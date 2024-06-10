package com.example.schedule_sheriff

data class Task(
    val task_deadline: String = "",
    val task_description: String = "",
    val task_end_time: String = "",
    val task_name: String = "",
    val task_start_time: String = "",
    val task_Category: String  = "",
    val task_image_url: String = ""
)
