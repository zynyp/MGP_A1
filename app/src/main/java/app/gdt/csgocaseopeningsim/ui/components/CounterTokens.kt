package app.gdt.csgocaseopeningsim.ui.components

import androidx.compose.material3.Text
import androidx.compose.foundation.Image

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width

import androidx.compose.ui.Alignment

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.res.painterResource

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

import app.gdt.csgocaseopeningsim.R
import app.gdt.csgocaseopeningsim.ui.theme.ThemeMain

@Composable
fun CounterTokens(nTokens: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painterResource(R.drawable.icon_coin),
            "Number of tokens"
        )

        Spacer(Modifier.width(8.dp))

        Text(
            "$nTokens",

            modifier = Modifier.padding(top = 4.dp),

            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            lineHeight = 1.sp,

            color = Color.White
        )
    }
}

@Preview
@Composable
fun CounterTokensPreview() {
    ThemeMain {
        CounterTokens(100)
    }
}
