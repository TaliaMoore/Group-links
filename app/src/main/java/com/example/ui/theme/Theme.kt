package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StatusColors(
    val joinedHighlight: Color,
    val onJoinedHighlight: Color,
    val joinedCardTint: Color,
    val joinedBorder: Color,
    val notJoinedHighlight: Color,
    val onNotJoinedHighlight: Color,
    val notJoinedCardTint: Color,
    val notJoinedBorder: Color,
)

private val LightStatusColors = StatusColors(
    joinedHighlight = JoinedHighlightLight,
    onJoinedHighlight = OnJoinedHighlightLight,
    joinedCardTint = JoinedCardTintLight,
    joinedBorder = JoinedBorderLight,
    notJoinedHighlight = NotJoinedHighlightLight,
    onNotJoinedHighlight = OnNotJoinedHighlightLight,
    notJoinedCardTint = NotJoinedCardTintLight,
    notJoinedBorder = NotJoinedBorderLight,
)

private val DarkStatusColors = StatusColors(
    joinedHighlight = JoinedHighlightDark,
    onJoinedHighlight = OnJoinedHighlightDark,
    joinedCardTint = JoinedCardTintDark,
    joinedBorder = JoinedBorderDark,
    notJoinedHighlight = NotJoinedHighlightDark,
    onNotJoinedHighlight = OnNotJoinedHighlightDark,
    notJoinedCardTint = NotJoinedCardTintDark,
    notJoinedBorder = NotJoinedBorderDark,
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = OnEmeraldPrimaryContainer,
    secondary = PineSecondary,
    onSecondary = OnPineSecondary,
    secondaryContainer = PineSecondaryContainer,
    onSecondaryContainer = OnPineSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = OnAmberTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = OnAmberTertiaryContainer,
    error = CoralError,
    onError = OnCoralError,
    errorContainer = CoralErrorContainer,
    onErrorContainer = OnCoralErrorContainer,
    background = MintIvoryBackground,
    onBackground = OnMintIvoryBackground,
    surface = PureCardSurface,
    onSurface = OnPureCardSurface,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = OnSageSurfaceVariant,
    outline = SageOutline,
    outlineVariant = SageOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = OnDarkEmeraldPrimary,
    primaryContainer = DarkEmeraldPrimaryContainer,
    onPrimaryContainer = OnDarkEmeraldPrimaryContainer,
    secondary = DarkPineSecondary,
    onSecondary = OnDarkPineSecondary,
    secondaryContainer = DarkPineSecondaryContainer,
    onSecondaryContainer = OnDarkPineSecondaryContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = OnDarkAmberTertiary,
    tertiaryContainer = DarkAmberTertiaryContainer,
    onTertiaryContainer = OnDarkAmberTertiaryContainer,
    error = DarkCoralError,
    onError = OnDarkCoralError,
    errorContainer = DarkCoralErrorContainer,
    onErrorContainer = OnDarkCoralErrorContainer,
    background = DeepForestBackground,
    onBackground = OnDeepForestBackground,
    surface = DeepPineSurface,
    onSurface = OnDeepPineSurface,
    surfaceVariant = DeepMossSurfaceVariant,
    onSurfaceVariant = OnDeepMossSurfaceVariant,
    outline = DeepMossOutline,
    outlineVariant = DeepMossOutlineVariant,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun GroupLinksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
