package io.github.octy1003.timekeeper

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

internal val AboutMono = FontFamily.Monospace

private enum class ColorTarget { Primary, Secondary }

@Composable
internal fun mutedText(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    var showCredits by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showCredits) { showCredits = false }
    if (showCredits) {
        CreditsScreen(modifier, onBack = { showCredits = false })
    } else {
        AboutMain(modifier, onCredits = { showCredits = true })
    }
}

@Composable
private fun AboutMain(modifier: Modifier, onCredits: () -> Unit) {
    val context = LocalContext.current
    val version = remember { appVersion(context) }
    var picking by remember { mutableStateOf<ColorTarget?>(null) }
    var savingPalette by remember { mutableStateOf(false) }
    var addingLocation by remember { mutableStateOf(false) }
    val mode = ThemeSettings.mode

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Timekeeper", fontSize = 30.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
        Text("version $version", fontSize = 13.sp, fontFamily = AboutMono, color = mutedText())
        Text(
            "Timezone codes at a glance, and how wrong your phone's clock is.",
            fontSize = 14.sp,
            fontFamily = AboutMono,
        )

        SectionTitle("Appearance")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModePill(
                "Material You",
                mode == ThemeMode.MaterialYou,
                MaterialYouAvailable,
                { ThemeSettings.selectMode(ThemeMode.MaterialYou) },
                Modifier.weight(1f),
            )
            ModePill("Mint", mode == ThemeMode.Mint, true, { ThemeSettings.selectMode(ThemeMode.Mint) }, Modifier.weight(1f))
            ModePill("Custom", mode == ThemeMode.Custom, true, { ThemeSettings.selectMode(ThemeMode.Custom) }, Modifier.weight(1f))
        }
        Text(
            when {
                mode == ThemeMode.Mint -> "The look from the mockups."
                mode == ThemeMode.MaterialYou && MaterialYouAvailable -> "Follows your wallpaper colors."
                mode == ThemeMode.MaterialYou -> "Needs Android 12 or newer, so mint is used."
                else -> "Pick your own colors."
            },
            fontSize = 13.sp,
            fontFamily = AboutMono,
            color = mutedText(),
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val brightness = ThemeSettings.brightness
            ModePill("System", brightness == Brightness.System, true, { ThemeSettings.selectBrightness(Brightness.System) }, Modifier.weight(1f))
            ModePill("Light", brightness == Brightness.Light, true, { ThemeSettings.selectBrightness(Brightness.Light) }, Modifier.weight(1f))
            ModePill("Dark", brightness == Brightness.Dark, true, { ThemeSettings.selectBrightness(Brightness.Dark) }, Modifier.weight(1f))
        }

        if (mode == ThemeMode.Custom) {
            ColorRow("Primary", "cards, pills, selected tab", ThemeSettings.primary) { picking = ColorTarget.Primary }
            ColorRow("Secondary", "text and icons", ThemeSettings.secondary) { picking = ColorTarget.Secondary }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = { savingPalette = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                ) { Text("Save palette", fontFamily = AboutMono) }
                TextButton(
                    onClick = {
                        ThemeSettings.selectPrimary(MintColor)
                        ThemeSettings.selectSecondary(MintColor)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                ) { Text("Reset to mint", fontFamily = AboutMono) }
            }
            ThemeSettings.palettes.toList().forEach { palette -> PaletteRow(palette) }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { ThemeSettings.selectPureBlack(!ThemeSettings.pureBlack) }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Pure black / white background", fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
                Text(
                    "On: true black (white in light mode), easiest on OLED screens. Off: soft dark gray.",
                    fontSize = 12.sp,
                    fontFamily = AboutMono,
                    color = mutedText(),
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = ThemeSettings.pureBlack, onCheckedChange = { ThemeSettings.selectPureBlack(it) })
        }

        SectionTitle("Location")
        Text(
            "Mark your place on the world map. It stays on this phone, and no location permission is used.",
            fontSize = 12.sp,
            fontFamily = AboutMono,
            color = mutedText(),
        )
        LocationStore.places.toList().forEach { place ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(place.name, fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
                    Text(
                        String.format(Locale.ROOT, "%.2f, %.2f", place.lat, place.lon),
                        fontSize = 12.sp,
                        fontFamily = AboutMono,
                        color = mutedText(),
                    )
                }
                TextButton(
                    onClick = { LocationStore.remove(place) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                ) { Text("Remove", fontFamily = AboutMono) }
            }
        }
        ModePill("Add location", false, true, { addingLocation = true }, Modifier.fillMaxWidth())

        SectionTitle("More")
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onCredits)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Credits and licences", fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
                Text("Who made Timekeeper, and what it is built with", fontSize = 12.sp, fontFamily = AboutMono, color = mutedText())
            }
            Text("›", fontSize = 22.sp, fontFamily = AboutMono, color = mutedText())
        }
    }

    when (picking) {
        ColorTarget.Primary -> ColorPickerDialog(
            title = "Primary color",
            initial = ThemeSettings.primary,
            asFill = true,
            onDismiss = { picking = null },
            onConfirm = { ThemeSettings.selectPrimary(it) },
        )
        ColorTarget.Secondary -> ColorPickerDialog(
            title = "Secondary color",
            initial = ThemeSettings.secondary,
            asFill = false,
            onDismiss = { picking = null },
            onConfirm = { ThemeSettings.selectSecondary(it) },
        )
        null -> Unit
    }
    if (savingPalette) SavePaletteDialog(onDismiss = { savingPalette = false })
    if (addingLocation) AddLocationDialog(onDismiss = { addingLocation = false })
}

@Composable
private fun PaletteRow(palette: SavedPalette) {
    val outline = MaterialTheme.colorScheme.outline
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { ThemeSettings.applyPalette(palette) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(palette.primary).border(1.dp, outline, CircleShape))
        Spacer(Modifier.width(6.dp))
        Box(Modifier.size(28.dp).clip(CircleShape).background(palette.secondary).border(1.dp, outline, CircleShape))
        Spacer(Modifier.width(12.dp))
        Text(palette.name, fontSize = 14.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        TextButton(
            onClick = { ThemeSettings.deletePalette(palette) },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) { Text("Delete", fontFamily = AboutMono, fontSize = 12.sp) }
    }
}

@Composable
private fun SavePaletteDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text("Save palette") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Saves the current primary (#${hexOf(ThemeSettings.primary)}) and secondary (#${hexOf(ThemeSettings.secondary)}) colors.",
                    fontSize = 13.sp,
                    color = mutedText(),
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    ThemeSettings.savePalette(name)
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            ) { Text("Save") }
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
internal fun SectionTitle(text: String) {
    Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text, fontSize = 18.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
        Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .clip(shape)
            .then(if (selected) Modifier.background(colors.primary) else Modifier.border(1.dp, colors.outline, shape))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontFamily = AboutMono,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            color = when {
                selected -> colors.onPrimary
                enabled -> colors.onSurface
                else -> colors.onSurface.copy(alpha = 0.35f)
            },
        )
    }
}

@Composable
private fun ColorRow(title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 12.sp, fontFamily = AboutMono, color = mutedText())
        }
        Text("#${hexOf(color)}", fontSize = 14.sp, fontFamily = AboutMono, color = mutedText())
    }
}

private fun appVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
} catch (e: Exception) {
    "?"
}
