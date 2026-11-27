package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.ButtonDefaults

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.ui.Alignment

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import app.gdt.csgocaseopeningsim.models.ModelInventory
import app.gdt.csgocaseopeningsim.utils.ModelState

@Composable
fun ScreenInventory() {
    val model: ModelInventory = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeReload = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Text(
            "Inventory",

            modifier =
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),

            textAlign = TextAlign.Center,

            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )

        Column(
            Modifier
                .padding(
                    start = 8.dp,
                      end = 6.dp
                )
        ) {
            when (val state = modelState) {
                is ModelState.Loading -> {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Loading filters...",

                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )

                    Spacer(Modifier.height(4.dp))
                }

                is ModelState.Success -> {
                    Spacer(Modifier.height(6.dp))

                    LazyRow {
                        item { TabFilter("All") }

                        items(
                            items = model.categories.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second) }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyRow {
                        item { TabFilter("All") }

                        items(
                            items = model.rarities.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second.name, Color(it.second.color.toColorInt())) }
                    }

                    Spacer(Modifier.height(6.dp))
                }

                is ModelState.Failure -> {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Failed! (${state.res.javaClass.simpleName}) - ${state.res.err}",

                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Red
                    )

                    Spacer(Modifier.height(4.dp))

                    Button({ scopeReload.launch { model.load() } }) { Text("Reload") }

                    Spacer(Modifier.height(6.dp))
                }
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

@Composable
fun TabFilter(name: String, color: Color = Color(0x50B8B8DA), onClick: () -> Unit = {}) {
    TextButton(
        onClick,

        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(28.dp),

        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),

        colors = ButtonDefaults.buttonColors(color)
    ) {
        Text(
            name,

            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            lineHeight = 14.sp,

            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun TabFilterPreview() {
    Row {
        TabFilter("Name1")
        TabFilter("NameName2")
        TabFilter("NameNameName3")
    }
}