package com.example.myapplication

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int
) {
    var quantity: Int = 0
}
