package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private val ArcadeDarkColorScheme = darkColorScheme(
    primary = ArcadeCyan,
    onPrimary = ShowroomBgBottom,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = ArcadeCyanBright,
    secondary = ArcadeCyanDeep,
    onSecondary = ShowroomBgBottom,
    secondaryContainer = ShowroomSurfaceHigh,
    onSecondaryContainer = ShowroomWhite,
    tertiary = ArcadeSuccess,
    onTertiary = ShowroomBgBottom,
    background = ShowroomBgCenter,
    onBackground = ShowroomWhite,
    surface = ShowroomSurface,
    onSurface = ShowroomWhite,
    surfaceVariant = ShowroomSurfaceHigh,
    onSurfaceVariant = ShowroomMuted,
    surfaceContainerLowest = ShowroomBgBottom,
    surfaceContainerLow = ShowroomBgCenter,
    surfaceContainer = ShowroomSurface,
    surfaceContainerHigh = ShowroomSurfaceHigh,
    surfaceContainerHighest = ShowroomSurfacePressed,
    outline = ShowroomOutline,
    outlineVariant = ShowroomOutlineBright,
    error = ArcadeDanger,
    onError = ShowroomBgBottom,
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF1A3A4A)
}

private val ArcadeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ArcadeDeskTheme(
    customFontPath: String? = null,
    content: @Composable () -> Unit,
) {
    val typography = remember(customFontPath) {
        buildTypographyWithCustomFont(customFontPath)
    }
    MaterialTheme(
        colorScheme = ArcadeDarkColorScheme,
        typography = typography,
        shapes = ArcadeShapes,
        content = content,
    )
}
