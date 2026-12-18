package com.example.neurosprint.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val MATH_DURATION_SECONDS = 30

@Composable
fun MathSprintGame(onFinish: (GameResult) -> Unit) {
    var timeLeft by rememberSaveable { mutableIntStateOf(MATH_DURATION_SECONDS) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var questionText by rememberSaveable { mutableStateOf("") }
    var correctAnswer by rememberSaveable { mutableIntStateOf(0) }
    var inputText by rememberSaveable { mutableStateOf("") }
    var finished by rememberSaveable { mutableStateOf(false) }

    fun loadNextQuestion(currentScore: Int) {
        val (prompt, answer) = generateMathQuestion(currentScore)
        questionText = prompt
        correctAnswer = answer
    }

    LaunchedEffect(Unit) {
        if (questionText.isEmpty()) {
            loadNextQuestion(score)
        }
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        if (!finished) {
            finished = true
            onFinish(
                GameResult(
                    gameId = GameId.MATH_SPRINT,
                    score = score,
                    detail = "Correct answers in 30 seconds"
                )
            )
        }
    }

    fun submitAnswer() {
        if (finished) return
        val parsed = inputText.toIntOrNull()
        if (parsed == correctAnswer) {
            score += 1
            inputText = ""
            loadNextQuestion(score)
        } else {
            inputText = ""
        }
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
            Text(
                text = "Time: ${timeLeft}s",
                style = MaterialTheme.typography.titleLarge,
                color = if (timeLeft <= 5) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics {
                    contentDescription = "$timeLeft seconds remaining"
                }
            )
            Text(
                text = "Score: $score",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics {
                    contentDescription = "Score $score"
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = questionText,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp, horizontal = 16.dp)
                    .semantics { contentDescription = "Question $questionText" }
            )
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = { value -> inputText = value.filter { it.isDigit() } },
            label = { Text("Your answer") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submitAnswer() }),
            textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Answer input field" }
        )

        Button(
            onClick = { submitAnswer() },
            enabled = inputText.isNotEmpty() && !finished,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Submit answer" }
        ) {
            Text("Submit", style = MaterialTheme.typography.titleMedium)
        }

        Text(
            text = when {
                score >= 20 -> "Level: +, −, ×, ÷"
                score >= 10 -> "Level: +, −, ×"
                else -> "Level: +, −"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun generateMathQuestion(score: Int): Pair<String, Int> {
    val opCount = when {
        score >= 20 -> 4
        score >= 10 -> 3
        else -> 2
    }
    return when (Random.nextInt(opCount)) {
        0 -> {
            val a = Random.nextInt(2, 21)
            val b = Random.nextInt(2, 21)
            "$a + $b" to (a + b)
        }
        1 -> {
            val a = Random.nextInt(2, 21)
            val b = Random.nextInt(2, a + 1)
            "$a − $b" to (a - b)
        }
        2 -> {
            val a = Random.nextInt(2, 10)
            val b = Random.nextInt(2, 10)
            "$a × $b" to (a * b)
        }
        else -> {
            val divisor = Random.nextInt(2, 10)
            val quotient = Random.nextInt(2, 13)
            val dividend = divisor * quotient
            "$dividend ÷ $divisor" to quotient
        }
    }
}
