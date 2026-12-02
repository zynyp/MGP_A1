package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.gdt.csgocaseopeningsim.R
import app.gdt.csgocaseopeningsim.apis.APICSGO
import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.models.ModelHome
import app.gdt.csgocaseopeningsim.ui.components.CounterTokens
import app.gdt.csgocaseopeningsim.ui.components.ImageTrimmed
import app.gdt.csgocaseopeningsim.utils.ModelState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

@Suppress("HighComplexityLevel")
@Composable
fun ScreenHome() {
    val model: ModelHome = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeAdd = rememberCoroutineScope()

    Random(128909)

    var isVisible by remember { mutableStateOf(false) }
    var isRolling by remember {mutableStateOf(false)}

    val listState = rememberLazyListState()

    var tokenCost by remember { mutableFloatStateOf(0.5f) }

    var rouletteItems by remember {
        mutableStateOf<List<APICSGO.Skin>>(emptyList())
    }

    var skinRolled by remember {
        mutableStateOf<APICSGO.Skin?>(null)
    }

    Column(
        Modifier.fillMaxSize().padding(0.dp),

        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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

        Spacer(Modifier.height(8.dp))

        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            Button(
                enabled = MLS.nTokens >= tokenCost.roundToInt()
                        && tokenCost.roundToInt() > 0
                        && modelState == ModelState.Success
                        && !isRolling,
                onClick = {
                    val nTokensUsed = tokenCost.roundToInt()

                    val result = model.skins.random()
                    skinRolled = result

                    rouletteItems = List(99) { model.skins.random() } + result

                    isVisible = !isVisible
                    if (isVisible) isRolling = true;

                    scopeAdd.launch {
                        model.useTokens(nTokensUsed, { if (tokenCost > MLS.nTokens) tokenCost = MLS.nTokens.toFloat() })
                        model.addSkin(result.id);
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth().padding(0.dp),
                shape = RectangleShape
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),

                    painter = painterResource(R.drawable.carsgo),
                    contentDescription = "Crate",

                    contentScale = ContentScale.Crop,

                    colorFilter = if (isRolling) ColorFilter.tint(Color.Black.copy(alpha = 0.28f), blendMode = BlendMode.Darken) else null
                )

                LaunchedEffect(isVisible) {
                    if (isRolling) {
                        //*
                        listState.scrollToItem(0)

                        listState.animateScrollToItem(
                            index = 100
                        )//*/
                        /*
                        scrollState.scrollTo(0)
                        scrollState.animateScrollTo(
                            value = 100,
                            animationSpec = tween(
                                durationMillis = 4000,
                                easing = LinearOutSlowInEasing
                            )
                        )*/
                        isRolling = false
                    }
                }

                AnimatedVisibility(
                    visible = isVisible,
                    exit = fadeOut() + slideOut { IntOffset(0, 100) },
                    enter = fadeIn() + slideIn  { IntOffset(4000, 0) }
                ) {
                    Box(Modifier
                        .background(Color(0xAAAAAAAA), RectangleShape)
                        .height(200.dp)
                        .fillMaxWidth().padding(horizontal = 0.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LazyRow(
                            state = listState,
                            userScrollEnabled = false,
                            modifier = Modifier.fillMaxHeight().width(1000.dp)
                        ) {
                            items(rouletteItems) {
                                ImageTrimmed(it.image, Modifier, description = it.description, onState = {})
                            }
                        }
                    }
                }
            }
        }

        Slider(
            modifier = Modifier.padding(vertical = 10.dp),
            value = tokenCost,
            onValueChange = { tokenCost = it },
            steps = maxOf(0,MLS.nTokens - 2),
            valueRange = 0f..MLS.nTokens.toFloat()
        )

        Text(tokenCost.roundToInt().toString())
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