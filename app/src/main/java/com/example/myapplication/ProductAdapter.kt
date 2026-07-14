package com.example.myapplication

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class ProductAdapter(
    private val context: Context,
    private val products: List<Product>
) : BaseAdapter() {

    private val productImageResources = listOf(
        R.drawable.phone_iphone,
        R.drawable.phone_mate,
        R.drawable.phone_xiaomi,
        R.drawable.phone_oppo
    )

    override fun getCount(): Int = products.size
    override fun getItem(position: Int): Any = products[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val product = products[position]
        val imageIndex = (product.id - 1) % productImageResources.size
        holder.ivImage.setImageResource(productImageResources[imageIndex])
        holder.tvName.text = product.name
        holder.tvPrice.text = product.price.toString()

        holder.btnAddToCart.setOnClickListener {
            ShoppingCartManager.addProduct(product)
            Toast.makeText(context, "已添加${product.name}到购物车", Toast.LENGTH_SHORT).show()
            if (context is HomeActivity) {
                context.updateCartCount()
            }
        }

        return view
    }

    private class ViewHolder(view: View) {
        val ivImage: ImageView = view.findViewById(R.id.ivProductImage)
        val tvName: TextView = view.findViewById(R.id.tvProductName)
        val tvPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val btnAddToCart: Button = view.findViewById(R.id.btnAddToCart)
    }
}
