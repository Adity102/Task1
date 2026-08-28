package com.example.adity_05_rest01.model

data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val images: List<String>,
    val category: Category
)

data class Category(
    val id: Int,
    val name: String,
    val image: String
)