package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

import androidx.compose.runtime.Composable

import app.gdt.csgocaseopeningsim.ui.components.BannerTokens

@Composable
fun ScreenTokens() {
    Column(Modifier.fillMaxSize()) {
        BannerTokens()

        Column(
            Modifier
                .weight(1.0f)
                .fillMaxSize(),

            horizontalAlignment =   Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Tokens Screen", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text("Hello, world!", style = MaterialTheme.typography.bodyLarge    , color = Color.White)
        }
    }
}
