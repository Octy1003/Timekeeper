package io.github.octy1003.timekeeper

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Mint = Color(0xFFBFF5C5)

// Everything in the UI reads color ROLES (primary, onPrimary, onSurface...),
// never raw hex, so Material You / custom-hex theming can replace this later.
private val MintScheme = darkColorScheme(
    primary = Mint,
    onPrimary = Color.Black,
    secondaryContainer = Mint,          // selected nav pill
    onSecondaryContainer = Color.Black,
    background = Color.Black,
    onBackground = Mint,
    surface = Color.Black,
    onSurface = Mint,
    surfaceContainer = Color.Black,     // nav bar background
    surfaceContainerHigh = Color(0xFF16201A), // "+" button
)

@Composable
fun ClockTheme(content: @Composable () -> Unit) {
    // TODO: Material You (dynamicDarkColorScheme), custom hex seed, pure-black toggle
    MaterialTheme(colorScheme = MintScheme, content = content)
}
