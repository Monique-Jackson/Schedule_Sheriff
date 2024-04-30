package com.example.schedule_sheriff

data class CategoryData(
    val categoryName: String,
    val categoryColor: String,
    val tasks: List<Task>
)
