package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid

import androidx.compose.material3.MaterialTheme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error

import androidx.compose.material3.ButtonDefaults

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items

import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.runtime.CompositionLocalProvider

import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext

import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler

import coil3.asImage
import coil3.compose.asPainter

import coil3.request.SuccessResult
import coil3.request.ErrorResult

import coil3.annotation.ExperimentalCoilApi

import app.gdt.csgocaseopeningsim.R

import app.gdt.csgocaseopeningsim.models.ModelInventory
import app.gdt.csgocaseopeningsim.managers.MNError

import app.gdt.csgocaseopeningsim.ui.components.ImageTrimmed

import app.gdt.csgocaseopeningsim.utils.ModelState

@Composable
fun ScreenInventory() {
    val model: ModelInventory = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeReload = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        Text(
            "Inventory",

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
                .padding(
                    start = 8.dp,
                      end = 6.dp
                )
        ) {
            when (val state = modelState) {
                is ModelState.Loading -> {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Loading filters...",

                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )

                    Spacer(Modifier.height(4.dp))
                }

                is ModelState.Success -> {
                    Spacer(Modifier.height(6.dp))

                    LazyRow {
                        item { TabFilter("All") }

                        items(
                            items = model.categories.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second) }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyRow {
                        item { TabFilter("All") }

                        items(
                            items = model.rarities.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second.name, Color(it.second.color.toColorInt())) }
                    }

                    Spacer(Modifier.height(6.dp))
                }

                is ModelState.Failure -> {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Failed! (${state.res.javaClass.simpleName}) - ${state.res.err}",

                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.height(4.dp))

                    Button({ scopeReload.launch { model.load() } }) { Text("Reload") }

                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        when (val state = modelState) {
            is ModelState.Loading ->
                Text(
                    "Loading items...",

                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )

            is ModelState.Success ->
                LazyVerticalGrid(
                    GridCells.Fixed(4),

                      verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = model.skins) {
                        ItemDisplay(it.name, it.description, 1, it.image)
                    }
                }

            is ModelState.Failure -> {
                Text(
                    "Failed! (${state.res.javaClass.simpleName}) - ${state.res.err}",

                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(4.dp))

                Button({ scopeReload.launch { model.load() } }) { Text("Reload") }
            }
        }
    }
}

@Composable
fun ItemDisplay(name: String, description: String, count: Int, urlImage: String) {
    Box(
        Modifier
            .background(Color.Black.copy(alpha = 0.4f))
            .aspectRatio(1.0f),

        contentAlignment = Alignment.Center
    ) {
        var state by remember { mutableStateOf<ModelState>(ModelState.Loading) }

        ImageTrimmed(
            urlImage,
            description = name,

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(6.dp),

            onState = {
                state = when (it) {
                    is AsyncImagePainter.State.Loading -> ModelState.Loading

                    is AsyncImagePainter.State.Success -> ModelState.Success
                    is AsyncImagePainter.State.Error   -> ModelState.Failure(MNError(err = "Cannot load thumbnail image"))

                    else -> ModelState.Loading
                }
            }
        )

        Text(
            "$count",

            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                           end = 8.dp,
                        bottom = 2.dp
                    ),

            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,

            color = Color.White
        )

        when (state) {
            is ModelState.Loading ->
                CircularProgressIndicator(
                    modifier = Modifier.size(42.dp),

                    color = Color.White,
                    strokeWidth = 4.2.dp
                )

            is ModelState.Success -> {}
            is ModelState.Failure ->
                Icon(
                    modifier = Modifier.size(36.dp),

                    imageVector = Icons.Default.Error,
                    contentDescription = "Cannot load image of $name",

                    tint = MaterialTheme.colorScheme.error
                )
        }
    }
}

@Composable
fun TabFilter(name: String, color: Color = Color(0x50B8B8DA), onClick: () -> Unit = {}) {
    TextButton(
        onClick,

        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(28.dp),

        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),

        colors = ButtonDefaults.buttonColors(color)
    ) {
        Text(
            name,

            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            lineHeight = 14.sp,

            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
@OptIn(ExperimentalCoilApi::class)
fun ItemDisplayPreview() {
    val ctx = LocalContext.current

    val urlLoading = "will-always-be-loading.com"
    val urlSuccess = "regular-image.net"
    val urlFailure = "does-not-work.org"

    val handler = AsyncImagePreviewHandler { _, req ->
        when (val url = req.data.toString()) {
            urlLoading -> AsyncImagePainter.State.Loading(painter = null)

            urlFailure ->
                AsyncImagePainter.State.Error(
                    painter = null,
                    result = ErrorResult(null, req, RuntimeException("Unable to load image from url <$url>"))
                )

            else -> {
                val img = ContextCompat.getDrawable(ctx, R.drawable.img_test)!!.asImage()
                AsyncImagePainter.State.Success(
                    painter = img.asPainter(ctx),
                    result = SuccessResult(img, req)
                )
            }
        }
    }

    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler) {
        Row(
            Modifier.height(72.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ItemDisplay("Image1", "This is the first image" , 19, urlLoading)
            ItemDisplay("Image2", "This is the second image",  3, urlSuccess)
            ItemDisplay("Image3", "This is the third image" , 64, urlFailure)
        }
    }

}

@Preview
@Composable
fun TabFilterPreview() {
    Row {
        TabFilter("Name1")
        TabFilter("NameName2")
        TabFilter("NameNameName3")
    }
}