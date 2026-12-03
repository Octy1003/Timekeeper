package io.github.octy1003.timekeeper

import android.content.Context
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AboutMono = FontFamily.Monospace

private enum class ColorTarget { Primary, Secondary }

@Composable
private fun mutedText(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val version = remember { appVersion(context) }
    var picking by remember { mutableStateOf<ColorTarget?>(null) }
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
            ModePill("Mint", mode == ThemeMode.Mint, true, { ThemeSettings.selectMode(ThemeMode.Mint) }, Modifier.weight(1f))
            ModePill(
                "Material You",
                mode == ThemeMode.MaterialYou,
                MaterialYouAvailable,
                { ThemeSettings.selectMode(ThemeMode.MaterialYou) },
                Modifier.weight(1f),
            )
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

        if (mode == ThemeMode.Custom) {
            ColorRow("Primary", "cards, pills, selected tab", ThemeSettings.primary) { picking = ColorTarget.Primary }
            ColorRow("Secondary", "text and icons", ThemeSettings.secondary) { picking = ColorTarget.Secondary }
            TextButton(
                onClick = {
                    ThemeSettings.selectPrimary(MintColor)
                    ThemeSettings.selectSecondary(MintColor)
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            ) { Text("Reset to mint", fontFamily = AboutMono) }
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
                Text("Pure black background", fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
                Text(
                    "On: easier on OLED screens. Off: a very dark tint of your primary color.",
                    fontSize = 12.sp,
                    fontFamily = AboutMono,
                    color = mutedText(),
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = ThemeSettings.pureBlack, onCheckedChange = { ThemeSettings.selectPureBlack(it) })
        }

        SectionTitle("Credits")
        CreditItem("Timekeeper", "Open source, MIT license", "https://github.com/Octy1003/Timekeeper")
        CreditItem(
            "PTB time servers",
            "Default time reference: Physikalisch-Technische Bundesanstalt, Germany's national metrology institute",
            "https://www.ptb.de",
        )
        CreditItem("Material Icons", "Google, Apache 2.0 license", "https://fonts.google.com/icons")
        CreditItem(
            "Jetpack Compose",
            "Android Open Source Project, Apache 2.0 license",
            "https://developer.android.com/jetpack/compose",
        )
        CreditItem(
            "world-daylight-map",
            "Land outlines and the day/night map idea by Paul Noble, MIT license. Land shapes: Natural Earth",
            "https://github.com/pauljnoble/world-daylight-map",
        )
        Text(
            "Designed by hand on a phone, written together with Claude.",
            fontSize = 12.sp,
            fontFamily = AboutMono,
            color = mutedText(),
            modifier = Modifier.padding(top = 8.dp),
        )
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
}

@Composable
private fun SectionTitle(text: String) {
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

@Composable
private fun CreditItem(title: String, detail: String, url: String) {
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            // no browser installed? then nothing happens instead of a crash
            .clickable { runCatching { uriHandler.openUri(url) } }
            .padding(vertical = 4.dp),
    ) {
        Text("$title ↗", fontSize = 15.sp, fontFamily = AboutMono, fontWeight = FontWeight.Bold)
        Text(detail, fontSize = 12.sp, fontFamily = AboutMono, color = mutedText())
    }
}

private fun appVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
} catch (e: Exception) {
    "?"
}
