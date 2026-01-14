package com.example.he2bproject.ui.about


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.he2bproject.data.model.HistoryEntity
import com.example.he2bproject.data.repository.QuizRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class AboutViewModel : ViewModel() {

    val uiState: StateFlow<AboutUiState> =
        combine(
            QuizRepository.getAllHistory(),
            QuizRepository.getFavoriteQuizzes()
        ) { history, favorites ->
            buildState(history, favorites.size)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AboutUiState()
        )

    private fun buildState(history: List<HistoryEntity>, favoriteCount: Int): AboutUiState {
        if (history.isEmpty()) {
            return AboutUiState(
                totalPlayed = 0,
                avgScorePercent = 0,
                bestScorePercent = 0,
                favoriteCount = favoriteCount,
                lastScoreText = "-",
                lastPlayedText = "-"
            )
        }

        val totalPlayed = history.size

        val percents = history.map { percent(it.score, it.totalQuestions) }
        val avg = percents.average().roundToInt().coerceIn(0, 100)
        val best = percents.maxOrNull()?.coerceIn(0, 100) ?: 0

        val last = history.first() // ton DAO trie déjà par playedAt DESC :contentReference[oaicite:9]{index=9}
        val lastScoreText = "${last.score}/${last.totalQuestions}"
        val lastPlayedText = formatDate(last.playedAt)

        return AboutUiState(
            totalPlayed = totalPlayed,
            avgScorePercent = avg,
            bestScorePercent = best,
            favoriteCount = favoriteCount,
            lastScoreText = lastScoreText,
            lastPlayedText = lastPlayedText
        )
    }

    private fun percent(score: Int, total: Int): Int {
        if (total <= 0) return 0
        return ((score.toDouble() / total.toDouble()) * 100.0).roundToInt()
    }

    private fun formatDate(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(epochMillis))
    }
}
