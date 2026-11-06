package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column

import androidx.compose.material3.Text
import androidx.compose.material3.Button

import androidx.compose.material3.MaterialTheme

import android.content.SharedPreferences
import androidx.core.content.edit

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

@Composable
fun ScreenHome(prefs: SharedPreferences?) {
    var count by remember { mutableIntStateOf(prefs?.getInt("count", 0) ?: 0) }

    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment =   Alignment.CenterHorizontally
    ) {
        Text(  "Home Screen", style = MaterialTheme.typography.headlineLarge, color = Color.White)

        Text("Count: $count", style = MaterialTheme.typography.bodyLarge    , color = Color.White)
        Button({ count++; prefs?.edit { putInt("count", count) } }) { Text("Click me") }
    }
}
