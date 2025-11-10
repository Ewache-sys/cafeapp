package com.example.myapplicationimat3911cw.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.example.myapplicationimat3911cw.model.DBHelper
import com.example.myapplicationimat3911cw.model.Product
import com.example.myapplicationimat3911cw.util.getIntOrNull
import com.example.myapplicationimat3911cw.util.getStringOrNull

class ProductDAO(private val dbHelper: DBHelper) {
    private val tableName = "TProduct"
    private val columnId = "ProdId"
    private val columnName = "ProdName"
    private val columnDescription = "ProdDescription"
    private val columnPrice = "ProdPrice"
    private val columnImage = "ProdImage"
    private val columnCategory = "ProdCategory"
    private val columnAvailable = "ProdAvailable"
    private val columnAdminId = "AdminId"

    fun insertProduct(product: Product): Long {
        val db = dbHelper.writableDatabase
        db.execSQL("PRAGMA foreign_keys = ON")
        
        val values = ContentValues().apply {
            put(columnName, product.prodName)
            put(columnDescription, product.prodDescription)
            put(columnPrice, product.prodPrice)
            put(columnImage, product.prodImage)
            put(columnCategory, product.prodCategory)
            put(columnAvailable, product.prodAvailable)
            put(columnAdminId, product.adminId)
        }

        val result = db.insert(tableName, null, values)
        db.close()
        return result
    }

    fun getAllProducts(): List<Product> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, null, null, null, null, columnName)
        val products = mutableListOf<Product>()

        while (cursor.moveToNext()) {
            products.add(
                Product(
                    prodId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    prodName = cursor.getString(cursor.getColumnIndexOrThrow(columnName)),
                    prodDescription = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnDescription)),
                    prodPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(columnPrice)),
                    prodImage = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnImage)),
                    prodCategory = cursor.getString(cursor.getColumnIndexOrThrow(columnCategory)),
                    prodAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(columnAvailable)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId))
                )
            )
        }

        cursor.close()
        db.close()
        return products
    }

    fun getAvailableProducts(): List<Product> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnAvailable = ?", arrayOf("1"), null, null, columnName)
        val products = mutableListOf<Product>()

        while (cursor.moveToNext()) {
            products.add(
                Product(
                    prodId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    prodName = cursor.getString(cursor.getColumnIndexOrThrow(columnName)),
                    prodDescription = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnDescription)),
                    prodPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(columnPrice)),
                    prodImage = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnImage)),
                    prodCategory = cursor.getString(cursor.getColumnIndexOrThrow(columnCategory)),
                    prodAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(columnAvailable)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId))
                )
            )
        }

        cursor.close()
        db.close()
        return products
    }

    fun getProductsByCategory(category: String): List<Product> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnCategory = ? AND $columnAvailable = ?", arrayOf(category, "1"), null, null, columnName)
        val products = mutableListOf<Product>()

        while (cursor.moveToNext()) {
            products.add(
                Product(
                    prodId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                    prodName = cursor.getString(cursor.getColumnIndexOrThrow(columnName)),
                    prodDescription = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnDescription)),
                    prodPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(columnPrice)),
                    prodImage = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnImage)),
                    prodCategory = cursor.getString(cursor.getColumnIndexOrThrow(columnCategory)),
                    prodAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(columnAvailable)),
                    adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId))
                )
            )
        }

        cursor.close()
        db.close()
        return products
    }

    fun getProductById(prodId: Int): Product? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(tableName, null, "$columnId = ?", arrayOf(prodId.toString()), null, null, null)

        val product = if (cursor.moveToFirst()) {
            Product(
                prodId = cursor.getInt(cursor.getColumnIndexOrThrow(columnId)),
                prodName = cursor.getString(cursor.getColumnIndexOrThrow(columnName)),
                prodDescription = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnDescription)),
                prodPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(columnPrice)),
                prodImage = cursor.getStringOrNull(cursor.getColumnIndexOrThrow(columnImage)),
                prodCategory = cursor.getString(cursor.getColumnIndexOrThrow(columnCategory)),
                prodAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(columnAvailable)),
                adminId = cursor.getIntOrNull(cursor.getColumnIndexOrThrow(columnAdminId))
            )
        } else null

        cursor.close()
        db.close()
        return product
    }

    fun updateProduct(product: Product): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(columnName, product.prodName)
            put(columnDescription, product.prodDescription)
            put(columnPrice, product.prodPrice)
            put(columnImage, product.prodImage)
            put(columnCategory, product.prodCategory)
            put(columnAvailable, product.prodAvailable)
            put(columnAdminId, product.adminId)
        }
        val result = db.update(tableName, values, "$columnId = ?", arrayOf(product.prodId.toString()))
        db.close()
        return result
    }

    fun deleteProduct(prodId: Int): Int {
        val db = dbHelper.writableDatabase
        val result = db.delete(tableName, "$columnId = ?", arrayOf(prodId.toString()))
        db.close()
        return result
    }
}

