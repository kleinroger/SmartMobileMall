package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class ProductManagementActivity : AppCompatActivity() {

    private lateinit var gvProducts: GridView
    private lateinit var btnAddProduct: Button
    private lateinit var adapter: ProductManagementAdapter
    private val productImageResources = listOf(
        R.drawable.phone_iphone, R.drawable.phone_mate,
        R.drawable.phone_xiaomi, R.drawable.phone_oppo
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_management)
        ProductManager.init(this)

        gvProducts = findViewById(R.id.gvProducts)
        btnAddProduct = findViewById(R.id.btnAddProduct)

        updateProductList()
        btnAddProduct.setOnClickListener { showProductEditDialog(null) }

        findViewById<LinearLayout>(R.id.navHome).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.navAdmin).setOnClickListener {
            startActivity(Intent(this, AdminCenterActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateProductList()
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navAdmin = findViewById<LinearLayout>(R.id.navAdmin)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        resetNavSelection(navHome, navAdmin, navProfile)
        selectNav(navAdmin, true)
    }

    private fun updateProductList() {
        adapter = ProductManagementAdapter(ProductManager.getProducts())
        gvProducts.adapter = adapter
    }

    private fun showProductEditDialog(product: Product?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_product_edit, null)
        val tvDialogTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etProductName = dialogView.findViewById<EditText>(R.id.etProductName)
        val etProductDescription = dialogView.findViewById<EditText>(R.id.etProductDescription)
        val etProductPrice = dialogView.findViewById<EditText>(R.id.etProductPrice)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)

        product?.let {
            tvDialogTitle.text = "编辑商品"
            etProductName.setText(it.name)
            etProductDescription.setText(it.description)
            etProductPrice.setText(it.price.toString())
        } ?: run { tvDialogTitle.text = "添加商品" }

        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val name = etProductName.text.toString().trim()
            val description = etProductDescription.text.toString().trim()
            val priceString = etProductPrice.text.toString().trim()
            if (name.isEmpty()) { Toast.makeText(this, "请输入商品名称", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            if (priceString.isEmpty()) { Toast.makeText(this, "请输入商品价格", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            val price = try { priceString.toInt() } catch (_: Exception) {
                Toast.makeText(this, "价格格式不正确", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (product != null) {
                ProductManager.updateProduct(product.copy(name = name, description = description, price = price))
                Toast.makeText(this, "商品更新成功", Toast.LENGTH_SHORT).show()
            } else {
                ProductManager.addProduct(name, description, price)
                Toast.makeText(this, "商品添加成功", Toast.LENGTH_SHORT).show()
            }
            updateProductList(); dialog.dismiss()
        }
        dialog.show()
    }

    private fun showDeleteConfirmDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("确认删除")
            .setMessage("确定要删除商品\"${product.name}\" 吗？")
            .setPositiveButton("删除") { _, _ ->
                ProductManager.deleteProduct(product.id); updateProductList()
                Toast.makeText(this, "商品已删除", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("取消", null).show()
    }

    private fun resetNavSelection(vararg navs: LinearLayout) {
        navs.forEach { nav -> selectNav(nav, false) }
    }
    private fun selectNav(nav: LinearLayout, selected: Boolean) {
        val purple500 = ContextCompat.getColor(this, R.color.purple_500)
        val gray = ContextCompat.getColor(this, R.color.gray)
        val lightPurple = ContextCompat.getColor(this, R.color.light_purple)
        val white = ContextCompat.getColor(this, R.color.white)
        val view = nav.getChildAt(0) as View
        val text = nav.getChildAt(1) as TextView
        if (selected) { nav.setBackgroundColor(lightPurple); view.setBackgroundColor(purple500); text.setTextColor(purple500) }
        else { nav.setBackgroundColor(white); view.setBackgroundColor(gray); text.setTextColor(gray) }
    }

    inner class ProductManagementAdapter(private val products: List<Product>) : BaseAdapter() {
        override fun getCount(): Int = products.size
        override fun getItem(position: Int): Any = products[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view: View
            val holder: ProductViewHolder

            if (convertView == null) {
                view = LayoutInflater.from(this@ProductManagementActivity)
                    .inflate(R.layout.item_product_management, parent, false)
                holder = ProductViewHolder(view)
                view.tag = holder
            } else {
                view = convertView
                holder = view.tag as ProductViewHolder
            }

            val product = products[position]
            val imageIndex = (product.id - 1) % productImageResources.size
            holder.ivImage.setImageResource(productImageResources[imageIndex])
            holder.tvName.text = product.name
            holder.tvDesc.text = product.description
            holder.tvPrice.text = "¥${product.price}"
            holder.btnEdit.setOnClickListener { showProductEditDialog(product) }
            holder.btnDelete.setOnClickListener { showDeleteConfirmDialog(product) }

            return view
        }
    }
}

private class ProductViewHolder(view: View) {
    val ivImage: ImageView = view.findViewById(R.id.ivProductImage)
    val tvName: TextView = view.findViewById(R.id.tvProductName)
    val tvDesc: TextView = view.findViewById(R.id.tvProductDescription)
    val tvPrice: TextView = view.findViewById(R.id.tvProductPrice)
    val btnEdit: Button = view.findViewById(R.id.btnEdit)
    val btnDelete: Button = view.findViewById(R.id.btnDelete)
}
