package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherGlyph
import com.example.ui.theme.CloudLight
import com.example.ui.theme.CloudShadow
import com.example.ui.theme.MistGrey
import com.example.ui.theme.MoonCream
import com.example.ui.theme.MoonGold
import com.example.ui.theme.RainBlue
import com.example.ui.theme.StarSparkle
import com.example.ui.theme.SunGoldCore
import com.example.ui.theme.SunGoldOuter
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WeatherGlyphIcon(
  glyph: WeatherGlyph,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  val transition = rememberInfiniteTransition(label = "weather_glyph_anim")

  val breathe by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "breathe",
    )

  val rainLoop by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
      label = "rain_loop",
    )

  Canvas(
    modifier =
      modifier
        .size(size)
        .then(
          if (contentDescription != null) {
            Modifier.semantics { this.contentDescription = contentDescription }
          } else {
            Modifier
          }
        )
  ) {
    val swayX = (breathe - 0.5f) * this.size.width * 0.055f

    when (glyph) {
      WeatherGlyph.SUNNY ->
        drawSun(
          center = center,
          radius = this.size.minDimension * (0.33f + breathe * 0.025f),
          haloScale = 1.50f + breathe * 0.35f,
        )
      WeatherGlyph.PARTLY_CLOUDY_DAY -> {
        drawSun(
          center = Offset(this.size.width * 0.62f, this.size.height * 0.36f),
          radius = this.size.minDimension * (0.22f + breathe * 0.015f),
          haloScale = 1.50f + breathe * 0.28f,
        )
        drawCloud(
          centerX = this.size.width * 0.45f + swayX,
          bottomY = this.size.height * 0.78f,
          scale = this.size.minDimension * 0.66f,
          colorTop = CloudLight,
          colorBottom = CloudShadow,
        )
      }
      WeatherGlyph.CLOUDY -> {
        drawCloud(
          centerX = this.size.width * 0.56f - swayX * 0.7f,
          bottomY = this.size.height * 0.66f,
          scale = this.size.minDimension * 0.54f,
          colorTop = CloudShadow,
          colorBottom = MistGrey,
        )
        drawCloud(
          centerX = this.size.width * 0.46f + swayX,
          bottomY = this.size.height * 0.78f,
          scale = this.size.minDimension * 0.68f,
          colorTop = CloudLight,
          colorBottom = CloudShadow,
        )
      }
      WeatherGlyph.RAIN_DAY,
      WeatherGlyph.RAIN_NIGHT -> {
        drawCloud(
          centerX = this.size.width * 0.50f + swayX * 0.4f,
          bottomY = this.size.height * 0.66f,
          scale = this.size.minDimension * 0.70f,
          colorTop = CloudLight,
          colorBottom = CloudShadow,
        )
        drawAnimatedRainDrops(count = 3, loop = rainLoop)
      }
      WeatherGlyph.HEAVY_RAIN -> {
        drawCloud(
          centerX = this.size.width * 0.50f + swayX * 0.5f,
          bottomY = this.size.height * 0.63f,
          scale = this.size.minDimension * 0.72f,
          colorTop = CloudShadow,
          colorBottom = MistGrey,
        )
        drawAnimatedRainDrops(count = 4, loop = rainLoop)
      }
      WeatherGlyph.STORM -> {
        drawCloud(
          centerX = this.size.width * 0.50f,
          bottomY = this.size.height * 0.63f,
          scale = this.size.minDimension * 0.72f,
          colorTop = CloudShadow,
          colorBottom = MistGrey,
        )
        drawLightningBolt(flashAlpha = 0.65f + 0.35f * sin(rainLoop * 2f * PI).toFloat().coerceAtLeast(0f))
      }
      WeatherGlyph.FOG_DAY -> {
        drawSun(
          center = Offset(this.size.width * 0.50f, this.size.height * 0.36f),
          radius = this.size.minDimension * 0.21f,
          haloScale = 1.50f + breathe * 0.20f,
        )
        drawMistLines(drift = swayX * 1.4f)
      }
      WeatherGlyph.FOG_NIGHT -> {
        drawCrescentMoon(
          center = Offset(this.size.width * 0.50f, this.size.height * 0.36f),
          radius = this.size.minDimension * 0.24f,
          color = MoonCream,
          haloScale = 1.45f + breathe * 0.25f,
        )
        drawMistLines(drift = swayX * 1.4f)
      }
      WeatherGlyph.SNOW -> {
        drawCloud(
          centerX = this.size.width * 0.50f + swayX * 0.3f,
          bottomY = this.size.height * 0.64f,
          scale = this.size.minDimension * 0.68f,
          colorTop = CloudLight,
          colorBottom = CloudShadow,
        )
        val dotR = this.size.minDimension * 0.048f
        val xs = listOf(0.33f, 0.50f, 0.67f)
        xs.forEachIndexed { idx, xRatio ->
          val p = (rainLoop + idx * 0.33f) % 1f
          val y = this.size.height * (0.71f + p * 0.24f)
          val x = this.size.width * xRatio + sin(p * 2f * PI).toFloat() * this.size.width * 0.03f
          val a = sin(p * PI).toFloat()
          drawCircle(Color.White.copy(alpha = a), dotR, Offset(x, y))
        }
      }
      WeatherGlyph.CLEAR_NIGHT -> {
        drawCrescentMoon(
          center = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
          radius = this.size.minDimension * 0.33f,
          color = MoonGold,
          haloScale = 1.48f + breathe * 0.32f,
        )
      }
      WeatherGlyph.CLEAR_NIGHT_STARS -> {
        drawCrescentMoon(
          center = Offset(this.size.width * 0.46f, this.size.height * 0.53f),
          radius = this.size.minDimension * 0.30f,
          color = MoonGold,
          haloScale = 1.45f + breathe * 0.28f,
        )
        drawStarDot(
          Offset(this.size.width * 0.76f, this.size.height * 0.28f),
          this.size.minDimension * (0.075f + 0.045f * breathe),
          alpha = 0.62f + 0.38f * breathe,
        )
        drawCircle(
          color = StarSparkle.copy(alpha = 0.45f + 0.55f * (1f - breathe)),
          radius = this.size.minDimension * 0.036f,
          center = Offset(this.size.width * 0.24f, this.size.height * 0.24f),
        )
      }
      WeatherGlyph.PARTLY_CLOUDY_NIGHT -> {
        drawCrescentMoon(
          center = Offset(this.size.width * 0.56f, this.size.height * 0.40f),
          radius = this.size.minDimension * 0.26f,
          color = MoonGold,
          haloScale = 1.42f + breathe * 0.22f,
        )
        drawCloud(
          centerX = this.size.width * 0.44f + swayX,
          bottomY = this.size.height * 0.77f,
          scale = this.size.minDimension * 0.58f,
          colorTop = CloudLight,
          colorBottom = CloudShadow,
        )
      }
    }
  }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, haloScale: Float) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(SunGoldCore.copy(alpha = 0.34f), Color.Transparent),
        center = center,
        radius = radius * haloScale,
      ),
    radius = radius * haloScale,
    center = center,
  )
  drawCircle(
    brush =
      Brush.linearGradient(
        colors = listOf(SunGoldCore, SunGoldOuter),
        start = Offset(center.x - radius, center.y - radius),
        end = Offset(center.x + radius, center.y + radius),
      ),
    radius = radius,
    center = center,
  )
}

private fun DrawScope.drawCrescentMoon(
  center: Offset,
  radius: Float,
  color: Color,
  haloScale: Float,
) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(color.copy(alpha = 0.24f), Color.Transparent),
        center = center,
        radius = radius * haloScale,
      ),
    radius = radius * haloScale,
    center = center,
  )
  val outer =
    Path().apply {
      addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }
  val cutout =
    Path().apply {
      val cutR = radius * 0.86f
      val cutCx = center.x + radius * 0.40f
      val cutCy = center.y - radius * 0.26f
      addOval(Rect(cutCx - cutR, cutCy - cutR, cutCx + cutR, cutCy + cutR))
    }
  drawPath(path = Path.combine(PathOperation.Difference, outer, cutout), color = color)
}

private fun DrawScope.drawCloud(
  centerX: Float,
  bottomY: Float,
  scale: Float,
  colorTop: Color,
  colorBottom: Color,
) {
  val width = scale * 1.05f
  val height = scale * 0.36f
  val path =
    Path().apply {
      addRoundRect(
        RoundRect(
          left = centerX - width * 0.5f,
          top = bottomY - height,
          right = centerX + width * 0.5f,
          bottom = bottomY,
          cornerRadius = CornerRadius(height * 0.5f, height * 0.5f),
        )
      )
      val r1 = scale * 0.23f
      addOval(Rect(centerX - width * 0.26f - r1, bottomY - height * 0.7f - r1, centerX - width * 0.26f + r1, bottomY - height * 0.7f + r1))
      val r2 = scale * 0.29f
      addOval(Rect(centerX - width * 0.02f - r2, bottomY - height * 0.88f - r2, centerX - width * 0.02f + r2, bottomY - height * 0.88f + r2))
      val r3 = scale * 0.20f
      addOval(Rect(centerX + width * 0.26f - r3, bottomY - height * 0.65f - r3, centerX + width * 0.26f + r3, bottomY - height * 0.65f + r3))
    }
  drawPath(
    path = path,
    brush =
      Brush.verticalGradient(
        colors = listOf(colorTop, colorBottom),
        startY = bottomY - scale * 0.68f,
        endY = bottomY,
      ),
  )
}

private fun DrawScope.drawAnimatedRainDrops(count: Int, loop: Float) {
  val strokeWidth = size.minDimension * 0.062f
  val slant = size.width * 0.06f
  val spanStart = if (count == 4) 0.24f else 0.30f
  val spanEnd = if (count == 4) 0.76f else 0.70f
  val step = if (count > 1) (spanEnd - spanStart) / (count - 1) else 0f

  for (i in 0 until count) {
    val p = (loop + i * 0.27f) % 1f
    val alpha = sin(p * PI).toFloat()
    val xStart = size.width * (spanStart + step * i) - slant * p * 0.6f
    val yStart = size.height * (0.66f + p * 0.16f)
    val dropLen = size.height * 0.11f
    drawLine(
      color = RainBlue.copy(alpha = alpha),
      start = Offset(xStart, yStart),
      end = Offset(xStart - slant, yStart + dropLen),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawLightningBolt(flashAlpha: Float) {
  val bolt =
    Path().apply {
      moveTo(size.width * 0.54f, size.height * 0.60f)
      lineTo(size.width * 0.42f, size.height * 0.77f)
      lineTo(size.width * 0.51f, size.height * 0.77f)
      lineTo(size.width * 0.46f, size.height * 0.94f)
      lineTo(size.width * 0.60f, size.height * 0.73f)
      lineTo(size.width * 0.51f, size.height * 0.73f)
      close()
    }
  drawPath(bolt, color = SunGoldCore.copy(alpha = flashAlpha))
}

private fun DrawScope.drawMistLines(drift: Float) {
  val stroke = size.minDimension * 0.065f
  val y1 = size.height * 0.62f
  val y2 = size.height * 0.76f
  val y3 = size.height * 0.89f
  drawLine(MistGrey.copy(alpha = 0.88f), Offset(size.width * 0.22f + drift, y1), Offset(size.width * 0.78f + drift, y1), stroke, StrokeCap.Round)
  drawLine(MistGrey.copy(alpha = 0.70f), Offset(size.width * 0.16f - drift, y2), Offset(size.width * 0.84f - drift, y2), stroke, StrokeCap.Round)
  drawLine(MistGrey.copy(alpha = 0.52f), Offset(size.width * 0.28f + drift * 0.7f, y3), Offset(size.width * 0.72f + drift * 0.7f, y3), stroke, StrokeCap.Round)
}

private fun DrawScope.drawStarDot(center: Offset, radius: Float, alpha: Float) {
  val path =
    Path().apply {
      moveTo(center.x, center.y - radius)
      quadraticTo(center.x, center.y, center.x + radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y + radius)
      quadraticTo(center.x, center.y, center.x - radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y - radius)
      close()
    }
  drawPath(path = path, color = StarSparkle.copy(alpha = alpha))
}
