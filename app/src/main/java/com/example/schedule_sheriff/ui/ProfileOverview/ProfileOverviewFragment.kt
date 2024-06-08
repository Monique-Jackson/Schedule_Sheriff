package com.example.schedule_sheriff.ui.ProfileOverview

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
import com.example.schedule_sheriff.ui.TrophyPath.TrophyPathFragment
import java.util.Calendar

/**
 * A simple [Fragment] subclass.
 * Use the [ProfileOverviewFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ProfileOverviewFragment : Fragment() {
    private lateinit var profileAvatarSpinner: Spinner
    private lateinit var availableThemesSpinner: Spinner
    private lateinit var profileAvatarImageView: ImageView
    private lateinit var saveButton: Button
    private lateinit var usernameTextView : TextView
    private  lateinit var seekBar:SeekBar
    private lateinit var BtnTrophyPath : Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_profile_overview, container, false)

        profileAvatarSpinner = rootView.findViewById(R.id.profileAvatarSpinner)
        availableThemesSpinner = rootView.findViewById(R.id.availableThemesSpinner)
        profileAvatarImageView = rootView.findViewById(R.id.profileAvatarImageView)
        saveButton = rootView.findViewById(R.id.saveButton)
        BtnTrophyPath = rootView.findViewById(R.id.BtnTrophyPath)
        seekBar = rootView.findViewById(R.id.seekBar)
        // Initialize views
        val minGoalEditText = rootView.findViewById<EditText>(R.id.minGoalEditTextNumber)
        val maxGoalEditText = rootView.findViewById<EditText>(R.id.maxGoalEditTextNumber)

        usernameTextView = rootView.findViewById(R.id.usernameTextView)
        usernameTextView.text = FirebaseHelper.getCurrentUser()

        // Populate the spinner with avatar names
        val avatarNames = resources.getStringArray(R.array.avatar_names)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, avatarNames)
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

            // Get the child fragment manager
            val fragmentManager = childFragmentManager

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
                        "min_goal" to minGoal.toDouble(),
                        "max_goal" to maxGoal.toDouble(),
                        "selected_Avatar" to selectedAvatar
                    )
                    profileDataRef.updateChildren(profileData)
                        .addOnSuccessListener {

                            // Fetch both minimum and maximum hours
                            FirebaseHelper.getMinHoursDouble { minHours ->
                                FirebaseHelper.getMaxHoursDouble { maxHours ->
                                    // Check if both minHours and maxHours are null
                                    if (minHours == null && maxHours == null) {
                                        // If both are null, save new minimum and maximum hours
                                        FirebaseHelper.saveHourData(0.0, minGoal.toDouble(), maxGoal.toDouble()) { success ->
                                            if (success) {
                                                // Handle success, e.g., show a toast message
                                                Toast.makeText(
                                                    requireContext(),
                                                    "Hour data saved successfully",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                // Handle failure, e.g., show a toast message
                                                Toast.makeText(
                                                    requireContext(),
                                                    "Failed to save hour data",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    } else {
                                        FirebaseHelper.updateMinHours(minGoal.toDouble())
                                        FirebaseHelper.updateMaxHours(maxGoal.toDouble())
                                    }
                                }
                            }


                            Toast.makeText(
                                requireContext(),
                                "Profile data updated successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .addOnFailureListener {
                            // Handle failure to update profile data
                            Toast.makeText(
                                requireContext(),
                                "Failed to update profile data.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
            } else {
                // Display error message if any field is empty
                Toast.makeText(
                    requireContext(),
                    "Please fill in all fields.",
                    Toast.LENGTH_SHORT
                ).show()

            }
        }

        return rootView
    }
    /// Displays Seekbar Values
    private fun UpdateSeekBar(){
        FirebaseHelper.getTotalTrophies { trophies:Int ->
            if(trophies<=500)
            {
                seekBar.progress = 0
            }
            else if(trophies in 501..1000)
            {
                seekBar.progress = 1
            }
            else if (trophies in 1001..1500)
            {
                seekBar.progress = 2
            }else if (trophies in 1501..2000){
                seekBar.progress = 3
            }
            else if(trophies > 2001){
                seekBar.progress = 4
            }
        }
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