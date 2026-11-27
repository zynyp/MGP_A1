package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.gdt.csgocaseopeningsim.R
import app.gdt.csgocaseopeningsim.managers.MLS
import kotlin.random.Random

@Composable
fun ScreenHome() {
    Random(128909)

    var isVisible by remember { mutableStateOf(true) }
    var interactionTimer by remember { mutableIntStateOf(10) }

    Column(
        Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier
                .padding(end = 8.dp)
                .fillMaxWidth(),

            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.icon_coin), "Number of tokens")

            Spacer(Modifier.width(8.dp))

            Text("${MLS.nTokens}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.height(8.dp))

        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            Button(onClick = { MLS.nTokens++; isVisible = !isVisible },
                Modifier.weight(1f).fillMaxWidth(),
                shape = RectangleShape,
                colors = ButtonColors(
                    Color(0xAAFFFFFF),
                    Color.White,
                    Color(0xAAFFFFFF),
                    Color(0xAAFFFFFF)
                )
            ) {
                AnimatedVisibility(
                    visible = isVisible,
                    exit = fadeOut() + slideOut { IntOffset(0, 100) },
                    enter = fadeIn() + slideIn  { IntOffset(4000, 0) }
                ){
                    Box(Modifier
                        .background(Color(0xAAAAAAAA), RectangleShape)
                        .requiredWidth(4000.dp)
                        .height(100.dp)
                    ) {
                        Text("Hello, Animation!")
                    }
                }

                //Image()
            }
        }

        Spacer(Modifier.height(6.dp))
        Button({ MLS.nTokens = 0; }) {
            Text("Open")
        }

    }
}

@Composable
fun NoFeedbackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null, // Disables the ripple/visual feedback
            onClick = onClick
        )
    ) {
        Text("Click Me")
    }
}