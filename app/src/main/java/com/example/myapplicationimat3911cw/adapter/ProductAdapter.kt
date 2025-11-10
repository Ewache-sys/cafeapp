package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.model.Product
import com.example.myapplicationimat3911cw.util.ImageLoader
import android.widget.RatingBar
import androidx.core.content.ContextCompat

data class ProductDisplay(
    val product: Product,
    val imagePaths: List<String>,
    val averageRating: Double,
    val ratingCount: Int
)

class ProductAdapter(
    private val productList: List<ProductDisplay>,
    private val onAddToCart: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val productDisplay = productList[position]
        holder.bind(productDisplay)
    }

    override fun getItemCount(): Int = productList.size

    override fun onViewRecycled(holder: ProductViewHolder) {
        super.onViewRecycled(holder)
        holder.cleanup()
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvProductDescription)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvProductCategory)
        private val btnAddToCart: Button = itemView.findViewById(R.id.btnAddToCart)
        private val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        private val tvRatingValue: TextView = itemView.findViewById(R.id.tvRatingValue)
        private val tvRatingCount: TextView = itemView.findViewById(R.id.tvRatingCount)
        private val viewPager: ViewPager2 = itemView.findViewById(R.id.viewPagerImages)
        private val indicatorLayout: LinearLayout = itemView.findViewById(R.id.layoutIndicators)

        private var pageChangeCallback: ViewPager2.OnPageChangeCallback? = null

        fun bind(productDisplay: ProductDisplay) {
            val product = productDisplay.product
            tvName.text = product.prodName
            tvDescription.text = product.prodDescription ?: "No description available"
            tvPrice.text = "£${String.format("%.2f", product.prodPrice)}"
            tvCategory.text = product.prodCategory

            // Rating
            if (productDisplay.ratingCount > 0) {
                ratingBar.rating = productDisplay.averageRating.toFloat()
                tvRatingValue.text = String.format("%.1f", productDisplay.averageRating)
                tvRatingCount.text = "(${productDisplay.ratingCount})"
            } else {
                ratingBar.rating = 0f
                tvRatingValue.text = itemView.context.getString(R.string.new_product)
                tvRatingCount.text = ""
            }

            // Setup images
            val images = if (productDisplay.imagePaths.isNotEmpty()) {
                productDisplay.imagePaths
            } else {
                listOf("")
            }

            viewPager.adapter = ImagePagerAdapter(images)
            setupIndicators(images.size)
            setCurrentIndicator(0)

            pageChangeCallback?.let { viewPager.unregisterOnPageChangeCallback(it) }
            pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    setCurrentIndicator(position)
                }
            }
            viewPager.registerOnPageChangeCallback(pageChangeCallback!!)

            indicatorLayout.visibility = if (images.size > 1) View.VISIBLE else View.GONE

            // Availability
            if (product.prodAvailable == 0) {
                btnAddToCart.isEnabled = false
                btnAddToCart.text = itemView.context.getString(R.string.out_of_stock)
            } else {
                btnAddToCart.isEnabled = true
                btnAddToCart.text = itemView.context.getString(R.string.add_to_cart)
            }

            btnAddToCart.setOnClickListener {
                if (product.prodAvailable == 1) {
                    onAddToCart(product)
                }
            }
        }

        private fun setupIndicators(count: Int) {
            indicatorLayout.removeAllViews()
            if (count <= 1) {
                return
            }

            val context = indicatorLayout.context
            val indicatorSize = (8 * context.resources.displayMetrics.density).toInt()
            val params = LinearLayout.LayoutParams(indicatorSize, indicatorSize)
            params.setMargins(6, 0, 6, 0)

            repeat(count) { index ->
                val indicator = View(context)
                indicator.setBackgroundResource(R.drawable.indicator_inactive)
                indicator.layoutParams = params
                indicatorLayout.addView(indicator)
            }
        }

        private fun setCurrentIndicator(position: Int) {
            val count = indicatorLayout.childCount
            for (i in 0 until count) {
                val view = indicatorLayout.getChildAt(i)
                val drawableId = if (i == position) R.drawable.indicator_active else R.drawable.indicator_inactive
                view.background = ContextCompat.getDrawable(view.context, drawableId)
            }
        }

        fun cleanup() {
            pageChangeCallback?.let {
                viewPager.unregisterOnPageChangeCallback(it)
            }
            pageChangeCallback = null
        }
    }

    private class ImagePagerAdapter(
        private val images: List<String>
    ) : RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_image, parent, false)
            return ImageViewHolder(view)
        }

        override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
            val imagePath = images[position]
            ImageLoader.loadImage(holder.itemView.context, holder.imageView, imagePath)
        }

        override fun getItemCount(): Int = images.size

        inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imageView: android.widget.ImageView = itemView.findViewById(R.id.ivPagerImage)
        }
    }
}

