package com.example.schedule_sheriff

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDateTime
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {
    private lateinit var deadline : String

    private lateinit var taskNameEditText: EditText
    private lateinit var taskDescEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var deadlineEditText: EditText
    private lateinit var startTimeEditText: EditText
    private lateinit var endTimeEditText: EditText
    private lateinit var createNewButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)
        // calling the action bar
        var actionBar = getSupportActionBar()

        // showing the back button in action bar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
        }

        // Initialize views
        taskNameEditText = findViewById(R.id.et_taskName)
        taskDescEditText = findViewById(R.id.tb_decs)
        categorySpinner = findViewById(R.id.spinner_category)

        startTimeEditText = findViewById(R.id.et_am) // this is for start time
        endTimeEditText = findViewById(R.id.et_pm) //  this is for end time
        createNewButton = findViewById(R.id.btn_create_new)

        // Fetch categories from Firebase and populate the spinner
        FirebaseHelper.getCategories { categories ->
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter
        }


        findViewById<Button>(R.id.btn_deadline).setOnClickListener {
            // Create a calendar to get today's date
            val datePickerCalendar = Calendar.getInstance()
            val year = datePickerCalendar.get(Calendar.YEAR)
            val month = datePickerCalendar.get(Calendar.MONTH)
            val day = datePickerCalendar.get(Calendar.DAY_OF_MONTH)

            // Show a date picker, starting from today's date
            val listener = object : DatePickerDialog.OnDateSetListener {
                override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
                    // Update your order's deadline here
                    deadline = "${day}-${month + 1}-${year}"
                    // Update the text of the button with the selected date
                    val selectedDate = "$dayOfMonth-${month + 1}-$year"
                    findViewById<Button>(R.id.btn_deadline).text = selectedDate
                }
            }
            val ordersDatePicker = DatePickerDialog(this@AddTaskActivity, listener, year, month, day)
            ordersDatePicker.show()
        }


        val startTimeEditText = findViewById<EditText>(R.id.et_am)
        startTimeEditText.setOnClickListener {
            val currentHour = LocalDateTime.now().hour
            val currentMinute = LocalDateTime.now().minute

            // Show a time picker, starting from the current time
            val listener = object : TimePickerDialog.OnTimeSetListener {
                override fun onTimeSet(view: TimePicker?, hourOfDay: Int, minute: Int) {
                    // Update the EditText's text with the selected time
                    val selectedTime = "${String.format("%02d", hourOfDay)}:${String.format("%02d", minute)}"
                    startTimeEditText.setText(selectedTime)
                }
            }

            val timePickerDialog = TimePickerDialog(
                this@AddTaskActivity,
                listener,
                currentHour,
                currentMinute,
                false
            )
            timePickerDialog.show()
        }

        val endTimeEditText = findViewById<EditText>(R.id.et_pm)
        endTimeEditText.setOnClickListener {
            val currentHour = LocalDateTime.now().hour
            val currentMinute = LocalDateTime.now().minute

            // Show a time picker, starting from the current time
            val listener = object : TimePickerDialog.OnTimeSetListener {
                override fun onTimeSet(view: TimePicker?, hourOfDay: Int, minute: Int) {
                    // Update the EditText's text with the selected time
                    val selectedTime = "${String.format("%02d", hourOfDay)}:${String.format("%02d", minute)}"
                    endTimeEditText.setText(selectedTime)
                }
            }

            val timePickerDialog = TimePickerDialog(
                this@AddTaskActivity,
                listener,
                currentHour,
                currentMinute,
                false
            )
            timePickerDialog.show()
        }

        // Set click listener for create new button
        createNewButton.setOnClickListener {
            val taskName = taskNameEditText.text.toString().trim()
            val taskDesc = taskDescEditText.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()
            val deadline = deadlineEditText.text.toString().trim()
            val startTime = startTimeEditText.text.toString().trim()
            val endTime = endTimeEditText.text.toString().trim()

            if (taskName.isNotEmpty() && taskDesc.isNotEmpty() && deadline.isNotEmpty() && startTime.isNotEmpty() && endTime.isNotEmpty()) {
                // Insert data into Firebase database
                val userId = FirebaseHelper.getCurrentUser()
                if (userId != null) {
                    val categoryRef = FirebaseHelper.databaseReference.child(userId).child("categories").child(category)
                    val taskRef = categoryRef.child("tasks").child(taskName)
                    val taskId = taskRef.key
                    val taskData = hashMapOf(
                        "task_name" to taskName,
                        "task_description" to taskDesc,
                        "task_deadline" to deadline,
                        "task_start_time" to startTime,
                        "task_end_time" to endTime
                    )

                    taskId?.let { taskKey ->
                        taskRef.setValue(taskData)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    this, "Task created successfully.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish() // Close activity after successful creation
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this, "Failed to create task: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } ?: run {
                        // Display error message if task key is null
                        Toast.makeText(
                            this, "Failed to create task: Task key is null.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    // Display error message if user is not logged in
                    Toast.makeText(
                        this, "Please log in to create tasks.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                // Display error message if any field is empty
                Toast.makeText(
                    this, "Please fill in all fields.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


    }
    // this event will enable the back
    // function to the button on press
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}
