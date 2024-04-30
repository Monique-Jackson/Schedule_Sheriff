package com.example.schedule_sheriff.ui.Category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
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

        dateText.text =  Worker.getCurrentDate()

        // Set click listener for the main add category button
        BtnAddCategoryMain.setOnClickListener {
            toggleAddCategoryView()
        }

        // Set click listener for the add category button
        BtnAddCategory.setOnClickListener {
            addCategory()
        }

        return view
    }

    private fun toggleAddCategoryView() {
        val addCategoryLayout = view?.findViewById<GridLayout>(R.id.AddCategoryGrid)

        // Toggle the visibility of the grid layout
        addCategoryLayout?.visibility = if (addCategoryLayout?.visibility == View.VISIBLE) View.GONE else View.VISIBLE

        // Toggle the visibility of the main add category button
        BtnAddCategoryMain.visibility = if (BtnAddCategoryMain.visibility == View.VISIBLE) View.GONE else View.VISIBLE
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
            val categoryRef = FirebaseHelper.databaseReference.child(userId).child("categories").child(categoryName)
            val categoryData = HashMap<String, Any>()
            categoryData["name"] = categoryName
            categoryData["color"] = categoryColor

            categoryRef.setValue(categoryData)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Category added successfully", Toast.LENGTH_SHORT).show()
                    // Clear input fields after successful addition
                    categoryNameEditText.setText("")
                    categoryColorRadioGroup.clearCheck()
                    // Hide the add category view
                    toggleAddCategoryView()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to add category: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

    }

}
