package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ProductManager {
    private const val PREFS_NAME = "ProductPrefs"
    private const val KEY_PRODUCTS = "products"
    
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    
    private val defaultProducts = listOf(
        Product(1, "iPhone12", "Apple iPhone12 256GB 白色 5G全网通手机", 6299),
        Product(2, "Mate30", "华为 HUAWEI Mate30 8GB +256GB 丹霞橙 5G全网通 全面屏手机", 4999),
        Product(3, "小米10", "小米 MI10 8GB+128GB 钛银黑 5G手机 游戏拍照手机", 3999),
        Product(4, "OPPO Reno3", "OPPO Reno3 8GB+128GB 蓝色星夜 5G手机 拍照游戏手机", 2999)
    )
    
    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedProducts = getProducts()
        if (savedProducts.isEmpty()) {
            saveProducts(defaultProducts)
        }
    }
    
    fun getProducts(): List<Product> {
        val json = sharedPreferences.getString(KEY_PRODUCTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Product>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    fun addProduct(name: String, description: String, price: Int): Product {
        val products = getProducts().toMutableList()
        val maxId = products.maxOfOrNull { it.id } ?: 0
        val newProduct = Product(
            id = maxId + 1,
            name = name,
            description = description,
            price = price
        )
        products.add(newProduct)
        saveProducts(products)
        return newProduct
    }
    
    fun updateProduct(product: Product): Boolean {
        val products = getProducts().toMutableList()
        val index = products.indexOfFirst { it.id == product.id }
        if (index != -1) {
            products[index] = product
            saveProducts(products)
            return true
        }
        return false
    }
    
    fun deleteProduct(productId: Int): Boolean {
        val products = getProducts().toMutableList()
        val removed = products.removeIf { it.id == productId }
        if (removed) {
            saveProducts(products)
        }
        return removed
    }
    
    fun getProductById(productId: Int): Product? {
        return getProducts().find { it.id == productId }
    }
    
    private fun saveProducts(products: List<Product>) {
        val json = gson.toJson(products)
        sharedPreferences.edit().putString(KEY_PRODUCTS, json).apply()
    }
    
    fun clearAllProducts() {
        sharedPreferences.edit().remove(KEY_PRODUCTS).apply()
    }
}
