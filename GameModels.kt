package com.example.neurosprint.games

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.ui.graphics.vector.ImageVector

enum class GameId(
    val key: String,
    val displayName: String,
    val description: String,
    val icon: ImageVector,
    val isLowerBetter: Boolean = false
) {
    MATH_SPRINT("math_sprint", "Math Sprint", "Fast arithmetic in 30 s", Icons.Rounded.Calculate, false),
    MEMORY_GRID("memory_grid", "Memory Grid", "Recall lit tiles", Icons.Rounded.GridView, false),
    REACTION_TAP("reaction_tap", "Reaction Tap", "Tap fast on cue", Icons.Rounded.Bolt, true),
    N_BACK("n_back", "2-Back", "Match 2 steps ago", Icons.Rounded.Psychology, false),
    STROOP("stroop", "Stroop", "Pick the ink color", Icons.Rounded.Palette, false),
    SEQUENCE_MEMORY("sequence_memory", "Sequence", "Replay tile order", Icons.Rounded.Timeline, false)
}

data class GameResult(
    val gameId: GameId,
    val score: Int,
    val detail: String,
    val isLowerBetter: Boolean = gameId.isLowerBetter
)

fun formatScore(gameId: GameId, score: Int?): String {
    if (score == null) return "—"
    return if (gameId.isLowerBetter) {
        if (score <= 0) "—" else "$score ms"
    } else {
        score.toString()
    }
}
