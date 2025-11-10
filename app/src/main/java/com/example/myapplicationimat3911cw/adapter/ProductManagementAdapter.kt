package com.example.myapplicationimat3911cw.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplicationimat3911cw.R
import com.example.myapplicationimat3911cw.model.Product

class ProductManagementAdapter(
    private val products: List<Product>,
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductManagementAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_management, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvProductCategory)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvProductStatus)
        private val btnEdit: Button = itemView.findViewById(R.id.btnEditProduct)
        private val btnDelete: Button = itemView.findViewById(R.id.btnDeleteProduct)

        fun bind(product: Product) {
            tvName.text = product.prodName
            tvCategory.text = product.prodCategory
            tvPrice.text = "£${String.format("%.2f", product.prodPrice)}"
            tvStatus.text = if (product.prodAvailable == 1) "Available" else "Out of Stock"

            btnEdit.setOnClickListener {
                onEditClick(product)
            }

            btnDelete.setOnClickListener {
                onDeleteClick(product)
            }
        }
    }
}



