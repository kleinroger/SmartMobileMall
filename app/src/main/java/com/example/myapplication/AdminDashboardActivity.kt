package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.AdapterView
import android.widget.Button
import android.widget.GridView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var gvAdminModules: GridView
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        UserManager.init(this)

        gvAdminModules = findViewById(R.id.gvAdminModules)
        btnLogout = findViewById(R.id.btnLogout)

        val modules = listOf(
            AdminModule("用户管理", "#4CAF50") {
                val intent = Intent(this, UserManagementActivity::class.java)
                startActivity(intent)
            },
            AdminModule("商品管理", "#2196F3") {
                Toast.makeText(this, "商品管理功能开发中", Toast.LENGTH_SHORT).show()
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

        btnLogout.setOnClickListener {
            UserManager.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    inner class AdminModuleAdapter(private val modules: List<AdminModule>) : BaseAdapter() {

        override fun getCount(): Int = modules.size

        override fun getItem(position: Int): Any = modules[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@AdminDashboardActivity)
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
