package io.github.octy1003.timekeeper

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import kotlin.math.max
import kotlin.math.min

enum class ThemeMode { Mint, MaterialYou, Custom }

val MintColor = Color(0xFFBFF5C5)

/** True when the phone can offer wallpaper-based colors (Android 12+). */
val MaterialYouAvailable: Boolean get() = Build.VERSION.SDK_INT >= 31

/**
 * The user's look choices. Compose state, so the whole app recolors the moment something changes.
 *
 * primary   = fills: the UTC card, lit pills, the selected nav pill
 * secondary = text and icons drawn on the background
 */
object ThemeSettings {
    var mode by mutableStateOf(ThemeMode.Mint)
        private set
    var primary by mutableStateOf(MintColor)
        private set
    var secondary by mutableStateOf(MintColor)
        private set
    var pureBlack by mutableStateOf(true)
        private set

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("timekeeper", Context.MODE_PRIVATE)
        prefs = p
        mode = runCatching { ThemeMode.valueOf(p.getString("themeMode", null) ?: "Mint") }
            .getOrDefault(ThemeMode.Mint)
        primary = Color(p.getInt("themePrimary", MintColor.toArgb()))
        secondary = Color(p.getInt("themeSecondary", MintColor.toArgb()))
        pureBlack = p.getBoolean("themePureBlack", true)
    }

    fun selectMode(value: ThemeMode) {
        mode = value
        prefs?.edit()?.putString("themeMode", value.name)?.apply()
    }

    fun selectPrimary(color: Color) {
        primary = color
        prefs?.edit()?.putInt("themePrimary", color.toArgb())?.apply()
    }

    fun selectSecondary(color: Color) {
        secondary = color
        prefs?.edit()?.putInt("themeSecondary", color.toArgb())?.apply()
    }

    fun selectPureBlack(value: Boolean) {
        pureBlack = value
        prefs?.edit()?.putBoolean("themePureBlack", value)?.apply()
    }
}

/** WCAG contrast ratio between two colors: 1 (identical) to 21 (black on white). */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** Black or white, whichever is easier to read on [color]. */
fun readableOn(color: Color): Color =
    if (contrastRatio(color, Color.Black) >= contrastRatio(color, Color.White)) Color.Black else Color.White

// Everything in the UI reads color ROLES (primary, onPrimary, onSurface...), never raw hex,
// so one scheme builder is all it takes to recolor the app.
private fun clockScheme(primary: Color, text: Color, pureBlack: Boolean): ColorScheme {
    val onPrimary = readableOn(primary)
    val bg = if (pureBlack) Color.Black else lerp(Color.Black, primary, 0.07f)
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = text,
        onSecondary = readableOn(text),
        secondaryContainer = primary,                    // selected nav pill
        onSecondaryContainer = onPrimary,
        background = bg,
        onBackground = text,
        surface = bg,
        onSurface = text,
        surfaceContainer = bg,                           // nav bar background
        surfaceContainerHigh = lerp(bg, primary, 0.12f), // "+" button, dialogs
        onSurfaceVariant = lerp(bg, text, 0.75f),        // muted: unselected nav items, secondary text
        outline = lerp(bg, text, 0.5f),                  // borders
    )
}

@Composable
fun ClockTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val mode = ThemeSettings.mode
    val pureBlack = ThemeSettings.pureBlack
    val scheme = when {
        mode == ThemeMode.MaterialYou && Build.VERSION.SDK_INT >= 31 -> {
            // wallpaper colors: one accent for fills and text, like the mint look
            val accent = dynamicDarkColorScheme(context).primary
            clockScheme(accent, accent, pureBlack)
        }
        mode == ThemeMode.Custom -> clockScheme(ThemeSettings.primary, ThemeSettings.secondary, pureBlack)
        else -> clockScheme(MintColor, MintColor, pureBlack)
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
