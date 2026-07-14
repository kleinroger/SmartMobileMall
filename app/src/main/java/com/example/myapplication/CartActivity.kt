package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CartActivity : AppCompatActivity() {

    private lateinit var cartAdapter: CartAdapter
    private lateinit var tvTotalPrice: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        TransactionManager.init(this)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val lvCartItems = findViewById<ListView>(R.id.lvCartItems)
        tvTotalPrice = findViewById<TextView>(R.id.tvTotalPrice)
        val btnClearCart = findViewById<Button>(R.id.btnClearCart)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)

        cartAdapter = CartAdapter()
        lvCartItems.adapter = cartAdapter
        updateTotalPrice()

        ivBack.setOnClickListener { finish() }

        btnClearCart.setOnClickListener {
            ShoppingCartManager.clearCart()
            cartAdapter.refreshData()
            updateTotalPrice()
            Toast.makeText(this, "购物车已清空", Toast.LENGTH_SHORT).show()
        }

        btnCheckout.setOnClickListener {
            val cartItems = ShoppingCartManager.getCartItems()
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "购物车为空", Toast.LENGTH_SHORT).show()
            } else {
                val totalPrice = ShoppingCartManager.getTotalPrice()
                val productNames = cartItems.joinToString(", ") { it.name }

                TransactionManager.addTransaction(
                    type = "expense", category = "购物",
                    amount = totalPrice.toDouble(),
                    description = "购买商品：$productNames", isAuto = true
                )

                Toast.makeText(this, "结算成功！共 $totalPrice 元，已自动记账", Toast.LENGTH_SHORT).show()
                ShoppingCartManager.clearCart()
                cartAdapter.refreshData()
                updateTotalPrice()
            }
        }
    }

    private fun updateTotalPrice() {
        tvTotalPrice.text = ShoppingCartManager.getTotalPrice().toString()
    }

    inner class CartAdapter : BaseAdapter() {

        private var cartItems = ShoppingCartManager.getCartItems()

        fun refreshData() {
            cartItems = ShoppingCartManager.getCartItems()
            notifyDataSetChanged()
        }

        override fun getCount(): Int = cartItems.size
        override fun getItem(position: Int): Any = cartItems[position]
        override fun getItemId(position: Int): Long = cartItems[position].id.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view: View
            val holder: CartViewHolder

            if (convertView == null) {
                view = LayoutInflater.from(this@CartActivity)
                    .inflate(R.layout.item_cart, parent, false)
                holder = CartViewHolder(view)
                view.tag = holder
            } else {
                view = convertView
                holder = view.tag as CartViewHolder
            }

            val product = cartItems[position]

            val imageResId = when (product.id) {
                1 -> resources.getIdentifier("phone_iphone", "drawable", packageName)
                2 -> resources.getIdentifier("phone_mate", "drawable", packageName)
                3 -> resources.getIdentifier("phone_xiaomi", "drawable", packageName)
                4 -> resources.getIdentifier("phone_oppo", "drawable", packageName)
                else -> android.R.drawable.ic_menu_gallery
            }
            holder.ivImage.setImageResource(imageResId)
            holder.tvName.text = product.name
            holder.tvDesc.text = product.description
            holder.tvQuantity.text = product.quantity.toString()
            holder.tvPrice.text = product.price.toString()
            holder.tvTotal.text = (product.price * product.quantity).toString()

            holder.btnDecrease.setOnClickListener {
                ShoppingCartManager.decrementQuantity(product.id)
                refreshData()
                updateTotalPrice()
            }

            holder.btnIncrease.setOnClickListener {
                ShoppingCartManager.incrementQuantity(product.id)
                refreshData()
                updateTotalPrice()
            }

            return view
        }
    }
}

private class CartViewHolder(view: View) {
    val ivImage: ImageView = view.findViewById(R.id.ivCartProductImage)
    val tvName: TextView = view.findViewById(R.id.tvCartProductName)
    val tvDesc: TextView = view.findViewById(R.id.tvCartProductDescription)
    val tvQuantity: TextView = view.findViewById(R.id.tvCartQuantity)
    val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
    val tvTotal: TextView = view.findViewById(R.id.tvCartTotalPrice)
    val btnDecrease: Button = view.findViewById(R.id.btnDecrease)
    val btnIncrease: Button = view.findViewById(R.id.btnIncrease)
}
