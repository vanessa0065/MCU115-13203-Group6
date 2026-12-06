package com.example.majorcitytemp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView

    data class CityItem(val displayName: String, val queryName: String)
    data class WeatherResponse(val main: MainData, val name: String)
    data class MainData(val temp: Double, val humidity: Int)

    private val cities = listOf(
        CityItem("台北市 (Taipei)", "Taipei"),
        CityItem("新北市 (New Taipei City)", "New Taipei"),
        CityItem("桃園市 (Taoyuan City)", "Taoyuan"),
        CityItem("新竹市 (Hsinchu City)", "Hsinchu"),
        CityItem("苗栗縣 (Miaoli County)", "Miaoli"),
        CityItem("台中市 (Taichung City)", "Taichung"),
        CityItem("彰化縣 (Changhua County)", "Changhua"),
        CityItem("南投縣 (Nantou County)", "Nantou"),
        CityItem("雲林縣 (Yunlin County / 斗六)", "Douliu"),
        CityItem("嘉義市 (Chiayi City)", "Chiayi"),
        CityItem("台南市 (Tainan City)", "Tainan"),
        CityItem("高雄市 (Kaohsiung City)", "Kaohsiung"),
        CityItem("屏東縣 (Pingtung County)", "Pingtung"),
        CityItem("宜蘭縣 (Yilan County)", "Yilan"),
        CityItem("花蓮縣 (Hualien County)", "Hualien"),
        CityItem("台東縣 (Taitung County)", "Taitung"),
        CityItem("基隆市 (Keelung City)", "Keelung"),
        CityItem("澎湖縣 (Penghu County / 馬公)", "Magong"),
        CityItem("金門縣 (Kinmen County / 金城)", "Jincheng"),
        CityItem("連江縣 (Lianjiang County / 南竿)", "Nangan")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val spinnerCities = findViewById<Spinner>(R.id.spinnerCities)
        val btnGetTemp = findViewById<Button>(R.id.btnGetTemp)
        tvResult = findViewById<TextView>(R.id.tvResult)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cities.map { it.displayName }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCities.adapter = adapter

        btnGetTemp.setOnClickListener {
            val selectedPosition = spinnerCities.selectedItemPosition
            if (selectedPosition in cities.indices) {
                val selectedCity = cities[selectedPosition]
                fetchWeather(selectedCity)
            }
        }
    }

    private fun fetchWeather(cityItem: CityItem) {
        // *** IMPORTANT: REPLACE WITH YOUR OWN OPENWEATHERMAP API KEY ***
        val apiKey = "YOUR_API_KEY"
        val encodedCity = URLEncoder.encode(cityItem.queryName, "UTF-8")
        val url = "https://api.openweathermap.org/data/2.5/weather?q=$encodedCity&units=metric&appid=$apiKey"

        val client = OkHttpClient()
        val tvResult = findViewById<TextView>(R.id.tvResult)

        tvResult.text = "正在查詢 ${cityItem.displayName} 天氣..."

        // Network operations must run on a background thread (Dispatchers.IO)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Create the Request (Defaults to GET method)
                val request = Request.Builder()
                    .url(url)
                    .build()

                // Execute the request
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val responseData = response.body?.string()

                    if (responseData != null) {
                        // Parse JSON using Gson
                        val gson = Gson()
                        val weatherData = gson.fromJson(responseData, WeatherResponse::class.java)

                        // Switch back to Main Thread to update UI
                        withContext(Dispatchers.Main) {
                            val resultText = "城市: ${cityItem.displayName}\n" +
                                    "氣溫: ${weatherData.main.temp}°C\n" +
                                    "濕度: ${weatherData.main.humidity}%"
                            tvResult.text = resultText
                            showAlertDialog(
                                "Current Weather",
                                resultText
                            )
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        val errorText = "Failed to get data. Code: ${response.code}"
                        tvResult.text = errorText
                        showAlertDialog("Error", errorText)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    val errorText = "Network error: ${e.message}"
                    tvResult.text = errorText
                    showAlertDialog("Error", errorText)
                }
            }
        }
    }

    private fun showAlertDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}
