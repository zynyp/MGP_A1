package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Surface

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

@Composable
fun ScreenInventory() {
    Surface {
        Column(
            Modifier.fillMaxSize(),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment =   Alignment.CenterHorizontally
        ) {
            Text("Inventory Screen", style = MaterialTheme.typography.headlineLarge)
            Text(   "Hello, world!", style = MaterialTheme.typography.bodyLarge    )
        }
    }
}
