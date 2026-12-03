package app.gdt.csgocaseopeningsim.ui.screens

import kotlin.math.max

import kotlinx.coroutines.launch

import android.content.res.Configuration

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.foundation.Image
import androidx.compose.material3.Slider

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.layout.Spacer

import androidx.compose.ui.platform.LocalConfiguration

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.res.painterResource

import androidx.compose.ui.unit.dp

import androidx.compose.runtime.Composable

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.ui.util.lerp

import coil3.compose.AsyncImagePainter

import app.gdt.csgocaseopeningsim.R

import app.gdt.csgocaseopeningsim.apis.APICSGO

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.models.ModelHome

import app.gdt.csgocaseopeningsim.ui.components.CounterTokens
import app.gdt.csgocaseopeningsim.ui.components.ImageTrimmed

import app.gdt.csgocaseopeningsim.utils.ModelState
import app.gdt.csgocaseopeningsim.utils.animateScrollToCenterBy

@Suppress("HighComplexityLevel")
@Composable
fun ScreenHome() {
    val config = LocalConfiguration.current

    val model: ModelHome = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeRoll   = rememberCoroutineScope()
    val scopeReload = rememberCoroutineScope()

    var isRolling by remember { mutableStateOf(false) }

    var isOpen by remember { mutableStateOf(false) }
    val  tOpen by animateFloatAsState(
        animationSpec = tween(
            durationMillis = 640,
            easing = FastOutSlowInEasing
        ),

        targetValue = if (isOpen) 1.0f else 0.0f
    )

    val tRoll by animateFloatAsState(
        animationSpec = tween(
            durationMillis = 480,
            delayMillis = 540,

            easing = FastOutSlowInEasing
        ),

        targetValue = if (isOpen) 1.0f else 0.0f
    )

    val  listRollSkins = remember { mutableStateListOf<APICSGO.Skin>() }
    val stateRollSkins = rememberLazyListState()

    val maxSliderToken = remember { mutableIntStateOf(max(MLS.nTokens, 10)) }
    val stateSliderToken = rememberSliderState(
        value = 10.0f,

        steps = 0,
        trackRange = 10.0f..maxSliderToken.intValue.toFloat()
    )

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .padding(
                    top = 12.dp,
                    bottom = 6.dp
                )
                .fillMaxWidth()
        ) {
            Text(
                "Roll Crates",

                modifier =
                    Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth(),

                textAlign = TextAlign.Center,

                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            CounterTokens(MLS.nTokens, Modifier
                .align(Alignment.End)
                .padding(end = 18.dp))
        }

        when (val state = modelState) {
            ModelState.Loading -> {
                Spacer(Modifier.height(14.dp))

                Text(
                    "Loading...",

                    modifier = Modifier.fillMaxWidth(),

                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,

                    color = Color.White
                )
            }

            is ModelState.Success -> {
                Spacer(Modifier.height(14.dp))

                Column {
                    Box(
                        Modifier
                            .weight(1.0f)
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,

                                onClick = {
                                    if (isRolling) return@clickable
                                    isRolling = true

                                    if (MLS.nTokens < 10) return@clickable
                                    isOpen = true

                                    val nTokensUsed = stateSliderToken.value.toInt()

                                    scopeRoll.launch {
                                        model.useTokens(
                                            nTokensUsed,

                                            onUse = { idSkin ->
                                                scopeRoll.launch {
                                                    listRollSkins.clear()
                                                    listRollSkins.addAll(List(240) { model.skins.random() })

                                                    listRollSkins[224] = model.skins.find { idSkin == it.id }!!

                                                    maxSliderToken.intValue = max(MLS.nTokens, 10)
                                                    stateSliderToken.value =
                                                        stateSliderToken.value.coerceIn(
                                                            10.0f,
                                                            maxSliderToken.intValue.toFloat()
                                                        )

                                                    model.addSkin(idSkin)
                                                }
                                            }
                                        )
                                    }

                                    scopeRoll.launch {
                                        stateRollSkins.animateScrollToCenterBy(
                                            90,
                                            tween(
                                                durationMillis = 1240,
                                                delayMillis = 840,

                                                easing = FastOutSlowInEasing
                                            )
                                        )
                                    }
                                }
                            ),

                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painterResource(R.drawable.icon_crate),
                            contentDescription = "Roll and open the crate!",

                            modifier =
                                Modifier
                                    .padding(horizontal = 28.dp)
                                    .widthIn(max = 308.dp)
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        val scale = lerp(1.0f, if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.0f else 0.76f, tOpen)

                                        translationY = if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) 0.0f else 384.0f * tOpen

                                        scaleX = scale
                                        scaleY = scale
                                    }
                        )

                        if (isOpen) {
                            LazyRow(
                                state = stateRollSkins,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer { translationX = (1.0f - tRoll) * stateRollSkins.layoutInfo.viewportSize.width },

                                horizontalArrangement = Arrangement.spacedBy(28.dp),

//                                userScrollEnabled = false
                            ) {
                                items(items = listRollSkins) {
                                    var isLoading by remember { mutableStateOf(false) }

                                    Row {
                                        ImageTrimmed(
                                            it.image,
                                            description = it.name,

                                            modifier = Modifier.size((if (isLoading) 0 else 128).dp),

                                            onState = { state -> isLoading = state !is AsyncImagePainter.State.Success }
                                        )

                                        if (isLoading)
                                            ImageTrimmed(
                                                R.drawable.img_gun_loading,
                                                description = "Loading gun...",

                                                modifier = Modifier.size(128.dp)
                                            )
                                        }
                                }
                            }
                        }

                        if (isOpen)
                            Box(
                                Modifier
                                    .size(2.dp, 144.dp)
                                    .graphicsLayer { alpha = tOpen * 1.0f }
                                    .background(Color.White)
                            )

                        Text(
                            "Click to open",

                            modifier =
                                Modifier
                                    .padding(top = 284.dp)
                                    .graphicsLayer { alpha = 1.0f - 1.0f * tOpen },

                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }

                    Text(
                        "Cost to open",

                        modifier = Modifier.fillMaxWidth(),

                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,

                        color = Color.White
                    )

                    if (MLS.nTokens < 10) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    space = 14.dp,
                                    alignment = Alignment.CenterHorizontally
                                )
                        ) {
                            Text(
                                "Requires at least",

                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,

                                color = Color.White
                            )

                            CounterTokens(10)
                        }
                    } else {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),

                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Slider(
                                state = stateSliderToken,

                                modifier = Modifier.weight(1.0f),

                                onValueChange = { stateSliderToken.value = it }
                            )

                            CounterTokens(
                                stateSliderToken.value.toInt(),
                                modifier = Modifier.widthIn(min = 56.dp)
                            )
                        }
                    }
                }
            }

            is ModelState.Failure -> {
                Spacer(Modifier.height(14.dp))

                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Opening crates require an internet connection - ${state.res.err}",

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
