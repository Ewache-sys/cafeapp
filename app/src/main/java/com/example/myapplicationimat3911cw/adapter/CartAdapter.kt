package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.util.CartManager

class CartAdapter(
    private val cartItems: List<CartManager.CartItem>,
    private val onRemove: (CartManager.CartItem) -> Unit,
    private val onQuantityChange: (CartManager.CartItem, Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    override fun getItemCount(): Int = cartItems.size

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvCartItemName)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvCartItemPrice)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvCartItemQuantity)
        private val tvSubtotal: TextView = itemView.findViewById(R.id.tvCartItemSubtotal)
        private val btnRemove: ImageButton = itemView.findViewById(R.id.btnRemoveFromCart)
        private val btnDecrease: ImageButton = itemView.findViewById(R.id.btnDecreaseQuantity)
        private val btnIncrease: ImageButton = itemView.findViewById(R.id.btnIncreaseQuantity)

        fun bind(item: CartManager.CartItem) {
            tvName.text = item.prodName
            tvPrice.text = "£${String.format("%.2f", item.price)}"
            tvQuantity.text = item.quantity.toString()
            tvSubtotal.text = "£${String.format("%.2f", item.price * item.quantity)}"

            btnRemove.setOnClickListener {
                onRemove(item)
            }

            btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    onQuantityChange(item, item.quantity - 1)
                }
            }

            btnIncrease.setOnClickListener {
                onQuantityChange(item, item.quantity + 1)
            }
        }
    }
}

