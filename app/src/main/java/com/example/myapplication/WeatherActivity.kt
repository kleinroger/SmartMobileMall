package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.zip.GZIPInputStream

class WeatherActivity : AppCompatActivity() {

    private val apiHost = "jy62b8g39w.re.qweatherapi.com"
    private val apiKey = "2115e34f00e74492938c3417e9d275c7"

    // 常用城市 ID 映射（和风天气 Location ID）
    private val cityIdMap = mapOf(
        "北京" to "101010100", "上海" to "101020100", "广州" to "101280101",
        "深圳" to "101280601", "杭州" to "101210101", "成都" to "101270101",
        "武汉" to "101200101", "南京" to "101190101", "重庆" to "101040100",
        "西安" to "101110101", "天津" to "101030100", "苏州" to "101190201",
        "长沙" to "101250101", "郑州" to "101180101", "东莞" to "101281601",
        "青岛" to "101120201", "沈阳" to "101070101", "宁波" to "101210401",
        "昆明" to "101290101", "大连" to "101070201", "厦门" to "101230201",
        "合肥" to "101220101", "佛山" to "101280301", "福州" to "101230101",
        "哈尔滨" to "101050101", "济南" to "101120101", "温州" to "101210701",
        "长春" to "101060101", "石家庄" to "101090101", "南宁" to "101300101",
        "贵阳" to "101260101", "南昌" to "101240101", "太原" to "101100101",
        "海口" to "101310101", "兰州" to "101160101", "乌鲁木齐" to "101130101",
        "呼和浩特" to "101080101", "银川" to "101170101", "西宁" to "101150101",
        "拉萨" to "101140101", "宜宾" to "101271101", "台北" to "101340101", "香港" to "101320101",
        "澳门" to "101330101"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        val ivBack = findViewById<ImageView>(R.id.ivBackWeather)
        val etCity = findViewById<EditText>(R.id.etCity)
        val btnSearch = findViewById<Button>(R.id.btnSearchWeather)
        val layoutResult = findViewById<LinearLayout>(R.id.layoutWeatherResult)
        val tvCityName = findViewById<TextView>(R.id.tvCityName)
        val tvTemperature = findViewById<TextView>(R.id.tvTemperature)
        val tvWeatherDesc = findViewById<TextView>(R.id.tvWeatherDesc)
        val tvHumidity = findViewById<TextView>(R.id.tvHumidity)
        val tvWindSpeed = findViewById<TextView>(R.id.tvWindSpeed)
        val tvFeelsLike = findViewById<TextView>(R.id.tvFeelsLike)
        val layoutForecast = findViewById<LinearLayout>(R.id.layoutForecast)
        val layoutForecastDays = findViewById<LinearLayout>(R.id.layoutForecastDays)
        val tvError = findViewById<TextView>(R.id.tvWeatherError)
        val tvLoading = findViewById<TextView>(R.id.tvWeatherLoading)

        ivBack.setOnClickListener { finish() }

        btnSearch.setOnClickListener {
            val city = etCity.text.toString().trim()
            if (city.isEmpty()) {
                Toast.makeText(this, "请输入城市名称", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            fetchWeather(city, layoutResult, tvCityName, tvTemperature, tvWeatherDesc,
                tvHumidity, tvWindSpeed, tvFeelsLike,
                layoutForecast, layoutForecastDays, tvError, tvLoading)
        }
    }

    private fun fetchWeather(
        city: String,
        layoutResult: LinearLayout,
        tvCityName: TextView, tvTemperature: TextView, tvWeatherDesc: TextView,
        tvHumidity: TextView, tvWindSpeed: TextView, tvFeelsLike: TextView,
        layoutForecast: LinearLayout, layoutForecastDays: LinearLayout,
        tvError: TextView, tvLoading: TextView
    ) {
        tvLoading.text = "查询中..."
        layoutResult.visibility = LinearLayout.GONE
        tvError.visibility = LinearLayout.GONE

        Thread {
            try {
                // 1. 通过本地映射获取城市 ID
                val locationId = getCityId(city)
                    ?: throw Exception("未找到该城市，支持中文城市名（如北京、上海）")

                // 2. 实时天气
                val nowJson = fetchApi(
                    "https://$apiHost/v7/weather/now?location=$locationId"
                )
                val now = nowJson.getJSONObject("now")
                if (nowJson.optString("code") != "200") {
                    throw Exception("天气接口返回错误")
                }

                val tempC = now.getString("temp")
                val weatherText = now.getString("text")
                val humidity = now.getString("humidity")
                val windSpeed = now.getString("windSpeed")
                val feelsLike = now.getString("feelsLike")
                val windDir = now.getString("windDir")

                // 3. 3天预报
                val forecastJson = fetchApi(
                    "https://$apiHost/v7/weather/3d?location=$locationId"
                )
                val dailyArray = forecastJson.optJSONArray("daily")
                val forecastDays = mutableListOf<ForecastDay>()
                if (dailyArray != null) {
                    for (i in 0 until dailyArray.length()) {
                        val day = dailyArray.getJSONObject(i)
                        forecastDays.add(ForecastDay(
                            date = day.getString("fxDate"),
                            tempMax = day.getString("tempMax"),
                            tempMin = day.getString("tempMin"),
                            textDay = day.getString("textDay")
                        ))
                    }
                }

                runOnUiThread {
                    tvCityName.text = city
                    tvTemperature.text = "${tempC}\u00B0C"
                    tvWeatherDesc.text = weatherText
                    tvHumidity.text = "${humidity}%"
                    tvWindSpeed.text = "${windSpeed} km/h $windDir"
                    tvFeelsLike.text = "${feelsLike}\u00B0C"
                    layoutResult.visibility = LinearLayout.VISIBLE
                    tvLoading.text = "输入城市名开始查询"

                    if (forecastDays.isNotEmpty()) {
                        layoutForecastDays.removeAllViews()
                        val inflater = LayoutInflater.from(this@WeatherActivity)
                        val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
                        val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                        for ((i, day) in forecastDays.withIndex()) {
                            val card = inflater.inflate(
                                R.layout.item_forecast, layoutForecastDays, false
                            )
                            val tvDate = card.findViewById<TextView>(R.id.tvForecastDate)
                            val tvTemp = card.findViewById<TextView>(R.id.tvForecastTemp)
                            val tvText = card.findViewById<TextView>(R.id.tvForecastText)

                            val label = if (i == 0) "今天" else {
                                try {
                                    sdf.format(dateParser.parse(day.date)!!)
                                } catch (_: Exception) {
                                    day.date.takeLast(5)
                                }
                            }
                            tvDate.text = label
                            tvTemp.text = "${day.tempMin}\u00B0/${day.tempMax}\u00B0"
                            tvText.text = day.textDay

                            layoutForecastDays.addView(card)
                        }
                        layoutForecast.visibility = LinearLayout.VISIBLE
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    tvError.text = "查询失败: ${e.localizedMessage ?: "未知错误"}"
                    tvError.visibility = LinearLayout.VISIBLE
                    tvLoading.text = "输入城市名开始查询"
                    e.printStackTrace()
                }
            }
        }.start()
    }

    /** 通过本地城市名映射获取 Location ID */
    private fun getCityId(city: String): String? {
        // 精确匹配
        cityIdMap[city]?.let { return it }
        // 模糊匹配（输入"四川"匹配到"成都"）
        for ((key, id) in cityIdMap) {
            if (city.contains(key) || key.contains(city)) {
                return id
            }
        }
        return null
    }

    /** 发起 HTTP GET 请求（Header 认证 + Gzip 解压） */
    private fun fetchApi(urlString: String): JSONObject {
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.requestMethod = "GET"
        conn.setRequestProperty("X-QW-Api-Key", apiKey)
        conn.setRequestProperty("Accept-Encoding", "gzip")

        val inputStream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
            GZIPInputStream(conn.inputStream)
        } else {
            conn.inputStream
        }
        val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
        val response = reader.readText()
        reader.close()
        return JSONObject(response)
    }

    data class ForecastDay(
        val date: String, val tempMax: String,
        val tempMin: String, val textDay: String
    )
}
