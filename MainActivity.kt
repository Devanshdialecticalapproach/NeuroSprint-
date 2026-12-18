package com.example.neurosprint

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.neurosprint.data.ScoreStore
import com.example.neurosprint.data.ThemeMode
import com.example.neurosprint.games.GameId
import com.example.neurosprint.games.GameResult
import com.example.neurosprint.games.MathSprintGame
import com.example.neurosprint.games.MemoryGridGame
import com.example.neurosprint.games.NBackGame
import com.example.neurosprint.games.ReactionTapGame
import com.example.neurosprint.games.SequenceMemoryGame
import com.example.neurosprint.games.StroopGame
import com.example.neurosprint.ui.HomeScreen
import com.example.neurosprint.ui.ResultScreen
import com.example.neurosprint.ui.SettingsScreen
import com.example.neurosprint.ui.StatsScreen
import com.example.neurosprint.ui.theme.NeuroSprintTheme

sealed class Screen {
    data object Home : Screen()
    data class Game(val gameId: GameId) : Screen()
    data class Result(val result: GameResult, val isNewBest: Boolean) : Screen()
    data object Stats : Screen()
    data object Settings : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeuroSprintApp()
        }
    }
}

@Composable
fun NeuroSprintApp() {
    val context = LocalContext.current
    val scoreStore = remember { ScoreStore(context.applicationContext) }

    var themeMode by remember { mutableStateOf(scoreStore.getThemeMode()) }
    var reducedMotion by remember { mutableStateOf(scoreStore.isReducedMotion()) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var dataVersion by remember { mutableIntStateOf(0) }

    NeuroSprintTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BackHandler(enabled = screen !is Screen.Home) {
                screen = Screen.Home
            }

            when (val current = screen) {
                is Screen.Home -> {
                    HomeScreen(
                        scoreStore = scoreStore,
                        dataVersion = dataVersion,
                        onSelectGame = { gameId -> screen = Screen.Game(gameId) },
                        onOpenStats = { screen = Screen.Stats },
                        onOpenSettings = { screen = Screen.Settings }
                    )
                }

                is Screen.Game -> {
                    GameHostScaffold(
                        title = current.gameId.displayName,
                        onBack = { screen = Screen.Home }
                    ) { modifier ->
                        val onFinish: (GameResult) -> Unit = { result ->
                            val isNewBest = scoreStore.recordResult(result)
                            dataVersion++
                            screen = Screen.Result(result = result, isNewBest = isNewBest)
                        }

                        Box(modifier = modifier) {
                            when (current.gameId) {
                                GameId.MATH_SPRINT -> MathSprintGame(onFinish = onFinish)
                                GameId.MEMORY_GRID -> MemoryGridGame(
                                    reducedMotion = reducedMotion,
                                    onFinish = onFinish
                                )
                                GameId.REACTION_TAP -> ReactionTapGame(onFinish = onFinish)
                                GameId.N_BACK -> NBackGame(
                                    reducedMotion = reducedMotion,
                                    onFinish = onFinish
                                )
                                GameId.STROOP -> StroopGame(
                                    reducedMotion = reducedMotion,
                                    onFinish = onFinish
                                )
                                GameId.SEQUENCE_MEMORY -> SequenceMemoryGame(
                                    reducedMotion = reducedMotion,
                                    onFinish = onFinish
                                )
                            }
                        }
                    }
                }

                is Screen.Result -> {
                    ResultScreen(
                        result = current.result,
                        isNewBest = current.isNewBest,
                        onPlayAgain = { screen = Screen.Game(current.result.gameId) },
                        onBackHome = { screen = Screen.Home }
                    )
                }

                is Screen.Stats -> {
                    StatsScreen(
                        scoreStore = scoreStore,
                        dataVersion = dataVersion,
                        onResetAll = {
                            scoreStore.resetAllProgress()
                            dataVersion++
                        },
                        onBack = { screen = Screen.Home }
                    )
                }

                is Screen.Settings -> {
                    SettingsScreen(
                        themeMode = themeMode,
                        reducedMotion = reducedMotion,
                        onThemeModeChange = { mode ->
                            themeMode = mode
                            scoreStore.setThemeMode(mode)
                        },
                        onReducedMotionChange = { enabled ->
                            reducedMotion = enabled
                            scoreStore.setReducedMotion(enabled)
                        },
                        onBack = { screen = Screen.Home }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameHostScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.semantics {
                            contentDescription = "Back to Home"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        content(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}
