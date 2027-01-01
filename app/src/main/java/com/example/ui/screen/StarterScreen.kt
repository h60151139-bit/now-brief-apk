package com.example.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BriefTimePeriod
import com.example.data.model.WeatherGlyph
import com.example.domain.AppLocale
import com.example.ui.components.AmbientBriefBackground
import com.example.ui.components.BriefingGenerateGifAnimation
import com.example.ui.components.WeatherGlyphIcon
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Starter / Onboarding screen matching the Now brief layout:
 * - Light-mode pastel gradient background adapting to time of day
 * - Bold dynamic check-in heading localized in English (LTR) or Arabic (RTL) + weather glyph
 * - Wide pill-shaped blue-to-teal gradient button
 */
@Composable
fun StarterOnboardingScreen(
  period: BriefTimePeriod,
  userName: String,
  weatherGlyph: WeatherGlyph,
  onStartNowBrief: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val context = LocalContext.current
  val isArabic = AppLocale.isArabic(context)
  val entrance = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    entrance.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
    )
  }

  val checkInWord =
    if (isArabic) {
      when (period) {
        BriefTimePeriod.MORNING -> "الصباح"
        BriefTimePeriod.AFTERNOON -> "الظهيرة"
        BriefTimePeriod.EVENING -> "المساء"
        BriefTimePeriod.NIGHT -> "الليل"
      }
    } else {
      when (period) {
        BriefTimePeriod.MORNING -> "Morning"
        BriefTimePeriod.AFTERNOON -> "Afternoon"
        BriefTimePeriod.EVENING -> "Evening"
        BriefTimePeriod.NIGHT -> "Night"
      }
    }

  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val bigFontSize = if (isArabic) 36.sp else 48.sp
  val bigLineHeight = if (isArabic) 48.sp else 53.sp
  val bigLetterSpacing = if (isArabic) 0.sp else (-1.1).sp

  val ctaBrush =
    if (palette.isLight) {
      Brush.horizontalGradient(
        colors = listOf(Color(0xFF3E7EDB), Color(0xFF289FA1))
      )
    } else {
      Brush.horizontalGradient(
        colors = listOf(Color(0xFF213C66), Color(0xFF264957), Color(0xFF244D4D))
      )
    }

  val ctaBorderColor =
    if (palette.isLight) Color.White.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.16f)

  val ctaGlowColor =
    if (palette.isLight) Color(0xFF2C99A8).copy(alpha = 0.25f) else Color(0xFF2D6582).copy(alpha = 0.36f)

  AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 28.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
      ) {
        // Bold dynamic check-in heading
        Column(
          modifier =
            Modifier.graphicsLayer {
              val t = entrance.value.coerceIn(0f, 1f)
              alpha = t
              translationY = (1f - t) * 24f
            },
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          val cleanName = userName.trim()
          if (isArabic) {
            Text(
              text = "موجز $checkInWord",
              fontFamily = headingFont,
              fontWeight = FontWeight.Bold,
              fontSize = bigFontSize,
              lineHeight = bigLineHeight,
              letterSpacing = 0.sp,
              color = palette.textPrimary,
              maxLines = 2,
              modifier = Modifier.testTag("starter_period_text"),
            )
            if (cleanName.isNotEmpty()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "أهلاً $cleanName!",
                  fontFamily = headingFont,
                  fontWeight = FontWeight.Bold,
                  fontSize = 32.sp,
                  lineHeight = 42.sp,
                  letterSpacing = 0.sp,
                  color = palette.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false).testTag("starter_name_text"),
                )
                Spacer(modifier = Modifier.width(12.dp))
                WeatherGlyphIcon(
                  glyph = weatherGlyph,
                  contentDescription = stringResource(R.string.cd_weather_icon, checkInWord),
                  size = 38.dp,
                )
              }
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "جاهز لك الآن!",
                  fontFamily = headingFont,
                  fontWeight = FontWeight.Bold,
                  fontSize = 32.sp,
                  lineHeight = 42.sp,
                  letterSpacing = 0.sp,
                  color = palette.textPrimary,
                  maxLines = 1,
                  modifier = Modifier.testTag("starter_name_text"),
                )
                Spacer(modifier = Modifier.width(12.dp))
                WeatherGlyphIcon(
                  glyph = weatherGlyph,
                  contentDescription = stringResource(R.string.cd_weather_icon, checkInWord),
                  size = 38.dp,
                )
              }
            }
          } else {
            Text(
              text = checkInWord,
              fontFamily = headingFont,
              fontWeight = FontWeight.Bold,
              fontSize = bigFontSize,
              lineHeight = bigLineHeight,
              letterSpacing = bigLetterSpacing,
              color = palette.textPrimary,
              maxLines = 1,
              modifier = Modifier.testTag("starter_period_text"),
            )
            if (cleanName.isNotEmpty()) {
              Text(
                text = "check-in,",
                fontFamily = headingFont,
                fontWeight = FontWeight.Bold,
                fontSize = bigFontSize,
                lineHeight = bigLineHeight,
                letterSpacing = bigLetterSpacing,
                color = palette.textPrimary,
                maxLines = 1,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "$cleanName!",
                  fontFamily = headingFont,
                  fontWeight = FontWeight.Bold,
                  fontSize = 46.sp,
                  lineHeight = 52.sp,
                  letterSpacing = (-1.0).sp,
                  color = palette.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false).testTag("starter_name_text"),
                )
                Spacer(modifier = Modifier.width(12.dp))
                WeatherGlyphIcon(
                  glyph = weatherGlyph,
                  contentDescription = "Current weather",
                  size = 38.dp,
                )
              }
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "check-in!",
                  fontFamily = headingFont,
                  fontWeight = FontWeight.Bold,
                  fontSize = bigFontSize,
                  lineHeight = bigLineHeight,
                  letterSpacing = bigLetterSpacing,
                  color = palette.textPrimary,
                  maxLines = 1,
                  modifier = Modifier.testTag("starter_name_text"),
                )
                Spacer(modifier = Modifier.width(12.dp))
                WeatherGlyphIcon(
                  glyph = weatherGlyph,
                  contentDescription = "Current weather",
                  size = 38.dp,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Subtitle
        Text(
          text = stringResource(R.string.starter_subtitle),
          fontFamily = bodyFont,
          fontWeight = FontWeight.Medium,
          fontSize = 18.sp,
          lineHeight = 26.sp,
          color = palette.textSecondary.copy(alpha = 0.92f),
          modifier =
            Modifier.graphicsLayer {
              val t = ((entrance.value - 0.14f) / 0.86f).coerceIn(0f, 1f)
              alpha = t
              translationY = (1f - t) * 20f
            },
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Centered wide pill-shaped blue-to-teal gradient CTA button
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .graphicsLayer {
                val t = ((entrance.value - 0.28f) / 0.72f).coerceIn(0f, 1f)
                alpha = t
                translationY = (1f - t) * 22f
                val s = 0.95f + 0.05f * t
                scaleX = s
                scaleY = s
              },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(0.84f)
                .widthIn(min = 240.dp, max = 310.dp)
                .height(60.dp)
                .shadow(
                  elevation = 16.dp,
                  shape = CircleShape,
                  ambientColor = ctaGlowColor,
                  spotColor = ctaGlowColor,
                )
                .clip(CircleShape)
                .background(ctaBrush)
                .border(1.dp, ctaBorderColor, CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.24f)),
                  onClick = onStartNowBrief,
                )
                .testTag("start_now_brief_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.starter_cta),
              fontFamily = headingFont,
              fontWeight = FontWeight.SemiBold,
              fontSize = 17.sp,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

/**
 * Brief animated transition screen displayed after tapping "Start Now brief",
 * featuring the energetic three-star teal-to-blue Galaxy AI emblem.
 */
@Composable
fun PreparingBriefScreen(
  locationLabel: String,
) {
  val palette = LocalBriefPalette.current
  val preparingTitle = stringResource(R.string.preparing_brief_title)

  AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.padding(24.dp),
      ) {
        BriefingGenerateGifAnimation(
          size = 128.dp,
          contentDescription = preparingTitle,
          modifier = Modifier.testTag("transition_sparkle_logo"),
        )
        Text(
          text = preparingTitle,
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )
        Text(
          text = locationLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textMuted,
        )
      }
    }
  }
}
