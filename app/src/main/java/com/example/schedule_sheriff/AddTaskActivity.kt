package com.example.schedule_sheriff

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.ExecutorService
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.Executors

class AddTaskActivity : AppCompatActivity() {
    private lateinit var taskNameEditText: EditText
    private lateinit var taskDescEditText: EditText
    private lateinit var categoryEditText: EditText
    private lateinit var deadlineEditText: EditText
    private lateinit var startTimeEditText: EditText
    private lateinit var endTimeEditText: EditText
    private lateinit var createNewButton: Button





    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        // Initialize views
        taskNameEditText = findViewById(R.id.et_taskName)
        taskDescEditText = findViewById(R.id.tb_decs)
        categoryEditText = findViewById(R.id.et_category)
        deadlineEditText = findViewById(R.id.et_deadline)
        startTimeEditText = findViewById(R.id.et_am) // Assuming this is for start time
        endTimeEditText = findViewById(R.id.et_pm) // Assuming this is for end time
        createNewButton = findViewById(R.id.btn_create_new)

        // Set click listener for create new button
        createNewButton.setOnClickListener {
            val taskName = taskNameEditText.text.toString().trim()
            val taskDesc = taskDescEditText.text.toString().trim()
            val category = categoryEditText.text.toString().trim()
            val deadline = deadlineEditText.text.toString().trim()
            val startTime = startTimeEditText.text.toString().trim()
            val endTime = endTimeEditText.text.toString().trim()

            // Validate input (you can add validation logic here if needed)
            if (taskName.isNotEmpty() && taskDesc.isNotEmpty() && category.isNotEmpty() && deadline.isNotEmpty() && startTime.isNotEmpty() && endTime.isNotEmpty()) {

                // Insert data into Firebase database
                val userId = FirebaseHelper.getCurrentUser()
                if (userId != null) {
                    val taskRef =
                        FirebaseHelper.databaseReference.child("users").child(userId).child("tasks")
                            .child(taskName)
                    val taskData = hashMapOf(
                        "taskName" to taskName,
                        "taskDesc" to taskDesc,
                        "category" to category,
                        "deadline" to deadline,
                        "startTime" to startTime,
                        "endTime" to endTime
                    )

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

                } else {
                    // Display error message if any field is empty
                    Toast.makeText(
                        this, "Please fill in all fields.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}