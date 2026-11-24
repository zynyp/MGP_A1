package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.Button

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio

import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells

import androidx.compose.material3.MaterialTheme

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background

import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp

import app.gdt.csgocaseopeningsim.models.ModelInventory
import app.gdt.csgocaseopeningsim.utils.ModelState

@Composable
fun ScreenInventory() {
    val model: ModelInventory = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeReload = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Text("Inventory", style = MaterialTheme.typography.headlineLarge, color = Color.White)

        when (val state = modelState) {
            is ModelState.Loading -> Text("Loading...", style = MaterialTheme.typography.bodyLarge, color = Color.White)

            is ModelState.Success -> {
                Text(model.categories.toString(), style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(model.rarities  .toString().slice(0..100), style = MaterialTheme.typography.bodyLarge, color = Color.White)
            }

            is ModelState.Failure -> {
                Text("Failed! (${state.res.javaClass.simpleName}) - ${state.res.err}", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Button({ scopeReload.launch { model.load() } }) { Text("Reload") }
            }
        }

        LazyVerticalGrid(GridCells.Fixed(4)) {
            items(500) {
                Box(
                    Modifier
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .aspectRatio(1.0f),

                    contentAlignment = Alignment.Center
                ) {
                    Text("${it + 1}", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                }
            }
        }
    }
}
