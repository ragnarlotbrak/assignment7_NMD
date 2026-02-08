package com.example.weatherapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import com.example.weatherapp.storage.FirebaseRepository
import com.example.weatherapp.view.FavoritesActivity
import com.example.weatherapp.view.SettingsActivity
import com.example.weatherapp.view.WeatherActivity

class MainActivity : ComponentActivity() {

    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository.signInAnonymously { success ->
            if (success) {
                Log.d("MainActivity", "Signed in successfully")
            } else {
                Log.e("MainActivity", "Sign in failed")
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 64, 64, 64)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val btnParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 16, 0, 16)
        }

        val weatherButton = Button(this).apply { 
            text = getString(R.string.go_to_weather)
            layoutParams = btnParams
        }
        val settingsButton = Button(this).apply { 
            text = getString(R.string.go_to_settings)
            layoutParams = btnParams
        }
        val favoritesButton = Button(this).apply { 
            text = getString(R.string.go_to_favorites)
            layoutParams = btnParams
        }

        layout.addView(weatherButton)
        layout.addView(settingsButton)
        layout.addView(favoritesButton)

        setContentView(layout)

        weatherButton.setOnClickListener {
            startActivity(Intent(this, WeatherActivity::class.java))
        }

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        favoritesButton.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
    }
}
