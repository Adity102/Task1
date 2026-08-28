package com.example.adity_05_rest01.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.adity_05_rest01.R
import com.example.adity_05_rest01.databinding.ItemProductBinding
import com.example.adity_05_rest01.model.Product

class ProductAdapter(
    private var productList: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {

            binding.root.setOnClickListener {
                onProductClick(product)
            }

            binding.tvProductTitle.text = product.title

            binding.tvProductPrice.text =
                "$${product.price}"

            binding.tvProductCategory.text =
                product.category.name

            binding.tvProductDescription.text =
                product.description

            // Clean image URLs
            val cleanImages = product.images.map { 
                it.trim().removePrefix("[").removeSuffix("]").replace("\"", "") 
            }

            val imageViews = listOf(binding.ivProductImage1, binding.ivProductImage2, binding.ivProductImage3)
            
            imageViews.forEachIndexed { index, imageView ->
                if (index < cleanImages.size) {
                    imageView.visibility = android.view.View.VISIBLE
                    Glide.with(imageView.context)
                        .load(cleanImages[index])
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(imageView)
                } else {
                    imageView.visibility = android.view.View.GONE
                }
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        holder.bind(productList[position])
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    fun updateProducts(newProducts: List<Product>) {
        productList = newProducts
        notifyDataSetChanged()
    }
}