package com.example.wellme.model

import java.util.Date

data class Mood(
    val moodState: Int, // 0: Sad, 1: Neutral, 2: Happy
    val timestamp: Long = Date().time,
    val date: String,
    val time: String
)
