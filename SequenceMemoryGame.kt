package com.example.neurosprint.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val MAX_SEQUENCE_LENGTH = 9

@Composable
fun SequenceMemoryGame(reducedMotion: Boolean, onFinish: (GameResult) -> Unit) {
    var round by rememberSaveable { mutableIntStateOf(1) }
    var roundsCompleted by rememberSaveable { mutableIntStateOf(0) }
    var lastCompletedLength by rememberSaveable { mutableIntStateOf(0) }
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var activeTile by remember { mutableStateOf<Int?>(null) }
    var isPlayingBack by remember { mutableStateOf(true) }
    var tapIndex by remember { mutableIntStateOf(0) }
    var gameOver by rememberSaveable { mutableStateOf(false) }

    val targetLength = (2 + round).coerceAtMost(MAX_SEQUENCE_LENGTH)

    LaunchedEffect(round) {
        if (gameOver) return@LaunchedEffect
        val newSeq = List(targetLength) { Random.nextInt(9) }
        sequence = newSeq
        tapIndex = 0
        isPlayingBack = true
        activeTile = null
        delay(450L)
        for (tile in newSeq) {
            activeTile = tile
            delay(400L)
            activeTile = null
            delay(200L)
        }
        isPlayingBack = false
    }

    val currentScore = 10 * roundsCompleted + 5 * lastCompletedLength

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Round $round", style = MaterialTheme.typography.titleLarge)
            Text("Score: $currentScore", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text(
            if (isPlayingBack) "Watch the sequence…" else "Replay in order",
            style = MaterialTheme.typography.headlineMedium,
            color = if (isPlayingBack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )
        Text("Length: $targetLength  •  Step: $tapIndex/$targetLength", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in 0 until 3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val isLit = activeTile == index
                        val tileColor by animateColorAsState(
                            targetValue = if (isLit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            animationSpec = tween(durationMillis = if (reducedMotion) 0 else 100),
                            label = "sequenceTileColor"
                        )
                        Surface(
                            onClick = {
                                if (isPlayingBack || gameOver) return@Surface
                                if (sequence.getOrNull(tapIndex) == index) {
                                    val nextStep = tapIndex + 1
                                    tapIndex = nextStep
                                    if (nextStep == sequence.size) {
                                        roundsCompleted += 1
                                        lastCompletedLength = sequence.size
                                        round += 1
                                    }
                                } else {
                                    gameOver = true
                                    val finalScore = 10 * roundsCompleted + 5 * lastCompletedLength
                                    onFinish(GameResult(GameId.SEQUENCE_MEMORY, finalScore, "Longest sequence: $lastCompletedLength"))
                                }
                            },
                            enabled = !isPlayingBack && !gameOver,
                            shape = RoundedCornerShape(16.dp),
                            color = tileColor,
                            border = BorderStroke(if (isLit) 3.dp else 1.dp, if (isLit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f).aspectRatio(1f).semantics { contentDescription = if (isLit) "Tile ${index + 1}, lit" else "Tile ${index + 1}" }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isLit) Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
