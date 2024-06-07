package com.example.schedule_sheriff

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.schedule_sheriff.databinding.ActivityTimerBinding
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import java.util.Date
import java.util.Timer
import java.util.TimerTask


class TimerActivity : AppCompatActivity() {

    private val storageRef = Firebase.storage.reference

    private val timer = Timer()
    lateinit var timerHelper: TimerHelper
    lateinit var binding: ActivityTimerBinding
    private var taskTime: Double = 0.0
    private var currentTask: Task? = null
    private lateinit var TxtCategoryTitle: TextView
    private lateinit var TxtTaskTitle: TextView
    private lateinit var TxtDescription: TextView
    private lateinit var TxtDeadline: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        timerHelper = TimerHelper(applicationContext)

        // calling the action bar
        var actionBar = getSupportActionBar()

        // showing the back button in action bar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        binding.BtnPlay.setOnClickListener { startStopAction() }
        binding.BtnReset.setOnClickListener { resetAction() }

        if (timerHelper.timerCounting()) {
            startTimer()
        } else {
            stopTimer()
            if (timerHelper.startTime() != null && timerHelper.stopTime() != null) {
                val time = Date().time - calcRestartTime().time
                binding.TxtTimer.text = FormatTime(time)
            }
        }

        timer.scheduleAtFixedRate(TimeTask(), 0, 500)


        TxtCategoryTitle = findViewById(R.id.TxtCategoryTitle)
        TxtTaskTitle = findViewById(R.id.TxtTaskTitle)
        TxtDescription = findViewById(R.id.TxtDescription)
        TxtDeadline = findViewById(R.id.TxtDeadline)

        /*        val regularTimerRadioButton = findViewById<RadioButton>(R.id.radioButton2)
        val pomodoroRadioButton = findViewById<RadioButton>(R.id.radioButton3)

        regularTimerRadioButton.isChecked = true

        regularTimerRadioButton.setOnClickListener {
            if (!regularTimerRadioButton.isChecked) {
                regularTimerRadioButton.isChecked = true
                pomodoroRadioButton.isChecked = false
            }
        }

        pomodoroRadioButton.setOnClickListener {
            if (!pomodoroRadioButton.isChecked) {
                pomodoroRadioButton.isChecked = true
                regularTimerRadioButton.isChecked = false
            }
        }*/


        //--------------------------------------------------------------------
        // Ensuring the data is accurate on timer and setting the description , task name and category
        val taskName: String? = intent.getStringExtra("title")
        if (!taskName.isNullOrEmpty()) {
            taskName?.let {
                FirebaseHelper.getTaskByName(it) { task ->
                    task?.let {
                        currentTask = task
                        TxtCategoryTitle.text = task.task_category
                        TxtTaskTitle.text = task.task_name
                        TxtDescription.text = task.task_description
                        TxtDeadline.text = task.task_deadline
                        loadImage(task.task_image_url)
                    } ?: run {
                        // Handle task not found or failed to fetch details
                    }
                }
            }
        }

        //--------------Radio Buttons------------------------------------------
        var isActivityStarted = false

        val radioGroup = findViewById<RadioGroup>(R.id.TimersRadioGroup)

        radioGroup.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.radioButton2 -> {
                    // Already in the Regular Timer Activity, nothing to do here.
                    // You can reset the flag if needed
                    isActivityStarted = false
                }

                R.id.radioButton3 -> {
                    // Check if the activity is not already started
                    if (!isActivityStarted) {
                        // Launch the PomodoroTimerActivity

                        val pomodoroIntent = Intent(this, PomodoroTimerActivity::class.java)
                        pomodoroIntent.putExtra("title", taskName)
                        pomodoroIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(pomodoroIntent)
                        // Set the flag to true indicating the activity is started
                        isActivityStarted = true
                    } else {
                        // If the activity is already started, you can display a message or handle it in any other way
                        Toast.makeText(this, " Timer Activity is already running", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            //--------------Radio Buttons------------------------------------------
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
                    taskTime =
                        elapsedTime.toDouble() / (1000 * 60 * 60) // Convert milliseconds to hours
                    CalculateTotalHrs(taskTime)
                    runOnUiThread {
                        binding.TxtTimer.text = FormatTime(elapsedTime)
                    }
                }
            }
        }
    }

    //Calculates total hours
    private fun CalculateTotalHrs(hrs: Double) {
        //getTotalHrs
        FirebaseHelper.getTotalHours { totalHours ->

            if (totalHours != null) {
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


    private fun loadImage(imageUri: String?) {

        if (!imageUri.isNullOrEmpty()) {

            val imageView: ImageView = findViewById(R.id.ImgTaskPic)
            Glide.with(this@TimerActivity)
                .load(imageUri)
                .into(imageView)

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
        SaveTrophies(timeInMillis)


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


    private fun stopTimer() {
        timerHelper.setTimerCounting(false)
        binding.BtnPlay.text = "Start Timer"
    }

    private fun startTimer() {
        timerHelper.setTimerCounting(true)
        binding.BtnPlay.text = "Stop Timer"
    }

    private fun startStopAction() {
        if (timerHelper.timerCounting()) {
            timerHelper.setStopTime(Date())
            stopTimer()
        } else {
            if (timerHelper.stopTime() != null) {
                timerHelper.setStartTime(calcRestartTime())
                timerHelper.setStopTime(null)
            } else {
                timerHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun calcRestartTime(): Date {
        val diff = timerHelper.startTime()!!.time - timerHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
    }

    private fun FormatTime(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)
        return makeTimeString(hours, minutes, seconds)
    }

    /// Adds Trophies to database
    private fun SaveTrophies(ms: Long) {
        val minutes: Long = (ms / (1000 * 60) % 60)
        var trophies: Int = minutes.toInt() * 25
        // Fetch current trophies asynchronously
        FirebaseHelper.getTotalTrophies { currentTrophies ->
            // Add earned trophies to current trophies
            val totalTrophies = trophies + currentTrophies

            // Save total trophies to Firebase
            FirebaseHelper.saveTotalTrophies(totalTrophies) {
                // Optionally handle completion
            }
        }

    }

    ///Formats time
    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
    //----------------------------------------------------------------------

}