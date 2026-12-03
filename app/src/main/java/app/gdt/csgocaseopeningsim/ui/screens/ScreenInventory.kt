package app.gdt.csgocaseopeningsim.ui.screens

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedSecureTextField

import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.Column

import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Card
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid

import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Spacer

import androidx.compose.runtime.SideEffect

import androidx.compose.material3.MaterialTheme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.OutlinedTextFieldDefaults

import androidx.compose.ui.window.DialogProperties

import androidx.compose.ui.window.DialogWindowProvider

import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.GridItemSpan

import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.input.TextObfuscationMode

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke

import androidx.compose.ui.graphics.Color

import androidx.core.graphics.toColorInt

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.mutableStateOf

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.runtime.CompositionLocalProvider

import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.platform.LocalView

import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler

import coil3.compose.AsyncImagePainter

import coil3.asImage
import coil3.compose.asPainter

import coil3.request.SuccessResult
import coil3.request.ErrorResult

import coil3.annotation.ExperimentalCoilApi

import app.gdt.csgocaseopeningsim.R

import app.gdt.csgocaseopeningsim.models.ModelInventory
import app.gdt.csgocaseopeningsim.managers.MNError

import app.gdt.csgocaseopeningsim.ui.components.CounterTokens
import app.gdt.csgocaseopeningsim.ui.components.ImageTrimmed

import app.gdt.csgocaseopeningsim.ui.theme.ThemeMain

import app.gdt.csgocaseopeningsim.utils.ModelState

@Suppress("HighComplexityLevel")
@Composable
fun ScreenInventory() {
    val config = LocalConfiguration.current

    val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

    val model: ModelInventory = viewModel()
    val modelState by model.state.collectAsStateWithLifecycle()

    val scopeAction = rememberCoroutineScope()
    val scopeReload = rememberCoroutineScope()

    var filterIdCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var filterIdRarity   by rememberSaveable { mutableStateOf<String?>(null) }

    var msgErrLogin by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Inventory",

            modifier =
                Modifier
                    .padding(top = (if (isLandscape) 6 else 12).dp)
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

                        modifier = Modifier.fillMaxWidth(),

                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,

                        color = Color.White
                    )
                }

                is ModelState.Success -> {
                    Spacer(Modifier.height(12.dp))

                    LoginPanel(
                        model.accountInfo?.username,
                        model.nTokensUsed,

                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        msgErrLogin,

                        onLogin = { username, password ->
                            scopeAction.launch {
                                val res = model.login(username, password)

                                msgErrLogin =
                                    if (res is MNError) res.err
                                    else ""
                            }
                        },

                        onLogout = {
                            scopeAction.launch {
                                model.logout()
                            }
                        }
                    )

                    Spacer(Modifier.height(if (isLandscape) 12.dp else 24.dp))

                    LazyRow {
                        item { TabFilter("All", isOutlined = filterIdCategory == null, onClick = { filterIdCategory = null }) }

                        items(
                            items = model.categories.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second, isOutlined = filterIdCategory == it.first, onClick = { filterIdCategory = it.first }) }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyRow {
                        item { TabFilter("All", isOutlined = filterIdRarity == null, onClick = { filterIdRarity = null }) }

                        items(
                            items = model.rarities.toList(),
                            key = { (id, _) -> id }
                        ) { TabFilter(it.second.name, Color(it.second.color.toColorInt()), isOutlined = filterIdRarity == it.first, onClick = { filterIdRarity = it.first }) }
                    }
                }

                is ModelState.Failure -> {
                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Failed to load filters! - [${state.res.javaClass.simpleName}] - ${state.res.err}",

                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        when (val state = modelState) {
            is ModelState.Loading -> {
                Text(
                    "Loading items...",

                    modifier = Modifier.fillMaxWidth(),

                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,

                    color = Color.White
                )
            }

            is ModelState.Success -> {
                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    GridCells.Fixed(if (isLandscape) 8 else 4),

                    modifier = Modifier.padding(horizontal = 12.dp),

                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    var hasNothing = true

                    model.inventory.forEach { (nameCategory, skins) ->
                        if (filterIdCategory != null && nameCategory != model.categories[filterIdCategory]) return@forEach

                        val skinsQualified = skins.filter { filterIdRarity == null || it.key.rarity.id == filterIdRarity }
                        if (skinsQualified.isEmpty()) return@forEach

                        hasNothing = false

                        stickyHeader { ItemCategory(nameCategory) }
                        items(
                            items = skinsQualified.toList(),
                            key = { (skin, _) -> skin.id }
                        ) { (skin, count) ->
                            ItemDisplay(skin.name, skin.description, count, skin.image, skin.rarity.name, Color(skin.rarity.color.toColorInt()))
                        }

                        item(
                            key = "footer_$nameCategory",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    if (hasNothing)
                        item(
                            key = "nothing_banner",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Text(
                                "No items found",

                                modifier = Modifier.padding(top = 4.dp),

                                textAlign = TextAlign.Center,

                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                }
            }

            is ModelState.Failure -> {
                Spacer(Modifier.height(4.dp))

                Text(
                    "Failed to load inventory - [${state.res.javaClass.simpleName}] ${state.res.err}",

                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (modelState is ModelState.Failure) {
            Spacer(Modifier.height(4.dp))
            Button({ scopeReload.launch { model.load() } }) { Text("Reload") }
        }
    }
}

@Composable
fun ItemDisplay(name: String, description: String, count: Int, urlImage: String, textRarity: String, colorRarity: Color) {
    var showDescription by remember { mutableStateOf(false) }

    Box(
        Modifier
            .aspectRatio(1.0f)
            .clip(RoundedCornerShape(14.dp ))
            .background(Color.Black.copy(alpha = 0.36f))
            .border(4.dp, colorRarity, RoundedCornerShape(14.dp))
            .clickable { showDescription = true },

        contentAlignment = Alignment.Center
    ) {
        var state by remember { mutableStateOf<ModelState>(ModelState.Loading) }

        ImageTrimmed(
            urlImage,
            description = name,

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(12.dp),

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

            style = MaterialTheme.typography.titleLarge,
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

        if (showDescription)
            Dialog(
                properties = DialogProperties(usePlatformDefaultWidth = false),
                onDismissRequest = { showDescription = false }
            ) {
                val dialog = (LocalView.current.parent as? DialogWindowProvider)?.window

                SideEffect { dialog?.setDimAmount(0.2f) }

                ItemDescription(
                    name,
                    description,

                    textRarity,
                    colorRarity,

                    urlImage,

                    modifier =
                        Modifier
                            .padding(horizontal = 14.dp)
                            .fillMaxWidth(0.96f),

                    onDismiss = { showDescription = false }
                )
            }
    }
}

@Composable
fun ItemDescription(name: String, description: String, textRarity: String, colorRarity: Color, urlImage: String, modifier: Modifier = Modifier, onDismiss: () -> Unit = {}) {
    Card(modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                name,
                modifier =
                    Modifier.padding(
                        top = 8.dp,

                        start = 18.dp,
                        end = 12.dp
                    ),

                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            ImageTrimmed(
                urlImage,
                description = name,

                modifier =
                    Modifier
                        .height(144.dp)
                        .aspectRatio(1.0f)
                        .padding(6.dp),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                AnnotatedString.fromHtml(
                    description
                        .replace( "\\n", "<br />")
                        .replace(  "\n", "<br />")
                        .replace("\\\"",     "\"")
                ),

                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                "Rarity - $textRarity",

                style = MaterialTheme.typography.bodyLarge,
                color = colorRarity
            )

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.padding(bottom = 6.dp)
            ) { Text("Ok") }
        }
    }
}

@Suppress("HighComplexityLevel")
@Composable
fun LoginPanel(username: String?, nTokensUsed: Int, modifier: Modifier = Modifier, errMsg: String = "", onLogin: (username: String, password: String) -> Unit = { _, _ -> }, onLogout: () -> Unit = {}) {
    val config = LocalConfiguration.current

    val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (username == null) {
        val stateUsername = rememberTextFieldState(initialText = "")
        val statePassword = rememberTextFieldState(initialText = "")

        var showPassword by rememberSaveable { mutableStateOf(false) }

        if (isLandscape) {
            Row(
                modifier = modifier.padding(horizontal = 24.dp)
            ) {
                Column(Modifier.weight(1.0f)) {
                    OutlinedTextField(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(36.dp),

                        state = stateUsername,

                        label = { Text("Username") },

                        contentPadding = OutlinedTextFieldDefaults.contentPaddingWithLabel(
                            top = 0.dp,
                            bottom = 0.dp
                        ),

                        textStyle = MaterialTheme.typography.bodyMedium,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White,

                            unfocusedBorderColor = Color.White,
                            unfocusedLabelColor = Color.White
                        ),

                        lineLimits = TextFieldLineLimits.SingleLine
                    )

                    OutlinedSecureTextField(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(36.dp),

                        state = statePassword,

                        label = { Text("Password") },

                        contentPadding = OutlinedTextFieldDefaults.contentPaddingWithLabel(
                            top = 0.dp,
                            bottom = 0.dp
                        ),

                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White,

                            unfocusedBorderColor = Color.White,
                            unfocusedLabelColor = Color.White
                        ),

                        textObfuscationMode =
                            if (showPassword) TextObfuscationMode.Visible
                            else TextObfuscationMode.RevealLastTyped,

                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector =
                                        if (showPassword) Icons.Default.Visibility
                                        else Icons.Default.VisibilityOff,

                                    modifier = Modifier.size(12.dp),

                                    tint = Color.White,

                                    contentDescription =
                                        if (showPassword) "Hide password"
                                        else "Reveal password"
                                )
                            }
                        }
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.width(244.dp)) {
                    if (errMsg.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))

                        Text(
                            errMsg,

                            modifier = Modifier.fillMaxWidth(),

                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,

                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        onClick = {
                            onLogin(stateUsername.text.toString(), statePassword.text.toString())
                        }
                    ) {
                        Text("Login/Register")
                    }
                }
            }
        } else {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                OutlinedTextField(
                    modifier =
                        Modifier
                            .padding(horizontal = 56.dp)
                            .fillMaxWidth()
                            .height(42.dp),

                    state = stateUsername,

                    label = { Text("Username") },

                    contentPadding = OutlinedTextFieldDefaults.contentPaddingWithLabel(
                        top = 0.dp,
                        bottom = 0.dp
                    ),

                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,

                        unfocusedBorderColor = Color.White,
                        unfocusedLabelColor = Color.White
                    ),

                    lineLimits = TextFieldLineLimits.SingleLine
                )

                OutlinedSecureTextField(
                    modifier =
                        Modifier
                            .padding(horizontal = 56.dp)
                            .fillMaxWidth()
                            .height(42.dp),

                    state = statePassword,

                    label = { Text("Password") },

                    contentPadding = OutlinedTextFieldDefaults.contentPaddingWithLabel(
                        top = 0.dp,
                        bottom = 0.dp
                    ),

                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,

                        unfocusedBorderColor = Color.White,
                        unfocusedLabelColor = Color.White
                    ),

                    textObfuscationMode =
                        if (showPassword) TextObfuscationMode.Visible
                        else              TextObfuscationMode.RevealLastTyped,

                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector =
                                    if (showPassword) Icons.Default.Visibility
                                    else              Icons.Default.VisibilityOff,

                                modifier = Modifier.size(12.dp),

                                tint = Color.White,

                                contentDescription =
                                    if (showPassword)   "Hide password"
                                    else              "Reveal password"
                            )
                        }
                    }
                )

                if (errMsg.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))

                    Text(
                        errMsg,

                        modifier = Modifier.fillMaxWidth(),

                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = {
                        onLogin(stateUsername.text.toString(), statePassword.text.toString())
                    }
                ) {
                    Text("Login/Register")
                }
            }
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier =
                    Modifier
                        .padding(horizontal = 8.dp)
                        .fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Username: $username",

                    modifier =
                        Modifier
                            .weight(1.0f)
                            .padding(top = 4.dp),

                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Spent",

                        modifier =
                            Modifier
                                .padding(
                                    top = 4.dp,
                                    end = 6.dp
                                ),

                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    CounterTokens(nTokensUsed)

                    if (isLandscape) {
                        Spacer(Modifier.width(8.dp))

                        Button(
                            modifier = Modifier.align(Alignment.CenterVertically),
                            onClick = onLogout
                        ) {
                            Text("Log Out")
                        }
                    }
                }
            }

            if (!isLandscape) {
                Spacer(Modifier.height(8.dp))

                Button(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = onLogout
                ) {
                    Text("Log Out")
                }
            }
        }
    }
}

@Composable
fun ItemCategory(name: String) {
    Column {
        Text(
            name,

            modifier =
                Modifier.padding(
                    start = 6.dp,

                    top = 8  .dp,
                    bottom = 1.5.dp
                ),

            style = MaterialTheme.typography.titleLarge,
            lineHeight = 2.5.sp,

            color = Color.White
        )

        Spacer(Modifier.height(0.dp))

        HorizontalDivider(
            modifier = Modifier.width(124.dp),

            thickness = 2.5.dp,
            color = Color.White
        )
    }
}

@Composable
fun TabFilter(name: String, color: Color = Color(0x50B8B8DA), isOutlined: Boolean = false, onClick: () -> Unit = {}) {
    TextButton(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(28.dp),

        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        border = if (isOutlined) BorderStroke(2.5.dp, Color.White) else null,

        colors = ButtonDefaults.buttonColors(color),

        onClick = onClick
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
                    result = ErrorResult(
                        null,
                        req,
                        RuntimeException("Unable to load image from url <$url>")
                    )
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

    ThemeMain {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler) {
            Row(
                Modifier.height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ItemDisplay("Image1", "This is the first image", 19, urlLoading, "hey, its me its verity.", Color(0x3A7F1CFF))
                ItemDisplay("Image2", "This is the second image", 3, urlSuccess, "hey, its me its verity.", Color(0x8E29B4FF))
                ItemDisplay("Image3", "This is the third image", 64, urlFailure, "hey, its me its verity.", Color(0xD4508FFF))
            }
        }
    }
}

@Preview
@Composable
@OptIn(ExperimentalCoilApi::class)
fun ItemDescriptionPreview() {
    val ctx = LocalContext.current
    val handler = AsyncImagePreviewHandler { ContextCompat.getDrawable(ctx, R.drawable.img_test)!!.asImage() }

    ThemeMain {
        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides handler) {
            ItemDescription(
                "Hello there",
                "You know... there are things out there that I just can't seem to put into words... They just have a... certain quality to them that I just can't seem to say out loud. Maybe they weren't meant to be recreated, reimagined and retold by others; rather be left alone and be let free.",

                "this is gay lmao",
                Color.Red,

                "triston.png"
            )
        }
    }
}

@Preview
@Composable
fun LoginPanelPreview() {
    ThemeMain {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            @Suppress("SpellCheckingInspection")
            LoginPanel(
                null,
                0,

                modifier = Modifier.fillMaxWidth(),

                errMsg = "I love gooning"
            )

            @Suppress("SpellCheckingInspection")
            LoginPanel(
                "PDF file",
                100,

                modifier = Modifier.fillMaxWidth(),

                errMsg = "I love gooning"
            )
        }
    }
}

@Preview
@Composable
fun ItemCategoryPreview() {
    ThemeMain {
        ItemCategory("Skibidi")
    }
}

@Preview
@Composable
fun TabFilterPreview() {
    ThemeMain {
        Row {
            TabFilter("Name1")
            TabFilter("NameName2", isOutlined = true)
            TabFilter("NameNameName3")
        }
    }
}
