package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.OrderDetailsDAO
import com.example.myapplicationimat3911cw.dao.ProductDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Order
import com.example.myapplicationimat3911cw.model.OrderItemDetail

class OrderManagementAdapter(
    private val orders: List<Order>,
    private val dbHelper: DBHelper,
    private val onStatusUpdate: (Int, String) -> Unit
) : RecyclerView.Adapter<OrderManagementAdapter.OrderViewHolder>() {

    private val statusOptions = listOf("Pending", "Preparing", "Ready for Collection", "Collected", "Cancelled")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_management, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        private val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        private val tvOrderTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)
        private val tvItemCount: TextView = itemView.findViewById(R.id.tvItemCount)
        private val spinnerStatus: Spinner = itemView.findViewById(R.id.spinnerOrderStatus)
        private val btnUpdateStatus: Button = itemView.findViewById(R.id.btnUpdateStatus)
        private val recyclerViewItems: RecyclerView = itemView.findViewById(R.id.recyclerViewOrderItems)
        private val imgExpandCollapse: ImageView = itemView.findViewById(R.id.imgExpandCollapse)
        private val layoutOrderItems: View = itemView.findViewById(R.id.layoutOrderItems)

        fun bind(order: Order) {
            tvOrderId.text = "Order #${order.orderId}"
            tvOrderDate.text = "${order.orderDate} ${order.orderTime}"
            tvOrderTotal.text = "£${String.format("%.2f", order.totalAmount)}"

            // Load order items
            val orderDetailsDAO = OrderDetailsDAO(dbHelper)
            val productDAO = ProductDAO(dbHelper)
            val orderDetails = orderDetailsDAO.getOrderDetailsByOrderId(order.orderId)
            
            val items = orderDetails.mapNotNull { detail ->
                productDAO.getProductById(detail.prodId)?.let { product ->
                    OrderItemDetail(detail, product)
                }
            }

            tvItemCount.text = "${items.size} item(s)"

            // Setup items recycler view
            val itemsAdapter = OrderItemsAdapter(items)
            recyclerViewItems.layoutManager = LinearLayoutManager(itemView.context)
            recyclerViewItems.adapter = itemsAdapter

            // Initially expanded
            layoutOrderItems.visibility = View.VISIBLE
            imgExpandCollapse.rotation = 180f

            // Toggle expand/collapse
            itemView.setOnClickListener {
                if (layoutOrderItems.visibility == View.GONE) {
                    layoutOrderItems.visibility = View.VISIBLE
                    imgExpandCollapse.rotation = 180f
                } else {
                    layoutOrderItems.visibility = View.GONE
                    imgExpandCollapse.rotation = 0f
                }
            }

            // Status spinner
            val adapter = android.widget.ArrayAdapter(itemView.context, android.R.layout.simple_spinner_item, statusOptions)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerStatus.adapter = adapter

            val currentStatusIndex = statusOptions.indexOf(order.orderStatus)
            if (currentStatusIndex >= 0) {
                spinnerStatus.setSelection(currentStatusIndex)
            }

            btnUpdateStatus.setOnClickListener {
                val newStatus = spinnerStatus.selectedItem.toString()
                if (newStatus != order.orderStatus) {
                    onStatusUpdate(order.orderId, newStatus)
                }
            }
        }
    }
}



