package com.example.schedule_sheriff

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView

class PomodoroTimerActivity: Activity() {

    //----------Variables-----------------------
    // Reference to the countdown timer object
    private lateinit var pomodoroTimer: CountDownTimer

    // Flag to track if the timer is currently running
    private var timerRunning = false

    // Current session number (starts from 1)
    private var currentSession = 1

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro_timer)

        // Initialize UI element references
        progressBar = findViewById(R.id.progressBar)
        pomodoroTxtTimer = findViewById(R.id.pomodoroTxtTimer)
        sessionCountTextView = findViewById(R.id.sessionCountTextView)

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

        //Attach click listener to the timers radio group
        val radioGroup = findViewById<RadioGroup>(R.id.TimersRadioGroup)

        radioGroup.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.RegTimerRadioBtn -> {
                    // Launch the Regular Timer Activity
                    val intent = Intent(this, TimerActivity::class.java)
                    startActivity(intent)
                }
                R.id.PomodoroRadioBtn -> {
                    // You're already in the PomodoroTimerActivity, nothing to do here.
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

}