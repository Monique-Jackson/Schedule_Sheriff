package com.example.schedule_sheriff

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide

class PomodoroTimerActivity : AppCompatActivity() {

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

    private lateinit var skipButton: Button

    // Number of complete sessions
    private var completedPomodoroSessions = 0

    // Duration of a pomodoro session in milliseconds
    private val pomodoroDuration: Long = 25 * 60 * 1000

    // Keeps track of the remaining time when the timer is paused
    private var timeLeftInMillis: Long = pomodoroDuration

    // Duration of a short break in milliseconds
    private val shortBreakDuration: Long = 5 * 60 * 1000

    // Duration of a long break in milliseconds
    private val longBreakDuration: Long = 15 * 60 * 1000


    // References to UI elements
    private lateinit var progressBar: ProgressBar
    private lateinit var pomodoroTxtTimer: TextView
    private lateinit var sessionCountTextView: TextView
    private lateinit var smallSessionCountTxtView: TextView


    private lateinit var TxtCategoryTitle: TextView
    private lateinit var TxtTaskTitle: TextView
    private lateinit var TxtDescription: TextView
    private lateinit var TxtDeadline: TextView

    private lateinit var btnPomodoroTimer: Button
    private lateinit var btnShortBreak: Button
    private lateinit var btnLongBreak: Button

    private var elapsedTime: Long = 0
    private var remainingTime: Long = 0
    private var totalDuration: Long = pomodoroDuration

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
        smallSessionCountTxtView = findViewById(R.id.smallSessionCountTxtView)
        skipButton = findViewById(R.id.skipBtn)

        // Update the timer display to show the initial pomodoro duration
        updateTimerDisplay(pomodoroDuration)

        // Initialize and disable timer buttons
        btnPomodoroTimer = findViewById(R.id.PomodoroTimerBtn)
        btnShortBreak = findViewById(R.id.ShortBreakBtn)
        btnLongBreak = findViewById(R.id.LongBreakBtn)
        btnPomodoroTimer.isEnabled = false
        btnShortBreak.isEnabled = false
        btnLongBreak.isEnabled = false


        // Update the timer display to show the initial pomodoro duration
        updateTimerDisplay(pomodoroDuration)

        //--------------------------------------------------------------------
        // Attach click listener to the start button
        val startBtn = findViewById<Button>(R.id.startBtn)
        startBtn.setOnClickListener {
            if (!timerRunning) {
                resumeTimer()
                updateButtons()
            }
        }

        //--------------------------------------------------------------------
        // Attach click listener to the pause button
        val pauseBtn = findViewById<Button>(R.id.pauseBtn)
        pauseBtn.setOnClickListener {
            if (timerRunning) {

                // elapsedTime += pomodoroDuration - remainingTime

                // Cancel the timer if it's running
                pomodoroTimer.cancel()
                timerRunning = false
                updateButtons()

                //Debug Statement for Logcat
                // Log elapsed time and remaining time
                Log.d("PauseButton", "Elapsed Time: $elapsedTime, Remaining Time: $remainingTime")

                // Update progress bar with elapsed time
                updateProgressBar(elapsedTime, totalDuration)
            }
        }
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
        //--------------------------------------------------------------------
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
                    Toast.makeText(
                        this,
                        "Pomodoro Timer Activity is already running",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        //--------------------------------------------------------------------
        //Attach click listener to the skip button
        skipButton.setOnClickListener {
            skipTimer()
            updateButtons()
        }

        // Update the text view showing the current session and total sessions
        updateSessionCount()

    }

    /**----------------------------------------------------------------------------------------------
     * Highlights which timer is ticking
     */
    private fun setButtonColors(pomodoroColor: Int, shortBreakColor: Int, longBreakColor: Int) {
        btnPomodoroTimer.setBackgroundColor(ContextCompat.getColor(this, pomodoroColor))
        btnShortBreak.setBackgroundColor(ContextCompat.getColor(this, shortBreakColor))
        btnLongBreak.setBackgroundColor(ContextCompat.getColor(this, longBreakColor))
    }

    /**----------------------------------------------------------------------------------------------
     * Starts pomodoro timer from Pomo btn
     * Changes btn to darker color to show it's selected
     */
    private fun startPomodoroTimer() {
        resetTimer()
        updateSessionCount()
        startTimer(pomodoroDuration) // Pass the pomodoro duration
        setButtonColors(R.color.TxtPrimaryDark, R.color.pomodoro_green, R.color.pomodoro_green)
    }

    /**----------------------------------------------------------------------------------------------
     * Starts short break timer from short break btn
     * Changes btn to darker color to show it's selected
     */
    private fun startShortBreakTimer() {
        resetTimer()
        startTimer(shortBreakDuration)
        setButtonColors(R.color.pomodoro_green, R.color.TxtPrimaryDark, R.color.pomodoro_green)
    }

    /**----------------------------------------------------------------------------------------------
     * Starts long break timer from long break btn
     * Changes btn to darker color to show it's selected
     */
    private fun startLongBreakTimer() {
        resetTimer()
        startTimer(longBreakDuration)
        setButtonColors(R.color.pomodoro_green, R.color.pomodoro_green, R.color.TxtPrimaryDark)
    }

    /**----------------------------------------------------------------------------------------------
     * Updates the text view displaying the timer
     *
     * @param millisUntilFinished: Time remaining in milliseconds.
     */
    private fun updateTimerDisplay(millisUntilFinished: Long) {
        val secondsRemaining = millisUntilFinished / 1000
        val minutes = secondsRemaining / 60 % 60
        val seconds = secondsRemaining % 60
        pomodoroTxtTimer.text = String.format("%02d:%02d", minutes, seconds)
    }

    /**----------------------------------------------------------------------------------------------
     * For the back button
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    /**----------------------------------------------------------------------------------------------
     * Updates the text view displaying the current session and total sessions.
     */
    private fun updateSessionCount() {
        val pomodoroSession = (currentSession + 1) / 2
        sessionCountTextView.text = "$pomodoroSession out of $totalSessions sessions"
        smallSessionCountTxtView.text = "$pomodoroSession/$totalSessions"
    }

    /**----------------------------------------------------------------------------------------------
     * Updates the progress bar
     */
    private fun updateProgressBar(elapsedTime: Long, totalDuration: Long) {

        val elapsedTimeFloat = elapsedTime.toFloat()
        val totalDurationFloat = totalDuration.toFloat()
        val progress = (elapsedTime.toFloat() / totalDuration.toFloat() * 100).toInt()

        //Debug Statements for Logcat
        Log.d("ProgressBar", "Elapsed Time: $elapsedTime, Total Duration: $totalDuration, Progress: $progress")
        Log.d("ProgressBar", "Elapsed Time (Float): $elapsedTimeFloat, Total Duration (Float): $totalDurationFloat")

        progressBar.progress = progress
    }
    /**----------------------------------------------------------------------------------------------
     * Starts a countdown timer with the specified duration.
     *
     * @param millisInFuture: Duration of the timer in milliseconds.
     */
    private fun startTimer(duration: Long) {

        timeLeftInMillis = duration
        totalDuration = duration
        elapsedTime = 0
        remainingTime = duration

        if (::pomodoroTimer.isInitialized && timerRunning) {
            pomodoroTimer.cancel()
        }

        pomodoroTimer = object : CountDownTimer(remainingTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished

                remainingTime = millisUntilFinished
                elapsedTime = totalDuration - remainingTime

                updateTimerDisplay(millisUntilFinished)
                updateProgressBar(elapsedTime, totalDuration)
            }

            override fun onFinish() {
                timerRunning = false

                elapsedTime = totalDuration
                updateProgressBar(elapsedTime, totalDuration)

                if (currentSession % 2 != 0) { // Pomodoro session finished
                    completedPomodoroSessions++
                    if (completedPomodoroSessions < totalSessions) {
                        startShortBreakTimer()
                    } else {
                        startLongBreakTimer()
                    }
                } else { // Break session finished
                    if (completedPomodoroSessions < totalSessions) {
                        startPomodoroTimer()
                    } else {
                        // All sessions finished, display toast and potentially reset
                        showCompletionMessage()
                        completedPomodoroSessions = 0
                        currentSession = 0
                        val totalTime = pomodoroDuration * totalSessions
                        saveTrophies(totalTime)
                        resetTimer()
                        return
                    }
                }
                currentSession++
                // Update the session count display
                updateSessionCount()
            }
        }
        pomodoroTimer.start()
        timerRunning = true
        updateButtons()
    }

    /**----------------------------------------------------------------------------------------------
     * Loads The image
     */
    private fun loadImage(imageUri: String?) {

        if (!imageUri.isNullOrEmpty()) {

            val imageView: ImageView = findViewById(R.id.ImgTaskPic)
            Glide.with(this@PomodoroTimerActivity)
                .load(imageUri)
                .into(imageView)
        }
    }

    /**---------------------------------------------------------------------------------------------
     * Resets the timer to its initial state.
     */
    private fun resetTimer() {
        if (this::pomodoroTimer.isInitialized) {
            pomodoroTimer.cancel()
        }
        timerRunning = false

        updateTimerDisplay(pomodoroDuration)
        updateSessionCount()
        updateButtons()
    }

    /**----------------------------------------------------------------------------------------------
     * Disables/enables buttons
     */
    private fun updateButtons() {
        val startBtn = findViewById<Button>(R.id.startBtn)
        val pauseBtn = findViewById<Button>(R.id.pauseBtn)
        if (timerRunning) {
            startBtn.text = "Start"
            pauseBtn.setTextColor(ContextCompat.getColor(this, R.color.pomodoro_green))
            pauseBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.timer_buttons_tint))

            pauseBtn.isEnabled = true
            startBtn.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            startBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.pomodoro_green))
        } else {
            startBtn.text = "Resume"
            startBtn.setTextColor(ContextCompat.getColor(this, R.color.pomodoro_green))
            startBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.timer_buttons_tint))


            pauseBtn.isEnabled = false
            pauseBtn.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            pauseBtn.setBackgroundColor(ContextCompat.getColor(this, R.color.pomodoro_green))
        }
    }
    /**----------------------------------------------------------------------------------------------
     * Disables/enables buttons
     */
    private fun resumeTimer() {
        if (timeLeftInMillis > 0) {
            startTimer(timeLeftInMillis)
        }
    }

    /**----------------------------------------------------------------------------------------------
     * Adds Trophies to database
     */
    private fun saveTrophies(ms: Long) {
        val minutes: Long = (ms / (1000 * 60) % 60)
        val trophies: Int = minutes.toInt() * 25
        FirebaseHelper.getTotalTrophies { currentTrophies ->
            // Add earned trophies to current trophies
            val totalTrophies = trophies + currentTrophies

            // Save total trophies to Firebase
            FirebaseHelper.saveTotalTrophies(totalTrophies) {
                // Optionally handle completion
            }
        }
    }
    /**----------------------------------------------------------------------------------------------
     * For Skip button functionality
     */
    private fun skipTimer() {
        // Cancel the current timer if running
        if (timerRunning) {
            pomodoroTimer.cancel()
            timerRunning = false
        }

        when {
            // If currently on a Pomodoro session
            currentSession % 2 != 0 -> {
                completedPomodoroSessions++
                if (completedPomodoroSessions < totalSessions) {
                    startShortBreakTimer()
                } else {
                    startLongBreakTimer()
                }
            }
            // If currently on a break session
            else -> {
                if (completedPomodoroSessions < totalSessions) {
                    startPomodoroTimer()
                } else {
                    // All sessions and breaks completed, reset
                    completedPomodoroSessions = 0
                    currentSession = 0
                    showCompletionMessage()
                    val totalTime = pomodoroDuration * totalSessions
                    saveTrophies(totalTime)
                    resetTimer()
                    return
                }
            }
        }
        currentSession++


        // Update the session count display
        updateSessionCount()

    }

    /**----------------------------------------------------------------------------------------------
     * Toast message to display after completing all pomodoro sesssions
     */
    private fun showCompletionMessage() {
        Toast.makeText(this, "All Pomodoro sessions completed!", Toast.LENGTH_LONG).show()
        // Add any additional completion logic here (e.g., notification, reset UI)
    }

}

/**-----------------------------------------------------------------------------------------------------------------------------**/