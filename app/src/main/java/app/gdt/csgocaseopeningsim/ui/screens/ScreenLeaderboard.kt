package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ShapeDefaults
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ScreenLeaderboard() {
    val leaderboard : Map<String, Int> = hashMapOf(Pair("Steve", 1),Pair("Steve 1k", 1000),Pair("The Cooler Steve", 100));

    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Leaderboard", style = MaterialTheme.typography.headlineLarge, color = Color.White)

        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            stickyHeader {
                BoardRow(hashMapOf(Pair("Name", 5f), Pair("Score", 2f)));
            }

            val scores : List<Pair<String, Int>> = leaderboard.toList().sortedByDescending { it.second }

            items(scores) { item ->
                BoardRow(hashMapOf(Pair(item.first, 5f), Pair(item.second.toString(), 2f)))
            }
        }
    }
}

@Composable
fun ColumnScope.BoardRow(display: Map<String, Modifier>, modifier: Modifier = Modifier) {
    Row (verticalAlignment = Alignment.CenterVertically, modifier = modifier
        .fillMaxWidth()
        .padding(16.dp)) {
        display.forEach{ (name, modifier) ->
            Text(name, style = MaterialTheme.typography.titleMedium, modifier = modifier
                .background(Color(0xFF1E88E5))
                .border(0.dp, Color.Transparent, ShapeDefaults.Small))
        }
    }
}

@JvmName("BoardRowWithModifier")
@Composable
fun ColumnScope.BoardRow(display: Map<String, Float>, modifier: Modifier = Modifier) {
    val displays : MutableMap<String, Modifier> = hashMapOf();

    display.forEach { (string, i) -> displays[string] = Modifier.weight(i) }

    BoardRow(displays, modifier)
}