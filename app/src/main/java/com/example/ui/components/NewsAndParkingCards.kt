package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Samsung One UI-style "Let's get you caught up on the day's news." card.
 * Opens Samsung News if installed, otherwise Google News in the browser.
 */
@Composable
fun DailyNewsBriefCard(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val accentBlue = if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder

  Column(
    modifier = modifier.fillMaxWidth().testTag("daily_news_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append("Let's get you caught up on ")
          }
          withStyle(SpanStyle(color = accentBlue, fontWeight = FontWeight.SemiBold)) {
            append("the day's news")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(".")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 20.sp,
      lineHeight = 26.sp,
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable {
            val samsungNews =
              context.packageManager.getLaunchIntentForPackage("com.samsung.android.app.spage")
            val intent =
              samsungNews
                ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://news.google.com")).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            val launched = runCatching { context.startActivity(intent) }.isSuccess
            if (!launched) {
              Toast.makeText(context, "Unable to open News.", Toast.LENGTH_SHORT).show()
            }
          }
          .padding(horizontal = 18.dp, vertical = 16.dp)
          .testTag("daily_news_card"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF3A82D9).copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.Newspaper,
          contentDescription = "Day's news",
          tint = accentBlue,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Top headlines",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.5.sp,
          color = palette.textPrimary,
        )
        Text(
          text = "Tap to read today's latest news",
          fontFamily = InterFontFamily,
          fontSize = 13.sp,
          color = palette.textMuted,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
        contentDescription = "Open news",
        tint = palette.textMuted,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

/**
 * Conditional "You parked here." mini-map card shown only when a saved parking spot exists.
 */
@Composable
fun ParkingSpotCard(
  label: String,
  lat: Double,
  lng: Double,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (label.isBlank()) return
  val context = LocalContext.current
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val accentBlue = if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder

  Column(
    modifier = modifier.fillMaxWidth().testTag("parking_spot_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append("You parked ")
          }
          withStyle(SpanStyle(color = accentBlue, fontWeight = FontWeight.SemiBold)) {
            append("here")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(".")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 20.sp,
      lineHeight = 26.sp,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable {
            val geoIntent =
              Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})"),
              ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            runCatching { context.startActivity(geoIntent) }
          }
          .testTag("parking_spot_card"),
    ) {
      // Crisp vector mini-map with blue dot and red P pin
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(if (palette.isLight) Color(0xFFE7EFF7) else Color(0xFF222D40)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val roadColor = if (palette.isLight) Color.White else Color(0xFF334155)
          val parkColor = if (palette.isLight) Color(0xFFCDEBD7) else Color(0xFF1F3B36)

          drawRect(color = parkColor, topLeft = Offset(w * 0.06f, h * 0.14f), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.56f))
          drawLine(roadColor, Offset(0f, h * 0.45f), Offset(w, h * 0.58f), strokeWidth = 16f, cap = StrokeCap.Round)
          drawLine(roadColor, Offset(w * 0.54f, 0f), Offset(w * 0.42f, h), strokeWidth = 14f, cap = StrokeCap.Round)
          drawLine(roadColor, Offset(w * 0.80f, 0f), Offset(w * 0.72f, h), strokeWidth = 10f, cap = StrokeCap.Round)

          // Current dot
          drawCircle(Color(0xFF3A82D9).copy(alpha = 0.22f), radius = 16f, center = Offset(w * 0.36f, h * 0.50f))
          drawCircle(Color(0xFF3A82D9), radius = 7f, center = Offset(w * 0.36f, h * 0.50f))
        }

        // Red P badge
        Box(
          modifier =
            Modifier.align(Alignment.Center)
              .size(30.dp)
              .clip(CircleShape)
              .background(Color(0xFFE15241))
              .border(2.dp, Color.White, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "P",
            color = Color.White,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Tap to open directions",
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            color = palette.textMuted,
          )
        }
        IconButton(
          onClick = onClear,
          modifier = Modifier.size(48.dp).testTag("clear_parking_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Clear parking spot",
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
