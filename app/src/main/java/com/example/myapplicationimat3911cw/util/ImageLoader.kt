package com.example.myapplicationimat3911cw.util

import android.widget.ImageView
import android.graphics.drawable.Drawable
import android.content.Context
import android.net.Uri

/**
 * Image Loader Utility
 * Loads images from URLs or local resources
 * Uses Glide if available, otherwise falls back to basic loading
 */
object ImageLoader {
    /**
     * Load image into ImageView
     * Supports URLs, file paths, and resource IDs
     * If imagePath contains multiple images (comma-separated), loads the first one
     */
    fun loadImage(context: Context, imageView: ImageView, imagePath: String?) {
        if (imagePath.isNullOrEmpty()) {
            // Use default placeholder
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
            return
        }

        // Handle comma-separated multiple images - use first one
        val firstImage = imagePath.split(",").firstOrNull()?.trim() ?: ""
        
        if (firstImage.isEmpty()) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
            return
        }

        try {
            // Try to load from URL
            if (firstImage.startsWith("http://") || firstImage.startsWith("https://")) {
                loadImageFromUrl(context, imageView, firstImage)
            } else if (firstImage.startsWith("file://") || firstImage.startsWith("/")) {
                // Load from local file
                loadImageFromFile(context, imageView, firstImage)
            } else {
                // Try as resource name
                val resourceId = context.resources.getIdentifier(firstImage, "drawable", context.packageName)
                if (resourceId != 0) {
                    imageView.setImageResource(resourceId)
                } else {
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        } catch (e: Exception) {
            // Fallback to default image
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun loadImageFromUrl(context: Context, imageView: ImageView, url: String) {
        // Try to use Glide if available
        try {
            val glideClass = Class.forName("com.bumptech.glide.Glide")
            val withMethod = glideClass.getMethod("with", Context::class.java)
            val glide = withMethod.invoke(null, context)
            
            val loadMethod = glide?.javaClass?.getMethod("load", String::class.java)
            val request = loadMethod?.invoke(glide, url)
            
            val intoMethod = request?.javaClass?.getMethod("into", ImageView::class.java)
            intoMethod?.invoke(request, imageView)
        } catch (e: Exception) {
            // Glide not available, use placeholder
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun loadImageFromFile(context: Context, imageView: ImageView, filePath: String) {
        try {
            // Try to load bitmap directly from file path
            val cleanPath = if (filePath.startsWith("file://")) {
                filePath.substring(7)
            } else {
                filePath
            }
            
            val bitmap = android.graphics.BitmapFactory.decodeFile(cleanPath)
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap)
            } else {
                // Fallback to URI parsing
                val uri = Uri.parse(filePath)
                imageView.setImageURI(uri)
            }
        } catch (e: Exception) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }
}



