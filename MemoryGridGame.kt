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
import androidx.compose.material.icons.rounded.Check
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

@Composable
fun MemoryGridGame(
    reducedMotion: Boolean,
    onFinish: (GameResult) -> Unit
) {
    var round by rememberSaveable { mutableIntStateOf(1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var completedRounds by rememberSaveable { mutableIntStateOf(0) }
    var isShowingPattern by remember { mutableStateOf(true) }
    var pattern by remember(round) { mutableStateOf(pickRandomTiles(patternSizeForRound(round))) }
    var selected by remember(round) { mutableStateOf(emptySet<Int>()) }
    var gameOver by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(round) {
        if (gameOver) return@LaunchedEffect
        isShowingPattern = true
        delay(900L)
        isShowingPattern = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Round $round", style = MaterialTheme.typography.titleLarge)
            Text(text = "Score: $score", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }

        Text(
            text = if (isShowingPattern) "Memorize…" else "Tap the squares you saw",
            style = MaterialTheme.typography.headlineMedium,
            color = if (isShowingPattern) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Squares: ${pattern.size}  •  Found: ${selected.size}/${pattern.size}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (row in 0 until 3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val highlighted = isShowingPattern && index in pattern
                        val found = !isShowingPattern && index in selected
                        val active = highlighted || found
                        val targetColor = when {
                            highlighted -> MaterialTheme.colorScheme.primary
                            found -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val tileColor by animateColorAsState(
                            targetValue = targetColor,
                            animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
                            label = "gridTileColor"
                        )
                        Surface(
                            onClick = {
                                if (isShowingPattern || gameOver || index in selected) return@Surface
                                if (index in pattern) {
                                    val updated = selected + index
                                    selected = updated
                                    if (updated.size == pattern.size) {
                                        score += 10
                                        completedRounds += 1
                                        round += 1
                                    }
                                } else {
                                    gameOver = true
                                    onFinish(GameResult(GameId.MEMORY_GRID, score, "Completed rounds: $completedRounds"))
                                }
                            },
                            enabled = !isShowingPattern && !gameOver,
                            shape = RoundedCornerShape(16.dp),
                            color = tileColor,
                            border = BorderStroke(
                                if (active) 3.dp else 1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .semantics {
                                    val stateText = when {
                                        highlighted -> "highlighted"
                                        found -> "selected"
                                        else -> "empty"
                                    }
                                    contentDescription = "Tile ${index + 1}, $stateText"
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (highlighted) {
                                    Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
                                } else if (found) {
                                    Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun patternSizeForRound(round: Int): Int = (3 + (round - 1) / 2).coerceAtMost(7)
private fun pickRandomTiles(count: Int): Set<Int> = (0 until 9).shuffled().take(count).toSet()
