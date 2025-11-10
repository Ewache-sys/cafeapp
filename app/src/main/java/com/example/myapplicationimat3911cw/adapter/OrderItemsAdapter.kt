package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.model.OrderItemDetail
import com.example.myapplicationimat3911cw.util.ImageLoader

class OrderItemsAdapter(
    private val items: List<OrderItemDetail>
) : RecyclerView.Adapter<OrderItemsAdapter.OrderItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_detail, parent, false)
        return OrderItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class OrderItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProductImage: ImageView = itemView.findViewById(R.id.ivProductImage)
        private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val tvUnitPrice: TextView = itemView.findViewById(R.id.tvUnitPrice)
        private val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)

        fun bind(item: OrderItemDetail) {
            tvProductName.text = item.product.prodName
            tvQuantity.text = "Qty: ${item.orderDetails.quantity}"
            tvUnitPrice.text = "£${String.format("%.2f", item.orderDetails.unitPrice)}"
            tvSubtotal.text = "£${String.format("%.2f", item.orderDetails.subtotal)}"

            // Load product image
            ImageLoader.loadImage(
                itemView.context,
                ivProductImage,
                item.product.prodImage
            )
        }
    }
}

