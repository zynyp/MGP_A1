package app.gdt.csgocaseopeningsim.ui.screens

import kotlin.math.max

import kotlin.time.Duration.Companion.milliseconds

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

import android.content.res.Configuration

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.foundation.Image
import androidx.compose.material3.Slider

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed

import androidx.compose.foundation.layout.Spacer

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity

import androidx.compose.material3.MaterialTheme

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.compose.ui.graphics.toColorLong

import androidx.compose.ui.res.painterResource

import androidx.compose.ui.unit.dp

import androidx.compose.runtime.Composable

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.util.lerp

import coil3.compose.AsyncImagePainter

import app.gdt.csgocaseopeningsim.R

import app.gdt.csgocaseopeningsim.apis.APICSGO

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.models.ModelHome

import app.gdt.csgocaseopeningsim.ui.components.CounterTokens
import app.gdt.csgocaseopeningsim.ui.components.ImageTrimmed

import app.gdt.csgocaseopeningsim.utils.ModelState

@Suppress("HighComplexityLevel")
@Composable
fun ScreenHome() {
    val  config = LocalConfiguration.current
    val density = LocalDensity      .current

    val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

    val model: ModelHome = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeRoll   = rememberCoroutineScope()
    val scopeReload = rememberCoroutineScope()

    var isRolling by rememberSaveable { mutableStateOf(false) }

    var isOpen by rememberSaveable { mutableStateOf(false) }
    val  tOpen by animateFloatAsState(
        animationSpec = tween(
            durationMillis = 640,
            easing = FastOutSlowInEasing
        ),

        targetValue = if (isOpen) 1.0f else 0.0f
    )

    var isFirstRoll by rememberSaveable { mutableStateOf(true) }
    val       tRoll by animateFloatAsState(
        animationSpec = tween(
            durationMillis = 480,
            delayMillis = 540,

            easing = FastOutSlowInEasing
        ),

        targetValue = if (isOpen) 1.0f else 0.0f
    )

    var isAppearing by rememberSaveable { mutableStateOf(false) }
    val  tAppear    by animateFloatAsState(
        animationSpec = tween(
            durationMillis = if (isAppearing) 1160 else 0,
            easing = FastOutSlowInEasing
        ),

        targetValue = if (isAppearing) 1.0f else 0.0f
    )

    var  textNameSelected by rememberSaveable { mutableStateOf("") }
    var colorNameSelected by rememberSaveable { mutableLongStateOf(Color.Transparent.toColorLong()) }

    val  listRollSkins = rememberSaveable { mutableStateListOf<APICSGO.Skin>() }
    val stateRollSkins = rememberLazyListState()

    var   maxSliderToken by rememberSaveable { mutableIntStateOf(max(MLS.nTokens, 10)) }
    val stateSliderToken = remember(maxSliderToken) {
        SliderState(
            value = 10.0f,

            steps = 0,
            trackRange = 10.0f..maxSliderToken.toFloat()
        )
    }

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

                                                    val skin = model.skins.find { idSkin == it.id }!!

                                                    listRollSkins[224] = skin

                                                     textNameSelected = skin.name
                                                    colorNameSelected = skin.rarity.color.toColorInt().toLong()

                                                    maxSliderToken = max(MLS.nTokens, 10)
                                                    stateSliderToken.value =
                                                        stateSliderToken.value.coerceIn(
                                                            10.0f,
                                                            maxSliderToken.toFloat()
                                                        )

                                                    model.addSkin(idSkin)
                                                }
                                            }
                                        )
                                    }

                                    scopeRoll.launch {
                                        isAppearing = false

                                        stateRollSkins.scrollToItem(0)

                                        stateRollSkins.animateScrollBy(
                                            with(density) { 224.0f * 156.dp.toPx() + 64.dp.toPx() - stateRollSkins.layoutInfo.viewportSize.width / 2.0f },

                                            tween(
                                                durationMillis = 2440,
                                                delayMillis = if (isFirstRoll) 840 else 0,

                                                easing = LinearOutSlowInEasing
                                            )
                                        )

                                        isFirstRoll = false

                                        delay(540.milliseconds)

                                        isAppearing = true
                                        isRolling = false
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
                                        val scale = lerp(if (isLandscape) 1.64f else 1.0f, if (isLandscape) 0.0f else 0.76f, tOpen)

                                        translationY = if (isLandscape) -48.0f else 384.0f * tOpen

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
                                        .graphicsLayer {
                                            translationX = (1.0f - tRoll) * stateRollSkins.layoutInfo.viewportSize.width
                                            translationY = if (isLandscape) -48.0f else 0.0f
                                        },

                                horizontalArrangement = Arrangement.spacedBy(28.dp),

                                userScrollEnabled = false
                            ) {
                                itemsIndexed(items = listRollSkins) { i, skin ->
                                    var isLoading by remember { mutableStateOf(false) }

                                    Row {
                                        ImageTrimmed(
                                            skin.image,
                                            description = skin.name,

                                            modifier =
                                                Modifier
                                                    .size((if (isLoading) 0 else 128).dp)
                                                    .graphicsLayer {
                                                        if (i == 224) {
                                                            val scale = 1.0f + (if (isLandscape) 0.42f else 0.54f) * tAppear

                                                            scaleX = scale
                                                            scaleY = scale
                                                        } else alpha = (1.0f - tAppear) * 1.0f
                                                    },

                                            onState = { state -> isLoading = state !is AsyncImagePainter.State.Success }
                                        )

                                        if (isLoading)
                                            ImageTrimmed(
                                                R.drawable.img_gun_loading,
                                                description = "Loading gun...",

                                                modifier =
                                                    Modifier
                                                        .size(128.dp)
                                                        .graphicsLayer {
                                                            if (i == 224) {
                                                                val scale = 1.0f + (if (isLandscape) 0.42f else 0.54f) * tAppear

                                                                scaleX = scale
                                                                scaleY = scale
                                                            } else alpha = (1.0f - tAppear) * 1.0f
                                                        }
                                            )
                                        }
                                }
                            }
                        }

                        if (isOpen)
                            Box(
                                Modifier
                                    .size(2.dp, 144.dp)
                                    .graphicsLayer {
                                        translationY = if (isLandscape) -48.0f else 0.0f
                                        alpha = tOpen * (1.0f - tAppear) * 1.0f
                                    }
                                    .background(Color.White)
                            )

                        Text(
                            "Click to open",

                            modifier =
                                Modifier
                                    .padding(top = (if (isLandscape) 0 else 284).dp)
                                    .graphicsLayer { alpha = 1.0f - 1.0f * tOpen },

                            style = if (isLandscape) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )

                        if (isAppearing)
                            Column(
                                modifier = Modifier
                                    .padding(bottom = (if (isLandscape) 0 else 284).dp)
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = 1.0f * tAppear },

                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "Click to roll again!",

                                    style = if (isLandscape) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center,

                                    color = Color.White
                                )

                                Text(
                                    textNameSelected,

                                    style = if (isLandscape) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                    textAlign = TextAlign.Center,

                                    color = Color(colorNameSelected)
                                )
                            }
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
                        "Opening crates require an internet connection - [${state.res.javaClass.simpleName}] ${state.res.err}",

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
