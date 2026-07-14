package com.example.myapplication

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class ContactAdapter(
    private val context: Context,
    private var contacts: List<Contact>,
    private val onDelete: (Contact) -> Unit
) : BaseAdapter() {

    fun updateData(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    override fun getCount(): Int = contacts.size

    override fun getItem(position: Int): Any = contacts[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false)

        val contact = contacts[position]

        val viewAvatar = view.findViewById<View>(R.id.viewAvatar)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvPhone = view.findViewById<TextView>(R.id.tvPhone)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val ivDelete = view.findViewById<ImageView>(R.id.ivDelete)

        // 设置头像颜色
        val colors = arrayOf("#9370DB", "#FF6B6B", "#4ECDC4", "#FFE66D", "#45B7D1")
        viewAvatar.setBackgroundColor(android.graphics.Color.parseColor(colors[position % colors.size]))

        tvName.text = contact.name
        tvPhone.text = contact.phone
        tvEmail.text = contact.email

        ivDelete.setOnClickListener {
            onDelete(contact)
        }

        return view
    }
}
