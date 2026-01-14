package com.example.he2bproject.network.trivia

/**
 * Represents the root response structure from the Open Trivia API.
 * Contains the list of questions (results) and the API response code.
 */
data class TriviaResponse(
    val results: List<TriviaQuestionDto>,
    val responseCode: Int,

    )
