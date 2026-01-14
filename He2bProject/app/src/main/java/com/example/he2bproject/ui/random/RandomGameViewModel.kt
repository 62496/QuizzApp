package com.example.he2bproject.ui.random

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.he2bproject.R
import com.example.he2bproject.data.model.QuestionEntity
import com.example.he2bproject.network.trivia.TriviaService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel used to configure and load a random quiz from the Trivia API.
 * It holds the selected filters and exposes loading/error state.
 */
class RandomGameViewModel : ViewModel() {


    private companion object {
        private const val DEFAULT_QUESTION_AMOUNT = 10
    }
    private val _selectedCategory = MutableStateFlow<TriviaCategory?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<TriviaDifficulty?>(null)
    val selectedDifficulty = _selectedDifficulty.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorResId = MutableStateFlow<Int?>(null)
    val errorResId = _errorResId.asStateFlow()

    /**
     * Updates the selected category filter. Null means "Any category".
     */
    fun selectCategory(category: TriviaCategory?) {
        _selectedCategory.value = category
    }


    /**
     * Updates the selected difficulty filter. Null means "Any difficulty".
     */
    fun selectDifficulty(difficulty: TriviaDifficulty?) {
        _selectedDifficulty.value = difficulty
    }

    /**
     * Loads random questions from the API using the selected filters.
     * When successful, returns a list of QuestionEntity formatted for the game screen.
     */
    fun startRandomQuiz(onReady: (List<QuestionEntity>) -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorResId.value = null

                val response = TriviaService.triviaClient.getQuestions(
                    amount = DEFAULT_QUESTION_AMOUNT,
                    category = selectedCategory.value?.id,
                    difficulty = selectedDifficulty.value?.apiValue
                )

                when (response.responseCode) {
                    0 -> {
                        if (response.results.isEmpty()) {
                            _errorResId.value = R.string.random_error_no_questions
                            return@launch
                        }

                        val questions = response.results.map { dto ->
                            val answers = (dto.incorrectAnswers + dto.correctAnswer)
                                .map { decodeHtml(it) }
                                .shuffled()

                            QuestionEntity(
                                quizId = -1L,
                                questionText = decodeHtml(dto.question),
                                correctAnswer = decodeHtml(dto.correctAnswer),
                                answers = answers
                            )
                        }

                        onReady(questions)
                    }

                    1 -> _errorResId.value =
                        R.string.random_error_no_questions_for_filters

                    2 -> _errorResId.value =
                        R.string.random_error_invalid_request

                    3, 4 -> _errorResId.value =
                        R.string.random_error_session_expired

                    5 -> _errorResId.value =
                        R.string.random_error_rate_limited

                    else -> _errorResId.value =
                        R.string.random_error_unexpected
                }

            }catch (e: Exception) {
                    _errorResId.value = R.string.random_error_connection
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Trivia API responses may contain HTML entities (e.g., &quot;).
     * This helper decodes them to display readable text.
     */
    fun decodeHtml(input: String): String =
        android.text.Html.fromHtml(input, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
}
