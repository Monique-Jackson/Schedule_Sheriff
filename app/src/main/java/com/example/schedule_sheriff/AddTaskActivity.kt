package com.example.schedule_sheriff

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.storage
import java.time.LocalDateTime
import java.util.Calendar

class AddTaskActivity : AppCompatActivity() {
    private lateinit var deadline: String
    private lateinit var pictureMeta: TextView
    private var uploadedImageUrl: String? = null

    private lateinit var taskNameEditText: EditText
    private lateinit var taskDescEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var deadlineEditText: Button
    private lateinit var startTimeEditText: Button
    private lateinit var endTimeEditText: Button
    private lateinit var createNewButton: Button

    // Request code for image pick
    private val IMAGE_PICK_CODE = 1002
    // Request code for permission
    private val PERMISSION_REQUEST_CODE = 1001

    private val storageRef = Firebase.storage.reference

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
        deadlineEditText = findViewById(R.id.btn_deadline)
        startTimeEditText = findViewById(R.id.et_am) // this is for start time
        endTimeEditText = findViewById(R.id.et_pm) //  this is for end time
        createNewButton = findViewById(R.id.btn_create_new)

        // Fetch categories from Firebase and populate the spinner
        FirebaseHelper.getCategories { categories ->
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            categorySpinner.adapter = adapter
        }

        //Getting the date through DatePicker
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
            val ordersDatePicker =
                DatePickerDialog(this@AddTaskActivity, listener, year, month, day)
            ordersDatePicker.show()
        }

        //Getting Start Time
        val startTimeButton = findViewById<Button>(R.id.et_am) // Update ID as needed
        startTimeButton.setOnClickListener {
            setupTimePicker(startTimeButton)
        }
        //Getting End Time
        val endTimeButton = findViewById<Button>(R.id.et_pm) // Update ID as needed
        endTimeButton.setOnClickListener {
            setupTimePicker(endTimeButton)
        }

        // Getting Image from user
        val btnAddPicture = findViewById<Button>(R.id.BtnAddPicture)
        pictureMeta = findViewById<Button>(R.id.picture_meta)

        btnAddPicture.setOnClickListener {
            // Check if permission is already granted
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission is granted, launch system file picker
                launchSystemFilePicker()
            } else {
                // Permission is not granted, request the permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),
                    PERMISSION_REQUEST_CODE
                )
            }
        }

        createNewButton.setOnClickListener {
            // Get user inputs
            val taskName = taskNameEditText.text.toString().trim()
            val taskDesc = taskDescEditText.text.toString().trim()
            val category = categorySpinner.selectedItem?.toString() ?: ""
            val deadline = deadlineEditText.text.toString().trim()
            val startTime = startTimeEditText.text.toString().trim()
            val endTime = endTimeEditText.text.toString().trim()

            // Validate and display error message if needed
            val errorMessage =
                validateUserInput(taskName, taskDesc, deadline, startTime, endTime)
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
                return@setOnClickListener // Exit click listener if validation fails
            }

            // Upload image if available
            uploadedImageUrl?.let { imageUrl ->
                // Save task to Firebase with image URL
                saveTaskToFirebase(taskName, taskDesc, category, deadline, startTime, endTime, imageUrl)
            }
        }
    }

    //TimePicker Method
    private fun setupTimePicker(button: Button) {
        val currentHour = LocalDateTime.now().hour
        val currentMinute = LocalDateTime.now().minute

        // Show a time picker, starting from the current time
        val listener = object : TimePickerDialog.OnTimeSetListener {
            override fun onTimeSet(view: TimePicker?, hourOfDay: Int, minute: Int) {
                val selectedTime =
                    "${String.format("%02d", hourOfDay)}:${String.format("%02d", minute)}"
                button.text = selectedTime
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

    //Navigate to Dashboard
    private fun navigateToLoginActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    // Function to validate user input (optional, customize validation logic)
    private fun validateUserInput(
        taskName: String,
        taskDesc: String,
        deadline: String,
        startTime: String,
        endTime: String
    ): String {
        val messages = mutableListOf<String>()
        if (taskName.isEmpty()) {
            messages.add("Please enter a task name.")
        }
        if (taskDesc.isEmpty()) {
            messages.add("Please enter a task description.")
        }
        if (deadline.isEmpty()) {
            messages.add("Please set a deadline for the task.")
        }
        if (startTime.isEmpty()) {
            messages.add("Please enter the start time for the task.")
        }
        if (endTime.isEmpty()) {
            messages.add("Please enter the end time for the task.")
        }
        return messages.joinToString("\n") // Combine error messages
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


    private fun launchSystemFilePicker() {
        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            // Permission is already granted, launch system file picker
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.type = "image/*"
            startActivityForResult(intent, IMAGE_PICK_CODE)
        }
        else {
            // Permission is not granted, request the permission
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun saveTaskToFirebase(
        taskName: String,
        taskDesc: String,
        category: String,
        deadline: String,
        startTime: String,
        endTime: String,
        imageUrl: String?
    ) {

        val taskData: Map<String, Any> = hashMapOf(
            "task_name" to taskName,
            "task_description" to taskDesc,
            "task_deadline" to deadline,
            "task_start_time" to startTime,
            "task_end_time" to endTime,
            "task_image_url" to imageUrl as Any
        ).toMap()


        // Save task to Firebase
        FirebaseHelper.saveTask(category, taskName, taskData) { success ->
            if (success) {
                // Task saved successfully
                Toast.makeText(this, "Task created successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                // Failed to save task
                Toast.makeText(this, "Failed to create task", Toast.LENGTH_SHORT).show()
            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_PICK_CODE) {
            data?.data?.let { uri ->
                // Get meta data of the selected image
                val cursor = contentResolver.query(uri, null, null, null, null)
                cursor?.use { cursor ->
                    // Check if the cursor contains the DISPLAY_NAME column
                    val displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (displayNameIndex != -1) {
                        // The DISPLAY_NAME column exists, retrieve the data
                        if (cursor.moveToFirst()) {
                            val displayName = cursor.getString(displayNameIndex)
                            pictureMeta.text = "Selected image: $displayName"
                        }
                    } else {
                        // The DISPLAY_NAME column doesn't exist or couldn't be found
                        // Handle this situation as needed
                        pictureMeta.text = "Selected image: Unknown"
                    }
                }
                // Upload the selected image to Firebase Storage
                uploadImageToFirebase(uri)
            }
        }
    }

    private fun uploadImageToFirebase(uri: Uri) {
        val storageRef: StorageReference = FirebaseStorage.getInstance().reference
        val imagesRef = storageRef.child("images/${System.currentTimeMillis()}")

        val uploadTask = imagesRef.putFile(uri)

        uploadTask.addOnSuccessListener { taskSnapshot ->
            // Image uploaded successfully, get download URL
            imagesRef.downloadUrl.addOnSuccessListener { imageUrl ->
                uploadedImageUrl = imageUrl.toString()
                Toast.makeText(this, "Image uploaded successfully", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener { exception ->
                // Handle failure to get download URL
                handleFirebaseStorageError("Failed to get download URL", exception)
            }
        }.addOnFailureListener { exception ->
            // Handle failure to upload image
            handleFirebaseStorageError("Failed to upload image", exception)
        }
    }



    private fun handleFirebaseStorageError(message: String, exception: Exception) {
        Toast.makeText(applicationContext, "$message: ${exception.message}", Toast.LENGTH_SHORT).show()
        Log.e("FirebaseStorage", message, exception)
    }





    //Getting Image
    private fun getImageName(uri: Uri?): String {
        uri?.let {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use { c ->
                val nameIndex = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                c.moveToFirst()
                return c.getString(nameIndex)
            }
        }
        return ""
    }

    //Getting permission from the app
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, launch system file picker
                launchSystemFilePicker()
            } else {
                // Permission denied, show a message to the user
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
