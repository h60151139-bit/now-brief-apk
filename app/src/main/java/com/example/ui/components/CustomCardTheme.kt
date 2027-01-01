package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLocale
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

data class OneUiSettingsColors(
  val isLight: Boolean,
  val settingsBg: Color,
  val cardBg: Color,
  val cardBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val divider: Color,
  val accentBlue: Color,
  val selectedChipBg: Color,
  val selectedChipText: Color,
  val switchTrackOn: Color,
  val switchTrackOff: Color,
  val pillSurface: Color,
)

@Composable
fun rememberOneUiSettingsColors(): OneUiSettingsColors {
  return remember {
    OneUiSettingsColors(
      isLight = true,
      settingsBg = Color(0xFFF3F4F8),
      cardBg = Color(0xFFFFFFFF),
      cardBorder = Color(0xFFE7EAF2),
      textPrimary = Color(0xFF141820),
      textSecondary = Color(0xFF5D6472),
      divider = Color(0xFFECEEF3),
      accentBlue = Color(0xFF3474F4),
      selectedChipBg = Color(0xFFBBD6FF),
      selectedChipText = Color(0xFF2164E6),
      switchTrackOn = Color(0xFF3876F6),
      switchTrackOff = Color(0xFFBFC6D4),
      pillSurface = Color(0xFFFFFFFF),
    )
  }
}

/**
 * Soft lavender-to-cream pastel gradient matching the One UI 9 Create custom card wizard
 * in light mode.
 */
@Composable
fun CustomCardWizardBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val bgBrush =
    remember {
      Brush.verticalGradient(
        0f to Color(0xFFCDE6FD),
        0.38f to Color(0xFFE7F5FA),
        0.72f to Color(0xFFF1F9F1),
        1f to Color(0xFFF3F8E9),
      )
    }
  Box(
    modifier =
      modifier.fillMaxSize().background(bgBrush).statusBarsPadding().navigationBarsPadding(),
    content = content,
  )
}

@Composable
fun OneUiTopBar(
  title: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  actions: @Composable RowScope.() -> Unit = {},
) {
  val colors = rememberOneUiSettingsColors()
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onBack,
      modifier = Modifier.size(48.dp).testTag("settings_back_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
        contentDescription = stringResource(R.string.cd_back),
        tint = colors.textPrimary,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.width(2.dp))
    Text(
      text = title,
      fontFamily = headingFont,
      fontWeight = FontWeight.Bold,
      fontSize = 21.sp,
      color = colors.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Row(verticalAlignment = Alignment.CenterVertically, content = actions)
  }
}

@Composable
fun OutlinedCircleInfoIcon(
  onClick: () -> Unit,
  testTag: String,
  tint: Color = rememberOneUiSettingsColors().textPrimary,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  IconButton(
    onClick = onClick,
    modifier = Modifier.size(48.dp).testTag(testTag),
  ) {
    Box(
      modifier = Modifier.size(22.dp).border(1.6.dp, tint, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Outlined.PriorityHigh,
        contentDescription = if (isArabic) "حدود البطاقات" else "Limits info",
        tint = tint,
        modifier = Modifier.size(14.dp),
      )
    }
  }
}

/**
 * Small circular blue-to-teal sunrise badge used on Custom card limits cards.
 */
@Composable
fun NowBriefMiniBadge(size: Dp = 26.dp) {
  Canvas(modifier = Modifier.size(size).clip(CircleShape)) {
    val w = this.size.width
    val h = this.size.height
    drawRect(
      brush =
        Brush.verticalGradient(
          0f to Color(0xFF839DFF),
          0.5f to Color(0xFF39A0F7),
          1f to Color(0xFF3BD3CB),
        )
    )
    val horizonY = h * 0.56f
    drawArc(
      color = Color.White,
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = true,
      topLeft = Offset(w * 0.25f, h * 0.30f),
      size = Size(w * 0.50f, h * 0.52f),
    )
    drawRoundRect(
      color = Color.White,
      topLeft = Offset(w * 0.18f, horizonY - h * 0.04f),
      size = Size(w * 0.64f, h * 0.08f),
      cornerRadius = CornerRadius(h * 0.05f),
    )
    drawRoundRect(
      color = Color.White.copy(alpha = 0.65f),
      topLeft = Offset(w * 0.28f, horizonY + h * 0.11f),
      size = Size(w * 0.44f, h * 0.065f),
      cornerRadius = CornerRadius(h * 0.04f),
    )
  }
}

/**
 * Layered neon cyber-grid artwork for the Videos subject card thumbnail.
 */
@Composable
fun VideosSubjectThumbnail(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.clip(RoundedCornerShape(14.dp))) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.linearGradient(
          0f to Color(0xFF0A071B),
          0.55f to Color(0xFF1A1040),
          1f to Color(0xFF071A38),
        )
    )
    val colors = listOf(Color(0xFF38D4FF), Color(0xFFFF3E9D), Color(0xFF8C52FF), Color(0xFF28F0B4))
    // Glowing angled screen panes
    for (i in 0..5) {
      val x = w * (0.08f + i * 0.15f)
      val y = h * (0.14f + (i % 3) * 0.16f)
      val paneW = w * 0.22f
      val paneH = h * (0.42f - (i % 2) * 0.10f)
      val c = colors[i % colors.size]
      val path =
        Path().apply {
          moveTo(x, y)
          lineTo(x + paneW, y - h * 0.05f)
          lineTo(x + paneW, y + paneH)
          lineTo(x, y + paneH + h * 0.06f)
          close()
        }
      drawPath(path, brush = Brush.verticalGradient(listOf(c.copy(alpha = 0.72f), c.copy(alpha = 0.18f))))
    }
    // Crisp horizontal grid light bars
    for (row in 1..4) {
      val gy = h * (row * 0.19f)
      drawLine(
        color = Color(0xFF88E8FF).copy(alpha = 0.35f),
        start = Offset(0f, gy),
        end = Offset(w, gy - h * 0.06f),
        strokeWidth = 1.6f,
      )
    }
    // Center bright play triangle hint
    val cx = w * 0.50f
    val cy = h * 0.52f
    val r = w * 0.13f
    val tri =
      Path().apply {
        moveTo(cx - r * 0.55f, cy - r * 0.78f)
        lineTo(cx + r * 0.85f, cy)
        lineTo(cx - r * 0.55f, cy + r * 0.78f)
        close()
      }
    drawPath(tri, color = Color.White.copy(alpha = 0.90f))
  }
}

/**
 * Crisp pastel notepad + checklist artwork for the Notes & Reminders subject card thumbnail.
 */
@Composable
fun NotesRemindersSubjectThumbnail(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.clip(RoundedCornerShape(14.dp))) {
    val w = size.width
    val h = size.height
    drawRect(
      brush =
        Brush.linearGradient(
          0f to Color(0xFFFFF3DC),
          0.55f to Color(0xFFFFE4C4),
          1f to Color(0xFFFED6B8),
        )
    )
    // Paper sheet
    val sheetLeft = w * 0.16f
    val sheetTop = h * 0.14f
    val sheetW = w * 0.68f
    val sheetH = h * 0.72f
    drawRoundRect(
      color = Color.White.copy(alpha = 0.95f),
      topLeft = Offset(sheetLeft, sheetTop),
      size = Size(sheetW, sheetH),
      cornerRadius = CornerRadius(w * 0.08f),
    )
    // Warm amber header strip
    drawRoundRect(
      color = Color(0xFFF59E42),
      topLeft = Offset(sheetLeft, sheetTop),
      size = Size(sheetW, h * 0.14f),
      cornerRadius = CornerRadius(w * 0.06f),
    )
    // Checklist lines + dots
    val rowYs = listOf(0.40f, 0.56f, 0.72f)
    rowYs.forEachIndexed { idx, yFrac ->
      val cy = h * yFrac
      drawCircle(
        color = if (idx == 0) Color(0xFF3474F4) else Color(0xFFE58C5E),
        radius = w * 0.04f,
        center = Offset(sheetLeft + sheetW * 0.18f, cy),
      )
      drawRoundRect(
        color = Color(0xFFD5DCE8),
        topLeft = Offset(sheetLeft + sheetW * 0.30f, cy - h * 0.025f),
        size = Size(sheetW * (if (idx == 2) 0.42f else 0.54f), h * 0.05f),
        cornerRadius = CornerRadius(h * 0.03f),
      )
    }
  }
}

@Composable
fun WizardPillButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  highlightedBorder: Boolean = false,
  glowingGenerate: Boolean = false,
  enabled: Boolean = true,
  testTag: String? = null,
) {
  val colors = rememberOneUiSettingsColors()
  val shape = CircleShape
  val bgModifier =
    if (glowingGenerate) {
      Modifier.background(
        Brush.horizontalGradient(
          listOf(Color(0xFFE5ECFF), Color(0xFFE6FAFF), Color(0xFFE9E8FF))
        )
      )
    } else {
      Modifier.background(colors.pillSurface.copy(alpha = if (enabled) 0.96f else 0.55f))
    }

  val borderModifier =
    when {
      glowingGenerate ->
        Modifier.border(
          1.5.dp,
          Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFF35C5D2), Color(0xFF6B7BFF))),
          shape,
        )
      highlightedBorder && enabled -> Modifier.border(1.5.dp, colors.accentBlue, shape)
      else -> Modifier.border(1.dp, colors.cardBorder, shape)
    }

  Box(
    modifier =
      modifier
        .heightIn(min = 50.dp)
        .clip(shape)
        .then(bgModifier)
        .then(borderModifier)
        .clickable(
          enabled = enabled,
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = colors.accentBlue.copy(alpha = 0.2f)),
          onClick = onClick,
        )
        .padding(horizontal = 24.dp, vertical = 12.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
    contentAlignment = Alignment.Center,
  ) {
    val headingFont =
      if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily
    Text(
      text = text,
      fontFamily = headingFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.5.sp,
      color = colors.textPrimary.copy(alpha = if (enabled) 1f else 0.4f),
      maxLines = 1,
    )
  }
}

@Composable
fun SettingsSwitchRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  val colors = rememberOneUiSettingsColors()
  val headingFont =
    if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 58.dp)
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .let { if (testTag != null) it.testTag(testTag) else it },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      fontFamily = headingFont,
      fontWeight = FontWeight.Medium,
      fontSize = 16.5.sp,
      color = colors.textPrimary,
      modifier = Modifier.weight(1f).padding(end = 12.dp),
    )
    androidx.compose.material3.Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        androidx.compose.material3.SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = colors.switchTrackOn,
          uncheckedThumbColor = Color.White,
          uncheckedTrackColor = colors.switchTrackOff,
          uncheckedBorderColor = Color.Transparent,
        ),
    )
  }
}
