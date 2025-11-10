package com.example.myapplicationimat3911cw.model

/**
 * Data model for Product entity
 * Corresponds to TProduct table in database
 * Products can be "Drink" or "Cake" based on ProdCategory
 * 
 * Note: prodImage can store multiple images separated by comma (,)
 * Use getImageList() to get list of images and setImageList() to update
 */
data class Product(
    val prodId: Int = 0,                   // Auto-incremented
    val prodName: String,
    val prodDescription: String? = null,
    val prodPrice: Double,
    val prodImage: String? = null,         // Path or URL to image(s) - comma-separated for multiple
    val prodCategory: String,              // "Drink" or "Cake"
    val prodAvailable: Int = 1,            // 1 = available, 0 = out of stock
    val adminId: Int? = null               // Admin who manages this product
) {
    /**
     * Get list of image paths from comma-separated string
     */
    fun getImageList(): List<String> {
        return if (prodImage.isNullOrEmpty()) {
            emptyList()
        } else {
            prodImage.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }

    /**
     * Get the first/primary image
     */
    fun getPrimaryImage(): String? {
        return getImageList().firstOrNull()
    }

    companion object {
        /**
         * Convert list of image paths to comma-separated string
         */
        fun imagesToString(images: List<String>): String {
            return images.filter { it.isNotEmpty() }.joinToString(",")
        }
    }
}

