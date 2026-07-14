package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivAvatar: View
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var btnLogout: Button

    // 头像选项：8种颜色 + 6张自定义图片
    private val avatarItems = listOf(
        "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
        "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F",
        "avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5", "avatar_6"
    )

    private var currentAvatar = "#9370DB"
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        UserManager.init(this)
        currentUser = UserManager.getCurrentUser()

        ivAvatar = findViewById(R.id.ivAvatar)
        tvUsername = findViewById(R.id.tvUsername)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        btnLogout = findViewById(R.id.btnLogout)

        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)
        val layoutChangeAvatar = findViewById<LinearLayout>(R.id.layoutChangeAvatar)
        val layoutEditInfo = findViewById<LinearLayout>(R.id.layoutEditInfo)
        val layoutAddress = findViewById<LinearLayout>(R.id.layoutAddress)
        val layoutContacts = findViewById<LinearLayout>(R.id.layoutContacts)
        val layoutAccountBook = findViewById<LinearLayout>(R.id.layoutAccountBook)

        navHome.setOnClickListener { finish() }

        layoutChangeAvatar.setOnClickListener { showAvatarSelectDialog() }
        layoutEditInfo.setOnClickListener { showEditInfoDialog() }
        layoutAddress.setOnClickListener { startActivity(Intent(this, AddressActivity::class.java)) }
        layoutContacts.setOnClickListener { startActivity(Intent(this, ContactsActivity::class.java)) }
        layoutAccountBook.setOnClickListener { startActivity(Intent(this, AccountBookActivity::class.java)) }

        findViewById<ImageView>(R.id.ivBackProfile).setOnClickListener { finish() }

        btnLogout.setOnClickListener {
            UserManager.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        updateUI()
    }

    private fun updateUI() {
        if (currentAvatar.startsWith("#")) {
            // 颜色头像
            ivAvatar.setBackgroundColor(android.graphics.Color.parseColor(currentAvatar))
        } else {
            // 图片头像：通过资源名获取 ID
            val resId = resources.getIdentifier(currentAvatar, "drawable", packageName)
            if (resId != 0) ivAvatar.setBackgroundResource(resId)
        }

        currentUser?.let {
            tvUsername.text = it.username
            tvEmail.text = if (it.email.isNotEmpty()) it.email else "未设置邮箱"
            tvPhone.text = if (it.phone.isNotEmpty()) it.phone else "未设置手机号"
        }
    }

    private fun showAvatarSelectDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_avatar_select, null)
        val gridView = dialogView.findViewById<GridView>(R.id.gridViewAvatars)

        val adapter = AvatarAdapter(this, avatarItems)
        gridView.adapter = adapter

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        gridView.onItemClickListener = object : AdapterView.OnItemClickListener {
            override fun onItemClick(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                currentAvatar = avatarItems[position]
                updateUI()
                Toast.makeText(this@ProfileActivity, "头像已更换", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun showEditInfoDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_info, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etEditUsername)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEditEmail)
        val etPhone = dialogView.findViewById<EditText>(R.id.etEditPhone)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveInfo)

        currentUser?.let {
            etUsername.setText(it.username)
            etEmail.setText(it.email)
            etPhone.setText(it.phone)
            etUsername.isEnabled = false
        }

        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val newEmail = etEmail.text.toString().trim()
            val newPhone = etPhone.text.toString().trim()
            currentUser?.let {
                val updatedUser = it.copy(email = newEmail, phone = newPhone)
                UserManager.updateUser(updatedUser)
                currentUser = updatedUser
                updateUI()
                Toast.makeText(this, "信息已更新", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        dialog.show()
    }
}
