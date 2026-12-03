package io.github.octy1003.timekeeper

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val PickerMono = FontFamily.Monospace

private fun hsvOf(color: Color): FloatArray {
    val out = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), out) // hue 0..360, saturation 0..1, brightness 0..1
    return out
}

/** "BFF5C5" */
fun hexOf(color: Color): String = String.format(Locale.ROOT, "%06X", color.toArgb() and 0xFFFFFF)

/** Accepts "BFF5C5" or "#bff5c5"; returns null for anything else. */
private fun parseHex(text: String): Color? {
    val t = text.trim().removePrefix("#")
    if (t.length != 6) return null
    if (!t.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
    return Color(0xFF000000L or t.toLong(16))
}

/**
 * Pick a color with hue / saturation / brightness bars or a hex code.
 * [asFill] is true for colors used as fills (needs less contrast) and false for text colors.
 */
@Composable
fun ColorPickerDialog(
    title: String,
    initial: Color,
    asFill: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Color) -> Unit,
) {
    val start = remember { hsvOf(initial) }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var bright by remember { mutableFloatStateOf(start[2]) }
    var current by remember { mutableStateOf(initial) }
    var hexText by remember { mutableStateOf(hexOf(initial)) }

    fun fromBars() {
        current = Color.hsv(hue.coerceIn(0f, 359.99f), sat.coerceIn(0f, 1f), bright.coerceIn(0f, 1f))
        hexText = hexOf(current)
    }

    fun fromColor(color: Color) {
        current = color
        val hsv = hsvOf(color)
        hue = hsv[0]
        sat = hsv[1]
        bright = hsv[2]
    }

    val background = MaterialTheme.colorScheme.background
    val ratio = contrastRatio(current, background)
    val needed = if (asFill) 3f else 4.5f
    val h = hue.coerceIn(0f, 359.99f)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // what it will look like
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(background)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (asFill) {
                        Text(
                            "CET",
                            color = readableOn(current),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(current)
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                        )
                    } else {
                        Text("17:18:03", color = current, fontSize = 26.sp, fontFamily = PickerMono, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("#$hexText", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontFamily = PickerMono, fontSize = 14.sp)
                }

                OutlinedTextField(
                    value = hexText,
                    onValueChange = { raw ->
                        val cleaned = raw.removePrefix("#").filter { it.isLetterOrDigit() }.take(6).uppercase(Locale.ROOT)
                        hexText = cleaned
                        parseHex(cleaned)?.let { fromColor(it) }
                    },
                    label = { Text("Hex code") },
                    prefix = { Text("#") },
                    singleLine = true,
                    isError = parseHex(hexText) == null,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth(),
                )

                BarLabel("Hue", "${h.toInt()}°")
                GradientBar(
                    fraction = h / 360f,
                    colors = (0..6).map { Color.hsv((it * 60f).coerceAtMost(359.99f), 1f, 1f) },
                    thumbColor = current,
                    onFraction = {
                        hue = it * 360f
                        fromBars()
                    },
                )
                BarLabel("Saturation", "${(sat * 100).toInt()}%")
                GradientBar(
                    fraction = sat,
                    colors = listOf(Color.hsv(h, 0f, bright), Color.hsv(h, 1f, bright)),
                    thumbColor = current,
                    onFraction = {
                        sat = it
                        fromBars()
                    },
                )
                BarLabel("Brightness", "${(bright * 100).toInt()}%")
                GradientBar(
                    fraction = bright,
                    colors = listOf(Color.hsv(h, sat, 0f), Color.hsv(h, sat, 1f)),
                    thumbColor = current,
                    onFraction = {
                        bright = it
                        fromBars()
                    },
                )

                if (ratio < needed) {
                    Text(
                        "Hard to see on the background (contrast ${String.format(Locale.ROOT, "%.1f", ratio)}:1, " +
                            "aim for ${if (asFill) "3" else "4.5"}:1 or more)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    )
                }
            }
        },
        // buttons use the text color, so they stay readable whatever primary color is being picked
        confirmButton = {
            TextButton(
                enabled = parseHex(hexText) != null,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                onClick = {
                    onConfirm(current)
                    onDismiss()
                },
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            ) { Text("Cancel") }
        },
    )
}

@Composable
private fun BarLabel(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(name, fontSize = 13.sp, fontFamily = PickerMono)
        Spacer(Modifier.weight(1f))
        Text(value, fontSize = 13.sp, fontFamily = PickerMono, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}

/** A gradient track with a round handle. Tap or drag anywhere on it. */
@Composable
private fun GradientBar(
    fraction: Float,
    colors: List<Color>,
    thumbColor: Color,
    onFraction: (Float) -> Unit,
) {
    val latest by rememberUpdatedState(onFraction)
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(32.dp)
            .pointerInput(Unit) {
                val r = 14.dp.toPx()
                detectTapGestures { p -> latest(((p.x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)) }
            }
            .pointerInput(Unit) {
                val r = 14.dp.toPx()
                detectHorizontalDragGestures(
                    onDragStart = { p -> latest(((p.x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        latest(((change.position.x - r) / (size.width - 2 * r)).coerceIn(0f, 1f))
                    },
                )
            }
            .drawBehind {
                val r = 14.dp.toPx()
                val trackHeight = 12.dp.toPx()
                drawRoundRect(
                    brush = Brush.horizontalGradient(colors),
                    topLeft = Offset(0f, (size.height - trackHeight) / 2),
                    size = Size(size.width, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2),
                )
                val cx = r + fraction.coerceIn(0f, 1f) * (size.width - 2 * r)
                val center = Offset(cx, size.height / 2)
                drawCircle(Color.White, radius = r, center = center)
                drawCircle(Color.Black, radius = r - 2.dp.toPx(), center = center)
                drawCircle(thumbColor, radius = r - 4.dp.toPx(), center = center)
            },
    )
}
