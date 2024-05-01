package com.example.schedule_sheriff

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.schedule_sheriff.databinding.ActivityTimerBinding
import java.util.Date
import java.util.Timer
import java.util.TimerTask


class TimerActivity : AppCompatActivity() {



    private val timer = Timer()
    lateinit var timerHelper:TimerHelper
    lateinit var binding: ActivityTimerBinding
    private var taskTime: Double = 0.0
    private var currentTask:Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        timerHelper = TimerHelper(applicationContext)

        // calling the action bar
        var actionBar = getSupportActionBar()


        // showing the back button in action bar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
        }

        binding.BtnPlay.setOnClickListener{ startStopAction() }
        binding.BtnReset.setOnClickListener{ resetAction() }

        if(timerHelper.timerCounting())
        {
            startTimer()
        }
        else
        {
            stopTimer()
            if(timerHelper.startTime() != null && timerHelper.stopTime() != null)
            {
                val time = Date().time - calcRestartTime().time
                binding.TxtTimer.text = FormatTime(time)
            }
        }

        timer.scheduleAtFixedRate(TimeTask(), 0, 500)
        //--------------------------------------------------------------------
        // Ensuring the data is accurate on timer and setting the description , task name and category
        val taskName: String? = intent.getStringExtra("title")
        if (!taskName.isNullOrEmpty()) {
            fetchTaskDetails(taskName)


        }


    }
    //For the back button
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private inner class TimeTask : TimerTask() {
        override fun run() {
            if (timerHelper.timerCounting()) {
                val startTime = timerHelper.startTime()
                if (startTime != null) {
                    val currentTime = Date().time
                    val elapsedTime = currentTime - startTime.time
                    taskTime = elapsedTime.toDouble() / (1000 * 60 * 60) // Convert milliseconds to hours
                    CalculateTotalHrs(taskTime)
                    runOnUiThread {
                        binding.TxtTimer.text = FormatTime(elapsedTime)
                    }
                }
            }
        }
    }
    //Calculates total hours
    private fun CalculateTotalHrs(hrs:Double){
        //getTotalHrs
        FirebaseHelper.getTotalHours { totalHours ->

            if (totalHours !=null){
                val newTotalHrs = hrs + totalHours
                saveTotalHours(newTotalHrs)

            }
        }

    }
//Saves new total hours
fun saveTotalHours(totalHours: Double) {
    FirebaseHelper.saveTotalHours(totalHours) { success ->
        if (success) {
            // Total hours saved successfully
        } else {
            // Failed to save total hours
        }
    }
}

    // fetches all task Info
    private fun fetchTaskDetails(taskName: String?) {
        taskName?.let {
            FirebaseHelper.getTaskByName(it) { task ->
                task?.let {
                    currentTask = task
                    updateUIWithTaskDetails(task)
                } ?: run {
                    // Handle task not found or failed to fetch details
                }
            }
        }
    }
    //Updates task details

    private fun updateUIWithTaskDetails(task: Task) {
        binding.apply {
            TxtCategoryTitle.text = task.task_Category.toString()
            TxtTaskTitle.text = task.task_name
            TxtDescription.text = task.task_description
            TxtDeadline.text = task.task_deadline
        }
    }
    //Reset and save the timer data
    private fun resetAction() {
        // Parse the text from TxtTimer into milliseconds
        val timerText = binding.TxtTimer.text.toString()

        val timeInMillis = parseTimeToMilliseconds(timerText)

        // Convert milliseconds to hours
        val totalHours = timeInMillis.toDouble() / (1000 * 60 * 60)

        // Save total hours to Firebase
        saveTotalHours(totalHours)

        // Reset timer and UI
        timerHelper.setStopTime(null)
        timerHelper.setStartTime(null)
        stopTimer()
        binding.TxtTimer.text = FormatTime(0)
    }

    private fun parseTimeToMilliseconds(timeString: String): Long {
        val timeParts = timeString.split(":")
        val hours = timeParts[0].toLong()
        val minutes = timeParts[1].toLong()
        val seconds = timeParts[2].toLong()
        return ((hours * 60 * 60) + (minutes * 60) + seconds) * 1000
    }


    private fun stopTimer()
    {
        timerHelper.setTimerCounting(false)
        binding.BtnPlay.text = "Start Timer"
    }

    private fun startTimer()
    {
        timerHelper.setTimerCounting(true)
        binding.BtnPlay.text = "Stop Timer"
    }

    private fun startStopAction()
    {
        if(timerHelper.timerCounting())
        {
            timerHelper.setStopTime(Date())
            stopTimer()
        }
        else
        {
            if(timerHelper.stopTime() != null)
            {
                timerHelper.setStartTime(calcRestartTime())
                timerHelper.setStopTime(null)
            }
            else
            {
                timerHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun calcRestartTime(): Date
    {
        val diff = timerHelper.startTime()!!.time - timerHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
    }
    private fun FormatTime(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)
        return makeTimeString(hours, minutes, seconds)
    }
    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String
    {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
    //----------------------------------------------------------------------

}