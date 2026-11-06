package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Surface

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.blur

import androidx.compose.ui.layout.ContentScale

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter

import androidx.compose.ui.graphics.BlendMode

import androidx.compose.ui.unit.dp

import app.gdt.csgocaseopeningsim.R

@Composable
fun ScreenLeaderboard() {
    Surface {
        Image(
            modifier = Modifier.fillMaxSize().blur(radius = 12.dp),

            painter = painterResource(R.drawable.bg_leaderboard),
            contentDescription = "Background",

            contentScale = ContentScale.FillBounds,

            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.18f), blendMode = BlendMode.Darken)
        )

        Column(
            Modifier.fillMaxSize(),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Leaderboard Screen", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(     "Hello, world!", style = MaterialTheme.typography.bodyLarge    , color = Color.White)
        }
    }
}
