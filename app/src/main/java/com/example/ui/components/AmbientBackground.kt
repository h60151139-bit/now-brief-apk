package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.model.BriefTimePeriod
import com.example.ui.theme.LocalBriefPalette
import kotlin.math.PI
import kotlin.math.sin

private data class StarPoint(
  val xFraction: Float,
  val yFraction: Float,
  val radius: Float,
  val phase: Float,
  val isFourPoint: Boolean = false,
)

private val AmbientStars =
  listOf(
    StarPoint(0.11f, 0.06f, 2.0f, 0.00f),
    StarPoint(0.28f, 0.04f, 1.5f, 0.25f),
    StarPoint(0.52f, 0.09f, 1.8f, 0.50f, isFourPoint = true),
    StarPoint(0.71f, 0.05f, 2.2f, 0.72f),
    StarPoint(0.89f, 0.11f, 2.4f, 0.14f, isFourPoint = true),
    StarPoint(0.17f, 0.16f, 1.4f, 0.85f),
    StarPoint(0.41f, 0.14f, 1.2f, 0.38f),
    StarPoint(0.64f, 0.17f, 1.6f, 0.63f),
    StarPoint(0.83f, 0.21f, 1.5f, 0.19f),
    StarPoint(0.94f, 0.29f, 1.8f, 0.44f),
    StarPoint(0.06f, 0.27f, 1.6f, 0.77f),
    StarPoint(0.24f, 0.24f, 1.3f, 0.55f),
    StarPoint(0.76f, 0.33f, 1.4f, 0.08f),
    StarPoint(0.90f, 0.63f, 1.9f, 0.31f, isFourPoint = true),
    StarPoint(0.09f, 0.66f, 1.6f, 0.69f),
    StarPoint(0.19f, 0.76f, 1.5f, 0.21f),
    StarPoint(0.44f, 0.83f, 1.4f, 0.48f),
    StarPoint(0.73f, 0.79f, 1.7f, 0.89f),
    StarPoint(0.86f, 0.87f, 1.5f, 0.12f),
    StarPoint(0.32f, 0.91f, 1.3f, 0.57f),
    StarPoint(0.61f, 0.93f, 1.8f, 0.34f, isFourPoint = true),
    StarPoint(0.14f, 0.49f, 1.1f, 0.93f),
    StarPoint(0.95f, 0.46f, 1.3f, 0.61f),
  )

private data class AmbientOrb(
  val xFraction: Float,
  val yStart: Float,
  val radiusDp: Float,
  val phase: Float,
)

private val FloatingMotes =
  listOf(
    AmbientOrb(0.16f, 0.18f, 2.4f, 0.00f),
    AmbientOrb(0.44f, 0.12f, 1.9f, 0.30f),
    AmbientOrb(0.78f, 0.15f, 2.8f, 0.55f),
    AmbientOrb(0.89f, 0.28f, 2.1f, 0.80f),
    AmbientOrb(0.29f, 0.34f, 1.7f, 0.18f),
    AmbientOrb(0.65f, 0.72f, 2.6f, 0.62f),
    AmbientOrb(0.18f, 0.79f, 2.2f, 0.42f),
    AmbientOrb(0.84f, 0.84f, 2.0f, 0.91f),
    AmbientOrb(0.51f, 0.91f, 2.3f, 0.25f),
    AmbientOrb(0.93f, 0.58f, 1.8f, 0.73f),
  )

@Composable
fun AmbientBriefBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val infinite = rememberInfiniteTransition(label = "ambient_sky")

  val twinkle by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
      label = "twinkle",
    )

  val glowDrift by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(9500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "glow_drift",
    )

  val shootingStarProgress by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(7600, easing = LinearEasing), RepeatMode.Restart),
      label = "shooting_star",
    )

  val isNight = palette.period == BriefTimePeriod.NIGHT
  val isEvening = palette.period == BriefTimePeriod.EVENING

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Base vertical pastel (light) or twilight/midnight (dark) gradient
      drawRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(palette.bgTop, palette.bgBottom),
            startY = 0f,
            endY = size.height,
          )
      )

      if (palette.isLight) {
        // Pastel drifting aurora/watercolor washes matching 54779, 54780, 54781
        val topLeftCenter = Offset(size.width * (0.18f + glowDrift * 0.14f), size.height * (0.10f + glowDrift * 0.05f))
        drawRect(
          brush =
            Brush.radialGradient(
              colors = listOf(palette.bgGlowPrimary, Color.Transparent),
              center = topLeftCenter,
              radius = size.width * 0.98f,
            )
        )

        val midLeftCenter = Offset(size.width * (0.08f + glowDrift * 0.12f), size.height * (0.56f - glowDrift * 0.08f))
        drawRect(
          brush =
            Brush.radialGradient(
              colors = listOf(palette.bgGlowSecondary, Color.Transparent),
              center = midLeftCenter,
              radius = size.width * 1.05f,
            )
        )

        val bottomRightCenter = Offset(size.width * (0.86f - glowDrift * 0.14f), size.height * (0.78f - glowDrift * 0.06f))
        drawRect(
          brush =
            Brush.radialGradient(
              colors = listOf(palette.bgGlowAccent, Color.Transparent),
              center = bottomRightCenter,
              radius = size.width * 0.95f,
            )
        )

        // Subtle drifting luminous shimmer motes
        FloatingMotes.forEach { mote ->
          val wave = ((twinkle + mote.phase) % 1f)
          val alpha = (0.16f + 0.34f * sin(wave * PI).toFloat())
          val driftX = sin((wave + mote.phase) * 2f * PI).toFloat() * 12f * density
          val driftY = (0.5f - wave) * 22f * density
          drawCircle(
            color = palette.moteColor.copy(alpha = alpha),
            radius = mote.radiusDp * density * 0.85f,
            center = Offset(size.width * mote.xFraction + driftX, size.height * mote.yStart + driftY),
          )
        }
      } else {
        // Dark-mode drifting radial atmosphere
        val topGlowX = size.width * (0.58f + glowDrift * 0.26f)
        val topGlowY = size.height * (-0.06f + glowDrift * 0.08f)
        drawRect(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  palette.bgGlowPrimary.copy(
                    alpha = (palette.bgGlowPrimary.alpha * 1.18f).coerceAtMost(0.65f)
                  ),
                  Color.Transparent,
                ),
              center = Offset(topGlowX, topGlowY),
              radius = size.width * (1.05f + glowDrift * 0.16f),
            )
        )

        val botGlowX = size.width * (0.28f - glowDrift * 0.12f)
        val botGlowY = size.height * (0.64f - glowDrift * 0.08f)
        drawRect(
          brush =
            Brush.radialGradient(
              colors = listOf(palette.bgGlowSecondary, Color.Transparent),
              center = Offset(botGlowX, botGlowY),
              radius = size.width * 1.18f,
            )
        )

        if (isNight || isEvening) {
          val alphaMultiplier = if (isNight) 1.0f else 0.55f
          AmbientStars.forEach { star ->
            val wave = ((twinkle + star.phase) % 1f)
            val rawAlpha = 0.18f + 0.72f * sin(wave * PI).toFloat()
            val starAlpha = rawAlpha * alphaMultiplier
            val center = Offset(size.width * star.xFraction, size.height * star.yFraction)
            val starColor = Color(0xFFEAF2FF).copy(alpha = starAlpha)

            if (star.isFourPoint) {
              val r = star.radius * density * (1.15f + 0.45f * sin(wave * PI).toFloat())
              drawSparkleStar(center = center, radius = r, color = starColor)
            } else {
              drawCircle(
                color = starColor,
                radius = star.radius * density * 0.72f,
                center = center,
              )
            }
          }

          if (isNight && shootingStarProgress in 0.12f..0.28f) {
            val t = (shootingStarProgress - 0.12f) / 0.16f
            val fade = sin(t * PI).toFloat()
            val startX = size.width * (0.12f + t * 0.68f)
            val startY = size.height * (0.06f + t * 0.18f)
            val tailX = startX - size.width * 0.18f
            val tailY = startY - size.height * 0.055f
            drawLine(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      Color(0xFFDDF0FF).copy(alpha = 0.72f * fade),
                      Color.White.copy(alpha = 0.92f * fade),
                    ),
                  start = Offset(tailX, tailY),
                  end = Offset(startX, startY),
                ),
              start = Offset(tailX, tailY),
              end = Offset(startX, startY),
              strokeWidth = 1.8f * density,
              cap = StrokeCap.Round,
            )
          }
        } else {
          FloatingMotes.forEach { mote ->
            val wave = ((twinkle + mote.phase) % 1f)
            val alpha = 0.10f + 0.30f * sin(wave * PI).toFloat()
            val driftX = sin((wave + mote.phase) * 2f * PI).toFloat() * 14f * density
            val driftY = (0.5f - wave) * 28f * density
            drawCircle(
              color = palette.moteColor.copy(alpha = alpha),
              radius = mote.radiusDp * density * 0.78f,
              center = Offset(size.width * mote.xFraction + driftX, size.height * mote.yStart + driftY),
            )
          }
        }
      }
    }

    content()
  }
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
  val path =
    Path().apply {
      moveTo(center.x, center.y - radius)
      quadraticTo(center.x, center.y, center.x + radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y + radius)
      quadraticTo(center.x, center.y, center.x - radius, center.y)
      quadraticTo(center.x, center.y, center.x, center.y - radius)
      close()
    }
  drawPath(path = path, color = color)
}
