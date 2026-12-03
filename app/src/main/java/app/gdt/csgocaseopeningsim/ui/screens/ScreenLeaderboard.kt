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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import app.gdt.csgocaseopeningsim.models.ModelLeaderboard
import app.gdt.csgocaseopeningsim.ui.theme.ThemeMain
import app.gdt.csgocaseopeningsim.utils.ModelState
import kotlinx.coroutines.launch

enum class BoardColumn(val weight: Float, val modifier: Modifier = Modifier) {
    RANKING(1f),
    NAME(5f),
    SCORE(2f)
}

@Suppress("HighComplexityLevel")
@Composable
fun ScreenLeaderboard() {
    val model: ModelLeaderboard = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeReload = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Text(
            "Leaderboard",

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
                .weight(1.0f)
                .fillMaxSize(),

            verticalArrangement = if (modelState == ModelState.Loading) Arrangement.Top else Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val order = BoardColumn.entries.toList()

            when (val state = modelState) {
                is ModelState.Loading -> {
                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Loading...",

                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }

                is ModelState.Success -> {
                    LazyColumn(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),

                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stickyHeader {
                            BoardRow(
                                mapOf(
                                    BoardColumn.RANKING to "#",
                                    BoardColumn.NAME to "Name",
                                    BoardColumn.SCORE to "Score"
                                ),
                                order = order,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 12.dp,
                                          end = 12.dp,

                                        top = 4.dp
                                    )
                            )
                        }

                        val scores : List<Pair<String, Int>> = model.rankings.toList().sortedByDescending { it.second }

                        itemsIndexed(
                            items = scores,
                            key = { i, _ -> i }
                        ) { i, (name, score) ->
                            val ranking = i + 1

                            BoardRow(
                                mapOf(
                                    BoardColumn.RANKING to ranking.toString(),
                                    BoardColumn.NAME to name,
                                    BoardColumn.SCORE to score.toString()
                                ),
                                order = order,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .background(
                                        Color(
                                            when (ranking) {
                                                1 -> 0xAAEFBF04
                                                2 -> 0xAAC0C0C0
                                                3 -> 0xAACD7F32

                                                else ->
                                                    if (ranking % 2 == 1) 0x55C7C7CD
                                                    else                  0x50A8A8CA
                                            }
                                        ),

                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(8.dp),

                                textSize = mapOf(
                                    BoardColumn.RANKING to with(LocalDensity.current) { 21.dp.toSp() },
                                    BoardColumn.SCORE to with(LocalDensity.current) { (if (ranking > 3) 18 else (32 - 4 * ranking)).dp.toSp() }
                                )
                            )
                        }
                    }
                }

                is ModelState.Failure -> {
                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Failed to load leaderboard rankings - [${state.res.javaClass.simpleName}] ${state.res.err}",

                        modifier = Modifier.padding(horizontal = 18.dp),

                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(14.dp))

                    Button({ scopeReload.launch { model.load() } }) { Text("Try Again") }
                }
            }
        }
    }
}

@Composable
fun BoardRow(display: Map<BoardColumn, String>, modifier: Modifier = Modifier, textSize: Map<BoardColumn, TextUnit> = emptyMap(), order: List<BoardColumn>) {
    Row (verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        val len : Int = display.size
        var i = 0
        order.forEach { column ->
            var textAlign : TextAlign? = null
            if (++i == len) textAlign = TextAlign.End
            Text(
                display[column] ?: "",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontSize = textSize[column] ?: TextUnit.Unspecified,
                modifier = column.modifier.weight(column.weight),
                textAlign = textAlign
            )
        }
    }
}

@Preview
@Composable
fun BoardRowPreview() {
    val order = BoardColumn.entries.toList()

    ThemeMain {
        Column {
            BoardRow(
                mapOf(
                    BoardColumn.RANKING to "1",
                    BoardColumn.NAME to "Benjamin Netanyahu",
                    BoardColumn.SCORE to "538"
                ),

                order = order,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            BoardRow(
                mapOf(
                    BoardColumn.RANKING to "2",
                    BoardColumn.NAME to "Charlie Kirk",
                    BoardColumn.SCORE to "434"
                ),

                order = order,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            BoardRow(
                mapOf(
                    BoardColumn.RANKING to "3",
                    BoardColumn.NAME to "Jeffrey Epstein",
                    BoardColumn.SCORE to "291"
                ),

                order = order,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
