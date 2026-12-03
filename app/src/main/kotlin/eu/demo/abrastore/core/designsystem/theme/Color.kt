package eu.demo.abrastore.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand palette: deep warehouse blue + amber accent (used when dynamic color is unavailable).
private val Blue10 = Color(0xFF001A41)
private val Blue20 = Color(0xFF002E69)
private val Blue30 = Color(0xFF004494)
private val Blue40 = Color(0xFF1F5BB5)
private val Blue80 = Color(0xFFADC6FF)
private val Blue90 = Color(0xFFD8E2FF)

private val Slate10 = Color(0xFF131C2B)
private val Slate20 = Color(0xFF283141)
private val Slate30 = Color(0xFF3E4759)
private val Slate40 = Color(0xFF565E71)
private val Slate80 = Color(0xFFBEC6DC)
private val Slate90 = Color(0xFFDAE2F9)

private val Amber10 = Color(0xFF2A1800)
private val Amber20 = Color(0xFF462A00)
private val Amber30 = Color(0xFF643F00)
private val Amber40 = Color(0xFF845400)
private val Amber80 = Color(0xFFFFB95C)
private val Amber90 = Color(0xFFFFDDB7)

private val Red10 = Color(0xFF410002)
private val Red20 = Color(0xFF690005)
private val Red30 = Color(0xFF93000A)
private val Red40 = Color(0xFFBA1A1A)
private val Red80 = Color(0xFFFFB4AB)
private val Red90 = Color(0xFFFFDAD6)

private val Neutral6 = Color(0xFF111318)
private val Neutral10 = Color(0xFF1A1B20)
private val Neutral12 = Color(0xFF1E1F25)
private val Neutral17 = Color(0xFF282A2F)
private val Neutral22 = Color(0xFF33353A)
private val Neutral90 = Color(0xFFE2E2E9)
private val Neutral94 = Color(0xFFEEEDF4)
private val Neutral96 = Color(0xFFF3F3FA)
private val Neutral98 = Color(0xFFF9F9FF)
private val NeutralVariant30 = Color(0xFF44474F)
private val NeutralVariant50 = Color(0xFF74777F)
private val NeutralVariant60 = Color(0xFF8E9099)
private val NeutralVariant80 = Color(0xFFC4C6D0)
private val NeutralVariant90 = Color(0xFFE0E2EC)

internal val LightColors = lightColorScheme(
    primary = Blue40,
    onPrimary = Color.White,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue10,
    secondary = Slate40,
    onSecondary = Color.White,
    secondaryContainer = Slate90,
    onSecondaryContainer = Slate10,
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Amber10,
    error = Red40,
    onError = Color.White,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = Neutral98,
    onBackground = Neutral10,
    surface = Neutral98,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Neutral96,
    surfaceContainer = Neutral94,
    surfaceContainerHigh = Color(0xFFE8E7EF),
    surfaceContainerHighest = Neutral90,
    outline = NeutralVariant50,
    outlineVariant = NeutralVariant80,
)

internal val DarkColors = darkColorScheme(
    primary = Blue80,
    onPrimary = Blue20,
    primaryContainer = Blue30,
    onPrimaryContainer = Blue90,
    secondary = Slate80,
    onSecondary = Slate20,
    secondaryContainer = Slate30,
    onSecondaryContainer = Slate90,
    tertiary = Amber80,
    onTertiary = Amber20,
    tertiaryContainer = Amber30,
    onTertiaryContainer = Amber90,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    background = Neutral6,
    onBackground = Neutral90,
    surface = Neutral6,
    onSurface = Neutral90,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Neutral10,
    surfaceContainer = Neutral12,
    surfaceContainerHigh = Neutral17,
    surfaceContainerHighest = Neutral22,
    outline = NeutralVariant60,
    outlineVariant = NeutralVariant30,
)

/** Festive palette of the confetti effect (matches the colors of the ABRA brand artwork). */
val ConfettiPalette = listOf(
    Color(0xFFE6007E),
    Color(0xFFFFB300),
    Color(0xFF1E88E5),
    Color(0xFF43A047),
    Color(0xFFFF7043),
    Color(0xFF00ACC1),
    Color(0xFF8E24AA),
)

/** The easter egg screen is white in both themes, as the brief requires. */
val EasterEggBackground = Color.White
