package app.gdt.csgocaseopeningsim.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun ThemeMain(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = TypographyMain,
        content = content
    )
}
