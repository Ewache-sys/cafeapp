package com.example.myapplicationimat3911cw.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.ProductAdapter
import com.example.myapplicationimat3911cw.adapter.ProductDisplay
import com.example.myapplicationimat3911cw.dao.FeedbackDAO
import com.example.myapplicationimat3911cw.dao.ProductDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Product
import com.example.myapplicationimat3911cw.util.CartManager
import com.example.myapplicationimat3911cw.util.SessionManager

class CustomerMenuActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var productDAO: ProductDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var cartManager: CartManager
    private lateinit var productAdapter: ProductAdapter
    private lateinit var feedbackDAO: FeedbackDAO
    private var selectedCategory: String = "All"
    private lateinit var toolbar: Toolbar
    private lateinit var recyclerViewProducts: RecyclerView
    private lateinit var btnAll: com.google.android.material.chip.Chip
    private lateinit var btnDrinks: com.google.android.material.chip.Chip
    private lateinit var btnCakes: com.google.android.material.chip.Chip

    private val productDisplays = mutableListOf<ProductDisplay>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_menu)

        dbHelper = DBHelper(this)
        productDAO = ProductDAO(dbHelper)
        sessionManager = SessionManager(this)
        cartManager = CartManager(this)
        feedbackDAO = FeedbackDAO(dbHelper)

        // Initialize views
        toolbar = findViewById(R.id.toolbar)
        recyclerViewProducts = findViewById(R.id.recyclerViewProducts)
        btnAll = findViewById(R.id.btnAll)
        btnDrinks = findViewById(R.id.btnDrinks)
        btnCakes = findViewById(R.id.btnCakes)

        // Check if logged in
        if (!sessionManager.isLoggedIn() || !sessionManager.isCustomer()) {
            startActivity(Intent(this, CustomerLoginActivity::class.java))
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        setupCategoryButtons()
        setupSearchFunctionality()
        loadProducts()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Menu"
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(productDisplays) { product ->
            // Add to cart
            cartManager.addToCart(product)
            Toast.makeText(this, "${product.prodName} added to cart!", Toast.LENGTH_SHORT).show()
            // Update cart badge
            invalidateOptionsMenu()
        }

        recyclerViewProducts.layoutManager = LinearLayoutManager(this)
        recyclerViewProducts.adapter = productAdapter
    }

    private fun setupCategoryButtons() {
        btnAll.setOnClickListener {
            selectedCategory = "All"
            loadProducts()
            updateCategoryButtons()
        }

        btnDrinks.setOnClickListener {
            selectedCategory = "Drink"
            loadProducts()
            updateCategoryButtons()
        }

        btnCakes.setOnClickListener {
            selectedCategory = "Cake"
            loadProducts()
            updateCategoryButtons()
        }
    }

    private fun setupSearchFunctionality() {
        // Add search view if available
        try {
            val searchView = findViewById<android.widget.SearchView>(R.id.searchView)
            searchView?.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    filterProducts(query ?: "")
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    filterProducts(newText ?: "")
                    return true
                }
            })
        } catch (e: Exception) {
            // SearchView not found, skip
        }
    }

    private fun filterProducts(query: String) {
        val allProducts = when (selectedCategory) {
            "Drink" -> productDAO.getProductsByCategory("Drink")
            "Cake" -> productDAO.getProductsByCategory("Cake")
            else -> productDAO.getAvailableProducts()
        }

        if (query.isEmpty()) {
            updateDisplayProducts(allProducts)
        } else {
            val filtered = allProducts.filter {
                it.prodName.contains(query, ignoreCase = true) ||
                it.prodDescription?.contains(query, ignoreCase = true) == true ||
                it.prodCategory.contains(query, ignoreCase = true)
            }
            updateDisplayProducts(filtered)
        }

        productAdapter.notifyDataSetChanged()
    }

    private fun updateCategoryButtons() {
        btnAll.isChecked = selectedCategory == "All"
        btnDrinks.isChecked = selectedCategory == "Drink"
        btnCakes.isChecked = selectedCategory == "Cake"
        
        // Update background colors for selected state
        btnAll.setChipBackgroundColorResource(if (selectedCategory == "All") R.color.primary else R.color.surface_variant)
        btnDrinks.setChipBackgroundColorResource(if (selectedCategory == "Drink") R.color.primary else R.color.surface_variant)
        btnCakes.setChipBackgroundColorResource(if (selectedCategory == "Cake") R.color.primary else R.color.surface_variant)
        
        // Update text colors
        val selectedColor = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            resources.getColor(R.color.white, null)
        } else {
            resources.getColor(R.color.white)
        }
        val normalColor = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            resources.getColor(R.color.text_primary, null)
        } else {
            resources.getColor(R.color.text_primary)
        }
        
        btnAll.setTextColor(if (selectedCategory == "All") selectedColor else normalColor)
        btnDrinks.setTextColor(if (selectedCategory == "Drink") selectedColor else normalColor)
        btnCakes.setTextColor(if (selectedCategory == "Cake") selectedColor else normalColor)
    }

    private fun loadProducts() {
        val products = when (selectedCategory) {
            "Drink" -> productDAO.getProductsByCategory("Drink")
            "Cake" -> productDAO.getProductsByCategory("Cake")
            else -> productDAO.getAvailableProducts()
        }

        updateDisplayProducts(products)
        productAdapter.notifyDataSetChanged()
        updateCategoryButtons()
    }

    private fun updateDisplayProducts(products: List<Product>) {
        productDisplays.clear()
        products.forEach { product ->
            val imageList = product.getImageList()
            val (averageRating, ratingCount) = feedbackDAO.getRatingSummaryForProduct(product.prodId)
            productDisplays.add(
                ProductDisplay(
                    product = product,
                    imagePaths = imageList,
                    averageRating = averageRating,
                    ratingCount = ratingCount
                )
            )
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_customer, menu)
        updateCartBadge(menu)
        return true
    }

    private fun updateCartBadge(menu: Menu?) {
        val cartItem = menu?.findItem(R.id.menu_cart)
        val actionView = cartItem?.actionView
        
        if (actionView != null) {
            val badge = actionView.findViewById<TextView>(R.id.cart_badge)
            val cartCount = cartManager.getCartItemCount()
            
            if (cartCount > 0) {
                badge.visibility = View.VISIBLE
                badge.text = if (cartCount > 99) "99+" else cartCount.toString()
            } else {
                badge.visibility = View.GONE
            }
            
            // Set click listener on the action view
            actionView.setOnClickListener {
                startActivity(Intent(this, CartActivity::class.java))
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_cart -> {
                startActivity(Intent(this, CartActivity::class.java))
                true
            }
            R.id.menu_notifications -> {
                startActivity(Intent(this, NotificationsActivity::class.java))
                true
            }
            R.id.menu_feedback -> {
                startActivity(Intent(this, FeedbackActivity::class.java))
                true
            }
            R.id.menu_order_history -> {
                startActivity(Intent(this, OrderHistoryActivity::class.java))
                true
            }
            R.id.menu_logout -> {
                sessionManager.logout()
                startActivity(Intent(this, com.example.myapplicationimat3911cw.ui.UnifiedLoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh cart count in menu
        invalidateOptionsMenu()
    }
}
