package com.example.he2bproject.ui.about

data class AboutUiState(
    val totalPlayed: Int = 0,
    val avgScorePercent: Int = 0,     // 0..100
    val bestScorePercent: Int = 0,    // 0..100
    val favoriteCount: Int = 0,
    val lastScoreText: String = "-",
    val lastPlayedText: String = "-"
)
