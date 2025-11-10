package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.model.Customer

class CustomerManagementAdapter(
    private val customers: List<Customer>
) : RecyclerView.Adapter<CustomerManagementAdapter.CustomerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer, parent, false)
        return CustomerViewHolder(view)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(customers[position])
    }

    override fun getItemCount(): Int = customers.size

    inner class CustomerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvCustomerName)
        private val tvUsername: TextView = itemView.findViewById(R.id.tvCustomerUsername)
        private val tvContact: TextView = itemView.findViewById(R.id.tvCustomerContact)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvCustomerStatus)

        fun bind(customer: Customer) {
            tvName.text = customer.cusFullName
            tvUsername.text = "@${customer.cusUserName}"
            tvContact.text = "${customer.cusEmail} • ${customer.cusPhoneNo}"
            
            if (customer.cusIsActive == 1) {
                tvStatus.text = "ACTIVE"
                tvStatus.setTextColor(itemView.context.getColor(R.color.primary))
            } else {
                tvStatus.text = "INACTIVE"
                tvStatus.setTextColor(itemView.context.getColor(R.color.text_secondary))
            }
        }
    }
}

