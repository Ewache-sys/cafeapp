package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.dao.OrderDetailsDAO
import com.example.myapplicationimat3911cw.dao.ProductDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Order
import com.example.myapplicationimat3911cw.model.OrderItemDetail

class OrderHistoryAdapter(
    private val orders: List<Order>,
    private val dbHelper: DBHelper
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        private val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        private val tvOrderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        private val tvOrderTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)
        private val tvItemsCount: TextView = itemView.findViewById(R.id.tvItemsCount)
        private val recyclerViewItems: RecyclerView = itemView.findViewById(R.id.recyclerViewOrderItems)
        private val imgExpandCollapse: ImageView = itemView.findViewById(R.id.imgExpandCollapse)
        private val layoutOrderItems: View = itemView.findViewById(R.id.layoutOrderItems)

        fun bind(order: Order) {
            tvOrderId.text = "Order #${order.orderId}"
            tvOrderDate.text = "${order.orderDate} ${order.orderTime}"
            tvOrderStatus.text = order.orderStatus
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

            tvItemsCount.text = "${items.size} item(s)"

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
        }
    }
}



