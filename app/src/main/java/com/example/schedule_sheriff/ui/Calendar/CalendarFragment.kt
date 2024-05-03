package com.example.schedule_sheriff.ui.Calendar

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.Task
import com.example.schedule_sheriff.databinding.FragmentCalendarBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarFragment : Fragment() {

    private lateinit var binding: FragmentCalendarBinding
    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up ViewModel
        viewModel.init(FirebaseHelper)

        // Observe tasks
        viewModel.tasks.observe(viewLifecycleOwner, Observer { tasks ->
            // Set up CalendarView listener
            binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
                displayTasksForSelectedDate(tasks, year, month, dayOfMonth)
            }
        })

        // Fetch categories and tasks from Firebase
        viewModel.fetchCategoriesAndTasks()
    }



    private fun displayTasksForSelectedDate(tasks: List<Task>, year: Int, month: Int, dayOfMonth: Int) {
        // Log the selected date components
        Log.d("CalendarFragment", "Selected date: Year: $year, Month: $month, Day: $dayOfMonth")

        // Clear existing tasks
        binding.tasksContainer.removeAllViews()

        // Set the selected date
        val selectedDate = Calendar.getInstance().apply {
            set(year, month, dayOfMonth)
        }.time

        // Format selected date to "dd-MM-yyyy"
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val selectedDateString = dateFormat.format(selectedDate)

        // Filter tasks based on deadline
        val filteredTasks = tasks.filter { task ->
            // Parse task deadline to Date object
            val deadlineDateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val taskDeadline = deadlineDateFormat.parse(task.task_deadline)

            // Compare task deadline date with selected date
            taskDeadline != null && deadlineDateFormat.format(taskDeadline) == selectedDateString
        }


        // Create TextViews for filtered tasks and add them to tasksContainer
        filteredTasks.forEach { task ->
            val taskTextView = createTaskTextView(task)
            binding.tasksContainer.addView(taskTextView)
        }
    }


    // Create TextView for a task
    private fun createTaskTextView(task: Task): TextView {
        val textView = TextView(requireContext())
        textView.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        textView.text = "${task.task_start_time} - ${task.task_end_time}: ${task.task_name}"
        textView.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f)
        textView.setTextColor(resources.getColor(android.R.color.white))

        textView.setPadding(10, 10, 10, 10)
        return textView
    }
}
