package com.example.myapplicationimat3911cw.ui.admin

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.adapter.ProductManagementAdapter
import com.example.myapplicationimat3911cw.dao.ProductDAO
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Product
import com.example.myapplicationimat3911cw.util.SessionManager
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class ProductManagementActivity : AppCompatActivity() {
    private lateinit var dbHelper: DBHelper
    private lateinit var productDAO: ProductDAO
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: ProductManagementAdapter
    private val productList = mutableListOf<Product>()
    private lateinit var recyclerViewProducts: RecyclerView
    private lateinit var fabAddProduct: FloatingActionButton
    
    // For image selection
    private val selectedImagePaths = mutableListOf<String>()
    private var currentPhotoPath: String? = null
    private var dialogView: View? = null

    // Permission request code
    private val PERMISSION_REQUEST_CODE = 100

    // Activity result launchers
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { data ->
                // Handle multiple images
                if (data.clipData != null) {
                    val count = data.clipData!!.itemCount
                    for (i in 0 until count) {
                        val imageUri = data.clipData!!.getItemAt(i).uri
                        saveImageToInternalStorage(imageUri)
                    }
                } else if (data.data != null) {
                    // Single image
                    saveImageToInternalStorage(data.data!!)
                }
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                selectedImagePaths.add(path)
                updateImagesContainer()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_management)

        dbHelper = DBHelper(this)
        productDAO = ProductDAO(dbHelper)
        sessionManager = SessionManager(this)

        // Initialize views
        recyclerViewProducts = findViewById(R.id.recyclerViewProducts)
        fabAddProduct = findViewById(R.id.fabAddProduct)
        
        // Setup toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        if (!sessionManager.isLoggedIn() || !sessionManager.isAdmin()) {
            finish()
            return
        }

        setupRecyclerView()

        fabAddProduct.setOnClickListener {
            checkPermissionsAndShowDialog()
        }
    }

    private fun checkPermissionsAndShowDialog() {
        val permissions = mutableListOf<String>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.CAMERA)
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), PERMISSION_REQUEST_CODE)
        } else {
            showAddProductDialog()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                showAddProductDialog()
            } else {
                Toast.makeText(this, "Permissions required to add images", Toast.LENGTH_SHORT).show()
                showAddProductDialog() // Still show dialog, but image features may be limited
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductManagementAdapter(
            products = productList,
            onEditClick = { product ->
                showEditProductDialog(product)
            },
            onDeleteClick = { product ->
                deleteProduct(product)
            }
        )

        recyclerViewProducts.layoutManager = LinearLayoutManager(this)
        recyclerViewProducts.adapter = adapter
        loadProducts()
    }

    private fun loadProducts() {
        productList.clear()
        productList.addAll(productDAO.getAllProducts())
        adapter.notifyDataSetChanged()
    }

    private fun showAddProductDialog() {
        selectedImagePaths.clear()
        dialogView = layoutInflater.inflate(R.layout.dialog_product_form, null)
        
        val etName = dialogView!!.findViewById<TextInputEditText>(R.id.etProductName)
        val etDescription = dialogView!!.findViewById<TextInputEditText>(R.id.etProductDescription)
        val etPrice = dialogView!!.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etCategory = dialogView!!.findViewById<TextInputEditText>(R.id.etProductCategory)
        val btnAddImage = dialogView!!.findViewById<MaterialCardView>(R.id.btnAddImage)

        btnAddImage.setOnClickListener {
            showImageSourceDialog()
        }

        AlertDialog.Builder(this)
            .setTitle("Add Product")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val priceStr = etPrice.text.toString().trim()
                val category = etCategory.text.toString().trim()

                if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
                    Toast.makeText(this, "Name, Price, and Category are required", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val price = priceStr.toDoubleOrNull()
                if (price == null || price < 0) {
                    Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val imagesString = Product.imagesToString(selectedImagePaths)

                val product = Product(
                    prodId = 0,
                    prodName = name,
                    prodDescription = if (description.isEmpty()) null else description,
                    prodPrice = price,
                    prodImage = if (imagesString.isEmpty()) null else imagesString,
                    prodCategory = category,
                    prodAvailable = 1,
                    adminId = sessionManager.getUserId()
                )

                val result = productDAO.insertProduct(product)
                if (result > 0) {
                    Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show()
                    loadProducts()
                } else {
                    Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditProductDialog(product: Product) {
        selectedImagePaths.clear()
        selectedImagePaths.addAll(product.getImageList())
        
        dialogView = layoutInflater.inflate(R.layout.dialog_product_form, null)
        
        val etName = dialogView!!.findViewById<TextInputEditText>(R.id.etProductName)
        val etDescription = dialogView!!.findViewById<TextInputEditText>(R.id.etProductDescription)
        val etPrice = dialogView!!.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etCategory = dialogView!!.findViewById<TextInputEditText>(R.id.etProductCategory)
        val btnAddImage = dialogView!!.findViewById<MaterialCardView>(R.id.btnAddImage)

        etName.setText(product.prodName)
        etDescription.setText(product.prodDescription ?: "")
        etPrice.setText(product.prodPrice.toString())
        etCategory.setText(product.prodCategory)

        updateImagesContainer()

        btnAddImage.setOnClickListener {
            showImageSourceDialog()
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Product")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val priceStr = etPrice.text.toString().trim()
                val category = etCategory.text.toString().trim()

                if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
                    Toast.makeText(this, "Name, Price, and Category are required", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val price = priceStr.toDoubleOrNull()
                if (price == null || price < 0) {
                    Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val imagesString = Product.imagesToString(selectedImagePaths)

                val updatedProduct = product.copy(
                    prodName = name,
                    prodDescription = if (description.isEmpty()) null else description,
                    prodPrice = price,
                    prodImage = if (imagesString.isEmpty()) null else imagesString,
                    prodCategory = category
                )

                val result = productDAO.updateProduct(updatedProduct)
                if (result > 0) {
                    Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show()
                    loadProducts()
                } else {
                    Toast.makeText(this, "Failed to update product", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Choose from Gallery", "Take Photo")
        AlertDialog.Builder(this)
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openGallery()
                    1 -> openCamera()
                }
            }
            .show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        pickImageLauncher.launch(intent)
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(packageManager) != null) {
            val photoFile = createImageFile()
            photoFile?.let {
                val photoURI = FileProvider.getUriForFile(
                    this,
                    "${applicationContext.packageName}.fileprovider",
                    it
                )
                currentPhotoPath = it.absolutePath
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                takePictureLauncher.launch(takePictureIntent)
            }
        }
    }

    private fun createImageFile(): File? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "IMG_${timeStamp}.jpg"
            val file = File(filesDir, fileName)
            
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
            outputStream.close()
            
            selectedImagePaths.add(file.absolutePath)
            updateImagesContainer()
        } catch (e: Exception) {
            Toast.makeText(this, "Error saving image: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateImagesContainer() {
        dialogView?.let { view ->
            val imagesContainer = view.findViewById<LinearLayout>(R.id.imagesContainer)
            val btnAddImage = view.findViewById<MaterialCardView>(R.id.btnAddImage)
            
            // Remove all views except the add button
            imagesContainer.removeAllViews()
            imagesContainer.addView(btnAddImage)
            
            // Add image previews
            for (imagePath in selectedImagePaths) {
                val imageCard = LayoutInflater.from(this).inflate(
                    R.layout.item_selected_image, 
                    imagesContainer, 
                    false
                ) as MaterialCardView
                
                val imageView = imageCard.findViewById<ImageView>(R.id.imagePreview)
                val btnRemove = imageCard.findViewById<ImageView>(R.id.btnRemoveImage)
                
                // Load image
                try {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(imagePath)
                    imageView.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    imageView.setImageResource(R.drawable.ic_coffee)
                }
                
                btnRemove.setOnClickListener {
                    selectedImagePaths.remove(imagePath)
                    updateImagesContainer()
                }
                
                imagesContainer.addView(imageCard)
            }
        }
    }

    private fun deleteProduct(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.prodName}?")
            .setPositiveButton("Delete") { _, _ ->
                val result = productDAO.deleteProduct(product.prodId)
                if (result > 0) {
                    Toast.makeText(this, "Product deleted successfully", Toast.LENGTH_SHORT).show()
                    loadProducts()
                } else {
                    Toast.makeText(this, "Failed to delete product", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }
}
