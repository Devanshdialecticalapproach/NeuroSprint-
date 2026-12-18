package com.example.neurosprint.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val TOTAL_TRIALS = 5
private enum class TapPhase { WAITING, READY, FEEDBACK }

@Composable
fun ReactionTapGame(onFinish: (GameResult) -> Unit) {
    var trial by rememberSaveable { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(TapPhase.WAITING) }
    var stimulusNanos by remember { mutableLongStateOf(0L) }
    var feedbackText by remember { mutableStateOf("") }
    var latencies by remember { mutableStateOf(listOf<Int>()) }
    var earlyCount by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(trial, phase) {
        if (finished) return@LaunchedEffect
        when (phase) {
            TapPhase.WAITING -> {
                delay(Random.nextLong(1000L, 3001L))
                stimulusNanos = System.nanoTime()
                phase = TapPhase.READY
            }
            TapPhase.FEEDBACK -> {
                delay(1000L)
                if (trial >= TOTAL_TRIALS) {
                    finished = true
                    val median = computeMedian(latencies)
                    val detail = if (median > 0) "Median reaction time" else "No valid taps (all too early)"
                    onFinish(GameResult(GameId.REACTION_TAP, median, detail, isLowerBetter = true))
                } else {
                    trial += 1
                    phase = TapPhase.WAITING
                }
            }
            TapPhase.READY -> Unit
        }
    }

    val panelColor = when (phase) {
        TapPhase.WAITING -> MaterialTheme.colorScheme.secondaryContainer
        TapPhase.READY -> Color(0xFF1B8A5A)
        TapPhase.FEEDBACK -> MaterialTheme.colorScheme.surfaceVariant
    }
    val panelTextColor = when (phase) {
        TapPhase.WAITING -> MaterialTheme.colorScheme.onSecondaryContainer
        TapPhase.READY -> Color.White
        TapPhase.FEEDBACK -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val panelLabel = when (phase) {
        TapPhase.WAITING -> "WAIT…"
        TapPhase.READY -> "TAP NOW!"
        TapPhase.FEEDBACK -> feedbackText
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Trial $trial / $TOTAL_TRIALS", style = MaterialTheme.typography.titleLarge)
            Text("Early: $earlyCount", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "Tap the box as soon as it changes to TAP NOW!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Surface(
            onClick = {
                if (finished) return@Surface
                when (phase) {
                    TapPhase.WAITING -> {
                        earlyCount += 1
                        feedbackText = "Too early!"
                        phase = TapPhase.FEEDBACK
                    }
                    TapPhase.READY -> {
                        val elapsedMs = ((System.nanoTime() - stimulusNanos) / 1_000_000L).toInt().coerceAtLeast(1)
                        latencies = latencies + elapsedMs
                        feedbackText = "$elapsedMs ms"
                        phase = TapPhase.FEEDBACK
                    }
                    TapPhase.FEEDBACK -> Unit
                }
            },
            shape = RoundedCornerShape(24.dp),
            color = panelColor,
            border = BorderStroke(
                if (phase == TapPhase.READY) 4.dp else 1.dp,
                if (phase == TapPhase.READY) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.fillMaxWidth().height(300.dp).semantics {
                contentDescription = when (phase) {
                    TapPhase.WAITING -> "Waiting for signal, do not tap yet"
                    TapPhase.READY -> "Tap now"
                    TapPhase.FEEDBACK -> feedbackText
                }
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(panelLabel, style = MaterialTheme.typography.displayMedium, color = panelTextColor, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
            }
        }
        if (latencies.isNotEmpty()) {
            Text("Recorded: ${latencies.joinToString(", ") { "${it}ms" }}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

private fun computeMedian(values: List<Int>): Int {
    if (values.isEmpty()) return 0
    val sorted = values.sorted()
    val mid = sorted.size / 2
    return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2
}
