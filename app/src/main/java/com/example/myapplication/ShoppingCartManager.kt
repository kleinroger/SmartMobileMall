package com.example.myapplication

object ShoppingCartManager {
    private val cartItems = mutableListOf<Product>()

    fun addProduct(product: Product) {
        val existingItem = cartItems.find { it.id == product.id }
        if (existingItem != null) {
            existingItem.quantity++
        } else {
            product.quantity = 1
            cartItems.add(product)
        }
    }

    fun removeProduct(productId: Int) {
        cartItems.removeAll { it.id == productId }
    }

    fun incrementQuantity(productId: Int) {
        val item = cartItems.find { it.id == productId }
        item?.quantity = (item?.quantity ?: 0) + 1
    }

    fun decrementQuantity(productId: Int) {
        val item = cartItems.find { it.id == productId }
        if (item != null) {
            if (item.quantity > 1) {
                item.quantity--
            } else {
                cartItems.remove(item)
            }
        }
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun getCartItems(): List<Product> {
        return cartItems.toList()
    }

    fun getCartSize(): Int {
        return cartItems.sumOf { it.quantity }
    }

    fun getTotalPrice(): Int {
        return cartItems.sumOf { it.price * it.quantity }
    }
}
