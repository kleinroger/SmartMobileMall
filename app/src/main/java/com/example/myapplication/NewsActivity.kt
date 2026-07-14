package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NewsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news)

        val ivBack = findViewById<ImageView>(R.id.ivBackNews)
        val etQuery = findViewById<EditText>(R.id.etNewsQuery)
        val btnSearch = findViewById<Button>(R.id.btnSearchNews)
        val lvNews = findViewById<ListView>(R.id.lvNews)
        val tvStatus = findViewById<TextView>(R.id.tvNewsStatus)

        ivBack.setOnClickListener { finish() }

        btnSearch.setOnClickListener {
            val query = etQuery.text.toString().trim()
            if (query.isEmpty()) {
                Toast.makeText(this, "Please enter keywords", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            fetchNews(query, lvNews, tvStatus)
        }
    }

   private fun fetchNews(query: String, lvNews: ListView, tvStatus: TextView) {
        tvStatus.text = "Searching..."
       tvStatus.visibility = TextView.VISIBLE

       Thread {
            var newsList = mutableListOf<NewsItem>()
            var errorMsg = "Request failed, check network connection"

            // 尝试多个RSS源
            val rssSources = listOf(
                "https://news.google.com/rss/search?q=$query&hl=zh-CN",
                "https://rss.sina.com.cn/news/allnews/soc.xml"
            )

            try {
                for (rssUrl in rssSources) {
                    try {
                        val encodedUrl = URLEncoder.encode(rssUrl, "UTF-8")
                        val apiUrl = URL("https://api.rss2json.com/v1/api.json?rss_url=$encodedUrl")
                        val conn = apiUrl.openConnection() as HttpURLConnection
                        conn.connectTimeout = 10000
                        conn.readTimeout = 10000
                        conn.requestMethod = "GET"

                        val reader = BufferedReader(InputStreamReader(conn.inputStream))
                        val response = reader.readText()
                        reader.close()

                        val json = JSONObject(response)
                        if (json.optString("status") != "ok") continue

                        val items = json.optJSONArray("items") ?: continue
                        for (i in 0 until items.length()) {
                            val item = items.getJSONObject(i)
                            val title = item.optString("title", "")
                            if (title.isEmpty()) continue
                            val description = item.optString("description", "").replace(Regex("<[^>]*>"), "").trim()
                            val source = item.optString("author", item.optString("source", ""))
                            val pubDate = item.optString("pubDate", "")
                            val link = item.optString("link", "")
                            newsList.add(NewsItem(title, description, source, pubDate, link))
                        }
                        if (newsList.isNotEmpty()) break
                    } catch (_: Exception) { continue }

                    val isBlocked = try {
                        URL("https://wttr.in?format=j1").openConnection().apply {
                            connectTimeout = 5000
                        }.connect().let { false }
                    } catch (_: Exception) { true }

                    errorMsg = if (isBlocked) {
                        "Network appears to be restricted"
                    } else {
                        "RSS service unavailable, try again later"
                    }
                }

            } catch (e: Exception) {
                errorMsg = "Error: ${e.localizedMessage ?: "Unknown error"}"
            }

            runOnUiThread {
                if (newsList.isEmpty()) {
                    tvStatus.text = errorMsg
                } else {
                    tvStatus.visibility = TextView.GONE
                    lvNews.adapter = NewsAdapter(newsList)
                }
            }
       }.start()
   }

    data class NewsItem(
        val title: String,
        val description: String,
        val source: String,
        val pubDate: String,
        val link: String
    )

    inner class NewsAdapter(private val items: List<NewsItem>) : BaseAdapter() {

        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@NewsActivity)
                .inflate(R.layout.item_news, parent, false)

            val item = items[position]

            val tvTitle = view.findViewById<TextView>(R.id.tvNewsTitle)
            val tvDesc = view.findViewById<TextView>(R.id.tvNewsDescription)
            val tvSource = view.findViewById<TextView>(R.id.tvNewsSource)
            val tvDate = view.findViewById<TextView>(R.id.tvNewsDate)

            tvTitle.text = item.title
            tvDesc.text = item.description
            tvSource.text = item.source.ifEmpty { "Unknown source" }

            // Format date
            tvDate.text = try {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                val originalFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val date = originalFormat.parse(item.pubDate)
                sdf.format(date!!)
            } catch (e: Exception) {
                item.pubDate.take(10)
            }

            return view
        }
    }
}
