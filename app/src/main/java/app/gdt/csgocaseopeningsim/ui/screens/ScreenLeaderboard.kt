package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

@Composable
fun ScreenLeaderboard() {
    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Leaderboard Screen", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(     "Hello, world!", style = MaterialTheme.typography.bodyLarge    , color = Color.White)
    }
}
