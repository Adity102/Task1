package com.example.adity_05_rest01

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.adity_05_rest01.adapter.ProductAdapter
import com.example.adity_05_rest01.databinding.ActivityProductBinding
import com.example.adity_05_rest01.databinding.DialogProductDetailsBinding
import com.example.adity_05_rest01.model.Product
import com.example.adity_05_rest01.network.RetrofitInstance
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class ProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductBinding
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.btnRetry.setOnClickListener {
            loadProducts()
        }

        binding.btnRefresh.setOnClickListener {
            // Scroll to top
            binding.rvProducts.smoothScrollToPosition(0)
            // Reload data
            loadProducts()
        }

        loadProducts()
    }

    private fun setupRecyclerView() {

        productAdapter = ProductAdapter(emptyList()) { product ->
            showProductDetailDialog(product)
        }

        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@ProductActivity)
            adapter = productAdapter
            setHasFixedSize(true)
        }
    }

    private fun showProductDetailDialog(product: Product) {
        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogProductDetailsBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.apply {
            tvDetailTitle.text = product.title
            tvDetailCategory.text = product.category.name
            tvDetailPrice.text = "$${product.price}"
            tvDetailDesc.text = product.description

            // Clean image URLs (some API responses have extra brackets/quotes)
            val cleanImages = product.images.map { 
                it.trim().removePrefix("[").removeSuffix("]").replace("\"", "") 
            }
            
            val imageViews = listOf(ivDetail1, ivDetail2, ivDetail3)
            
            imageViews.forEachIndexed { index, imageView ->
                if (index < cleanImages.size) {
                    imageView.visibility = View.VISIBLE
                    com.bumptech.glide.Glide.with(this@ProductActivity)
                        .load(cleanImages[index])
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(imageView)
                } else {
                    imageView.visibility = View.GONE
                }
            }

            btnCloseDetail.setOnClickListener {
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun loadProducts() {

        if (!isInternetAvailable()) {
            showError("No internet connection")
            return
        }

        showLoading()

        lifecycleScope.launch {

            try {

                val products = RetrofitInstance.api.getProducts()

                if (products.isNotEmpty()) {

                    productAdapter.updateProducts(products)

                    binding.tvProductCount.text =
                        "${products.size} products available"

                    showProducts()

                } else {

                    showError("No products found")

                }

            } catch (e: Exception) {

                showError("Unable to load products")

                Toast.makeText(
                    this@ProductActivity,
                    "Something went wrong. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showLoading() {

        binding.loadingLayout.visibility = View.VISIBLE
        binding.rvProducts.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    private fun showProducts() {

        binding.loadingLayout.visibility = View.GONE
        binding.rvProducts.visibility = View.VISIBLE
        binding.errorLayout.visibility = View.GONE
    }

    private fun showError(message: String) {

        binding.loadingLayout.visibility = View.GONE
        binding.rvProducts.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE

        binding.tvErrorMessage.text = message
    }

    private fun isInternetAvailable(): Boolean {

        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE)
                    as ConnectivityManager

        val network =
            connectivityManager.activeNetwork
                ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        )
    }
}