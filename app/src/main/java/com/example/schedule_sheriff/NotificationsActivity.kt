package com.example.schedule_sheriff


import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class NotificationsActivity : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        // Initialize RecyclerView
        val recyclerView: RecyclerView = view.findViewById(R.id.notificationRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Dummy data
        val notificationItems = mutableListOf(
            NotificationItem("Congratulations!\n"+
                    " You levelled up and are now a Citizen!"),
            NotificationItem("Yee-haw!!\n" +
                    "You’ve met your maximum daily goals."),
            NotificationItem("Sooo close partner!!\n" +
                    "You are 1 hour  away from meeting your maximum daily goal."),
            NotificationItem("Oh no!\n" +
                    "You levelled down and are now an Outlaw!"),
            NotificationItem("Mobile Application Interface Optimization\n" +
                    "Starts in 20 minutes"),
        )


        // Set up adapter
        val adapter = NotificationAdapter(notificationItems)
        recyclerView.adapter = adapter

        return view
    }



    //For the back button
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                requireActivity().onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

data class NotificationItem(val text: String)

class NotificationAdapter(private var items: List<NotificationItem>) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.notification_item, parent, false)
        return ViewHolder(view)
    }

      override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.checkBox.text = item.text
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val newItems = items.toMutableList()
                // Remove the item from the list when CheckBox is checked
                newItems.removeAt(position)
                // Update adapter with the new list
                items = newItems
                notifyDataSetChanged()
            }
        }
    }
    override fun getItemCount(): Int {
        return items.size
    }
}
