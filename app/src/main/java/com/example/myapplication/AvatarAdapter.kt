package com.example.myapplication

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView

class AvatarAdapter(
    private val context: Context,
    private val items: List<String>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_avatar, parent, false)

        val avatarView = view.findViewById<ImageView>(R.id.ivAvatarItem)
        val item = items[position]

        if (item.startsWith("#")) {
            // 颜色类：清除图片，设置背景色
            avatarView.setImageDrawable(null)
            avatarView.setBackgroundColor(Color.parseColor(item))
        } else {
            // 图片类：通过资源名获取 ID 并显示
            val resId = context.resources.getIdentifier(item, "drawable", context.packageName)
            if (resId != 0) {
                avatarView.setImageResource(resId)
                avatarView.setBackgroundColor(Color.TRANSPARENT)
            }
        }
        return view
    }
}
