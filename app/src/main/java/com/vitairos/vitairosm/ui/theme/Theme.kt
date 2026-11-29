package com.vitairos.vitairosm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val VitairosColors = lightColorScheme(
    primary = CianTexto,
    onPrimary = BlancoBase,
    secondary = VerdeContinuidad,
    tertiary = AzulDigital,
    background = BlancoBase,
    onBackground = NavyPrincipal,
    surface = BlancoBase,
    onSurface = NavyPrincipal,
    surfaceVariant = FondoSecundario,
    onSurfaceVariant = GrisAzulado,
    primaryContainer = MintSuave,
    secondaryContainer = AzulSuave
)

@Composable
fun VitairosMTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VitairosColors, content = content)
}