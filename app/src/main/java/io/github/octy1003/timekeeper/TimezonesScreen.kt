package io.github.octy1003.timekeeper

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/** All eyeballed sizes live here, so real specs can replace them in one spot. */
private object Dims {
    val ScreenPadding = 16.dp
    val TopPadding = 24.dp
    val BlockSpacing = 28.dp
    val UtcCardRadius = 48.dp

    val Abbr: TextUnit = 24.sp
    val Clock: TextUnit = 28.sp
    val ClockDayMark: TextUnit = 16.sp
    val Name: TextUnit = 13.sp
    val NameLineHeight: TextUnit = 16.sp
    val Offset: TextUnit = 13.sp
    val Cities: TextUnit = 10.sp
    val SwitchDate: TextUnit = 10.sp
}

private val Mono = FontFamily.Monospace
private val ClockStyle = TextStyle(
    fontFamily = Mono,
    fontWeight = FontWeight.SemiBold,
    fontSize = Dims.Clock,
)

@Composable
private fun dimColor(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

@Composable
fun TimezonesScreen(modifier: Modifier = Modifier) {
    val now by rememberNow()
    val zones = ZoneStore.zones
    var picking by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = Dims.ScreenPadding),
        contentPadding = PaddingValues(top = Dims.TopPadding, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(Dims.BlockSpacing),
    ) {
        item { UtcCard(now) }
        itemsIndexed(zones, key = { _, def -> def.zoneId.id }) { index, def ->
            ZoneBlock(def, now, canMoveUp = index > 0, canMoveDown = index < zones.lastIndex)
        }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FilledIconButton(
                    onClick = { picking = true },
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                ) { Icon(Icons.Filled.Add, contentDescription = "Add timezone") }
            }
        }
        if (zones.isNotEmpty()) {
            item {
                Text(
                    "Long-press a zone to move or remove it",
                    fontSize = Dims.Cities,
                    fontFamily = Mono,
                    color = dimColor(),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
        // TODO: day/night map goes here (scrolls with the list)
    }

    if (picking) {
        ZonePicker(onPick = { ZoneStore.add(it) }, onDismiss = { picking = false })
    }
}

@Composable
private fun UtcCard(now: Instant) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(Dims.UtcCardRadius),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("UTC", fontSize = Dims.Abbr, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(
                    clockText(now, ZoneOffset.UTC),
                    style = ClockStyle,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Coordinated Universal Time",
                    fontSize = Dims.Name,
                    fontFamily = Mono,
                    modifier = Modifier.weight(1f),
                )
                Text("UTC+0", fontSize = Dims.Offset, fontFamily = Mono)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ZoneBlock(def: ZoneDef, now: Instant, canMoveUp: Boolean, canMoveDown: Boolean) {
    val info = zoneInfo(def, now)
    val haptic = LocalHapticFeedback.current
    var menuOpen by remember { mutableStateOf(false) }
    Box {
    Column(
        Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuOpen = true
                },
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AbbrChip(def.stdAbbr, active = !info.isDst)
            def.dstAbbr?.let { AbbrChip(it, active = info.isDst) }
            info.nextSwitch?.let { SwitchDate(it) }
            Spacer(Modifier.weight(1f))
            Text(clockText(now, def.zoneId), style = ClockStyle, maxLines = 1, softWrap = false)
        }
        Spacer(Modifier.size(4.dp))
        NameRow(def.stdName, formatOffset(info.std), active = !info.isDst)
        if (def.dstName != null && info.dst != null) {
            NameRow(def.dstName, formatOffset(info.dst), active = info.isDst)
        }
        Text(
            def.cities.joinToString("  •  "),
            fontSize = Dims.Cities,
            fontFamily = Mono,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .fadeEdges()
                .basicMarquee(iterations = Int.MAX_VALUE),
        )
    }
    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        if (canMoveUp) {
            DropdownMenuItem(text = { Text("Move up") }, onClick = { menuOpen = false; ZoneStore.move(def, -1) })
        }
        if (canMoveDown) {
            DropdownMenuItem(text = { Text("Move down") }, onClick = { menuOpen = false; ZoneStore.move(def, 1) })
        }
        DropdownMenuItem(text = { Text("Remove") }, onClick = { menuOpen = false; ZoneStore.remove(def) })
    }
    }
}

@Composable
private fun AbbrChip(text: String, active: Boolean) {
    val cs = MaterialTheme.colorScheme
    val base = if (active) Modifier.background(cs.primary, RoundedCornerShape(50)) else Modifier
    Text(
        text,
        fontSize = Dims.Abbr,
        fontWeight = FontWeight.Bold,
        color = if (active) cs.onPrimary else dimColor(),
        modifier = base.padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun SwitchDate(date: LocalDate) {
    Column(Modifier.padding(start = 4.dp)) {
        val style = TextStyle(fontFamily = Mono, fontSize = Dims.SwitchDate, fontWeight = FontWeight.Bold)
        Text("${date.year}.", style = style, color = dimColor())
        Text("%02d.%02d".format(date.monthValue, date.dayOfMonth), style = style, color = dimColor())
    }
}

@Composable
private fun NameRow(name: String, offset: String, active: Boolean) {
    val color = if (active) MaterialTheme.colorScheme.onSurface else dimColor()
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
        Box(Modifier.width(16.dp)) { if (active) Text("●", fontSize = 9.sp, color = color) }
        Text(
            name,
            fontSize = Dims.Name,
            lineHeight = Dims.NameLineHeight,
            fontFamily = Mono,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.weight(1f),
        )
        Text(offset, fontSize = Dims.Offset, fontFamily = Mono, fontWeight = FontWeight.Medium, color = color)
    }
}

/** 17:18:03, with a small ⁺ / ⁻ in front when the zone's date differs from UTC's. */
private fun clockText(now: Instant, zone: ZoneId): AnnotatedString {
    val local = now.atZone(zone)
    val utcDate = now.atZone(ZoneOffset.UTC).toLocalDate()
    val dayShift = ChronoUnit.DAYS.between(utcDate, local.toLocalDate())
    val body = "%d:%02d:%02d".format(local.hour, local.minute, local.second)
    return buildAnnotatedString {
        if (dayShift != 0L) {
            withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = Dims.ClockDayMark)) {
                append(if (dayShift > 0) "+" else "−")
            }
        }
        append(body)
    }
}

/** Fades the left and right edges of a row, like in the mockup's city ticker. */
private fun Modifier.fadeEdges(fade: Dp = 24.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val f = (fade.toPx() / size.width).coerceIn(0f, 0.5f)
        drawRect(
            brush = Brush.horizontalGradient(
                0f to Color.Transparent,
                f to Color.Black,
                1f - f to Color.Black,
                1f to Color.Transparent,
            ),
            blendMode = BlendMode.DstIn,
        )
    }
