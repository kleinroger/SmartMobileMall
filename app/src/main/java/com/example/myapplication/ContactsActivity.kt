package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ContactsActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var lvContacts: ListView
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: ContactAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val ivAdd = findViewById<ImageView>(R.id.ivAdd)
        etSearch = findViewById(R.id.etSearch)
        lvContacts = findViewById(R.id.lvContacts)
        tvEmpty = findViewById(R.id.tvEmpty)

        // 初始化适配器
        adapter = ContactAdapter(this, ContactManager.getAllContacts()) { contact ->
            ContactManager.deleteContact(contact.id)
            updateContactList()
            Toast.makeText(this, "已删除 ${contact.name}", Toast.LENGTH_SHORT).show()
        }
        lvContacts.adapter = adapter

        // 返回按钮
        ivBack.setOnClickListener {
            finish()
        }

        // 添加联系人
        ivAdd.setOnClickListener {
            val intent = Intent(this, AddContactActivity::class.java)
            startActivity(intent)
        }

        // 搜索功能
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                val filteredContacts = ContactManager.searchContacts(query)
                adapter.updateData(filteredContacts)
                updateEmptyView(filteredContacts.isEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        updateContactList()
    }

    override fun onResume() {
        super.onResume()
        updateContactList()
        etSearch.text.clear()
    }

    private fun updateContactList() {
        val contacts = ContactManager.getAllContacts()
        adapter.updateData(contacts)
        updateEmptyView(contacts.isEmpty())
    }

    private fun updateEmptyView(isEmpty: Boolean) {
        if (isEmpty) {
            lvContacts.visibility = ListView.GONE
            tvEmpty.visibility = TextView.VISIBLE
        } else {
            lvContacts.visibility = ListView.VISIBLE
            tvEmpty.visibility = TextView.GONE
        }
    }
}
