package com.example.schedule_sheriff

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.schedule_sheriff.FirebaseHelper.databaseReference
import com.example.schedule_sheriff.FirebaseHelper.getCurrentUser
import com.example.schedule_sheriff.ui.TrophyPath.TrophyPathFragment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import java.util.Calendar


class ProfileOverviewActivity : AppCompatActivity() {

    private lateinit var profileAvatarSpinner: Spinner
    private lateinit var availableThemesSpinner: Spinner
    private lateinit var profileAvatarImageView: ImageView
    private lateinit var saveButton: Button
    private lateinit var usernameTextView : TextView
    private  lateinit var BtnTrophyPath : Button

    //POE Variables
    private lateinit var goalProgressBar: ProgressBar
    // Timer variables
    private var minHours: Double = 0.0
    private var maxHours: Double = 0.0
    private var elapsedTime: Double = 0.0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_overview)
        // calling the action bar
        var actionBar = supportActionBar

        // showing the back button in action bar
        actionBar?.setDisplayHomeAsUpEnabled(true)

        actionBar?.setTitle("Profile Overview")


        profileAvatarSpinner = findViewById(R.id.profileAvatarSpinner)
        availableThemesSpinner = findViewById(R.id.availableThemesSpinner)
        profileAvatarSpinner = findViewById(R.id.profileAvatarSpinner)
        profileAvatarImageView = findViewById(R.id.profileAvatarImageView)
        saveButton = findViewById(R.id.saveButton)
        BtnTrophyPath = findViewById(R.id.BtnTrophyPath)
        // Initialize views
        val minGoalEditText = findViewById<EditText>(R.id.minGoalEditTextNumber)
        val maxGoalEditText = findViewById<EditText>(R.id.maxGoalEditTextNumber)
        // Initialize views
        goalProgressBar = findViewById(R.id.goalProgressBar)

        // Start fetching min and max hours and setting up progress bar
        setupProgressBar()


        usernameTextView = findViewById(R.id.usernameTextView)


        usernameTextView.text = FirebaseHelper.getCurrentUser()

        // Populate the spinner with avatar names
        val avatarNames = resources.getStringArray(R.array.avatar_names)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, avatarNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        profileAvatarSpinner.adapter = adapter

        // Set an OnItemSelectedListener for the spinner
        profileAvatarSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Update the profile avatar when an option is selected
                val selectedAvatarName = avatarNames[position]
                updateProfileAvatar(selectedAvatarName)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Handle case where nothing is selected
            }
        }

        BtnTrophyPath.setOnClickListener {
            // Create an instance of the TrophyPathFragment
            val fragment = TrophyPathFragment()

            // Get the support fragment manager
            val fragmentManager = supportFragmentManager

            // Begin the fragment transaction
            val transaction = fragmentManager.beginTransaction()

            // Replace the current fragment with the TrophyPathFragment
            transaction.replace(R.id.profile_overview, fragment)

            // Add the transaction to the back stack (optional)
            transaction.addToBackStack(null)

            // Commit the transaction
            transaction.commit()
        }


        // Check if fields are not empty when save button is clicked or when required
        saveButton.setOnClickListener {
            val minGoal = minGoalEditText.text.toString()
            val maxGoal = maxGoalEditText.text.toString()
            val selectedAvatar = profileAvatarSpinner.selectedItem.toString()

            if (minGoal.isNotEmpty() && maxGoal.isNotEmpty() ) {
                // Insert data into Firebase database
                val userId = FirebaseHelper.getCurrentUser()

                if (userId != null) {
                    // Save profile data
                    val profileDataRef = FirebaseHelper.databaseReference.child(userId).child("profileData")
                    val profileData = mapOf(
                        "min_goal" to minGoal.toInt(),
                        "max_goal" to maxGoal.toInt(),
                        "selected_Avatar" to selectedAvatar
                    )
                    profileDataRef.setValue(profileData)
                        .addOnSuccessListener {
                            // Save minimum and maximum hours
                            FirebaseHelper.saveHourData(0.0, minGoal.toDouble(), maxGoal.toDouble()) { success ->
                                if (success) {
                                    Toast.makeText(
                                        this@ProfileOverviewActivity,
                                        "Profile data added successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        this@ProfileOverviewActivity,
                                        "Failed to save minimum and maximum hours.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                        .addOnFailureListener {
                            // Handle failure to save profile data
                            Toast.makeText(
                                this@ProfileOverviewActivity,
                                "Failed to save profile data.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                }
            } else {
                // Display error message if any field is empty
                Toast.makeText(
                    this@ProfileOverviewActivity,
                    "Please fill in all fields.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    private fun setupProgressBar() {
        // Fetch min and max hours from Firebase
        FirebaseHelper.getMinHours { min ->
            min?.let {
                minHours = it

                FirebaseHelper.getMaxHours { max ->
                    max?.let {
                        maxHours = it

                        // Calculate elapsed time
                        elapsedTime = calculateElapsedTime()

                        // Update progress bar
                        updateProgressBar()
                    }
                }
            }
        }
    }
    private fun calculateElapsedTime(): Double {
        // Calculate elapsed time within the range
        // For simplicity, assume the current time is between min and max hours
        // You may need to adjust this based on your actual requirements
        val currentTime = Calendar.getInstance().timeInMillis
        val startTime = minHours // Use minHours as the start time

        // Calculate the difference between current time and start time
        val elapsedTimeMillis = currentTime - startTime

        // Convert milliseconds to hours
        return (elapsedTimeMillis / (60 * 60 * 1000)).toDouble()
    }

    private fun updateProgressBar() {
        // Calculate progress percentage
        val progress = ((elapsedTime - minHours) / (maxHours - minHours) * 100).toInt()

        // Update progress bar
        goalProgressBar.progress = progress
    }



    private fun updateProfileAvatar(selectedAvatarName: String) {
        // Assuming you have a method to get the avatar resource ID
        val avatarResourceId = getAvatarResourceId(selectedAvatarName)

        // Load the PNG into the ImageView
        profileAvatarImageView.setImageResource(avatarResourceId)
    }

    private fun getAvatarResourceId(avatarName: String): Int {
        // Assuming you have a mapping between avatar names and their resource IDs, replace this with your implementation
        when (avatarName) {
            "Mushroom Mike" -> return R.drawable.mushroom_mike
            "Mushroom Gal" -> return R.drawable.mushroom_gal
            "Hungry Henry" -> return R.drawable.hungry_henry
            "Love Holster" -> return R.drawable.love_holster
            "Sally the Seal" -> return R.drawable.sally_the_seal
            else -> return R.drawable.mushroom_mike // Default avatar resource ID
        }
    }

}