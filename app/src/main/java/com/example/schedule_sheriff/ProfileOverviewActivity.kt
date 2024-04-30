package com.example.schedule_sheriff

import android.os.Bundle
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class ProfileOverviewActivity : AppCompatActivity() {
    private lateinit var minGoalEditTextTime: EditText
    //private lateinit var usernameTextView: TextView
    private lateinit var maxGoalEditTextTime: EditText
    private lateinit var profileNameEditText: EditText
    private lateinit var profileAvatarSpinner: Spinner
    private lateinit var availableThemesSpinner: Spinner
    //private lateinit var numTrophiesTextView: TextView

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
        var actionBar = getSupportActionBar()

        // showing the back button in action bar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
        }


        // Initialize views
        minGoalEditTextTime = findViewById(R.id.minGoalEditTextTime) // this is for min daily goal
        maxGoalEditTextTime = findViewById(R.id.maxGoalEditTextTime)//  this is for max daily goal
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
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Update profile image in Firebase Storage based on the selected avatar
                val selectedAvatarResourceId = avatarList[position]
                // Call a function to update the profile image in Firebase Storage using the selected avatar resource ID
                updateProfileImage(selectedAvatarResourceId)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing if nothing is selected
            }
        }*/


    }
}