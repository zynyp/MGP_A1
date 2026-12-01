package app.gdt.csgocaseopeningsim.ui.screens

import kotlin.math.floor
import kotlinx.coroutines.isActive

import androidx.compose.material3.Text

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp

import androidx.compose.runtime.Composable

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.runtime.withFrameMillis

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.ui.components.CounterTokens

@Suppress("HighComplexityLevel")
@Composable
fun ScreenTokens() {
    val constTierMultiplier = 1.18f
    val constTierAmtStart   = 5.6f
    val constTierDrainSecs  = 0.64f

    var tier by rememberSaveable { mutableIntStateOf(0) }
    var amtBar by rememberSaveable { mutableFloatStateOf(0.0f) }

    var deltaSecs by rememberSaveable { mutableFloatStateOf(0.0f) }

    LaunchedEffect(Unit) {
        var frameLastNanoSecs       = withFrameMillis { it }
        var frameLastActiveNanoSecs = frameLastNanoSecs

        while (true) {
            withFrameMillis { frameCurrNanoSecs ->
                deltaSecs = (frameCurrNanoSecs - frameLastNanoSecs) / 1_000.0f
                frameLastNanoSecs = frameCurrNanoSecs

                if (isActive) {
                    frameLastActiveNanoSecs = frameLastNanoSecs

                    amtBar -= constTierDrainSecs * constTierMultiplier * tier * deltaSecs

                    if (tier > 0 && amtBar <= 0.0f) {
                        tier--
                        amtBar = (constTierAmtStart * constTierMultiplier * (tier + 1)) / 3.0f
                    }
                } else if (frameCurrNanoSecs - frameLastActiveNanoSecs > 1200.0f) {
                    tier = 0
                    amtBar = 0.0f
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .padding(
                       top = 12.dp,
                    bottom =  6.dp
                )
                .fillMaxWidth(),

            horizontalArrangement = Arrangement.End
        ) {
            CounterTokens(MLS.nTokens, Modifier.padding(end = 18.dp))
        }

        Column(
            Modifier
                .weight(1.0f)
                .fillMaxSize()
        ) {
            Column(
                Modifier
                    .weight(1.0f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,

                        onClick = {
                            amtBar += 1.0f

                            if (amtBar > constTierAmtStart * constTierMultiplier * (tier + 1)) {
                                MLS.nTokens += floor((tier + 1) * constTierMultiplier).toInt()

                                tier++
                                amtBar = (constTierAmtStart * constTierMultiplier * (tier + 1)) / 2.0f
                            }
                        }
                    ),

                horizontalAlignment =   Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Click the screen to earn points!", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text(             "or shake the phone!", style = MaterialTheme.typography.bodyLarge    , color = Color.White)
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 14.dp,
                          end = 14.dp,

                        bottom = 14.dp
                    ),

                horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier
                        .weight(1.0f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(amtBar / (constTierAmtStart * constTierMultiplier * (tier + 1)))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }

                CounterTokens(floor((tier + 1) * constTierMultiplier).toInt())
            }
        }
    }
}
