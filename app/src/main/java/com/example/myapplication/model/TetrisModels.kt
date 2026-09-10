package com.example.myapplication.model

data class TetrisScoreRequest(
    val email: String,
    val score: Int
)

data class TetrisScoreResponse(
    val email: String,
    val score: Int,
    val high_score: Int,
    val is_new_high_score: Boolean,
    val games_played: Int,
    val last_played: String? = null
)

data class TetrisLeaderboardItem(
    val rank: Int? = null,
    val email: String,
    val high_score: Int,
    val games_played: Int
)
