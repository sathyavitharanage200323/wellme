package com.example.wellme.model

import java.util.Date

data class Habit(
    var name: String,
    var completed: Boolean = false,
    var date: Long = Date().time
)
