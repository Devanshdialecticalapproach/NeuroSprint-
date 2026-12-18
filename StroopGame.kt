package com.example.neurosprint.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val STROOP_DURATION_SECONDS = 30
private enum class StroopColor(val label: String, val ink: Color) {
    RED("RED", Color(0xFFD32F2F)),
    GREEN("GREEN", Color(0xFF2E7D32)),
    BLUE("BLUE", Color(0xFF1565C0)),
    YELLOW("YELLOW", Color(0xFFD99A00))
}

@Composable
fun StroopGame(reducedMotion: Boolean, onFinish: (GameResult) -> Unit) {
    val scope = rememberCoroutineScope()
    var timeLeft by rememberSaveable { mutableIntStateOf(STROOP_DURATION_SECONDS) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var wordIndex by rememberSaveable { mutableIntStateOf(0) }
    var inkIndex by rememberSaveable { mutableIntStateOf(1) }
    var showWrongFlash by remember { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }

    fun nextTrial() {
        val word = StroopColor.entries.random()
        val ink = StroopColor.entries.filter { it != word }.random()
        wordIndex = word.ordinal
        inkIndex = ink.ordinal
    }

    LaunchedEffect(Unit) {
        nextTrial()
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        if (!finished) {
            finished = true
            onFinish(GameResult(GameId.STROOP, score, "Correct in 30 seconds"))
        }
    }

    val currentWord = StroopColor.entries[wordIndex]
    val currentInk = StroopColor.entries[inkIndex]
    val cardColor = if (showWrongFlash && !reducedMotion) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Time: ${timeLeft}s", style = MaterialTheme.typography.titleLarge, color = if (timeLeft <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground)
            Text("Score: $score", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text("Tap the INK color, not the word", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardColor), border = if (showWrongFlash) BorderStroke(3.dp, MaterialTheme.colorScheme.error) else null) {
            Text(
                text = currentWord.label,
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = currentInk.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp).semantics { contentDescription = "Word ${currentWord.label} displayed in ${currentInk.label} ink" }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StroopColor.entries.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { option ->
                        Button(
                            onClick = {
                                if (finished) return@Button
                                if (option == currentInk) {
                                    score += 1
                                    nextTrial()
                                } else {
                                    showWrongFlash = true
                                    nextTrial()
                                    scope.launch { delay(220L); showWrongFlash = false }
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics { contentDescription = "Ink color ${option.label}" }
                        ) {
                            Text(option.label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
