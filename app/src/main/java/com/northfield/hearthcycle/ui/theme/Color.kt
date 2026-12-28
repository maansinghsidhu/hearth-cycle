package com.northfield.hearthcycle.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightBackground = Color(0xFFFAF7F2)
val LightSurface = Color(0xFFFAF7F2)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF4EFE6)
val LightSurfaceContainer = Color(0xFFEDE6DA)
val LightSurfaceContainerHigh = Color(0xFFE4DBCD)
val LightOnSurface = Color(0xFF1E1B18)
val LightOnSurfaceVariant = Color(0xFF544D46)
val LightOutline = Color(0xFF756C61)
val LightOutlineVariant = Color(0xFFD6CCBE)

val LightPrimary = Color(0xFFAD3808)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFDBCD)
val LightOnPrimaryContainer = Color(0xFF3B0E00)

val LightSecondary = Color(0xFF2D6A4F)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD4EDE0)
val LightOnSecondaryContainer = Color(0xFF0B291B)

val LightTertiary = Color(0xFF8A5A19)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF7E3C3)
val LightOnTertiaryContainer = Color(0xFF2C1A00)

val LightError = Color(0xFFB3261E)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF9DEDC)
val LightOnErrorContainer = Color(0xFF410E0B)

val DarkBackground = Color(0xFF171412)
val DarkSurface = Color(0xFF171412)
val DarkSurfaceContainerLowest = Color(0xFF120F0D)
val DarkSurfaceContainerLow = Color(0xFF1F1B18)
val DarkSurfaceContainer = Color(0xFF26211D)
val DarkSurfaceContainerHigh = Color(0xFF312B26)
val DarkOnSurface = Color(0xFFF4EFE8)
val DarkOnSurfaceVariant = Color(0xFFCBC2B8)
val DarkOutline = Color(0xFF968C81)
val DarkOutlineVariant = Color(0xFF484038)

val DarkPrimary = Color(0xFFFF8A5B)
val DarkOnPrimary = Color(0xFF3E1000)
val DarkPrimaryContainer = Color(0xFF7C2A07)
val DarkOnPrimaryContainer = Color(0xFFFFDBCD)

val DarkSecondary = Color(0xFF74C69D)
val DarkOnSecondary = Color(0xFF072B1A)
val DarkSecondaryContainer = Color(0xFF1B4332)
val DarkOnSecondaryContainer = Color(0xFFD8F3DC)

val DarkTertiary = Color(0xFFE2B066)
val DarkOnTertiary = Color(0xFF2E1B00)
val DarkTertiaryContainer = Color(0xFF5C3B0B)
val DarkOnTertiaryContainer = Color(0xFFFCE8CA)

val DarkError = Color(0xFFF2B8B5)
val DarkOnError = Color(0xFF601410)
val DarkErrorContainer = Color(0xFF8C1D18)
val DarkOnErrorContainer = Color(0xFFF9DEDC)

val HearthLightColorScheme =
    lightColorScheme(
        primary = LightPrimary,
        onPrimary = LightOnPrimary,
        primaryContainer = LightPrimaryContainer,
        onPrimaryContainer = LightOnPrimaryContainer,
        secondary = LightSecondary,
        onSecondary = LightOnSecondary,
        secondaryContainer = LightSecondaryContainer,
        onSecondaryContainer = LightOnSecondaryContainer,
        tertiary = LightTertiary,
        onTertiary = LightOnTertiary,
        tertiaryContainer = LightTertiaryContainer,
        onTertiaryContainer = LightOnTertiaryContainer,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceContainer,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = LightSurfaceContainerLowest,
        surfaceContainerLow = LightSurfaceContainerLow,
        surfaceContainer = LightSurfaceContainer,
        surfaceContainerHigh = LightSurfaceContainerHigh,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        error = LightError,
        onError = LightOnError,
        errorContainer = LightErrorContainer,
        onErrorContainer = LightOnErrorContainer,
    )

val HearthDarkColorScheme =
    darkColorScheme(
        primary = DarkPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = DarkPrimaryContainer,
        onPrimaryContainer = DarkOnPrimaryContainer,
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        secondaryContainer = DarkSecondaryContainer,
        onSecondaryContainer = DarkOnSecondaryContainer,
        tertiary = DarkTertiary,
        onTertiary = DarkOnTertiary,
        tertiaryContainer = DarkTertiaryContainer,
        onTertiaryContainer = DarkOnTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceContainer,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = DarkSurfaceContainerLowest,
        surfaceContainerLow = DarkSurfaceContainerLow,
        surfaceContainer = DarkSurfaceContainer,
        surfaceContainerHigh = DarkSurfaceContainerHigh,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = DarkError,
        onError = DarkOnError,
        errorContainer = DarkErrorContainer,
        onErrorContainer = DarkOnErrorContainer,
    )
