package com.example.schedule_sheriff.ui.Settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.schedule_sheriff.LoginActivity
import com.example.schedule_sheriff.ProfileOverviewActivity
import com.example.schedule_sheriff.R
import com.example.schedule_sheriff.databinding.FragmentSettingsBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SettingsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SettingsFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var binding: FragmentSettingsBinding
    private fun signOutUser() {
         // Launch the LoginActivity
        val intent = Intent(requireActivity(), LoginActivity::class.java)
        // Clear any existing activities on top (optional)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        // Optional: Add flags to clear any existing activities
        startActivity(intent)
    }

    /*override fun onCreateView(

        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }*/

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        // Find the sign-out button using the inflated view


        // Set click listener for sign-out button
        binding.signOutButton.setOnClickListener {
            signOutUser() // Call a method to handle sign-out logic
        }

        // ... rest of your code in onCreateView

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        populateSpinners()
        // Set OnClickListener for the button with ID @id/saveButton
        val saveButton = view.findViewById<Button>(R.id.profileOverviewButton)
        saveButton.setOnClickListener {
            openProfileOverviewActivity()
        }

    }
    //Populates the spinners with options
    private fun populateSpinners() {
        // Create adapters for each spinner using string arrays from resources

        val themeAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.theme_array,
            android.R.layout.simple_spinner_item
        )
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropTheme.adapter = themeAdapter

        val volumeAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.volume_array,
            android.R.layout.simple_spinner_item
        )
        volumeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropVolume.adapter = volumeAdapter

        val notifyAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.notifications_array,
            android.R.layout.simple_spinner_item
        )
        notifyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropNotify.adapter = notifyAdapter

        val notifyStartAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.notifications_start_array,
            android.R.layout.simple_spinner_item
        )
        notifyStartAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropNotifyStart.adapter = notifyStartAdapter

        val notifyEndAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.notifications_start_array,
            android.R.layout.simple_spinner_item
        )
        notifyEndAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropNotifyEnd.adapter = notifyEndAdapter

        val notifySoundAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.notifications_sound,
            android.R.layout.simple_spinner_item
        )
        notifySoundAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.DropNotifySound.adapter = notifySoundAdapter
    }


    private fun openProfileOverviewActivity() {
        //  Navigate to the profile overview activity here
        val intent = Intent(context, ProfileOverviewActivity::class.java)
        startActivity(intent)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SettingsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SettingsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}