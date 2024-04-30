package com.example.schedule_sheriff

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Timer
import java.util.TimerTask

class TimerActivity : AppCompatActivity() {


    private lateinit var txtTimer: TextView
    private lateinit var timer: Timer
    private var elapsedTime = 0L
    private var isTimerRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_timer)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //Timer Code
        //-------------------------------------------------------------------
        val timer = Timer()
        val msDelay = 1000L //1 second
        val txtTimer = findViewById<TextView>(R.id.TxtTimer)

        //Play Button
        val btnPlay = findViewById<Button>(R.id.BtnPlay)
        btnPlay.setOnClickListener{
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }
        //Pause Button




        //--------------------------------------------------------------------


        // calling the action bar
        var actionBar = getSupportActionBar()

        // showing the back button in action bar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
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
    //When Timer is started
    private fun startTimer(){
        timer.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                elapsedTime += 1000 // Increment elapsed time by 1 second
                val seconds = elapsedTime / 1000
                val minutes = seconds / 60
                val hours = minutes / 60
                val timeString = String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60)
                Handler(Looper.getMainLooper()).post {
                    txtTimer.text = timeString
                }
            }
        }, 0, 1000) // Schedule the task to run immediately and repeat every 1 second

        isTimerRunning = true
    }
    // When Timer is paused
    private fun pauseTimer(){

    }
    // Resets Timer
    private fun ResetTimer(){

    }
}