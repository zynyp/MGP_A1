package app.gdt.csgocaseopeningsim.ui.components

import android.os.Build

import android.graphics.Bitmap
import android.graphics.Color

import androidx.compose.foundation.Image

import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap

import androidx.compose.runtime.Composable

import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember

import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

import coil3.request.ImageRequest
import coil3.request.transformations

import coil3.transform.Transformation
import coil3.size.Size

@Composable
fun ImageTrimmed(id: Int, modifier: Modifier = Modifier, alphaThreshold: Int = 0, description: String) {
    val bitmap        = ImageBitmap.imageResource(id)
    val bitmapTrimmed = remember(bitmap, alphaThreshold) { bitmap.asAndroidBitmap().trimTransparent(alphaThreshold).asImageBitmap() }

    Image(
        bitmap = bitmapTrimmed,
        modifier = modifier,

        contentDescription = description
    )
}

@Composable
fun ImageTrimmed(url: String, modifier: Modifier = Modifier, alphaThreshold: Int = 0, description: String, onState: (AsyncImagePainter.State) -> Unit = {}) {
    val ctx = LocalContext.current

    AsyncImage(
        model =
            ImageRequest.Builder(ctx)
                .data(url)
                .transformations(TransformationTrimTransparent())
                .build(),

        modifier = modifier,

        contentDescription = description,

        onState = onState
    )
}

private class TransformationTrimTransparent(private val alphaThreshold: Int = 0) : Transformation() {
    override val cacheKey: String = "trim_transparent_alpha$alphaThreshold"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        return (
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && input.config == Bitmap.Config.HARDWARE) input.copy(Bitmap.Config.ARGB_8888, false)
            else input
        ).trimTransparent(alphaThreshold)
    }
}

@Suppress("HighComplexityLevel")
private fun Bitmap.trimTransparent(alphaThreshold: Int = 0): Bitmap {
    val pixels = IntArray(width * height)

    getPixels(pixels, 0, width, 0, 0, width, height)

    var xMin = width
    var xMax = -1
    var yMin = height
    var yMax = -1

    for (y in 0 until height) {
        for (x in 0 until width) {
            if (Color.alpha(pixels[x + y * width]) <= alphaThreshold) continue

            if (x < xMin) xMin = x
            if (x > xMax) xMax = x
            if (y < yMin) yMin = y
            if (y > yMax) yMax = y
        }
    }

    return (
        if (
            xMax < 0 ||
            yMax < 0 ||

            (
                xMin <= 0 && xMax >=  width - 1 &&
                yMin <= 0 && yMax >= height - 1
            )
        ) this
        else
            Bitmap.createBitmap(
                this,

                xMin,
                yMin,

                xMax - xMin + 1,
                yMax - yMin + 1
            )
    )
}
