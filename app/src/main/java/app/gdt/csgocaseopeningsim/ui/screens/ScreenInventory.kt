package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio

import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background

import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp

@Composable
fun ScreenInventory() {
    Column(Modifier.fillMaxSize()) {
        Text("Inventory", style = MaterialTheme.typography.headlineLarge, color = Color.White)

        LazyVerticalGrid(GridCells.Fixed(4)) {
            items(500) {
                Box(
                    Modifier
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .aspectRatio(1.0f),

                    contentAlignment = Alignment.Center
                ) {
                    Text("${it + 1}", color = Color.White)
                }
            }
        }
    }
}
