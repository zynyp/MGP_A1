package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.unit.dp

import androidx.compose.runtime.Composable

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.ui.components.CounterTokens

@Composable
fun ScreenTokens() {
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
                .fillMaxSize(),

            horizontalAlignment =   Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Column(
                Modifier
                    .weight(1.0f)
                    .fillMaxWidth()
                    .clickable(true, onClick = {})
            ) {}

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
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.3f)
                            .height(8.dp)
                            .background(Color.White)
                    )
                }

                CounterTokens(1)
            }
        }
    }
}
