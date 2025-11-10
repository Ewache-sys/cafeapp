package com.example.myapplicationimat3911cw.util

import android.content.Context
import android.content.SharedPreferences
import com.example.myapplicationimat3911cw.model.Product
import org.json.JSONArray
import org.json.JSONObject

/**
 * Cart Manager for managing shopping cart items
 * Uses SharedPreferences to persist cart data
 */
class CartManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(CART_PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val CART_PREF_NAME = "CafeAppCart"
        private const val KEY_CART_ITEMS = "cartItems"
    }

    /**
     * Add product to cart
     * @param product Product to add
     * @param quantity Quantity to add (default: 1)
     */
    fun addToCart(product: Product, quantity: Int = 1) {
        val cartItems = getCartItems()
        val existingItem = cartItems.find { it.prodId == product.prodId }

        if (existingItem != null) {
            existingItem.quantity += quantity
            val index = cartItems.indexOf(existingItem)
            cartItems[index] = existingItem
        } else {
            cartItems.add(CartItem(product.prodId, product.prodName, product.prodPrice, quantity, product.prodImage))
        }

        saveCartItems(cartItems)
    }

    /**
     * Remove product from cart
     */
    fun removeFromCart(prodId: Int) {
        val cartItems = getCartItems()
        cartItems.removeAll { it.prodId == prodId }
        saveCartItems(cartItems)
    }

    /**
     * Update product quantity in cart
     */
    fun updateQuantity(prodId: Int, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(prodId)
            return
        }

        val cartItems = getCartItems()
        val item = cartItems.find { it.prodId == prodId }
        item?.let {
            it.quantity = quantity
            val index = cartItems.indexOf(it)
            cartItems[index] = it
            saveCartItems(cartItems)
        }
    }

    /**
     * Get all cart items
     */
    fun getCartItems(): MutableList<CartItem> {
        val jsonString = prefs.getString(KEY_CART_ITEMS, "[]") ?: "[]"
        val jsonArray = JSONArray(jsonString)
        val items = mutableListOf<CartItem>()

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            items.add(
                CartItem(
                    prodId = jsonObject.getInt("prodId"),
                    prodName = jsonObject.getString("prodName"),
                    price = jsonObject.getDouble("price"),
                    quantity = jsonObject.getInt("quantity"),
                    image = jsonObject.optString("image")
                )
            )
        }

        return items
    }

    /**
     * Get cart total amount
     */
    fun getCartTotal(): Double {
        return getCartItems().sumOf { it.price * it.quantity }
    }

    /**
     * Get cart item count
     */
    fun getCartItemCount(): Int {
        return getCartItems().sumOf { it.quantity }
    }

    /**
     * Clear cart
     */
    fun clearCart() {
        editor.remove(KEY_CART_ITEMS)
        editor.apply()
    }

    /**
     * Check if cart is empty
     */
    fun isCartEmpty(): Boolean {
        return getCartItems().isEmpty()
    }

    /**
     * Save cart items to SharedPreferences
     */
    private fun saveCartItems(items: List<CartItem>) {
        val jsonArray = JSONArray()
        items.forEach { item ->
            val jsonObject = JSONObject().apply {
                put("prodId", item.prodId)
                put("prodName", item.prodName)
                put("price", item.price)
                put("quantity", item.quantity)
                put("image", item.image ?: "")
            }
            jsonArray.put(jsonObject)
        }
        editor.putString(KEY_CART_ITEMS, jsonArray.toString())
        editor.apply()
    }

    /**
     * Data class for cart items
     */
    data class CartItem(
        val prodId: Int,
        val prodName: String,
        val price: Double,
        var quantity: Int,
        val image: String? = null
    )
}

