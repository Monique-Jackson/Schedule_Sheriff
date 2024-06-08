package com.example.schedule_sheriff.ui.home

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.example.schedule_sheriff.AddTaskActivity
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.FirebaseHelper.userId
import com.example.schedule_sheriff.R
import com.example.schedule_sheriff.Task
import com.example.schedule_sheriff.TimerActivity
import com.example.schedule_sheriff.Worker
import com.example.schedule_sheriff.databinding.FragmentHomeBinding
import com.example.schedule_sheriff.ui.Notifications.NotificationsActivity
import com.example.schedule_sheriff.ui.Report.ReportFragment
import com.google.firebase.database.FirebaseDatabase
import java.text.ParseException

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var helloText: TextView
    private lateinit var dateText: TextView
    private lateinit var showAllTasksRadioButton: RadioButton
    private lateinit var showTasksInProgressRadioButton: RadioButton
    private lateinit var showCompletedTasksRadioButton: RadioButton
    private lateinit var numberOfCategoriesTextView: TextView
    private lateinit var numberOfTasksTextView: TextView
    private lateinit var completedTasksTextView: TextView
    private lateinit var completedTotalHors: TextView
    private lateinit var totalHoursTextView: TextView
    private lateinit var spinner: Spinner

    //POE Variables
    //private var profileName: String? = null // Define profileName variable
    private lateinit var minCountDownTimer: CountDownTimer
    private lateinit var maxCountDownTimer: CountDownTimer
    // Declare TxtMinTimer as a member variable
    private lateinit var TxtMinTimer: TextView
    // Declare TxtMaxTimer as a member variable
    private lateinit var TxtMaxTimer: TextView
    private lateinit var goalProgressBar: ProgressBar  // Declare goalProgressBar here
    private lateinit var sharedPreferences: SharedPreferences
    private var minTimeRemaining: Long = 0
    private var maxTimeRemaining: Long = 0
    private var minHours: Double = 5.0 // Default value
    private var maxHours: Double = 10.0 // Default value
    private lateinit var database: DatabaseReference


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        // Find the ImageButton by its ID
        val notificationButton: ImageButton = root.findViewById(R.id.imageView2)

        // Set an OnClickListener on the ImageButton
        notificationButton.setOnClickListener {
            // Create an instance of the NotificationsFragment
            val fragment = NotificationsActivity()

            // Replace the current fragment with the NotificationsFragment
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_home, fragment)
                .addToBackStack(null)
                .commit()
        }

        //--------- For the Stats Report ------------------------------------
        // Find the "View Report" button
        val viewReportButton: Button = root.findViewById(R.id.btnViewReport)

        // Set an OnClickListener on the "View Report" button
        viewReportButton.setOnClickListener {
            // Create an instance of ReportFragment
            val fragment = ReportFragment()

            // Replace the current fragment with ReportFragment
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit()
        }
        //-

        helloText = root.findViewById(R.id.textView2)
        dateText = root.findViewById(R.id.textView3)
        numberOfCategoriesTextView = root.findViewById(R.id.number_of_categories)
        numberOfTasksTextView = root.findViewById(R.id.number_of_tasks)
        completedTasksTextView = root.findViewById(R.id.completed_tasks)
        totalHoursTextView = root.findViewById(R.id.total_hours_spent_on_task)



        // Fetch data from Firebase and update the TextViews
        fetchCategoryCount()
        fetchTaskCount()
        fetchCompletedTaskCount()
        fetchTotalHours()

        Worker.updateHelloLabel { greeting: String ->
            helloText.text = greeting
        }

        dateText.text = Worker.getCurrentDate()

        val addTaskButton: Button = root.findViewById(R.id.BtnAddTask)

        addTaskButton.setOnClickListener {
            val intent = Intent(requireActivity(), AddTaskActivity::class.java)
            startActivity(intent)
        }
// Initialize the spinner
        spinner = root.findViewById(R.id.dashboard_spinner)

        // Define the items to be displayed in the spinner
        val items = arrayOf(
            "Select Tasks To View",
            "View Tasks For Today",
            "View Tasks For This Week",
            "View Tasks For This Month"
        )

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Apply the adapter to the spinner
        spinner.adapter = adapter

        // Set a listener to handle item selections
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            var firstSelection = true
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                if (!firstSelection) {
                    FirebaseHelper.getTasks { tasks ->
                        val filteredTasks = when (selectedItem) {
                            "View Tasks For Today" -> filterTasksForToday(tasks)
                            "View Tasks For This Week" -> filterTasksForThisWeek(tasks)
                            "View Tasks For This Month" -> filterTasksForThisMonth(tasks)
                            else -> tasks
                        }
                        displayTasks(filteredTasks)
                    }
                }
                firstSelection = false
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing if nothing is selected
            }
        }


        val parentLayout = root.findViewById<LinearLayout>(R.id.task_linear_layout)
        showAllTasksRadioButton = root.findViewById(R.id.show_all_tasks)
        showTasksInProgressRadioButton = root.findViewById(R.id.show_tasks_in_progress)
        showCompletedTasksRadioButton = root.findViewById(R.id.show_completed_tasks)

        val radioGroup = root.findViewById<RadioGroup>(R.id.taskFilterRadioGroup)

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val allTasksRadioButton = root.findViewById<RadioButton>(R.id.show_all_tasks)
            val tasksInProgressRadioButton = root.findViewById<RadioButton>(R.id.show_tasks_in_progress)
            val completedTasksRadioButton = root.findViewById<RadioButton>(R.id.show_completed_tasks)

            when (checkedId) {
                R.id.show_all_tasks -> {
                    allTasksRadioButton.setBackgroundResource(R.drawable.roundedstyle)
                    allTasksRadioButton.setTextColor(resources.getColor(R.color.white))
                    allTasksRadioButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.TxtPrimaryDark))

                    tasksInProgressRadioButton.background = null
                    tasksInProgressRadioButton.setTextColor(resources.getColor(R.color.black))

                    completedTasksRadioButton.background = null
                    completedTasksRadioButton.setTextColor(resources.getColor(R.color.black))

                    fetchAllTasks()
                }
                R.id.show_tasks_in_progress -> {
                    tasksInProgressRadioButton.setBackgroundResource(R.drawable.roundedstyle)
                    tasksInProgressRadioButton.setTextColor(resources.getColor(R.color.white))
                    tasksInProgressRadioButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.TxtPrimaryDark))

                    allTasksRadioButton.background = null
                    allTasksRadioButton.setTextColor(resources.getColor(R.color.black))

                    completedTasksRadioButton.background = null
                    completedTasksRadioButton.setTextColor(resources.getColor(R.color.black))

                    fetchTasksInProgress()
                }
                R.id.show_completed_tasks -> {
                    completedTasksRadioButton.setBackgroundResource(R.drawable.roundedstyle)
                    completedTasksRadioButton.setTextColor(resources.getColor(R.color.white))
                    completedTasksRadioButton.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.TxtPrimaryDark))

                    allTasksRadioButton.background = null
                    allTasksRadioButton.setTextColor(resources.getColor(R.color.black))

                    tasksInProgressRadioButton.background = null
                    tasksInProgressRadioButton.setTextColor(resources.getColor(R.color.black))

                    fetchCompletedTasks()
                }

            }
        }
        // Fetch all tasks by default
        fetchAllTasks()

        //----------------------------- Daily Goal Timer ----------------------------------------//
        // Initialize TxtMinTimer
        TxtMinTimer = root.findViewById(R.id.TxtMinTimer)
        // Initialize TxtMaxTimer
        TxtMaxTimer = root.findViewById(R.id.TxtMaxTimer)
        // Initialize your progress bar here
        goalProgressBar = root.findViewById(R.id.goalProgressBar)

        database = Firebase.database.reference

        // Initialize sharedPreferences
        sharedPreferences = requireActivity().getSharedPreferences("TimerPrefs", Context.MODE_PRIVATE)
        setupCountDownTimers()
        //---------------------------------------------------------------------------------------//

        return root
    }

    // Function to set up countdown timers for minimum and maximum hours
    private fun setupCountDownTimers() {
        var minHours: Double? = sharedPreferences.getFloat("minHours", 0f).toDouble()
        var maxHours: Double? = sharedPreferences.getFloat("maxHours", 0f).toDouble()

        // Fetch minimum hours from Firebase if not already retrieved from SharedPreferences
        if (minHours == 0.0) {
            FirebaseHelper.getMinHours { min ->
                min?.let {
                    minHours = it

                    // Once minimum hours are fetched, fetch maximum hours
                    FirebaseHelper.getMaxHours { max ->
                        max?.let {
                            maxHours = it

                            // Start countdown timers with fetched values
                            startMinCountDownTimer(minHours!!, maxHours!!)
                            startMaxCountDownTimer(minHours!!, maxHours!!)
                        }
                    }
                }
            }
        } else {
            // Start countdown timers with previously fetched values
            minHours?.let { startMinCountDownTimer(it, maxHours!!) }
            maxHours?.let { startMaxCountDownTimer(minHours!!, it) }
        }
    }

    // Function to start the countdown timer for minimum hours
    private fun startMinCountDownTimer(minHours: Double, maxHours: Double) {
        // Retrieve remaining time from SharedPreferences if available
        var remainingMillis = sharedPreferences.getLong("minMillis", (minHours * 60 * 60 * 1000).toLong())

        // Create a countdown timer with the specified remaining duration
        minCountDownTimer = object : CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // Calculate hours, minutes, and seconds from milliseconds
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (millisUntilFinished % (1000 * 60)) / 1000

                // Format the time into a string (e.g., "02:30:15")
                val timeLeftString = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                // Update the TextView with the time left for min hours
                TxtMinTimer.text = timeLeftString

                // Update the progress bar
                updateProgressBar(minHours, maxHours, millisUntilFinished)

                // Save remaining time to SharedPreferences
                sharedPreferences.edit().putLong("minMillis", millisUntilFinished).apply()
            }

            override fun onFinish() {
                // Notify the user when min countdown finishes
                TxtMinTimer.text = "Time's up!"

                // Show a toast message to indicate minimum time reached
                Toast.makeText(requireContext(), "Minimum time reached!", Toast.LENGTH_SHORT).show()

                // Clear remaining time from SharedPreferences
                sharedPreferences.edit().remove("minMillis").apply()
            }
        }
        minCountDownTimer.start() // Start the countdown timer
    }

    // Function to start the countdown timer for maximum hours
    private fun startMaxCountDownTimer(minHours: Double, maxHours: Double) {
        // Retrieve remaining time from SharedPreferences if available
        var remainingMillis = sharedPreferences.getLong("maxMillis", (maxHours * 60 * 60 * 1000).toLong())

        // Create a countdown timer with the specified remaining duration
        maxCountDownTimer = object : CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // Calculate hours, minutes, and seconds from milliseconds
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (millisUntilFinished % (1000 * 60)) / 1000

                // Format the time into a string (e.g., "02:30:15")
                val timeLeftString = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                // Update the TextView with the time left for max hours
                TxtMaxTimer.text = timeLeftString

                // Update the progress bar
                updateProgressBar(minHours, maxHours, millisUntilFinished)

                // Save remaining time to SharedPreferences
                sharedPreferences.edit().putLong("maxMillis", millisUntilFinished).apply()
            }

            override fun onFinish() {
                // Notify the user when max countdown finishes
                TxtMinTimer.text = "Time's up!"

                // Show a toast message to indicate maximum time reached
                Toast.makeText(requireContext(), "Maximum time reached!", Toast.LENGTH_SHORT).show()

                // Clear remaining time from SharedPreferences
                sharedPreferences.edit().remove("maxMillis").apply()
            }
        }
        maxCountDownTimer.start() // Start the countdown timer
    }

    private fun updateProgressBar(minHours: Double, maxHours: Double, millisUntilFinished: Long) {
        val totalMillis = (maxHours - minHours) * 60 * 60 * 1000
        val progress = ((totalMillis - millisUntilFinished) / totalMillis * 100).toInt()
        goalProgressBar.progress = progress
    }


    private fun filterTasksForToday(tasks: List<Task>): List<Task> {
        val currentDate = Worker.getCurrentDateInCorrectFormat()
        val currentDateSplit = currentDate.split("-")
        val currentYear = currentDateSplit[2].toInt()
        val currentMonth = currentDateSplit[1].toInt()
        val currentDay = currentDateSplit[0].toInt()
        return tasks.filter { task ->
            val deadlineDate = task.task_deadline.split("-")
            val taskYear = deadlineDate[2].toInt()
            val taskMonth = deadlineDate[1].toInt()
            val taskDay = deadlineDate[0].toInt()
            taskYear == currentYear && taskMonth == currentMonth && taskDay == currentDay
        }
    }

    private fun filterTasksForThisWeek(tasks: List<Task>): List<Task> {
        val currentDate = Worker.getCurrentDateInCorrectFormat()
        val endDate = Worker.getDateAfterDays(currentDate, 7)
        return tasks.filter { isDateInRange(it.task_deadline, currentDate, endDate) }
    }

    private fun filterTasksForThisMonth(tasks: List<Task>): List<Task> {
        val currentCalendar = Calendar.getInstance()
        val currentYear = currentCalendar.get(Calendar.YEAR)
        val currentMonth = currentCalendar.get(Calendar.MONTH) + 1
        return tasks.filter { task ->
            val deadlineDate = task.task_deadline.split("-")
            val taskYear = deadlineDate[2].toInt()
            val taskMonth = deadlineDate[1].toInt()
            taskYear == currentYear && taskMonth == currentMonth
        }
    }




    private fun isDateInRange(dateToCheck: String, startDate: String, endDate: String): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val date = sdf.parse(dateToCheck)
            val start = sdf.parse(startDate)
            val end = sdf.parse(endDate)
            return date in start..end
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return false
    }




    private fun fetchAllTasks() {
        FirebaseHelper.getTasks { tasks ->
            displayTasks(tasks)
        }
    }

    private fun fetchTotalHours() {
        FirebaseHelper.getTotalHours { totalHours ->
            totalHours?.let {
                val roundedHours = String.format("%.2f", it)
                totalHoursTextView.text = roundedHours
            }
        }
    }

    // Function to fetch the number of categories from Firebase
    private fun fetchCategoryCount() {
        FirebaseHelper.getCategories { categories ->
            numberOfCategoriesTextView.text = categories.size.toString()
        }
    }

    // Function to fetch the total number of tasks from Firebase
    private fun fetchTaskCount() {
        FirebaseHelper.getTasks { tasks ->
            numberOfTasksTextView.text = tasks.size.toString()
        }
    }


    // Function to fetch the number of completed tasks from Firebase
    private fun fetchCompletedTaskCount() {
        FirebaseHelper.getTasks { tasks ->
            val currentDate = Calendar.getInstance().timeInMillis
            val completedTasksCount = tasks.count { task ->
                val deadlineDate = SimpleDateFormat("yyyy-MM-dd").parse(task.task_deadline)
                val deadlineMillis = Calendar.getInstance().apply { time = deadlineDate }.timeInMillis
                deadlineMillis < currentDate
            }
            completedTasksTextView.text = completedTasksCount.toString()
        }
    }


    private fun fetchTasksInProgress() {
        FirebaseHelper.getTasks { tasks ->
            val currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val tasksInProgress = tasks.filter { task ->
                val deadlineDate = SimpleDateFormat("yyyy-MM-dd").parse(task.task_deadline)
                val taskMonth = Calendar.getInstance().apply { time = deadlineDate }.get(Calendar.MONTH) + 1
                val taskYear = Calendar.getInstance().apply { time = deadlineDate }.get(Calendar.YEAR)
                taskMonth == currentMonth && taskYear == currentYear
            }
            displayTasks(tasksInProgress)
        }
    }

    private fun fetchCompletedTasks() {
        FirebaseHelper.getTasks { tasks ->
            val currentDate = Calendar.getInstance().timeInMillis
            val completedTasks = tasks.filter { task ->
                val deadlineDate = SimpleDateFormat("yyyy-MM-dd").parse(task.task_deadline)
                val deadlineMillis = Calendar.getInstance().apply { time = deadlineDate }.timeInMillis
                deadlineMillis < currentDate
            }
            displayTasks(completedTasks)
        }
    }


    private fun displayTasks(tasks: List<Task>) {
        val parentLayout = binding.taskLinearLayout
        parentLayout.removeAllViews() // Clear existing views
        tasks.forEach { task ->
            createDynamicBlock(parentLayout, task.task_name, task.task_description, task.task_deadline)
        }
    }

    private fun createDynamicBlock(parentLayout: ViewGroup, title: String, description: String, date: String) {
        val blockLayout = LinearLayout(parentLayout.context)
        blockLayout.orientation = LinearLayout.VERTICAL
        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(convertDpToPx(25), convertDpToPx(12), convertDpToPx(25), 0)
        blockLayout.layoutParams = layoutParams
        blockLayout.setBackgroundResource(R.drawable.big_block)
        parentLayout.addView(blockLayout)

        // Create a horizontal layout to hold the title and button
        val titleLayout = LinearLayout(parentLayout.context)
        titleLayout.orientation = LinearLayout.HORIZONTAL
        blockLayout.addView(titleLayout)

        val titleTextView = TextView(parentLayout.context)
        titleTextView.id = View.generateViewId()
        val titleLayoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        titleLayoutParams.weight = 1f
        titleLayoutParams.setMargins(convertDpToPx(20), convertDpToPx(12), 0, 0)
        titleTextView.layoutParams = titleLayoutParams
        titleTextView.text = title
        titleTextView.setTextColor(Color.BLACK)
        titleTextView.setTextSize(
            TypedValue.COMPLEX_UNIT_PX,
            parentLayout.context.resources.getDimensionPixelSize(R.dimen.text_size).toFloat()
        )
        titleTextView.typeface = ResourcesCompat.getFont(parentLayout.context, R.font.poppins)
        titleLayout.addView(titleTextView)

        // Create a timer button
        val timerButton = Button(parentLayout.context)

        // Set the background drawable to play_solid.xml
        val drawable = ContextCompat.getDrawable(parentLayout.context, R.drawable.play_solid)
        timerButton.background = drawable

        val buttonLayoutParams = LinearLayout.LayoutParams(
            convertDpToPx(25),
            convertDpToPx(25)
        )
        buttonLayoutParams.setMargins(convertDpToPx(10), convertDpToPx(15), convertDpToPx(10), 0)
        timerButton.layoutParams = buttonLayoutParams

        timerButton.setOnClickListener {
            val intent = Intent(parentLayout.context, TimerActivity::class.java)
            intent.putExtra("title", title)
            parentLayout.context.startActivity(intent)
        }

        titleLayout.addView(timerButton)


        val descriptionTextView = TextView(parentLayout.context)
        descriptionTextView.id = View.generateViewId()
        val descriptionLayoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        descriptionLayoutParams.setMargins(convertDpToPx(20), convertDpToPx(12), 0, 0)
        descriptionTextView.layoutParams = descriptionLayoutParams
        descriptionTextView.text = description
        descriptionTextView.setTextSize(
            TypedValue.COMPLEX_UNIT_PX,
            parentLayout.context.resources.getDimensionPixelSize(R.dimen.text_size_2).toFloat()
        )
        descriptionTextView.setTextColor(Color.parseColor("#000000"))
        blockLayout.addView(descriptionTextView)

        val dateTextView = TextView(parentLayout.context)
        dateTextView.id = View.generateViewId()
        val dateLayoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dateLayoutParams.setMargins(convertDpToPx(20), convertDpToPx(12), 0, 0)
        dateTextView.layoutParams = dateLayoutParams
        dateTextView.text = date
        dateTextView.setTextColor(Color.parseColor("#8B4513"))
        dateTextView.setBackgroundColor(Color.parseColor("#D6E9D5"))
        blockLayout.addView(dateTextView)
    }



    private fun convertDpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            Resources.getSystem().displayMetrics
        ).toInt()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // Stop countdown timers to avoid memory leaks
        if (::minCountDownTimer.isInitialized) {
            minCountDownTimer.cancel()
        }
        if (::maxCountDownTimer.isInitialized) {
            maxCountDownTimer.cancel()
        }
    }

}
