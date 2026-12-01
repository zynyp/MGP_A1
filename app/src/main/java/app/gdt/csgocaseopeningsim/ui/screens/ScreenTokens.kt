package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.foundation.layout.Column

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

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
            verticalArrangement = Arrangement.Center
        ) {

        }
    }
}
