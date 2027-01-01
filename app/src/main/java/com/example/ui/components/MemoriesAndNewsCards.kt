package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.AppLocale
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar

/**
 * Computes a dynamic date range label for last month's featured week
 * (e.g., "22–28 Nov 2026").
 */
fun computeLastMonthDateRange(): String {
  val cal = Calendar.getInstance()
  cal.set(Calendar.DAY_OF_MONTH, 1)
  cal.add(Calendar.MONTH, -1)
  val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  val endDay = (maxDay - 2).coerceAtLeast(7)
  val startDay = (endDay - 6).coerceAtLeast(1)
  val monthYear = SimpleDateFormat("MMM yyyy", AppLocale.displayLocale()).format(cal.time)
  return "$startDay–$endDay $monthYear"
}

/**
 * Opens the system Gallery app (prioritizing Samsung Gallery / Google Photos)
 * cleanly without requesting broad storage permissions.
 */
private fun openGalleryApp(context: Context) {
  val pm = context.packageManager
  val preferredPackages =
    listOf(
      "com.sec.android.gallery3d",
      "com.google.android.apps.photos",
    )
  for (pkg in preferredPackages) {
    val launchIntent = pm.getLaunchIntentForPackage(pkg)?.apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (launchIntent != null && runCatching { context.startActivity(launchIntent) }.isSuccess) {
      return
    }
  }
  val galleryIntent =
    Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_APP_GALLERY)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  val launched = runCatching { context.startActivity(galleryIntent) }.isSuccess
  if (!launched) {
    val fallback =
      Intent(Intent.ACTION_VIEW).apply {
        type = "image/*"
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val fallbackOk = runCatching { context.startActivity(fallback) }.isSuccess
    if (!fallbackOk) {
      Toast.makeText(
          context,
          context.getString(R.string.no_gallery_app_toast),
          Toast.LENGTH_SHORT,
        )
        .show()
    }
  }
}

data class MemoryStorySlide(
  val uri: String,
  val dateLabel: String,
)

/**
 * Automatically selects a featured photo URI from accessible system Gallery Memories
 * without broad storage permissions.
 */
fun resolveAutoMemoryPhoto(
  context: Context,
  savedUri: String = "",
): String = resolveAutoMemoryStory(context, savedUri).firstOrNull()?.uri.orEmpty()

/**
 * Builds an automatic multi-slide Story list from accessible system Gallery Memories
 * (prioritizing photos captured/modified during last month) without broad storage permissions.
 * Returns an empty list if no external URIs are currently accessible (UI falls back to cover slide).
 */
fun resolveAutoMemoryStory(
  context: Context,
  savedUri: String = "",
  maxSlides: Int = 6,
): List<MemoryStorySlide> {
  val lastMonthRange = previousMonthEpochRange()
  val allCandidates = linkedMapOf<String, Long>()

  if (savedUri.isNotBlank()) {
    val parsed = runCatching { Uri.parse(savedUri) }.getOrNull()
    if (parsed != null && isReadableImageUri(context, parsed)) {
      allCandidates[savedUri] = queryLastModifiedMs(context, parsed)
    }
  }

  runCatching {
    context.contentResolver.persistedUriPermissions.forEach { perm ->
      if (!perm.isReadPermission) return@forEach
      val uri = perm.uri
      if (DocumentsContract.isTreeUri(uri)) {
        collectImagesFromTree(context, uri, allCandidates, maxCount = 60)
      } else if (isReadableImageUri(context, uri)) {
        allCandidates[uri.toString()] = queryLastModifiedMs(context, uri)
      }
    }
  }

  if (allCandidates.isEmpty()) return emptyList()

  val lastMonthEntries =
    allCandidates.entries.filter { it.value in lastMonthRange.first..lastMonthRange.second }
  val pool =
    (if (lastMonthEntries.isNotEmpty()) lastMonthEntries else allCandidates.entries.toList())
      .sortedByDescending { it.value }

  val cal = Calendar.getInstance()
  val offset = ((cal.get(Calendar.YEAR) * 12) + cal.get(Calendar.MONTH) + cal.get(Calendar.WEEK_OF_MONTH)) % pool.size
  val rotated = pool.drop(offset) + pool.take(offset)
  val dayFmt = SimpleDateFormat("MMM d", AppLocale.displayLocale())

  return rotated.take(maxSlides).map { entry ->
    val label = if (entry.value > 0L) dayFmt.format(entry.value) else computeLastMonthDateRange()
    MemoryStorySlide(uri = entry.key, dateLabel = label)
  }
}

private fun previousMonthEpochRange(): Pair<Long, Long> {
  val start = Calendar.getInstance().apply {
    add(Calendar.MONTH, -1)
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }
  val end = (start.clone() as Calendar).apply {
    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
    set(Calendar.HOUR_OF_DAY, 23)
    set(Calendar.MINUTE, 59)
    set(Calendar.SECOND, 59)
    set(Calendar.MILLISECOND, 999)
  }
  return start.timeInMillis to end.timeInMillis
}

private fun collectImagesFromTree(
  context: Context,
  treeUri: Uri,
  out: MutableMap<String, Long>,
  maxCount: Int,
) {
  runCatching {
    val docId = DocumentsContract.getTreeDocumentId(treeUri)
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
    val projection =
      arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_MIME_TYPE,
        DocumentsContract.Document.COLUMN_LAST_MODIFIED,
      )
    context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
      val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
      val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
      val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
      while (cursor.moveToNext() && out.size < maxCount) {
        val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else null
        if (mime != null && mime.startsWith("image/") && idCol >= 0) {
          val childId = cursor.getString(idCol)
          val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
          val modMs = if (modCol >= 0 && !cursor.isNull(modCol)) cursor.getLong(modCol) else 0L
          out[childUri.toString()] = modMs
        }
      }
    }
  }
}

private fun queryLastModifiedMs(context: Context, uri: Uri): Long =
  runCatching {
    context.contentResolver
      .query(uri, arrayOf(DocumentsContract.Document.COLUMN_LAST_MODIFIED), null, null, null)
      ?.use { cursor ->
        if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else 0L
      } ?: 0L
  }.getOrDefault(0L)

private fun isReadableImageUri(context: Context, uri: Uri): Boolean {
  val type = runCatching { context.contentResolver.getType(uri) }.getOrNull()
  if (type != null && !type.startsWith("image/")) return false
  return runCatching {
    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
  }.getOrDefault(false)
}

/**
 * Memories briefing card shown automatically in the daily layout.
 * Uses an automatically selected featured image with zero manual photo picker UI
 * and zero broad storage permissions.
 * Tapping opens a full-screen gallery story modal with a shortcut to Gallery.
 */
@Composable
fun MemoriesBriefCard(
  photoUri: String,
  dateRangeLabel: String,
  onOpenStory: () -> Unit,
  headlineText: String = stringResource(R.string.memories_section_headline),
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val outerShape = RoundedCornerShape(24.dp)
  val innerShape = RoundedCornerShape(18.dp)
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_memories_cover) else null
  val fallbackPainter = painterResource(R.drawable.img_memories_cover)
  val imageModel: Any = photoUri.takeIf { it.isNotBlank() }?.let { Uri.parse(it) } ?: R.drawable.img_memories_cover

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = headlineText,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 18.sp,
      lineHeight = 25.sp,
      color = palette.textPrimary,
      modifier = Modifier.testTag("memories_section_headline"),
    )

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(outerShape)
          .background(palette.bannerSurface)
          .border(1.dp, palette.cardBorder, outerShape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = palette.rippleColor),
            onClick = onOpenStory,
          )
          .padding(10.dp)
          .testTag("memories_brief_card")
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 11f)
            .clip(innerShape)
      ) {
        AsyncImage(
          model = imageModel,
          contentDescription = stringResource(R.string.memories_card_title),
          placeholder = previewPainter ?: fallbackPainter,
          error = fallbackPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  0f to Color.Transparent,
                  0.45f to Color.Black.copy(alpha = 0.08f),
                  1f to Color.Black.copy(alpha = 0.72f),
                )
              )
        )

        // Subtle Story indicator pill
        Row(
          modifier =
            Modifier.align(Alignment.TopStart)
              .padding(12.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.42f))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "Story",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            color = Color.White,
            maxLines = 1,
          )
        }

        Column(
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = stringResource(R.string.memories_card_title),
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = dateRangeLabel,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.88f),
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

/**
 * Full-screen interactive Story viewer for automatically selected Gallery Memories.
 * Supports segmented auto-advance progress bars, tap left/right navigation,
 * pause/resume, and a direct shortcut to open system Gallery Memories.
 */
@Composable
fun MemoryStoryDialog(
  photoUri: String,
  dateRangeLabel: String,
  onDismiss: () -> Unit,
  slides: List<MemoryStorySlide> = emptyList(),
) {
  val context = LocalContext.current
  val fallbackPainter = painterResource(R.drawable.img_memories_cover)
  val storySlides =
    remember(slides, photoUri, dateRangeLabel) {
      when {
        slides.isNotEmpty() -> slides
        photoUri.isNotBlank() -> listOf(MemoryStorySlide(photoUri, dateRangeLabel))
        else -> listOf(MemoryStorySlide("", dateRangeLabel))
      }
    }

  var currentIndex by remember(storySlides) { mutableIntStateOf(0) }
  var lastSlideIndex by remember(storySlides) { mutableIntStateOf(0) }
  var isPaused by remember { mutableStateOf(false) }
  val progress = remember { Animatable(0f) }

  LaunchedEffect(currentIndex, isPaused, storySlides.size) {
    if (lastSlideIndex != currentIndex) {
      progress.snapTo(0f)
      lastSlideIndex = currentIndex
    }
    if (isPaused) return@LaunchedEffect
    if (progress.value >= 1f) progress.snapTo(0f)
    val remainingMs = ((1f - progress.value) * 4500f).toInt().coerceAtLeast(100)
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing),
    )
    if (currentIndex < storySlides.lastIndex) {
      progress.snapTo(0f)
      lastSlideIndex = currentIndex + 1
      currentIndex += 1
    } else if (storySlides.size > 1) {
      onDismiss()
    }
  }

  val activeSlide = storySlides.getOrElse(currentIndex) { MemoryStorySlide("", dateRangeLabel) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color(0xFF0A0D14))
          .pointerInput(storySlides.size) {
            detectTapGestures { offset ->
              when {
                offset.x < size.width * 0.30f -> {
                  if (currentIndex > 0) {
                    currentIndex -= 1
                  }
                }
                offset.x > size.width * 0.70f -> {
                  if (currentIndex < storySlides.lastIndex) {
                    currentIndex += 1
                  } else {
                    onDismiss()
                  }
                }
                else -> isPaused = !isPaused
              }
            }
          }
          .testTag("memory_story_dialog")
    ) {
      AnimatedContent(
        targetState = currentIndex,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
        label = "memory_story_slide",
      ) { idx ->
        val slide = storySlides.getOrElse(idx) { MemoryStorySlide("", dateRangeLabel) }
        val model: Any =
          slide.uri.takeIf { it.isNotBlank() }?.let { Uri.parse(it) } ?: R.drawable.img_memories_cover
        AsyncImage(
          model = model,
          contentDescription = stringResource(R.string.memories_card_title),
          placeholder = fallbackPainter,
          error = fallbackPainter,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.56f),
                0.22f to Color.Transparent,
                0.62f to Color.Black.copy(alpha = 0.25f),
                1f to Color.Black.copy(alpha = 0.88f),
              )
            )
      )

      // Top segmented Story progress bar + header
      Column(
        modifier =
          Modifier.align(Alignment.TopCenter)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          storySlides.indices.forEach { idx ->
            val fill =
              when {
                idx < currentIndex -> 1f
                idx == currentIndex -> progress.value
                else -> 0f
              }
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(3.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.34f))
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth(fill.coerceIn(0f, 1f))
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White)
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = stringResource(R.string.memories_title),
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 17.sp,
              color = Color.White,
            )
            Text(
              text =
                if (storySlides.size > 1) {
                  "${currentIndex + 1} / ${storySlides.size}  •  ${activeSlide.dateLabel}"
                } else {
                  activeSlide.dateLabel
                },
              fontFamily = InterFontFamily,
              fontSize = 12.sp,
              color = Color.White.copy(alpha = 0.80f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = { isPaused = !isPaused },
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.35f))
                  .testTag("memory_story_pause_button"),
            ) {
              Icon(
                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (isPaused) "Play story" else "Pause story",
                tint = Color.White,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.35f))
                  .testTag("memory_story_close_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = Color.White,
              )
            }
          }
        }
      }

      // Bottom story details & actions
      Column(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.memories_card_title),
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 26.sp,
          color = Color.White,
          textAlign = TextAlign.Center,
        )
        Text(
          text = activeSlide.dateLabel,
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 14.5.sp,
          color = Color.White.copy(alpha = 0.86f),
          textAlign = TextAlign.Center,
        )

        Text(
          text =
            if (storySlides.size > 1) {
              "Tap left/right to skip • Chosen automatically from Gallery Memories"
            } else {
              "Chosen automatically from your Gallery Memories"
            },
          fontFamily = InterFontFamily,
          fontSize = 12.5.sp,
          color = Color.White.copy(alpha = 0.72f),
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
          onClick = { openGalleryApp(context) },
          shape = CircleShape,
          colors = ButtonDefaults.buttonColors(containerColor = Color.White),
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("memory_open_gallery_button"),
        ) {
          Text(
            text = stringResource(R.string.memories_open_gallery),
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color(0xFF101622),
            maxLines = 1,
          )
        }
      }
    }
  }
}
