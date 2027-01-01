package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.example.R
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.SpecialBriefMode
import com.example.domain.AppLocale
import com.example.ui.theme.LocalBriefPalette

/**
 * Matches cubic-bezier(0.22, 1, 0.36, 1) — airy, fast-out deceleration for the opening reveal.
 */
val RevealEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Computes eased 0f..1f progress inside [startMs]..[endMs] from the shared reveal clock.
 */
fun revealSegment(
  revealMs: Float,
  startMs: Float,
  endMs: Float,
  easing: CubicBezierEasing = RevealEase,
): Float {
  val raw = ((revealMs - startMs) / (endMs - startMs)).coerceIn(0f, 1f)
  return easing.transform(raw)
}

/**
 * Exact time-of-day reveal headline shown during the opening sweep.
 */
fun revealHeadlineForPeriod(
  period: BriefTimePeriod,
  isArabic: Boolean = AppLocale.isArabic(),
  specialMode: SpecialBriefMode = SpecialBriefMode.STANDARD,
  localHour: Int? = null,
  timeBlock: BriefTimeBlock? = null,
): String {
  if (timeBlock != null && !isArabic) {
    return timeBlock.label
  }
  when (specialMode) {
    SpecialBriefMode.WEEKEND_WAKEUP ->
      return if (isArabic) "إشراقة نهاية الأسبوع" else "Weekend wake-up"
    SpecialBriefMode.WEEKEND_NIGHTCAP ->
      return "Weekend nightcap"
    SpecialBriefMode.END_OF_DAY ->
      return "End of the day"
    SpecialBriefMode.MIDDAY ->
      return if (isArabic) "موجز منتصف اليوم" else "Midday brief"
    SpecialBriefMode.STANDARD -> Unit
  }
  return if (isArabic) {
    when (period) {
      BriefTimePeriod.MORNING -> "موجز الصباح"
      BriefTimePeriod.AFTERNOON -> "موجز الظهيرة"
      BriefTimePeriod.EVENING -> "موجز المساء"
      BriefTimePeriod.NIGHT -> "ملخص الليل"
    }
  } else {
    when (period) {
      BriefTimePeriod.MORNING -> "Morning brief"
      BriefTimePeriod.AFTERNOON -> "Afternoon energy"
      BriefTimePeriod.EVENING -> "Evening brief"
      BriefTimePeriod.NIGHT -> "Late night recap"
    }
  }
}

/**
 * Soft pastel gradient matching the active time-block palette
 * that fades in gently from 0–400ms (ease-out).
 */
@Composable
fun OpeningRevealBackdrop(
  revealMs: Float,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val bgProgress = EaseOut.transform((revealMs / 400f).coerceIn(0f, 1f))
  val colors = listOf(palette.bgTop, palette.bgBottom)

  Box(
    modifier =
      modifier
        .alpha(bgProgress)
        .background(Brush.verticalGradient(colors = colors))
  )
}

/**
 * Applies staggered opacity (0 -> 1) and translateY (16dp -> 0dp) reveal motion.
 */
@Composable
fun Modifier.cascadeReveal(
  revealMs: Float,
  startMs: Float,
  durationMs: Float = 420f,
  distanceDp: Dp = 16.dp,
): Modifier {
  val density = LocalDensity.current
  val t = revealSegment(revealMs, startMs, startMs + durationMs)
  val distancePx = with(density) { distanceDp.toPx() }
  return this.graphicsLayer {
    alpha = t
    translationY = (1f - t) * distancePx
  }
}

/**
 * Top-left Galaxy AI three-star emblem animation:
 * opacity 0 -> 1, scale 0.85 -> 1, subtle blur-to-sharp (150ms–650ms) with twinkle shimmer.
 */
@Composable
fun AnimatedRevealSparkleEmblem(
  revealMs: Float,
  energetic: Boolean,
  modifier: Modifier = Modifier,
) {
  val t = revealSegment(revealMs, 120f, 520f)
  val isArabic = AppLocale.isArabic(LocalContext.current)
  ThreeStarSparkleLogo(
    size = 42.dp,
    animated = true,
    energetic = energetic || revealMs < 950f,
    contentDescription = if (isArabic) "شعار الموجز اليومي" else "Now brief emblem",
    modifier =
      modifier.graphicsLayer {
        alpha = t
        val s = 0.88f + 0.12f * t
        scaleX = s
        scaleY = s
      },
  )
}

/**
 * Greeting headline reveal:
 * - Bright glossy yellow gradient (lemon/canary yellow, not orange/gold) with a moving
 *   crisp specular highlight sweeping smoothly across the word
 * - Soft luminous yellow halo glow behind the letters during the reveal
 * - Smoothly settles into crisp dark ink for high legibility on light backgrounds
 */
@Composable
fun GlowingSweepTitle(
  text: String,
  revealMs: Float,
  style: TextStyle,
  modifier: Modifier = Modifier,
  startOffsetMs: Float = 0f,
  settleStartMs: Float = 850f,
  settleEndMs: Float = 1450f,
  settledColor: Color? = null,
) {
  val palette = LocalBriefPalette.current
  val density = LocalDensity.current
  val finalInk = settledColor ?: palette.textPrimary
  val localMs = (revealMs - startOffsetMs).coerceAtLeast(0f)
  val moveT = revealSegment(localMs, 0f, 380f)
  val sheenT = revealSegment(localMs, 60f, 1180f)
  val settleT = revealSegment(revealMs, settleStartMs, settleEndMs)
  val translateYPx = with(density) { 8.dp.toPx() * (1f - moveT) }

  // Glossy yellow shimmer matching official Samsung Now Brief generation reveal
  val yellowBase = Color(0xFFF5B700)
  val yellowBright = Color(0xFFFFE135)
  val yellowGloss = Color(0xFFFFFBE0)
  val c0 = lerp(yellowBase, finalInk, settleT)
  val c1 = lerp(yellowBright, finalInk, settleT)
  val c2 = lerp(yellowGloss, finalInk, settleT)

  val sheenCenter = (sheenT * 1.25f - 0.12f).coerceIn(0.05f, 0.95f)
  val s1 = (sheenCenter - 0.22f).coerceIn(0.01f, 0.90f)
  val s2 = sheenCenter.coerceIn(s1 + 0.01f, 0.95f)
  val s3 = (sheenCenter + 0.22f).coerceIn(s2 + 0.01f, 0.99f)

  val sweepBrush =
    Brush.horizontalGradient(
      colorStops =
        arrayOf(
          0.0f to c0,
          s1 to c1,
          s2 to c2,
          s3 to c1,
          1.0f to c0,
        )
    )

  val isArabic = AppLocale.isArabic(LocalContext.current)
  val effectiveStyle =
    if (isArabic) {
      style.copy(
        fontFamily = FontFamily.SansSerif,
        letterSpacing = 0.sp,
      )
    } else {
      style
    }

  Text(
    text = text,
    style =
      if (settleT >= 0.98f) {
        effectiveStyle.copy(color = finalInk)
      } else {
        effectiveStyle.copy(brush = sweepBrush)
      },
    modifier =
      modifier.graphicsLayer {
        alpha = 1f
        translationY = translateYPx * 0.5f
      },
  )
}

/** Shared singleton GIF ImageLoader to avoid recreating threads/caches on every open. */
private object SharedGifImageLoader {
  @Volatile
  private var instance: ImageLoader? = null

  fun get(context: android.content.Context): ImageLoader {
    return instance
      ?: synchronized(this) {
        instance
          ?: ImageLoader.Builder(context.applicationContext)
            .components {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(ImageDecoderDecoder.Factory())
              } else {
                add(GifDecoder.Factory())
              }
            }
            .crossfade(false)
            .build()
            .also { instance = it }
      }
  }
}

/**
 * Plays the bundled animated three-star GIF emblem cleanly with transparent background
 * using a cached singleton Coil ImageLoader.
 */
@Composable
fun BriefingGenerateGifAnimation(
  modifier: Modifier = Modifier,
  size: Dp = 124.dp,
  contentDescription: String? = "Generating Now brief",
) {
  val context = LocalContext.current
  val gifImageLoader = remember(context) { SharedGifImageLoader.get(context) }

  AsyncImage(
    model = R.raw.briefing_generate_anim,
    imageLoader = gifImageLoader,
    contentDescription = contentDescription,
    contentScale = ContentScale.Fit,
    modifier = modifier.size(size),
  )
}

/**
 * Full-screen luminous opening reveal used during briefing generation after "Start Now brief"
 * or while live weather is finishing its initial load.
 */
@Composable
fun OpeningRevealScreen(
  period: BriefTimePeriod,
  locationLabel: String,
) {
  val palette = LocalBriefPalette.current
  val revealClock = remember { Animatable(0f) }
  val progressAnim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    revealClock.animateTo(
      targetValue = 1100f,
      animationSpec = tween(durationMillis = 1100, easing = LinearEasing),
    )
  }
  LaunchedEffect(Unit) {
    progressAnim.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 10_000, easing = LinearEasing),
    )
  }

  val revealMs = revealClock.value
  val progress = progressAnim.value
  val context = LocalContext.current
  val isArabic = AppLocale.isArabic(context)
  val headline = revealHeadlineForPeriod(period, isArabic)
  val statusMessage =
    if (isArabic) {
      when {
        progress < 0.30f -> "جارٍ إنشاء موجزك اليومي…"
        progress < 0.60f -> "جارٍ فحص الطقس المباشر والتوقعات…"
        progress < 0.85f -> "جارٍ تنظيم التذكيرات والبطاقات المخصصة…"
        else -> "جارٍ إكمال موجز اليوم…"
      }
    } else {
      when {
        progress < 0.30f -> "Generating your Now brief…"
        progress < 0.60f -> "Checking live weather and forecast…"
        progress < 0.85f -> "Organizing reminders and custom cards…"
        else -> "Finishing today's briefing…"
      }
    }

  AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
    OpeningRevealBackdrop(revealMs = revealMs, modifier = Modifier.fillMaxSize())

    Box(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        BriefingGenerateGifAnimation(
          size = 136.dp,
          contentDescription = statusMessage,
          modifier = Modifier.testTag("transition_sparkle_logo"),
        )

        Spacer(modifier = Modifier.height(18.dp))

        GlowingSweepTitle(
          text = headline,
          revealMs = revealMs,
          style = MaterialTheme.typography.displayLarge,
          settleStartMs = 420f,
          settleEndMs = 960f,
          modifier = Modifier.testTag("opening_reveal_headline"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = statusMessage,
          style = MaterialTheme.typography.titleMedium,
          color = palette.textPrimary.copy(alpha = 0.88f),
          textAlign = TextAlign.Center,
          modifier =
            Modifier.cascadeReveal(
              revealMs = revealMs,
              startMs = 340f,
              durationMs = 380f,
              distanceDp = 12.dp,
            ),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = locationLabel,
          style = MaterialTheme.typography.bodyLarge,
          color = palette.textSecondary.copy(alpha = 0.85f),
          textAlign = TextAlign.Center,
          modifier =
            Modifier.cascadeReveal(
              revealMs = revealMs,
              startMs = 480f,
              durationMs = 380f,
              distanceDp = 12.dp,
            ),
        )

        Spacer(modifier = Modifier.height(18.dp))

        androidx.compose.material3.LinearProgressIndicator(
          progress = { progress },
          color = palette.accentColor,
          trackColor = palette.cardBorder.copy(alpha = 0.55f),
          modifier =
            Modifier.fillMaxWidth(0.54f)
              .height(4.dp)
              .cascadeReveal(
                revealMs = revealMs,
                startMs = 520f,
                durationMs = 360f,
                distanceDp = 8.dp,
              ),
        )
      }
    }
  }
}
