package com.example.schedule_sheriff.ui.Category

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.schedule_sheriff.CategoryData
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
import com.example.schedule_sheriff.Task
import com.example.schedule_sheriff.Worker

class CategoryFragment : Fragment() {

    private lateinit var BtnAddCategoryMain: Button
    private lateinit var BtnAddCategory: Button
    private lateinit var categoryNameEditText: EditText
    private lateinit var categoryColorRadioGroup: RadioGroup
    private lateinit var helloText: TextView
    private lateinit var dateText: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_category, container, false)

        // Initialize views
        BtnAddCategoryMain = view.findViewById(R.id.btn_add_category_main)
        BtnAddCategory = view.findViewById(R.id.btn_add_category)
        categoryNameEditText = view.findViewById(R.id.editTextText)
        categoryColorRadioGroup = view.findViewById(R.id.radioGroupColor)

        helloText = view.findViewById(R.id.good_mornin)
        dateText = view.findViewById(R.id.sept_2024)

        Worker.updateHelloLabel { greeting: String ->
            helloText.text = greeting
        }

        dateText.text = Worker.getCurrentDate()

        // Set click listener for the main add category button
        BtnAddCategoryMain.setOnClickListener {
            toggleAddCategoryView()
        }

        // Set click listener for the add category button
        BtnAddCategory.setOnClickListener {
            addCategory()
        }

        //BtnAddCategory.setOnClickListener {
        //    addCategory()
        //    FirebaseHelper.getCategoriesWithData { categories ->
        //        val categoryLinearLayout = view.findViewById<LinearLayout>(R.id.category_linear_layout)
        //        if (categories.isNotEmpty()) {
        //            val lastCategoryData = categories.last()
        //            buildCategoryLayout(categoryLinearLayout, lastCategoryData)
        //        }
        //    }
        //}


        // Fetch categories from Firebase along with their data
        FirebaseHelper.getCategoriesWithData { categories ->
            val categoryLinearLayout = view.findViewById<LinearLayout>(R.id.category_linear_layout)
            for (categoryData in categories) {
                buildCategoryLayout(categoryLinearLayout, categoryData)
            }
        }

        return view
    }


    private fun toggleAddCategoryView() {
        val addCategoryLayout = view?.findViewById<GridLayout>(R.id.AddCategoryGrid)

        // Toggle the visibility of the grid layout
        addCategoryLayout?.visibility =
            if (addCategoryLayout?.visibility == View.VISIBLE) View.GONE else View.VISIBLE

        // Toggle the visibility of the main add category button
        BtnAddCategoryMain.visibility =
            if (BtnAddCategoryMain.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }


    private fun addCategory() {
        val categoryName = categoryNameEditText.text.toString().trim()
        val selectedColorId = categoryColorRadioGroup.checkedRadioButtonId
        val categoryColor = when (selectedColorId) {
            R.id.radioButtonBlue -> "#16697A" // SecondaryBlue
            R.id.radioButtonOrange -> "#FFA62B" // OrangeSecondary
            R.id.radioButtonGreen -> "#68AC65" // PrimaryGreen
            R.id.radioButtonRed -> "#E64646" // PrimaryRed
            else -> "#16697A" // Default to SecondaryBlue
        }

        // Validate category name
        if (categoryName.isEmpty()) {
            Toast.makeText(context, "Please enter a category name", Toast.LENGTH_SHORT).show()
            return
        }

        // Save category to Firebase
        val userId = FirebaseHelper.getCurrentUser()

        if (userId != null) {
            val categoryRef = FirebaseHelper.databaseReference.child(userId).child("categories")
                .child(categoryName)
            val categoryData = HashMap<String, Any>()
            categoryData["name"] = categoryName
            categoryData["color"] = categoryColor

            categoryRef.setValue(categoryData)
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Category added successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Clear input fields after successful addition
                    categoryNameEditText.setText("")
                    categoryColorRadioGroup.clearCheck()
                    // Hide the add category view
                    toggleAddCategoryView()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(
                        requireContext(),
                        "Failed to add category: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }

    }

    @SuppressLint("ResourceAsColor")
    private fun buildCategoryLayout(categoryLinearLayout: ViewGroup, categoryData: CategoryData) {

        val categoryContainer1 = LinearLayout(requireContext())
        categoryContainer1.orientation = LinearLayout.VERTICAL
        categoryContainer1.setBackgroundResource(R.drawable.roundedstyle)
        categoryContainer1.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor(categoryData.categoryColor))


        val params = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.layout_width),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(
            resources.getDimensionPixelSize(R.dimen.layout_margin),
            resources.getDimensionPixelSize(R.dimen.layout_margin_top),
            0,
            0
        )

        categoryContainer1.layoutParams = params
        categoryContainer1.setPadding(
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding)
        )

        // Creating TextView
        val categoryTextView1 = TextView(requireContext())
        categoryTextView1.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        categoryTextView1.text = categoryData.categoryName
        categoryTextView1.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.TxtPrimaryDark
            )
        )
        categoryTextView1.textSize =
            resources.getDimensionPixelSize(R.dimen.text_size).toFloat()
        categoryContainer1.addView(categoryTextView1)

        // Creating Spinner
        val spinner1 = Spinner(requireContext())
        spinner1.id = View.generateViewId()
        val spinnerParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        spinnerParams.topMargin = resources.getDimensionPixelSize(R.dimen.spinner_margin_top)
        spinner1.layoutParams = spinnerParams

// Set spinner properties as required
        val items = arrayOf(
            "View Tasks For Today",
            "View Tasks For This Week",
            "View Tasks For This Month"
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner1.adapter = adapter

        // Set default selection to "View Tasks For Today"
        spinner1.setSelection(0, false)

        // Handle item selection
        spinner1.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                FirebaseHelper.getTasksForCategory(categoryData.categoryName) { tasks ->
                    val filteredTasks = when (selectedItem) {
                        "View Tasks For Today" -> filterTasksForToday(tasks)
                        "View Tasks For This Week" -> filterTasksForThisWeek(tasks)
                        "View Tasks For This Month" -> filterTasksForThisMonth(tasks)
                        else -> tasks
                    }
                    displayTasks(filteredTasks, categoryContainer1)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        categoryContainer1.addView(spinner1)


        // Creating TextView
        val tasksView = TextView(requireContext())
        tasksView.id = View.generateViewId()
        tasksView.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tasksView.text = "Upcoming Tasks:"
        tasksView.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        tasksView.textSize = resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
        categoryContainer1.addView(tasksView)

        // Fetch tasks for the current category
        FirebaseHelper.getTasksForCategory(categoryData.categoryName) { tasks ->
            for (task in tasks) {
                val textView = TextView(requireContext())
                textView.text = "${task.task_deadline} - ${task.task_name}"
                textView.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                textView.textSize =
                    resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
                textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.SandyWhite))
                categoryContainer1.addView(textView)
            }
        }

        // Creating horizontal LinearLayout for Button
        val buttonLayout = LinearLayout(requireContext())
        buttonLayout.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        buttonLayout.orientation = LinearLayout.HORIZONTAL

        // Creating empty TextView for spacing
        val emptyTextView = TextView(requireContext())
        emptyTextView.layoutParams = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.empty_textview_width),
            LinearLayout.LayoutParams.MATCH_PARENT
        )
        buttonLayout.addView(emptyTextView)

        // Creating Button
        val button = Button(requireContext())
        button.layoutParams = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.button_width),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        button.text = "+ Add Task"
        button.setTextColor(ContextCompat.getColor(requireContext(), R.color.TxtPrimaryDark))
        button.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white))
        button.textSize = resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
        buttonLayout.addView(button)

        categoryContainer1.addView(buttonLayout)

        categoryLinearLayout.addView(categoryContainer1)

    }
    private fun filterTasksForToday(tasks: List<Task>): List<Task> {
        val currentDate = Worker.getCurrentDate()
        return tasks.filter { it.task_deadline == currentDate }
    }

    private fun filterTasksForThisWeek(tasks: List<Task>): List<Task> {
        // Get the current date
        val currentDate = Worker.getCurrentDate()

        // Calculate the date after 7 days
        val endDate = Worker.getDateAfterDays(currentDate, 7)

        // Filter tasks for this week
        return tasks.filter { it.task_deadline in currentDate..endDate }
    }

    private fun filterTasksForThisMonth(tasks: List<Task>): List<Task> {
        // Get the current date
        val currentDate = Worker.getCurrentDate()

        // Calculate the date after 30 days (approximately a month)
        val endDate = Worker.getDateAfterDays(currentDate, 30)

        // Filter tasks for this month
        return tasks.filter { it.task_deadline in currentDate..endDate }
    }

    private fun displayTasks(tasks: List<Task>, categoryContainer: LinearLayout) {
        // Clear previous tasks
        categoryContainer.removeAllViews()

        // Display filtered tasks
        for (task in tasks) {
            val textView = TextView(requireContext())
            textView.text = "${task.task_deadline} - ${task.task_name}"
            textView.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            textView.textSize =
                resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.SandyWhite))
            categoryContainer.addView(textView)
        }
    }
}
