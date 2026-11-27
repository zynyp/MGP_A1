package app.gdt.csgocaseopeningsim.ui.theme

import androidx.compose.material3.Typography

import androidx.compose.ui.text.font.Font

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import app.gdt.csgocaseopeningsim.R

val FontFamilyCounterStrike = FontFamily(
    Font(R.font.counterstrike_regular, FontWeight.Normal)
)

private val TypographyDefault = Typography()

val TypographyMain = Typography(
    displayLarge  = TypographyDefault.displayLarge .copy(fontFamily = FontFamilyCounterStrike),
    displayMedium = TypographyDefault.displayMedium.copy(fontFamily = FontFamilyCounterStrike),
    displaySmall  = TypographyDefault.displaySmall .copy(fontFamily = FontFamilyCounterStrike),

    headlineLarge  = TypographyDefault.headlineLarge .copy(fontFamily = FontFamilyCounterStrike),
    headlineMedium = TypographyDefault.headlineMedium.copy(fontFamily = FontFamilyCounterStrike),
    headlineSmall  = TypographyDefault.headlineSmall .copy(fontFamily = FontFamilyCounterStrike),

    titleLarge  = TypographyDefault.titleLarge .copy(fontFamily = FontFamilyCounterStrike),
    titleMedium = TypographyDefault.titleMedium.copy(fontFamily = FontFamilyCounterStrike),
    titleSmall  = TypographyDefault.titleSmall .copy(fontFamily = FontFamilyCounterStrike),

    bodyLarge  = TypographyDefault.bodyLarge .copy(fontFamily = FontFamilyCounterStrike),
    bodyMedium = TypographyDefault.bodyMedium.copy(fontFamily = FontFamilyCounterStrike),
    bodySmall  = TypographyDefault.bodySmall .copy(fontFamily = FontFamilyCounterStrike),

    labelLarge  = TypographyDefault.labelLarge .copy(fontFamily = FontFamilyCounterStrike),
    labelMedium = TypographyDefault.labelMedium.copy(fontFamily = FontFamilyCounterStrike),
    labelSmall  = TypographyDefault.labelSmall .copy(fontFamily = FontFamilyCounterStrike),
)
