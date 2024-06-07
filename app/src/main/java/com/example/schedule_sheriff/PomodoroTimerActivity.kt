package com.example.schedule_sheriff

import android.app.Activity
import android.content.Intent
import android.icu.text.CaseMap.Title
import android.os.Bundle
import android.os.CountDownTimer
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import kotlin.math.min

class PomodoroTimerActivity: AppCompatActivity() {

    //----------Variables-----------------------
    // Reference to the countdown timer object
    private lateinit var pomodoroTimer: CountDownTimer

    // Flag to track if the timer is currently running
    private var timerRunning = false

    // Current session number (starts from 1)
    private var currentSession = 1

    private var currentTask: Task? = null

    // Total number of pomodoro sessions
    private val totalSessions = 4

    // Duration of a pomodoro session in milliseconds
    private val pomodoroDuration: Long = 25 * 60 * 1000 // in milliseconds

    // Duration of a short break in milliseconds
    private val shortBreakDuration: Long = 5 * 60 * 1000 // in milliseconds

    // References to UI elements
    private lateinit var progressBar: ProgressBar
    private lateinit var pomodoroTxtTimer: TextView
    private lateinit var sessionCountTextView: TextView
    private lateinit var TxtCategoryTitle: TextView
    private lateinit var TxtTaskTitle: TextView
    private lateinit var TxtDescription: TextView
    private lateinit var TxtDeadline: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro_timer)
        // calling the action bar
        var actionBar = getSupportActionBar()

        // showing the back button in action bar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize UI element references
        progressBar = findViewById(R.id.progressBar)
        pomodoroTxtTimer = findViewById(R.id.pomodoroTxtTimer)
        sessionCountTextView = findViewById(R.id.sessionCountTextView)
        TxtCategoryTitle = findViewById(R.id.TxtCategoryTitle)
        TxtTaskTitle = findViewById(R.id.TxtTaskTitle)
        TxtDescription = findViewById(R.id.TxtDescription)
        TxtDeadline = findViewById(R.id.TxtDeadline)

        // showing the back button in action bar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        // Update the timer display to show the initial pomodoro duration
        updateTimerDisplay(pomodoroDuration)

        // Update the text view showing the current session and total sessions
        updateSessionCount()

        // Attach click listener to the start button
        val startBtn = findViewById<Button>(R.id.startBtn)
        startBtn.setOnClickListener {
            if (!timerRunning) {
                // Start the timer with the pomodoro duration
                startTimer(pomodoroDuration)
                timerRunning = true
                updateButtons()
            }
        }

        // Attach click listener to the pause button
        val pauseBtn = findViewById<Button>(R.id.pauseBtn)
        pauseBtn.setOnClickListener {
            if (timerRunning) {
                // Cancel the timer if it's running
                pomodoroTimer.cancel()
                timerRunning = false
                updateButtons()
            }
        }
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

        //Attach click listener to the timers radio group
        val radioGroup = findViewById<RadioGroup>(R.id.TimersRadioGroup)

        radioGroup.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.RegTimerRadioBtn -> {
                    // Launch the Regular Timer Activity

                    val timerIntent = Intent(this, TimerActivity::class.java)
                    timerIntent.putExtra("title", taskName)
                    startActivity(timerIntent)

                }
                R.id.PomodoroRadioBtn -> {
                    // Already in the PomodoroTimerActivity, nothing to do here.
                    Toast.makeText(this, "Pomodoro Timer Activity is already running", Toast.LENGTH_SHORT).show()
                }
            }


        }


        //--------------------------------------------------------------------
        // Ensuring the data is accurate on timer and setting the description , task name and category
   /*     val taskName: String? = intent.getStringExtra("title")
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
            }*/
    }

    /**
     * Updates the text view displaying the remaining time in MM:SS format.
     *
     * @param millisUntilFinished: Time remaining in milliseconds.
     */
    private fun updateTimerDisplay(millisUntilFinished: Long) {
        val secondsRemaining = millisUntilFinished / 1000
        val minutes = secondsRemaining / 60 % 60
        val seconds = secondsRemaining % 60
        pomodoroTxtTimer.text = String.format("%02d:%02d", minutes, seconds)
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
    /**
     * Updates the text view displaying the current session and total sessions.
     */
    private fun updateSessionCount() {
        sessionCountTextView.text = "$currentSession out of $totalSessions sessions"
    }

    /**
     * Starts a countdown timer with the specified duration.
     *
     * @param millisInFuture: Duration of the timer in milliseconds.
     */
    private fun startTimer(millisInFuture: Long) {
        pomodoroTimer = object : CountDownTimer(millisInFuture, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                updateTimerDisplay(millisUntilFinished)
                val progress = (millisInFuture - millisUntilFinished) / pomodoroDuration.toFloat() * 100
                progressBar.progress = progress.toInt()
            }

            override fun onFinish() {
                if (currentSession == totalSessions) {
                    // All sessions completed
                    // Show notification or congratulations message
                    val totalTime = pomodoroDuration*4
                    SaveTrophies(totalTime)
                    resetTimer()
                } else {
                    currentSession++
                    updateSessionCount()
                    if (currentSession % 2 == 0) {
                        startTimer(shortBreakDuration)
                    } else {
                        startTimer(pomodoroDuration)
                    }
                }
            }
        }.start()
    }

    ///Loads The image
    private fun loadImage(imageUri: String?) {

        if (!imageUri.isNullOrEmpty()) {

            val imageView: ImageView = findViewById(R.id.ImgTaskPic)
            Glide.with(this@PomodoroTimerActivity)
                .load(imageUri)
                .into(imageView)

        }

    }

    /**
     * Resets the timer to its initial state.
     */
    private fun resetTimer() {
        pomodoroTimer.cancel()
        timerRunning = false
        currentSession = 1
        updateTimerDisplay(pomodoroDuration)
        updateSessionCount()
        updateButtons()
    }

    /**
     *
     */
    private fun updateButtons() {
        val startBtn = findViewById<Button>(R.id.startBtn)
        val pauseBtn = findViewById<Button>(R.id.pauseBtn)
        if (timerRunning) {
            startBtn.text = "Resume"
            pauseBtn.isEnabled = true
        } else {
            startBtn.text = "Start"
            pauseBtn.isEnabled = false
        }
    }
    /// Adds Trophies to database
    private fun SaveTrophies (ms:Long){
        val minutes:Long = (ms / (1000 * 60) % 60)
        val trophies:Int = minutes.toInt() * 25
        FirebaseHelper.getTotalTrophies { currentTrophies ->
            // Add earned trophies to current trophies
            val totalTrophies = trophies + currentTrophies

            // Save total trophies to Firebase
            FirebaseHelper.saveTotalTrophies(totalTrophies) {
                // Optionally handle completion
            }
        }
    }


}