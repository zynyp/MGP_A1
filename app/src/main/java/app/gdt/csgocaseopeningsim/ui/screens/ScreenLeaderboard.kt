package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class BoardColumn(val weight: Float, val modifier: Modifier = Modifier) {
    RANKING(1f),
    NAME(5f),
    SCORE(2f)
}

@Composable
fun ScreenLeaderboard() {
    val leaderboard : Map<String, Int> = mapOf(
        Pair("Steve", 1),
        Pair("Steve 1k", 1000),
        Pair("The Cooler Steve", 100),
        Pair("Zy", 0),
        Pair("Matt", 1),
        Pair("SZ", 8)
    )
    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Leaderboard", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        val order = BoardColumn.entries.toList()

        LazyColumn(Modifier
            .weight(1f)
            .fillMaxWidth()) {
            stickyHeader {
                BoardRow(
                    mapOf(
                        BoardColumn.RANKING to "#",
                        BoardColumn.NAME to "Name",
                        BoardColumn.SCORE to "Score"
                    ),
                    BoardColumn.entries.toList(),
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            val scores : List<Pair<String, Int>> = leaderboard.toList().sortedByDescending { it.second }

            var ranking = 0
            items(scores) { item ->
                BoardRow(
                    mapOf(
                        BoardColumn.RANKING to (++ranking).toString(),
                        BoardColumn.NAME to item.first,
                        BoardColumn.SCORE to item.second.toString()
                    ),
                    order,
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .background(
                            if (ranking == 1) Color(0xAAEFBF04) else
                                if (ranking == 2) Color(0xAAC0C0C0) else
                                    if (ranking == 3) Color(0xAACD7F32) else
                                        if (ranking % 2 == 1) Color(0x55D1D1D1)
                                        else Color(0x55C0C0DD),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun BoardRow(display: Map<BoardColumn, String>, order: List<BoardColumn>, modifier: Modifier = Modifier) {
    Row (verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        val len : Int = display.size
        var i = 0
        order.forEach { column ->
            var textAlign : TextAlign? = null
            if (++i == len) textAlign = TextAlign.End
            Text(
                display[column] ?: "",
                style = MaterialTheme.typography.titleMedium,
                modifier = column.modifier.weight(column.weight),
                textAlign = textAlign
            )
        }
    }
}