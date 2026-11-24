package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column

import androidx.compose.material3.Text
import androidx.compose.material3.Button

import androidx.compose.foundation.layout.Spacer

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun ScreenHome(prefs: SharedPreferences?) {
    var count by remember { mutableIntStateOf(prefs?.getInt("count", 0) ?: 0) }

    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment =   Alignment.CenterHorizontally
    ) {
        Random(128909);

        Text(  "Home Screen", style = MaterialTheme.typography.headlineLarge, color = Color.White)

        Spacer(Modifier.height(28.dp))

        Text("Count: $count", style = MaterialTheme.typography.bodyLarge    , color = Color.White)

        Button({ count++; prefs?.edit { putInt("count", count) } }) { Text("Click me") }

        Spacer(Modifier.height(6.dp))

        Row (verticalAlignment = Alignment.CenterVertically, modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)) {
            Text("open", style = MaterialTheme.typography.titleMedium)

        }

        Button({ count = 0; prefs?.edit { putInt("count", count) } }) { Text("Reset") }
    }
}
