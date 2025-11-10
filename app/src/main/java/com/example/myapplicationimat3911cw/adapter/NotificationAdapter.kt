package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.model.Notification

class NotificationAdapter(
    private val notifications: List<Notification>,
    private val onNotificationClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position])
    }

    override fun getItemCount(): Int = notifications.size

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvNotificationTitle)
        private val tvMessage: TextView = itemView.findViewById(R.id.tvNotificationMessage)
        private val tvDate: TextView = itemView.findViewById(R.id.tvNotificationDate)
        private val viewUnreadIndicator: View = itemView.findViewById(R.id.viewUnreadIndicator)

        fun bind(notification: Notification) {
            tvTitle.text = notification.notificationTitle
            tvMessage.text = notification.notificationMessage
            tvDate.text = "${notification.notificationDate} ${notification.notificationTime}"

            // Show/hide unread indicator
            viewUnreadIndicator.visibility = if (notification.isRead == 0) View.VISIBLE else View.GONE

            itemView.setOnClickListener {
                onNotificationClick(notification)
            }
        }
    }
}

