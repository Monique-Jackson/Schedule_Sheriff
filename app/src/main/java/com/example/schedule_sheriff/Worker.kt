package com.example.schedule_sheriff

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Worker {

    fun updateHelloLabel(callback: (String) -> Unit) {
        val userId = FirebaseHelper.getCurrentUser()
        val currentTime = Calendar.getInstance()
        val hourOfDay = currentTime.get(Calendar.HOUR_OF_DAY)
        val greetingMessage = getGreetingMessage(hourOfDay, userId)
        callback(greetingMessage)
    }

    private fun getGreetingMessage(hourOfDay: Int, userId: String?): String {
        val userName = getUserName(userId)
        return when (hourOfDay) {
            in 0..11 -> "Good Morning$userName"
            in 12..17 -> "Good Afternoon$userName"
            else -> "Good Evening$userName"
        }
    }

    private fun getUserName(userId: String?): String {
        return if (userId != null) {
            " $userId!"
        } else {
            "!"
        }
    }

    fun getLastDayOfMonth(date: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.time = sdf.parse(date) ?: Date()
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        return sdf.format(calendar.time)
    }

    fun getFirstDayOfMonth(date: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.time = sdf.parse(date) ?: Date()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return sdf.format(calendar.time)
    }


    fun getCurrentDate(): String {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

    fun getCurrentDateInCorrectFormat(): String {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

    // Function to calculate the date after a specified number of days
    fun getDateAfterDays(date: String, days: Int): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        val calendar = Calendar.getInstance()
        calendar.time = dateFormat.parse(date)
        calendar.add(Calendar.DATE, days)
        return dateFormat.format(calendar.time)
    }
}