package com.example.weatherapp.view

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class WeatherActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var temperatureTextView: TextView
    private lateinit var cityNameTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(16, 16, 16, 16)

        cityNameTextView = TextView(this)
        temperatureTextView = TextView(this)

        layout.addView(cityNameTextView)
        layout.addView(temperatureTextView)

        setContentView(layout)

        sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)

        val isCelsius = sharedPreferences.getBoolean("isCelsius", true)

        loadWeatherData(isCelsius)
    }

    private fun loadWeatherData(isCelsius: Boolean) {
        val city = "London"

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        apiService.getWeather(city, "2dea0604714d1328815a8892dd3eef44").enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful) {
                    val weather = response.body()
                    weather?.let {
                        val temp = if (isCelsius) {
                            "${it.main.temp} °C"
                        } else {
                            "${(it.main.temp * 9/5) + 32} °F"
                        }
                        cityNameTextView.text = it.name
                        temperatureTextView.text = temp
                    }
                } else {
                    Toast.makeText(this@WeatherActivity, "Error fetching data", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                Toast.makeText(this@WeatherActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

interface ApiService {
    @GET("weather")
    fun getWeather(
        @Query("q") city: String,
        @Query("APPID") appId: String
    ): Call<WeatherResponse>
}

data class WeatherResponse(
    val name: String,
    val main: Main
)

data class Main(
    val temp: Double
)