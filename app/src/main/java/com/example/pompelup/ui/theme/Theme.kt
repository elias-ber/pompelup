package com.example.pompelup.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


private val PompelupColorScheme = lightColorScheme(

    // Couleur principale : boutons, champs actifs, indicateurs de chargement
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlue,

    // Couleur secondaire : éléments moins importants
    secondary = TextSecondary,
    onSecondary = Color.White,

    // Élément sélectionné (filtres du classement)
    secondaryContainer = PrimaryBlue,
    onSecondaryContainer = Color.White,

    // Couleur d'accent : favoris, stations plus chères
    tertiary = AccentOrange,
    onTertiary = TextPrimary,

    // Fonds de l'app et des cartes
    background = Color.White,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,

    // Fonds utilisés par défaut par Material (sinon violet clair)
    surfaceContainerLow = Color.White,      // fiche station
    surfaceContainer = Color.White,         // barre du bas
    surfaceContainerHigh = Color.White,     // boîtes de dialogue
    surfaceContainerHighest = Color.White,  // cartes, champ de recherche

    // Séparateurs et contours
    outline = TextSecondary,
    outlineVariant = DividerGray,

    // Messages d'erreur
    error = ErrorOrange,
    onError = Color.White
)

// Arrondis des composants
private val PompelupShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),  // champs de texte, petits blocs
    medium = RoundedCornerShape(22.dp),      // cartes
    large = RoundedCornerShape(18.dp),       // boutons, panneaux de la carte
    extraLarge = RoundedCornerShape(26.dp)   // fiche station, boîtes de dialogue
)

@Composable
fun PompelupTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = PompelupColorScheme,
        typography = Typography,
        shapes = PompelupShapes,
        content = content
    )
}
