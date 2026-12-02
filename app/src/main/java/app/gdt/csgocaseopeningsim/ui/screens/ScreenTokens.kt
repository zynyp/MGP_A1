package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Text

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Spacer

import androidx.compose.ui.platform.LocalHapticFeedback

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.LaunchedEffect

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

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp

import androidx.compose.runtime.Composable

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.models.ModelTokens

import app.gdt.csgocaseopeningsim.ui.components.CounterTokens

@Composable
fun ScreenTokens() {
    val model: ModelTokens = viewModel()
    val modelProgress by model.amtProgress.collectAsState()

    val managerHaptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        model.channelHaptic.collect { type -> managerHaptic.performHapticFeedback(type) }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .padding(
                    top = 12.dp,
                    bottom =  6.dp
                )
                .fillMaxWidth()
        ) {
            Text(
                "Token Clicker",

                modifier =
                    Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth(),

                textAlign = TextAlign.Center,

                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            CounterTokens(MLS.nTokens, Modifier.align(Alignment.End).padding(end = 18.dp))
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

                        onClick = { model.makeProgress() }
                    ),

                horizontalAlignment =   Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Click the screen \nto earn points", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(              "or shake the phone!", style = MaterialTheme.typography.titleLarge   , textAlign = TextAlign.Center, color = Color.White)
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
                            .fillMaxWidth(modelProgress / model.amtMax)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }

                CounterTokens(model.nTokensEarnable)
            }
        }
    }
}
