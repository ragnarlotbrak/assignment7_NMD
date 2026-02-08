package com.example.weatherapp.view

import android.content.SharedPreferences
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class WeatherActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var temperatureTextView: TextView
    private lateinit var cityNameTextView: TextView
    private lateinit var detailsTextView: TextView
    private lateinit var cityInput: EditText
    private lateinit var searchButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        cityInput = EditText(this).apply {
            hint = "Enter city name"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        searchButton = Button(this).apply {
            text = "Search"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        cityNameTextView = TextView(this).apply {
            textSize = 28f
            setPadding(0, 32, 0, 8)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }
        
        temperatureTextView = TextView(this).apply {
            textSize = 22f
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }

        detailsTextView = TextView(this).apply {
            textSize = 16f
            setPadding(0, 16, 0, 0)
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }

        layout.addView(cityInput)
        layout.addView(searchButton)
        layout.addView(cityNameTextView)
        layout.addView(temperatureTextView)
        layout.addView(detailsTextView)

        setContentView(layout)

        sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)

        searchButton.setOnClickListener {
            val city = cityInput.text.toString().trim()
            if (city.isNotEmpty()) {
                loadWeatherData(city)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadWeatherData(city: String) {
        val isCelsius = sharedPreferences.getBoolean("isCelsius", true)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        apiService.getWeather(city, "2dea0604714d1328815a8892dd3eef44", "metric")
            .enqueue(object : Callback<WeatherResponse> {
                override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            val temp = if (isCelsius) "${it.main.temp} °C" else "${(it.main.temp * 9/5) + 32} °F"
                            cityNameTextView.text = it.name
                            temperatureTextView.text = temp
                            detailsTextView.text = "Humidity: ${it.main.humidity}%\nWind: ${it.wind.speed} m/s"
                        }
                    } else {
                        Toast.makeText(this@WeatherActivity, "City not found", Toast.LENGTH_SHORT).show()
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
        @Query("APPID") appId: String,
        @Query("units") units: String = "metric"
    ): Call<WeatherResponse>
}

data class WeatherResponse(
    val name: String,
    val main: MainData,
    val wind: WindData
)

data class MainData(
    val temp: Double,
    val humidity: Int
)

data class WindData(
    val speed: Double
)
