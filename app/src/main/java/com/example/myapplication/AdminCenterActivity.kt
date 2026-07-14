package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

data class AdminModule(
    val name: String,
    val iconColor: String,
    val action: () -> Unit
)

class AdminCenterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_center)

        val gvAdminModules = findViewById<GridView>(R.id.gvAdminModules)
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navAdmin = findViewById<LinearLayout>(R.id.navAdmin)
       val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        val ivBackAdmin = findViewById<ImageView>(R.id.ivBackAdmin)
        ivBackAdmin.setOnClickListener { finish() }

       val modules = listOf(
            AdminModule("用户管理", "#4CAF50") {
                val intent = Intent(this, UserManagementActivity::class.java)
                startActivity(intent)
            },
            AdminModule("商品管理", "#2196F3") {
                val intent = Intent(this, ProductManagementActivity::class.java)
                startActivity(intent)
            },
            AdminModule("订单管理", "#FF9800") {
                Toast.makeText(this, "订单管理功能开发中", Toast.LENGTH_SHORT).show()
            },
            AdminModule("数据统计", "#9C27B0") {
                Toast.makeText(this, "数据统计功能开发中", Toast.LENGTH_SHORT).show()
            }
        )

        val adapter = AdminModuleAdapter(modules)
        gvAdminModules.adapter = adapter

        gvAdminModules.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            modules[position].action()
        }

        // 底部导航
        navHome.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile)
            selectNav(navHome, true)
            finish()
        }

        navAdmin.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile)
            selectNav(navAdmin, true)
        }

        navProfile.setOnClickListener {
            resetNavSelection(navHome, navAdmin, navProfile)
            selectNav(navProfile, true)
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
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
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navAdmin = findViewById<LinearLayout>(R.id.navAdmin)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        resetNavSelection(navHome, navAdmin, navProfile)
        selectNav(navAdmin, true)
    }

    inner class AdminModuleAdapter(private val modules: List<AdminModule>) : BaseAdapter() {

        override fun getCount(): Int = modules.size

        override fun getItem(position: Int): Any = modules[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@AdminCenterActivity)
                .inflate(R.layout.item_admin_module, parent, false)

            val module = modules[position]
            val tvModuleName = view.findViewById<TextView>(R.id.tvModuleName)
            val vModuleIcon = view.findViewById<View>(R.id.vModuleIcon)

            tvModuleName.text = module.name
            vModuleIcon.setBackgroundColor(android.graphics.Color.parseColor(module.iconColor))

            return view
        }
    }
}
