package com.example.schedule_sheriff.ui.Category

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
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
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CategoryFragment : Fragment() {

    private lateinit var addCategoryMainButton: Button
    private lateinit var addCategoryButton: Button
    private lateinit var categoryNameEditText: EditText
    private lateinit var categoryColorRadioGroup: RadioGroup
    private lateinit var helloText: TextView
    private lateinit var dateText: TextView
    private lateinit var categoryLinearLayout: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_category, container, false)

        addCategoryMainButton = view.findViewById(R.id.btn_add_category_main)
        addCategoryButton = view.findViewById(R.id.btn_add_category)
        categoryNameEditText = view.findViewById(R.id.editTextText)
        categoryColorRadioGroup = view.findViewById(R.id.radioGroupColor)
        helloText = view.findViewById(R.id.good_mornin)
        dateText = view.findViewById(R.id.sept_2024)
        categoryLinearLayout = view.findViewById(R.id.category_linear_layout)

        Worker.updateHelloLabel { greeting ->
            helloText.text = greeting
        }

        dateText.text = Worker.getCurrentDate()

        addCategoryMainButton.setOnClickListener {
            toggleAddCategoryView()
        }

        addCategoryButton.setOnClickListener {
            addCategory()
        }

        fetchCategoriesFromFirebase()

        return view
    }

    private fun toggleAddCategoryView() {
        val addCategoryLayout = view?.findViewById<GridLayout>(R.id.AddCategoryGrid)
        addCategoryLayout?.visibility = if (addCategoryLayout?.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        addCategoryMainButton.visibility = if (addCategoryMainButton.visibility == View.VISIBLE) View.GONE else View.VISIBLE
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

        if (categoryName.isEmpty()) {
            Toast.makeText(context, "Please enter a category name", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseHelper.getCurrentUser()

        if (userId != null) {
            val categoryRef = FirebaseHelper.databaseReference.child(userId).child("categories").child(categoryName)
            val categoryData = hashMapOf(
                "name" to categoryName,
                "color" to categoryColor
            )

            categoryRef.setValue(categoryData)
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Category added successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    clearInputFields()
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

    private fun clearInputFields() {
        categoryNameEditText.setText("")
        categoryColorRadioGroup.clearCheck()
    }

    private fun fetchCategoriesFromFirebase() {
        FirebaseHelper.getCategoriesWithData { categories ->
            categories.forEach { categoryData ->
                buildCategoryLayout(categoryData)
            }
        }
    }
    private fun convertDpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            Resources.getSystem().displayMetrics
        ).toInt()
    }
    @SuppressLint("ResourceAsColor")
    private fun buildCategoryLayout(categoryData: CategoryData) {
        val categoryContainer = LinearLayout(requireContext())
        categoryContainer.orientation = LinearLayout.VERTICAL
        categoryContainer.setBackgroundResource(R.drawable.roundedstyle)
        categoryContainer.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor(categoryData.categoryColor))


        val params = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.layout_width),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(convertDpToPx(25), convertDpToPx(12), convertDpToPx(25), 0)

        categoryContainer.layoutParams = params
        categoryContainer.setPadding(
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding),
            resources.getDimensionPixelSize(R.dimen.layout_padding)
        )


        val categoryTextView = TextView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            text = categoryData.categoryName
            setTextColor(ContextCompat.getColor(requireContext(), R.color.TxtPrimaryDark))
            textSize = resources.getDimensionPixelSize(R.dimen.text_size).toFloat()
        }
        categoryContainer.addView(categoryTextView)

        val spinner = Spinner(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            val items = arrayOf(
                "Select Tasks To View",
                "View Tasks For Today",
                "View Tasks For This Week",
                "View Tasks For This Month"
            )
            adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, items).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                var firstSelection = true
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selectedItem = parent?.getItemAtPosition(position).toString()
                    if (!firstSelection) {
                        FirebaseHelper.getTasksForCategory(categoryData.categoryName) { tasks ->
                            val filteredTasks = when (selectedItem) {
                                "View Tasks For Today" -> filterTasksForToday(tasks)
                                "View Tasks For This Week" -> filterTasksForThisWeek(tasks)
                                "View Tasks For This Month" -> filterTasksForThisMonth(tasks)
                                else -> tasks
                            }
                            displayTasks(filteredTasks, categoryContainer)
                        }
                    }
                    firstSelection = false
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
        categoryContainer.addView(spinner)

        val tasksView = TextView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            text = "Upcoming Tasks:"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            textSize = resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
        }
        categoryContainer.addView(tasksView)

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

        /* Creating Button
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

        categoryContainer.addView(buttonLayout)*/

        categoryLinearLayout.addView(categoryContainer)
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


    private fun displayTasks(tasks: List<Task>, categoryContainer: LinearLayout) {
        categoryContainer.removeViews(3, categoryContainer.childCount - 3)
        val tasksLabel = categoryContainer.getChildAt(2) as TextView
        if (tasks.isEmpty()) {
            tasksLabel.text = "No tasks available."
        } else {
            tasksLabel.text = "Upcoming Tasks:"
            for (task in tasks) {
                val textView = TextView(requireContext()).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    text = "${task.task_deadline} - ${task.task_name}"
                    textSize = resources.getDimensionPixelSize(R.dimen.button_text_size).toFloat()
                    setTextColor(ContextCompat.getColor(requireContext(), R.color.SandyWhite))
                }
                categoryContainer.addView(textView)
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
    }
}
