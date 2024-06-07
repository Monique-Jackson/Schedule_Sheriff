package com.example.schedule_sheriff

data class UserData(
    val username: String,
    val categories: Map<String, CategoryData>,
    val maxHours: Double,
    val minHours: Double,
    val profileData: ProfileData,
    val totalHours: Double
)
