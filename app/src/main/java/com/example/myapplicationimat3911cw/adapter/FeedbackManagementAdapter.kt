package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.CustomerDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Feedback

class FeedbackManagementAdapter(
    private val feedbackList: List<Feedback>,
    private val dbHelper: DBHelper
) : RecyclerView.Adapter<FeedbackManagementAdapter.FeedbackViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedbackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feedback_management, parent, false)
        return FeedbackViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeedbackViewHolder, position: Int) {
        holder.bind(feedbackList[position])
    }

    override fun getItemCount(): Int = feedbackList.size

    inner class FeedbackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
        private val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        private val tvFeedbackText: TextView = itemView.findViewById(R.id.tvFeedbackText)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)

        fun bind(feedback: Feedback) {
            // Get customer name
            val customerDAO = CustomerDAO(dbHelper)
            val customer = customerDAO.getCustomerById(feedback.cusId)
            tvCustomerName.text = customer?.cusFullName ?: "Unknown Customer"
            
            tvRating.text = "${feedback.rating} / 5"
            ratingBar.rating = feedback.rating.toFloat()
            tvFeedbackText.text = feedback.feedbackText ?: "No comment"
            tvDate.text = "${feedback.feedbackDate} ${feedback.feedbackTime}"
        }
    }
}



