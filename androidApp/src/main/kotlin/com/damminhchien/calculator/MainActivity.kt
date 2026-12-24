package com.damminhchien.calculator

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val settings = store("settings")
        val calculator = store("calculator")
        val device = AndroidDevice(this)
        setContent { App(settings, calculator, device) }
    }

    private fun store(name: String) = PreferencesStore(getSharedPreferences(name, Context.MODE_PRIVATE))
}
