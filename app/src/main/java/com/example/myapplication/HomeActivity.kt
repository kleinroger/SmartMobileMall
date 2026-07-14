package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class HomeActivity : AppCompatActivity() {

    private lateinit var tvCartCount: TextView
    private lateinit var gvProducts: GridView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private var isAdmin = false
    private var allProducts: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        UserManager.init(this)
        ProductManager.init(this)
        val currentUser = UserManager.getCurrentUser()
        isAdmin = currentUser?.isAdmin == true

       gvProducts = findViewById(R.id.gvProducts)
       val ivCart = findViewById<ImageView>(R.id.ivCart)
        val ivBackHome = findViewById<ImageView>(R.id.ivBackHome)
       tvCartCount = findViewById(R.id.tvCartCount)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navAdmin = findViewById<LinearLayout>(R.id.navAdmin)
       val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        val navWeather = findViewById<LinearLayout>(R.id.navWeather)
        val navNews = findViewById<LinearLayout>(R.id.navNews)

       // 如果是管理员，显示管理导航
        if (isAdmin) {
            navAdmin.visibility = LinearLayout.VISIBLE
        }

        // 设置商品适配器
        updateProducts()

        // 搜索功能
        btnSearch.setOnClickListener {
            performSearch()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                performSearch()
            }
        })

       // 购物车图标点击事件
       ivCart.setOnClickListener {
           val intent = Intent(this, CartActivity::class.java)
           startActivity(intent)
       }

        // 返回按钮（退出登录）
        ivBackHome.setOnClickListener {
            UserManager.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

       // 底部导航
       navHome.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
           selectNav(navHome, true)
       }

       navAdmin.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
           selectNav(navAdmin, true)
           val intent = Intent(this, AdminCenterActivity::class.java)
           startActivity(intent)
       }

       navProfile.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
           selectNav(navProfile, true)
           val intent = Intent(this, ProfileActivity::class.java)
           startActivity(intent)
       }

        navWeather.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
            selectNav(navWeather, true)
            val intent = Intent(this, WeatherActivity::class.java)
            startActivity(intent)
        }

        navNews.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
            selectNav(navNews, true)
            val intent = Intent(this, NewsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateProducts() {
        allProducts = ProductManager.getProducts()
        val adapter = ProductAdapter(this, allProducts)
        gvProducts.adapter = adapter
    }

    private fun performSearch() {
        val searchText = etSearch.text.toString().trim().lowercase()
        
        val filteredProducts = if (searchText.isEmpty()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.name.lowercase().contains(searchText) ||
                product.description.lowercase().contains(searchText)
            }
        }

        val adapter = ProductAdapter(this, filteredProducts)
        gvProducts.adapter = adapter
    }

    private fun resetNavSelection(vararg navs: LinearLayout) {
        navs.forEach { nav ->
            selectNav(nav, false)
        }
    }

    private fun selectNav(nav: LinearLayout, selected: Boolean) {
        val purple500 = ContextCompat.getColor(this, R.color.purple_500)
        val gray = ContextCompat.getColor(this, R.color.gray)
        val lightPurple = ContextCompat.getColor(this, R.color.light_purple)
        val white = ContextCompat.getColor(this, R.color.white)

        val view = nav.getChildAt(0) as View
        val text = nav.getChildAt(1) as TextView

        if (selected) {
            nav.setBackgroundColor(lightPurple)
            view.setBackgroundColor(purple500)
            text.setTextColor(purple500)
        } else {
            nav.setBackgroundColor(white)
            view.setBackgroundColor(gray)
            text.setTextColor(gray)
        }
    }

    override fun onResume() {
        super.onResume()
        updateProducts()
        updateCartCount()
        // 返回时重置导航选中状态
       val navHome = findViewById<LinearLayout>(R.id.navHome)
       val navAdmin = findViewById<LinearLayout>(R.id.navAdmin)
       val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        val navWeather = findViewById<LinearLayout>(R.id.navWeather)
        val navNews = findViewById<LinearLayout>(R.id.navNews)
        resetNavSelection(navHome, navAdmin, navProfile, navWeather, navNews)
       selectNav(navHome, true)
    }

    fun updateCartCount() {
        val count = ShoppingCartManager.getCartSize()
        tvCartCount.text = count.toString()
    }
}
