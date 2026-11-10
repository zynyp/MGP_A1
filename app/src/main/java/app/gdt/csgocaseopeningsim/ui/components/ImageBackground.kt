package app.gdt.csgocaseopeningsim.ui.components

import androidx.compose.runtime.Composable

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.blur

import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode

import androidx.compose.ui.unit.dp

import app.gdt.csgocaseopeningsim.R
import app.gdt.csgocaseopeningsim.utils.Screen

@Composable
fun ImageBackground(screen: Screen) {
    val id = when (screen) {
        Screen.Home        -> R.drawable.bg_home
        Screen.Tokens      -> R.drawable.bg_tokens
        Screen.Inventory   -> R.drawable.bg_inventory
        Screen.Leaderboard -> R.drawable.bg_leaderboard
    }

    Image(
        modifier = Modifier.fillMaxSize().blur(radius = 12.dp),

        painter = painterResource(id),
        contentDescription = "Background",

        contentScale = ContentScale.Crop,

        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.18f), blendMode = BlendMode.Darken)
    )
}
