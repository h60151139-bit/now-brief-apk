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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

// Colors sampled directly from the attached three-star teal-cyan-royal-blue logo
private val StarTopTealStart = Color(0xFF1BB3BE)
private val StarTopTealEnd = Color(0xFF20DB9F)

private val StarBottomLeftBlue = Color(0xFF3A8BFF)
private val StarBottomLeftCyan = Color(0xFF1FD2DF)

private val StarRightRoyalStart = Color(0xFF3B87FF)
private val StarRightRoyalEnd = Color(0xFF2768EB)

/**
 * Flat front-facing three-star teal-to-blue sparkle emblem matching the attached reference:
 * - Small teal rounded four-point star (top-left)
 * - Medium cyan-to-blue rounded four-point star (bottom-left)
 * - Large royal-blue rounded four-point star (right)
 *
 * Includes continuous staggered twinkle, breathing scale, gentle rotation, float, and aura glow.
 */
@Composable
fun ThreeStarSparkleLogo(
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
  animated: Boolean = true,
  energetic: Boolean = false,
  contentDescription: String? = "Now brief logo",
) {
  val transition = rememberInfiniteTransition(label = "three_star_logo")
  val speedDivisor = if (energetic) 1.6f else 1.0f

  val cycleSmall by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = (1900 / speedDivisor).toInt(), easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "small_cycle",
    )

  val cycleMed by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation =
            tween(
              durationMillis = (2300 / speedDivisor).toInt(),
              delayMillis = 220,
              easing = FastOutSlowInEasing,
            ),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "med_cycle",
    )

  val cycleLarge by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation =
            tween(
              durationMillis = (2600 / speedDivisor).toInt(),
              delayMillis = 120,
              easing = FastOutSlowInEasing,
            ),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "large_cycle",
    )

  val auraPhase by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = (3400 / speedDivisor).toInt(), easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "aura_phase",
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
    val w = this.size.width
    val h = this.size.height

    val amp = if (energetic) 1.45f else 1.0f
    val smallScale = if (animated) 1f + (cycleSmall - 0.5f) * 0.24f * amp else 1f
    val medScale = if (animated) 1f + (0.5f - cycleMed) * 0.19f * amp else 1f
    val largeScale = if (animated) 1f + (cycleLarge - 0.5f) * 0.14f * amp else 1f

    val smallRot = if (animated) (cycleSmall - 0.5f) * 14f * amp else 0f
    val medRot = if (animated) (cycleMed - 0.5f) * -10f * amp else 0f
    val largeRot = if (animated) (cycleLarge - 0.5f) * 7f * amp else 0f

    val smallDriftY = if (animated) (cycleSmall - 0.5f) * h * 0.05f * amp else 0f
    val medDriftY = if (animated) (0.5f - cycleMed) * h * 0.04f * amp else 0f
    val largeDriftY = if (animated) (cycleLarge - 0.5f) * h * 0.03f * amp else 0f

    val smallAlpha = if (animated) 0.72f + 0.28f * cycleSmall else 1f
    val medAlpha = if (animated) 0.80f + 0.20f * (1f - cycleMed) else 1f
    val auraStrength = if (animated) (0.16f + 0.14f * sin(auraPhase * 2f * PI).toFloat().coerceAtLeast(0f)) * amp else 0f

    // Subtle glowing radial aura behind the constellation
    if (animated && auraStrength > 0f) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF2CC5F2).copy(alpha = auraStrength), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.52f),
            radius = w * 0.62f,
          ),
        radius = w * 0.62f,
        center = Offset(w * 0.50f, h * 0.52f),
      )
    }

    // 1. Small teal star (top-left)
    val smallCenter = Offset(w * 0.415f, h * 0.255f + smallDriftY)
    val smallRx = w * 0.138f
    val smallRy = h * 0.165f
    withTransform({
      rotate(smallRot, pivot = smallCenter)
      scale(smallScale, smallScale, pivot = smallCenter)
    }) {
      drawFourPointRoundedStar(
        center = smallCenter,
        radiusX = smallRx,
        radiusY = smallRy,
        waistRatio = 0.34f,
        cornerRound = 0.18f,
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                StarTopTealStart.copy(alpha = smallAlpha),
                StarTopTealEnd.copy(alpha = smallAlpha),
              ),
            start = Offset(smallCenter.x - smallRx, smallCenter.y - smallRy),
            end = Offset(smallCenter.x + smallRx, smallCenter.y + smallRy),
          ),
      )
    }

    // 2. Medium cyan-to-blue star (bottom-left)
    val medCenter = Offset(w * 0.325f, h * 0.675f + medDriftY)
    val medRx = w * 0.218f
    val medRy = h * 0.252f
    withTransform({
      rotate(medRot, pivot = medCenter)
      scale(medScale, medScale, pivot = medCenter)
    }) {
      drawFourPointRoundedStar(
        center = medCenter,
        radiusX = medRx,
        radiusY = medRy,
        waistRatio = 0.33f,
        cornerRound = 0.17f,
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                StarBottomLeftBlue.copy(alpha = medAlpha),
                StarBottomLeftCyan.copy(alpha = medAlpha),
              ),
            start = Offset(medCenter.x - medRx * 0.85f, medCenter.y - medRy * 0.4f),
            end = Offset(medCenter.x + medRx * 0.45f, medCenter.y + medRy * 0.9f),
          ),
      )
    }

    // 3. Large royal-blue star (right)
    val largeCenter = Offset(w * 0.655f, h * 0.545f + largeDriftY)
    val largeRx = w * 0.275f
    val largeRy = h * 0.318f
    withTransform({
      rotate(largeRot, pivot = largeCenter)
      scale(largeScale, largeScale, pivot = largeCenter)
    }) {
      drawFourPointRoundedStar(
        center = largeCenter,
        radiusX = largeRx,
        radiusY = largeRy,
        waistRatio = 0.35f,
        cornerRound = 0.17f,
        brush =
          Brush.linearGradient(
            colors = listOf(StarRightRoyalStart, StarRightRoyalEnd),
            start = Offset(largeCenter.x - largeRx * 0.8f, largeCenter.y - largeRy * 0.7f),
            end = Offset(largeCenter.x + largeRx * 0.8f, largeCenter.y + largeRy * 0.85f),
          ),
      )
    }
  }
}

/**
 * Draws a crisp four-point star with subtly rounded outer tips and smooth concave waists,
 * matching the exact geometry of the attached Galaxy AI three-star emblem.
 */
private fun DrawScope.drawFourPointRoundedStar(
  center: Offset,
  radiusX: Float,
  radiusY: Float,
  waistRatio: Float,
  cornerRound: Float,
  brush: Brush,
) {
  val cx = center.x
  val cy = center.y
  val wx = radiusX * waistRatio
  val wy = radiusY * waistRatio
  val tipX = radiusX * cornerRound
  val tipY = radiusY * cornerRound

  val path =
    Path().apply {
      moveTo(cx - tipX * 0.45f, cy - radiusY + tipY * 0.55f)
      quadraticTo(cx, cy - radiusY - tipY * 0.18f, cx + tipX * 0.45f, cy - radiusY + tipY * 0.55f)
      lineTo(cx + wx, cy - wy)
      lineTo(cx + radiusX - tipX * 0.55f, cy - tipY * 0.45f)
      quadraticTo(cx + radiusX + tipX * 0.18f, cy, cx + radiusX - tipX * 0.55f, cy + tipY * 0.45f)
      lineTo(cx + wx, cy + wy)
      lineTo(cx + tipX * 0.45f, cy + radiusY - tipY * 0.55f)
      quadraticTo(cx, cy + radiusY + tipY * 0.18f, cx - tipX * 0.45f, cy + radiusY - tipY * 0.55f)
      lineTo(cx - wx, cy + wy)
      lineTo(cx - radiusX + tipX * 0.55f, cy + tipY * 0.45f)
      quadraticTo(cx - radiusX - tipX * 0.18f, cy, cx - radiusX + tipX * 0.55f, cy - tipY * 0.45f)
      lineTo(cx - wx, cy - wy)
      close()
    }

  drawPath(path = path, brush = brush)
}
