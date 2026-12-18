package com.example.neurosprint.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val N_BACK_TRIALS = 20
private const val N_BACK_STEP = 2
private val LETTER_POOL = listOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'K', 'L', 'M', 'P', 'R', 'T')

@Composable
fun NBackGame(reducedMotion: Boolean, onFinish: (GameResult) -> Unit) {
    val sequence = remember { generateNBackSequence(N_BACK_TRIALS, N_BACK_STEP) }
    var trialIndex by rememberSaveable { mutableIntStateOf(0) }
    var showLetter by remember { mutableStateOf(true) }
    var answeredThisTrial by remember { mutableStateOf(false) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var hits by rememberSaveable { mutableIntStateOf(0) }
    var falseAlarms by rememberSaveable { mutableIntStateOf(0) }
    var lastFeedback by remember { mutableStateOf("") }
    var finished by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        for (i in trialIndex until N_BACK_TRIALS) {
            trialIndex = i
            answeredThisTrial = false
            lastFeedback = ""
            showLetter = true
            delay(2000L)
            showLetter = false
            delay(500L)
        }
        if (!finished) {
            finished = true
            onFinish(GameResult(GameId.N_BACK, correctCount, "Correct trials"))
        }
    }

    fun respond(userSaysMatch: Boolean) {
        if (answeredThisTrial || finished) return
        answeredThisTrial = true
        val isMatch = trialIndex >= N_BACK_STEP && sequence[trialIndex] == sequence[trialIndex - N_BACK_STEP]
        if (userSaysMatch == isMatch) {
            correctCount += 1
            if (isMatch) hits += 1
            lastFeedback = "Correct"
        } else {
            if (userSaysMatch && !isMatch) falseAlarms += 1
            lastFeedback = "Missed"
        }
    }

    val currentLetter = if (showLetter && trialIndex < sequence.size) sequence[trialIndex].toString() else ""

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Trial ${(trialIndex + 1).coerceAtMost(N_BACK_TRIALS)} / $N_BACK_TRIALS", style = MaterialTheme.typography.titleLarge)
            Text("Correct: $correctCount", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text("Does this letter match the one from 2 steps ago?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Card(modifier = Modifier.fillMaxWidth().height(200.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (reducedMotion) {
                    Text(currentLetter, style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.semantics { contentDescription = if (currentLetter.isEmpty()) "Blank gap" else "Letter $currentLetter" })
                } else {
                    AnimatedContent(targetState = currentLetter, transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) }, label = "nBackLetter") { letter ->
                        Text(letter, style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.semantics { contentDescription = if (letter.isEmpty()) "Blank gap" else "Letter $letter" })
                    }
                }
            }
        }
        Text(if (lastFeedback.isNotEmpty()) lastFeedback else "Hits: $hits  •  False alarms: $falseAlarms", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { respond(false) }, enabled = !answeredThisTrial && !finished, modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics { contentDescription = "No match" }) {
                Text("NO MATCH", style = MaterialTheme.typography.labelLarge)
            }
            Button(onClick = { respond(true) }, enabled = !answeredThisTrial && !finished, modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics { contentDescription = "Match 2 steps ago" }) {
                Text("MATCH", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun generateNBackSequence(length: Int, step: Int): List<Char> {
    val result = mutableListOf<Char>()
    for (i in 0 until length) {
        if (i >= step && Random.nextFloat() < 0.35f) {
            result.add(result[i - step])
        } else {
            val avoid = if (i >= step) result[i - step] else null
            result.add(LETTER_POOL.filter { it != avoid }.random())
        }
    }
    return result
}
