package com.example.schedule_sheriff.ui.Notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.schedule_sheriff.R

class NotificationsActivity : Fragment() {

    private lateinit var notificationsContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)
        notificationsContainer = view.findViewById(R.id.notification_display)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dummy data
        val notificationItems = mutableListOf(
            NotificationItem(
                "Congratulations!\n" +
                        " You levelled up and are now a Citizen!"
            ),
            NotificationItem(
                "Yee-haw!!\n" +
                        "You’ve met your maximum daily goals."
            ),
            NotificationItem(
                "Sooo close partner!!\n" +
                        "You are 1 hour  away from meeting your maximum daily goal."
            ),
            NotificationItem(
                "Oh no!\n" +
                        "You levelled down and are now an Outlaw!"
            ),
            NotificationItem(
                "Mobile Application Interface Optimization\n" +
                        "Starts in 20 minutes"
            )
        )

        // Add notifications to LinearLayout
        addNotifications(notificationItems)
    }

    private fun addNotifications(notificationItems: List<NotificationItem>) {
        for (notificationItem in notificationItems) {
            createNotificationRecyclerView(notificationItem)
        }
    }

    private fun createNotificationRecyclerView(notificationItem: NotificationItem) {
        val notificationContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.roundedstyle)
            backgroundTintList =
                ContextCompat.getColorStateList(requireContext(), R.color.darkest_blue_13)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    resources.getDimensionPixelSize(R.dimen.layout_margin),
                    resources.getDimensionPixelSize(R.dimen.layout_margin_top),
                    resources.getDimensionPixelSize(R.dimen.layout_margin),
                    0
                )
            }
            setPadding(
                resources.getDimensionPixelSize(R.dimen.layout_padding),
                resources.getDimensionPixelSize(R.dimen.layout_padding),
                resources.getDimensionPixelSize(R.dimen.layout_padding),
                resources.getDimensionPixelSize(R.dimen.layout_padding)
            )
        }

        val categoryTextView = CheckBox(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            text = notificationItem.text
            setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            textSize = resources.getDimensionPixelSize(R.dimen.text_size_3).toFloat()
            setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    notificationsContainer.removeView(notificationContainer)
                }
            }
        }
        notificationContainer.addView(categoryTextView)

        notificationsContainer.addView(notificationContainer)
    }

}

data class NotificationItem(val text: String)
