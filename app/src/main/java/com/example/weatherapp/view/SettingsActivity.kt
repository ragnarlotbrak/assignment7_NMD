package com.example.weatherapp.view

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.LinearLayout

class SettingsActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var unitSwitch: Switch
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(16, 16, 16, 16)

        unitSwitch = Switch(this)
        unitSwitch.text = "Use Celsius"
        unitSwitch.isChecked = true

        saveButton = Button(this)
        saveButton.text = "Save Settings"

        layout.addView(unitSwitch)
        layout.addView(saveButton)

        setContentView(layout)

        sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)

        loadSettings()

        saveButton.setOnClickListener {
            saveSettings()
            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSettings() {
        val isCelsius = sharedPreferences.getBoolean("isCelsius", true)
        unitSwitch.isChecked = isCelsius
    }

    private fun saveSettings() {
        val editor = sharedPreferences.edit()
        editor.putBoolean("isCelsius", unitSwitch.isChecked)
        editor.apply()
    }
}