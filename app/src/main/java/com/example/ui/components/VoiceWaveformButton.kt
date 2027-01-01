package com.example.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.AppLocale
import com.example.ui.theme.LocalBriefPalette
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Circular voice waveform button at the top-right of Now Brief.
 * Uses Android's built-in TextToSpeech engine to read today's briefing aloud,
 * animating the 5 vertical equalizer bars while speaking.
 */
@Composable
fun VoiceBriefReadoutButton(
  briefingText: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = LocalBriefPalette.current
  var isSpeaking by remember { mutableStateOf(false) }
  var ttsReady by remember { mutableStateOf(false) }
  var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

  val isArabic = AppLocale.isArabic(context)

  DisposableEffect(context, isArabic) {
    val engine =
      TextToSpeech(context.applicationContext) { status ->
        ttsReady = status == TextToSpeech.SUCCESS
      }
    engine.language = if (isArabic) Locale("ar") else Locale.US
    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          isSpeaking = true
        }

        override fun onDone(utteranceId: String?) {
          isSpeaking = false
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          isSpeaking = false
        }
      }
    )
    ttsInstance = engine

    onDispose {
      engine.stop()
      engine.shutdown()
      ttsInstance = null
    }
  }

  val transition = rememberInfiniteTransition(label = "voice_waveform")
  val wavePhase by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "wave_phase",
    )

  val barColor = if (isSpeaking) palette.learnHowAccent else palette.textPrimary
  val desc =
    if (isArabic) {
      if (isSpeaking) "إيقاف قراءة الموجز" else "قراءة الموجز بصوت مسموع"
    } else {
      if (isSpeaking) "Stop reading briefing" else "Read briefing aloud"
    }

  Box(
    modifier =
      modifier
        .size(48.dp)
        .clip(CircleShape)
        .background(
          if (isSpeaking) palette.learnHowAccent.copy(alpha = 0.22f) else palette.iconCircleBg
        )
        .border(
          width = 1.dp,
          color = if (isSpeaking) palette.learnHowAccent.copy(alpha = 0.65f) else palette.iconCircleBorder,
          shape = CircleShape,
        )
        .semantics { contentDescription = desc }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = palette.rippleColor),
          onClick = {
            val engine = ttsInstance ?: return@clickable
            if (isSpeaking) {
              engine.stop()
              isSpeaking = false
            } else if (ttsReady && briefingText.isNotBlank()) {
              engine.language = if (isArabic) Locale("ar") else Locale.US
              engine.speak(briefingText, TextToSpeech.QUEUE_FLUSH, null, "now_brief_readout")
              isSpeaking = true
            }
          },
        )
        .testTag("voice_waveform_button"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(20.dp)) {
      val restingHeights = listOf(0.26f, 0.56f, 0.88f, 0.50f, 0.26f)
      val barCount = restingHeights.size
      val totalWidth = size.width
      val spacing = totalWidth / (barCount - 1).coerceAtLeast(1)
      val strokeW = size.minDimension * 0.115f
      val cy = size.height / 2f

      restingHeights.forEachIndexed { idx, rest ->
        val animatedFactor =
          if (isSpeaking) {
            val wave = sin((wavePhase + idx * 0.22f) * 2f * PI).toFloat()
            (0.45f + 0.50f * ((wave + 1f) / 2f)).coerceIn(0.20f, 1.0f)
          } else {
            rest
          }
        val halfH = (size.height * animatedFactor) / 2f
        val x = idx * spacing
        drawLine(
          color = barColor,
          start = Offset(x, cy - halfH),
          end = Offset(x, cy + halfH),
          strokeWidth = strokeW,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}
