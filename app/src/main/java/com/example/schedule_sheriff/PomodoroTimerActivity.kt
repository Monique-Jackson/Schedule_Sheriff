package com.example.schedule_sheriff

import android.app.Activity
import android.content.Intent
import android.icu.text.CaseMap.Title
import android.os.Bundle
import android.os.CountDownTimer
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

    private lateinit var skipButton: Button

    // Number of complete sessions
    private var completedPomodoroSessions = 0

    private var completedSession = false

    // Duration of a pomodoro session in milliseconds
    private val pomodoroDuration: Long = 25 * 60 * 1000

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

    private val btnPomodoroTimer: Button by lazy { findViewById(R.id.PomodoroTimerBtn) }
    private val btnShortBreak: Button by lazy { findViewById(R.id.ShortBreakBtn) }
    private val btnLongBreak: Button by lazy { findViewById(R.id.LongBreakBtn) }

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
        smallSessionCountTxtView = findViewById (R.id.smallSessionCountTxtView)
        skipButton = findViewById(R.id.skipBtn)

        // Update the timer display to show the initial pomodoro duration
        updateTimerDisplay(pomodoroDuration)

        // Attach click listeners to timer buttons
        btnPomodoroTimer.setOnClickListener { startPomodoroTimer() }
        btnShortBreak.setOnClickListener { startShortBreakTimer () }
        btnLongBreak.setOnClickListener { startLongBreakTimer() }


        // Update the text view showing the current session and total sessions
        updateSessionCount()

        //--------------------------------------------------------------------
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

        //--------------------------------------------------------------------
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
                    Toast.makeText(this, "Pomodoro Timer Activity is already running", Toast.LENGTH_SHORT).show()
                }
            }
        }

       /* //--------------------------------------------------------------------
        TxtCategoryTitle = findViewById(R.id.TxtCategoryTitle)
        TxtTaskTitle = findViewById(R.id.TxtTaskTitle)
        TxtDescription = findViewById(R.id.TxtDescription)
        TxtDeadline = findViewById(R.id.TxtDeadline)

        // Ensuring the data is accurate on timer and setting the description , task name and category
        val taskName: String? = intent.getStringExtra("title")
        if (!taskName.isNullOrEmpty()) {
            taskName?.let {
                FirebaseHelper.getTaskByName(it) { task ->
                    task?.let  {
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
        }*/

        skipButton.setOnClickListener {
            skipTimer()
        }

    }
    /**----------------------------------------------------------------------------------------------
     *
     *
     */
    private fun setButtonColors(pomodoroColor: Int, shortBreakColor: Int, longBreakColor: Int)
    {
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
        currentSession = 1
        updateSessionCount()
        startTimer(pomodoroDuration) // Pass the pomodoro duration
        setButtonColors(R.color.TxtPrimaryDark, R.color.pomodoro_green, R.color.pomodoro_green)
    }

    private fun continuePomodoroTimer() {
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
        if (completedSession) {
            sessionCountTextView.text = "$currentSession out of $totalSessions sessions"
            smallSessionCountTxtView.text="$currentSession/$totalSessions"
            completedSession = false; // Reset flag after updating
        }
    }
    /**----------------------------------------------------------------------------------------------
     * Updates the progress bar
     */
    private fun updateProgressBar(millisUntilFinished: Long, totalDuration: Long) {
        val progress = (totalDuration - millisUntilFinished).toFloat() / totalDuration.toFloat() * 100
        progressBar.progress = progress.toInt()
    }

    /**----------------------------------------------------------------------------------------------
     * Starts a countdown timer with the specified duration.
     *
     * @param millisInFuture: Duration of the timer in milliseconds.
     */
    private fun startTimer(duration: Long) {
        pomodoroTimer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                updateTimerDisplay(millisUntilFinished)
                updateProgressBar(millisUntilFinished, duration)
            }

            override fun onFinish() {
                if (currentSession == totalSessions) {
                    // All sessions completed
                    // Show notification or congratulations message
                    val totalTime = pomodoroDuration * 4
                    SaveTrophies(totalTime)
                    resetTimer()
                } else {
                    timerRunning = false
                    if (currentSession < totalSessions) {
                        currentSession++
                        updateSessionCount()
                        completedPomodoroSessions++ // Track completed Pomodoros
                        startShortBreakTimer() // Start short break after Pomodoro session
                    } else {
                        if (completedPomodoroSessions == 4) {
                            startLongBreakTimer()
                        } else {
                            // All sessions finished, display toast and potentially reset
                            showToast("Times Up!")
                            completedPomodoroSessions = 0
                            // Reset or handle completion here
                        }
                    }
                }
            }
        }
            pomodoroTimer.start()
            timerRunning = true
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
            pomodoroTimer.cancel()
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
                pauseBtn.isEnabled = true
            } else {
                startBtn.text = "Resume"
                pauseBtn.isEnabled = false
            }
        }

        /**----------------------------------------------------------------------------------------------
         * Adds Trophies to database
         */
        private fun SaveTrophies(ms: Long) {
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

        /* ----------------------------------------------------------------------------
         * !!!!!!!!! Doesn't work!!!!!!!!!!!!
         * loads img from
        private fun loadImage(imageUri: String?) {

            if (!imageUri.isNullOrEmpty()) {

                val imageView: ImageView = findViewById(R.id.ImgTaskPic)
                Glide.with(this@PomodoroTimerActivity)
                    .load(imageUri)
                    .into(imageView)

            }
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
    */
        /**----------------------------------------------------------------------------------------------
         * For the back button
         */
        private fun showToast(message: String) {
            val toast = Toast.makeText(this, message, Toast.LENGTH_SHORT)
            toast.show()
        }

        /**----------------------------------------------------------------------------------------------
         *
         */
        private fun skipTimer() {

            when {
                // If currently on a Pomodoro session and not the last session
                currentSession < totalSessions -> {
                    if (currentSession % 3 != 0) {
                        // Skip to the next break
                        startShortBreakTimer()
                    } else {
                        // Skip to the next Pomodoro
                        if (completedPomodoroSessions < totalSessions - 1) {
                            // Move to the next Pomodoro
                            completedPomodoroSessions++
                            continuePomodoroTimer()
                        } else {
                            // Move to the last Pomodoro and long break
                            completedPomodoroSessions++
                            startLongBreakTimer()
                        }
                    }
                    currentSession++ // Update the session count
                }
                // If completed all Pomodoro sessions
                completedPomodoroSessions == totalSessions -> {
                    // Reset the timer and start a new cycle
                    completedPomodoroSessions = 0
                    startPomodoroTimer() // Start a new Pomodoro cycle
                    currentSession = 1 // Reset the session count
                }
                // If completed a long break or no Pomodoro sessions completed
                else -> {
                    // Start a new Pomodoro cycle
                    startPomodoroTimer()
                    currentSession = 1 // Reset the session count
                }
            }
            // Call function to update the session count TextViews
            updateSessionCount()

            /*    when {
            currentSession < totalSessions -> {
                if (currentSession % 2 != 0) {
                    startShortBreakTimer(onFinish = onFinish) // Update after break finishes
                } else {
                    completedPomodoroSessions++
                    startShortBreakTimer(onFinish = onFinish) // Update after break finishes
                    if (completedPomodoroSessions < totalSessions - 1) {
                        continuePomodoroTimer()
                    } else {
                        completedPomodoroSessions++
                        startLongBreakTimer()
                    }
                }
                currentSession++
            }
            completedPomodoroSessions == totalSessions -> {
                completedPomodoroSessions = 0
                startPomodoroTimer()
                onFinish() // Update here since all sessions are completed
            }
            else -> {
                startPomodoroTimer()
            }
        }*/
            /* when {
                // If currently on a Pomodoro session and not the last session
                currentSession < totalSessions -> {
                    if (currentSession % 2 != 0) {
                        // Skip to the next break
                        startShortBreakTimer()
                    } else {
                        // Skip to the next Pomodoro
                        if (completedPomodoroSessions < totalSessions - 1) {
                            // Move to the next Pomodoro
                            completedPomodoroSessions++
                            startPomodoroTimer()
                        } else {
                            // Move to the last Pomodoro and long break
                            completedPomodoroSessions++
                            startLongBreakTimer()
                        }
                    }
                    currentSession++
                }
                // If completed all Pomodoro sessions
                completedPomodoroSessions == totalSessions -> {
                    // Reset the timer and start a new cycle
                   currentSession = 1
                    completedPomodoroSessions = 0
                    startPomodoroTimer() // Start a new Pomodoro cycle
                }
                // If completed a long break or no Pomodoro sessions completed
                else -> {
                    // Start a new Pomodoro cycle
                    startPomodoroTimer()
                    currentSession = 1
                }
            }*/

            /*   when {
            // If currently on a Pomodoro session and not the last session
            currentSession < totalSessions -> {
                if (currentSession % 3 != 0) {
                    // Skip to the next break
                    startShortBreakTimer()
                } else {
                    // Skip to the next Pomodoro
                    if (completedPomodoroSessions < totalSessions - 1) {
                        // Move to the next Pomodoro
                        completedPomodoroSessions++
                        continuePomodoroTimer()
                    } else {
                        // Move to the last Pomodoro and long break
                        completedPomodoroSessions++
                        startLongBreakTimer()
                    }
                }
                currentSession++
            }
            // If completed all Pomodoro sessions
            completedPomodoroSessions == totalSessions -> {
                // Reset the timer and start a new cycle
                //currentSession = 1
                completedPomodoroSessions = 0
                startPomodoroTimer() // Start a new Pomodoro cycle
            }
            // If completed a long break or no Pomodoro sessions completed
            else -> {
                // Start a new Pomodoro cycle
                startPomodoroTimer()
               // currentSession = 1
            }
        }*/
        }

}


/**-----------------------------------------------------------------------------------------------------------------------------**/