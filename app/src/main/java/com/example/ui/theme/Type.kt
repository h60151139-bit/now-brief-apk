package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSansFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val InterFontFamily = FontFamily(
  Font(R.font.inter, FontWeight.Normal),
  Font(R.font.inter, FontWeight.Medium),
  Font(R.font.inter, FontWeight.SemiBold),
  Font(R.font.inter, FontWeight.Bold),
)

fun nowBriefTypography(isArabic: Boolean): Typography {
  val displayFamily = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFamily = if (isArabic) FontFamily.SansSerif else InterFontFamily

  return Typography(
    displayLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (isArabic) 34.sp else 40.sp,
        lineHeight = if (isArabic) 48.sp else 46.sp,
        letterSpacing = if (isArabic) 0.sp else (-0.8).sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Normal,
        fontSize = if (isArabic) 19.sp else 21.sp,
        lineHeight = if (isArabic) 28.sp else 27.sp,
        letterSpacing = if (isArabic) 0.sp else (-0.2).sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = if (isArabic) 27.sp else 25.sp,
        letterSpacing = if (isArabic) 0.sp else (-0.2).sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = if (isArabic) 24.sp else 22.sp,
        letterSpacing = if (isArabic) 0.sp else (-0.1).sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = if (isArabic) 25.sp else 23.sp,
        letterSpacing = 0.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = if (isArabic) 22.sp else 20.sp,
        letterSpacing = if (isArabic) 0.sp else 0.1.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = if (isArabic) 18.sp else 16.sp,
        letterSpacing = if (isArabic) 0.sp else 0.2.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = if (isArabic) 0.sp else 0.2.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = if (isArabic) 0.sp else 0.3.sp,
      ),
  )
}

val NowBriefTypography = nowBriefTypography(isArabic = false)
