package com.example.pompelup.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val PompelupColorScheme = lightColorScheme(

    // Couleur principale : boutons, champs actifs, indicateurs de chargement
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlue,

    // Couleur secondaire : éléments moins importants
    secondary = TextSecondary,
    onSecondary = Color.White,

    // Couleur d'accent : favoris
    tertiary = AccentOrange,
    onTertiary = Color.White,

    // Fonds de l'app et des cartes
    background = Color.White,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,

    // Séparateurs et contours
    outline = TextSecondary,
    outlineVariant = DividerGray,

    // Messages d'erreur
    error = ErrorOrange,
    onError = Color.White
)

@Composable
fun PompelupTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = PompelupColorScheme,
        typography = Typography,
        content = content
    )
}
