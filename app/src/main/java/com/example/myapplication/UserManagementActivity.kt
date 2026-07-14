package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.UUID

class UserManagementActivity : AppCompatActivity() {

    private lateinit var btnBack: Button
    private lateinit var btnAddUser: Button
    private lateinit var lvUsers: ListView
    private lateinit var userAdapter: UserAdapter
    private var userList = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        UserManager.init(this)

        btnBack = findViewById(R.id.btnBack)
        btnAddUser = findViewById(R.id.btnAddUser)
        lvUsers = findViewById(R.id.lvUsers)

        loadUsers()

        userAdapter = UserAdapter(userList)
        lvUsers.adapter = userAdapter

        btnBack.setOnClickListener {
            finish()
        }

        btnAddUser.setOnClickListener {
            showUserEditDialog(null)
        }
    }

    private fun loadUsers() {
        userList.clear()
        userList.addAll(UserManager.getUsers())
    }

    private fun refreshUserList() {
        loadUsers()
        userAdapter.notifyDataSetChanged()
    }

    private fun showUserEditDialog(user: User?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user_edit, null)
        val tvDialogTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEmail)
        val etPhone = dialogView.findViewById<EditText>(R.id.etPhone)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)

        if (user != null) {
            tvDialogTitle.text = "编辑用户"
            etUsername.setText(user.username)
            etPassword.setText(user.password)
            etEmail.setText(user.email)
            etPhone.setText(user.phone)
            etUsername.isEnabled = false
        } else {
            tvDialogTitle.text = "添加用户"
            etUsername.isEnabled = true
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "用户名和密码不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (user != null) {
                val updatedUser = user.copy(
                    password = password,
                    email = email,
                    phone = phone
                )
                UserManager.updateUser(updatedUser)
                Toast.makeText(this, "用户更新成功", Toast.LENGTH_SHORT).show()
            } else {
                if (UserManager.getUserByUsername(username) != null) {
                    Toast.makeText(this, "用户名已存在", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val newUser = User(
                    id = UUID.randomUUID().toString(),
                    username = username,
                    password = password,
                    email = email,
                    phone = phone,
                    isAdmin = false
                )
                UserManager.addUser(newUser)
                Toast.makeText(this, "用户添加成功", Toast.LENGTH_SHORT).show()
            }

            refreshUserList()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDeleteConfirmDialog(user: User) {
        if (user.isAdmin) {
            Toast.makeText(this, "不能删除管理员账号", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("确认删除")
            .setMessage("确定要删除用户 \"${user.username}\" 吗？")
            .setPositiveButton("删除") { _, _ ->
                UserManager.deleteUser(user.id)
                refreshUserList()
                Toast.makeText(this, "用户删除成功", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    inner class UserAdapter(private val users: List<User>) : BaseAdapter() {

        private val avatarColors = listOf(
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
            "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"
        )

        override fun getCount(): Int = users.size

        override fun getItem(position: Int): Any = users[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@UserManagementActivity)
                .inflate(R.layout.item_user, parent, false)

            val user = users[position]
            val vUserAvatar = view.findViewById<View>(R.id.vUserAvatar)
            val tvUsername = view.findViewById<TextView>(R.id.tvUsername)
            val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
            val tvPhone = view.findViewById<TextView>(R.id.tvPhone)
            val tvRole = view.findViewById<TextView>(R.id.tvRole)
            val btnEdit = view.findViewById<Button>(R.id.btnEdit)
            val btnDelete = view.findViewById<Button>(R.id.btnDelete)

            vUserAvatar.setBackgroundColor(android.graphics.Color.parseColor(avatarColors[position % avatarColors.size]))
            tvUsername.text = user.username
            tvEmail.text = if (user.email.isNotEmpty()) user.email else "未设置邮箱"
            tvPhone.text = if (user.phone.isNotEmpty()) user.phone else "未设置手机号"
            tvRole.text = if (user.isAdmin) "管理员" else "用户"
            tvRole.setBackgroundColor(
                if (user.isAdmin) android.graphics.Color.parseColor("#FF9800")
                else android.graphics.Color.parseColor("#4CAF50")
            )

            btnEdit.setOnClickListener {
                showUserEditDialog(user)
            }

            btnDelete.setOnClickListener {
                showDeleteConfirmDialog(user)
            }

            return view
        }
    }
}
