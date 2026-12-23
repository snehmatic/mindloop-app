package com.snehmatic.mindloop.ui.screens

import android.app.Activity
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.WindowManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

@Composable
fun VoidScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var selectedMinutes by remember { mutableIntStateOf(0) }
    var remainingSec by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }

    // Keep screen softly awake while inside The Void
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // 12s breath cycle: 4s inhale, 4s hold, 4s exhale
    val cyclePos = (selectedMinutes * 60 - remainingSec).coerceAtLeast(0) % 12
    val targetScale = when {
        selectedMinutes == 0 || completed -> 1f
        cyclePos < 4 -> 1.55f
        cyclePos < 8 -> 1.55f
        else -> 1f
    }
    val phaseLabel = when {
        completed -> "WELCOME BACK"
        cyclePos < 4 -> "INHALE"
        cyclePos < 8 -> "HOLD"
        else -> "EXHALE"
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
        label = "void_breath",
    )

    LaunchedEffect(selectedMinutes) {
        if (selectedMinutes <= 0) return@LaunchedEffect
        remainingSec = selectedMinutes * 60
        completed = false
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec--
            val phase = (selectedMinutes * 60 - remainingSec) % 12
            if (phase == 0 || phase == 4 || phase == 8) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
        completed = true
        playSingingBowl()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505)),
        contentAlignment = Alignment.Center,
    ) {
        if (selectedMinutes == 0) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                Text(
                    "Enter The Void",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Light,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Disconnect to reconnect.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF999999),
                )
                Spacer(Modifier.height(36.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf(5, 10, 15).forEach { min ->
                        OutlinedButton(
                            onClick = { selectedMinutes = min },
                            border = BorderStroke(1.dp, Color(0xFF555555)),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("${min}m", color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))
                TextButton(onClick = onExit) {
                    Text("Nevermind", color = Color(0xFF666666))
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = 58.dp.toPx() * animatedScale
                        drawCircle(color = Color.White.copy(alpha = 0.05f), radius = radius)
                        drawCircle(
                            color = Color.White.copy(alpha = if (completed) 0.9f else 0.5f),
                            radius = radius,
                            style = Stroke(width = 3.dp.toPx()),
                        )
                    }
                }
                Spacer(Modifier.height(28.dp))
                val mm = remainingSec / 60
                val ss = remainingSec % 60
                Text(
                    text = "%02d:%02d".format(mm, ss),
                    color = Color(0xFFE0E0E0),
                    fontSize = 48.sp,
                    letterSpacing = 4.sp,
                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = phaseLabel,
                    color = if (completed) Color.White else Color(0xFF888888),
                    letterSpacing = 3.sp,
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.height(52.dp))
                TextButton(onClick = onExit) {
                    Text("exit", color = Color(0xFF777777), letterSpacing = 2.sp)
                }
            }
        }
    }
}

private suspend fun playSingingBowl() = withContext(Dispatchers.Default) {
    runCatching {
        val sampleRate = 44100
        val durationSec = 3.5
        val numSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(numSamples)
        val freq = 440.0
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = if (t < 0.06) t / 0.06 else exp(-(t - 0.06) * 1.45)
            val tone = sin(2.0 * PI * freq * t) * 0.7 + sin(2.0 * PI * freq * 2.0 * t) * 0.2
            samples[i] = (tone * env * Short.MAX_VALUE * 0.5).toInt().toShort()
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        delay(3600L)
        track.release()
    }
}
