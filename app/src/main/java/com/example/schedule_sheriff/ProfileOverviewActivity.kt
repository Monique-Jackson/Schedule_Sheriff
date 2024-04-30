package com.example.schedule_sheriff

import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext

class ProfileOverviewActivity : AppCompatActivity() {

    //private lateinit var usernameTextView: TextView
    private lateinit var profileNameEditText: EditText
    private lateinit var profileAvatarSpinner: Spinner
    private lateinit var availableThemesSpinner: Spinner

    //private lateinit var numTrophiesTextView: TextView
    private lateinit var saveButton: Button

    //List of Avatars
    /* val avatarList = listOf(
        R.drawable.avatar1,
        R.drawable.avatar2,
        R.drawable.avatar3,
        // Add more avatars as needed
    )*/


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_overview)
        // calling the action bar
        var actionBar = supportActionBar

        // showing the back button in action bar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize views
        val minGoalEditText = findViewById<EditText>(R.id.minGoalEditTextNumber)
        val maxGoalEditText = findViewById<EditText>(R.id.maxGoalEditTextNumber)
        profileNameEditText = findViewById(R.id.profileNameEditText)
        profileAvatarSpinner = findViewById(R.id.profileAvatarSpinner)
        availableThemesSpinner = findViewById(R.id.availableThemesSpinner)

        //For changing the profile pic
        /* val spinner: Spinner = findViewById(R.id.profileAvatarSpinner)
        // ArrayAdapter using the avatar list and a default spinner layout
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.avatar_array,
            android.R.layout.simple_spinner_item
        )
        // Specifies the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // Apply the adapter to the spinner
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                // Update profile image in Firebase Storage based on the selected avatar
                val selectedAvatarResourceId = avatarList[position]
                // Call a function to update the profile image in Firebase Storage using the selected avatar resource ID
                updateProfileImage(selectedAvatarResourceId)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing if nothing is selected
            }
        } */

        // Check if fields are not empty when save button is clicked or when required
        saveButton.setOnClickListener {
            val minGoal = minGoalEditText.text.toString()
            val maxGoal = maxGoalEditText.text.toString()
            val profileName = profileNameEditText.text.toString()
            val selectedAvatar = profileAvatarSpinner.selectedItem.toString()
            val selectedTheme = availableThemesSpinner.selectedItem.toString()

            if (minGoal.isNotEmpty() && maxGoal.isNotEmpty() && profileName.isNotEmpty()) {
                // Insert data into Firebase database
                val userId = FirebaseHelper.getCurrentUser()

                if (userId != null) {
                    val userRef =
                        FirebaseHelper.databaseReference.child(userId).child("profileData")
                            .child(profileName)
                    val profileData = HashMap<String, Any>()
                    profileData["min_goal"] = minGoal
                    profileData["max_goal"] = maxGoal
                    profileData["profile_name"] = profileName
                    profileData["selected_Avatar"] = selectedAvatar
                    profileData["selected_Theme"] = selectedTheme
                    userRef.setValue(profileData)
                        .addOnSuccessListener {
                            Toast.makeText(
                                this@ProfileOverviewActivity,
                                "Profile data added successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
                else {
                    // Display error message if any field is empty
                    Toast.makeText(
                        this@ProfileOverviewActivity,
                        "Please fill in all fields.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}