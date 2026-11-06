package app.gdt.csgocaseopeningsim

import android.os.Build

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import android.content.SharedPreferences

import androidx.compose.material3.MaterialTheme

import androidx.activity.SystemBarStyle
import android.graphics.Color

import app.gdt.csgocaseopeningsim.ui.AppMain

class ActivityMain : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // so that the image background covers the entirety of the phone

        enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false

        setContent {
            MaterialTheme {
                AppMain(getSharedPreferences("app", MODE_PRIVATE))
            }
        }
    }
}
