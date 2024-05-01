package com.example.schedule_sheriff.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.schedule_sheriff.AddTaskActivity
import com.example.schedule_sheriff.NotificationsActivity
import com.example.schedule_sheriff.R
import com.example.schedule_sheriff.Worker
import com.example.schedule_sheriff.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

private var _binding: FragmentHomeBinding? = null
  // This property is only valid between onCreateView and
  // onDestroyView.
  private val binding get() = _binding!!
  private lateinit var helloText: TextView
  private lateinit var dateText: TextView

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
      val homeViewModel =
          ViewModelProvider(this).get(HomeViewModel::class.java)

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


      helloText = root.findViewById(R.id.textView2)
      dateText = root.findViewById(R.id.textView3)

      Worker.updateHelloLabel { greeting: String ->
          helloText.text = greeting
      }

      dateText.text = Worker.getCurrentDate()

      val addTaskButton: Button = root.findViewById(R.id.BtnAddTask)

// Set an OnClickListener on the button
      addTaskButton.setOnClickListener {
          // Create an Intent to navigate to AddTaskActivity
          val intent = Intent(requireActivity(), AddTaskActivity::class.java)

          // Start the AddTaskActivity
          startActivity(intent)
      }
      val textView: TextView = binding.textView10
      homeViewModel.text.observe(viewLifecycleOwner) {
          textView.text = it
      }
      return root
  }

override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}