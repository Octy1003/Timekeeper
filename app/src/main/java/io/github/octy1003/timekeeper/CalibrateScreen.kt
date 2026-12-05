package io.github.octy1003.timekeeper

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import java.time.Instant
import kotlin.math.abs

/** Eyeballed from the mockup. Real specs can replace these in one spot. */
private object CalDims {
    val SidePadding = 24.dp

    /** The biggest text: the server's hh:mm:ss. */
    val Clock: TextUnit = 45.sp

    /** The second size is the golden ratio smaller: server .sss, offset, error and the UTC label. */
    val Second: TextUnit = (45f * 0.618f).sp

    /** Text inside the server pill, smaller than the rows next to it. */
    val Pill: TextUnit = 15.sp
    val Status: TextUnit = 13.sp
}

private val CalMono = FontFamily.Monospace

@Composable
private fun mutedColor(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

@Composable
fun CalibrateScreen(modifier: Modifier = Modifier) {
    var showServers by remember { mutableStateOf(false) }
    var showIntervals by remember { mutableStateOf(false) }
    var showZones by remember { mutableStateOf(false) }
    var clockWidthPx by remember { mutableIntStateOf(0) }
    val sample = Calibrator.sample
    val density = LocalDensity.current
    val offsetNow = ClockZone.zone().rules.getOffset(TimeSource.now())
    // every line under the clock is as tall as a line of the second text size; the pill fills it
    val rowHeight = with(density) { (CalDims.Second * 1.3f).toDp() }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = CalDims.SidePadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // the time block, centered on the screen
        Column {
            BigClock(Modifier.onSizeChanged { clockWidthPx = it.width })
            Spacer(Modifier.height(6.dp))
            // as wide as the clock above, so the .xxx of the offset and the error line up with its milliseconds
            Row(
                if (clockWidthPx > 0) Modifier.width(with(density) { clockWidthPx.toDp() }) else Modifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // left: which server (tap to change) and which zone the clock shows (tap to change)
                Column(Modifier.weight(1f, fill = false), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .height(rowHeight)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { showServers = true }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            Calibrator.server,
                            fontSize = CalDims.Pill,
                            fontFamily = CalMono,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        Modifier
                            .height(rowHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showZones = true }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            formatOffset(offsetNow),
                            fontSize = CalDims.Second,
                            fontFamily = CalMono,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedColor(),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                // right: offset and error, all in the second size (tap either to set how often we measure)
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.clickable { showIntervals = true }) {
                    val (deltaWhole, deltaFrac) = deltaParts(sample)
                    val (errorWhole, errorFrac) = errorParts(sample)
                    SecondText(deltaWhole + deltaFrac, MaterialTheme.colorScheme.onSurface, rowHeight)
                    SecondText(errorWhole + errorFrac, mutedColor(), rowHeight)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        StatusLine()
    }

    if (showServers) ServerDialog(onDismiss = { showServers = false })
    if (showIntervals) IntervalDialog(onDismiss = { showIntervals = false })
    if (showZones) ClockZoneDialog(onDismiss = { showZones = false })
}

/** One line of the second text size, right-aligned in a row of the shared height. */
@Composable
private fun SecondText(text: String, color: Color, rowHeight: androidx.compose.ui.unit.Dp) {
    Box(Modifier.height(rowHeight), contentAlignment = Alignment.CenterEnd) {
        Text(
            text,
            fontSize = CalDims.Second,
            fontFamily = CalMono,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Server time with milliseconds. Redraws every frame from local math only, so it costs no network. */
@Composable
private fun BigClock(modifier: Modifier = Modifier) {
    var ms by remember { mutableLongStateOf(TimeSource.nowMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { ms = TimeSource.nowMillis() }
        }
    }
    val offsetSec = ClockZone.zone().rules.getOffset(Instant.ofEpochMilli(ms)).totalSeconds
    val secondOfDay = Math.floorMod(Math.floorDiv(ms, 1000L) + offsetSec, 86_400L).toInt()
    val milli = Math.floorMod(ms, 1000L).toInt()
    val hms = String.format(Locale.ROOT, "%02d:%02d:%02d", secondOfDay / 3600, secondOfDay % 3600 / 60, secondOfDay % 60)
    Row(modifier) {
        Text(
            hms,
            fontSize = CalDims.Clock,
            fontFamily = CalMono,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            String.format(Locale.ROOT, ".%03d", milli),
            fontSize = CalDims.Second,
            fontFamily = CalMono,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun StatusLine() {
    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowElapsed = SystemClock.elapsedRealtime()
            delay(1000)
        }
    }
    val sample = Calibrator.sample
    val problem = Calibrator.problem
    val nextAt = Calibrator.nextPollAt

    val first = if (sample != null) {
        "${directionText(sample)} · delay ${sample.delayNs / 1_000_000} ms · stratum ${sample.stratum}"
    } else null

    val retry = if (nextAt > 0L) " · retry in ${spanText(nextAt - nowElapsed)}" else ""
    val second = when {
        Calibrator.measuring -> "measuring…"
        problem != null -> problem + retry
        sample != null -> {
            val next = if (nextAt > 0L) " · next in ${spanText(nextAt - nowElapsed)}" else ""
            "synced ${spanText(nowElapsed - sample.measuredAtElapsedMs)} ago$next · tap to measure now"
        }
        else -> "waiting for the first answer…"
    }

    Column(
        Modifier.fillMaxWidth().clickable { Calibrator.measureNow() }.padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (first != null) {
            Text(first, fontSize = CalDims.Status, fontFamily = CalMono, color = mutedColor(), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Text(
            second,
            fontSize = CalDims.Status,
            fontFamily = CalMono,
            color = if (problem != null) MaterialTheme.colorScheme.onSurface else mutedColor(),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ServerDialog(onDismiss: () -> Unit) {
    var custom by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text("Time server") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Calibrator.ServerChoices.forEach { choice ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                Calibrator.selectServer(choice.host)
                                onDismiss()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = choice.host == Calibrator.server,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(unselectedColor = mutedColor()),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(choice.host, fontFamily = CalMono, fontSize = 14.sp)
                            Text(choice.note, fontSize = 12.sp, color = mutedColor())
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = custom,
                    onValueChange = {
                        custom = it
                        invalid = false
                    },
                    label = { Text("Custom server") },
                    singleLine = true,
                    isError = invalid,
                    supportingText = if (invalid) ({ Text("That doesn't look like a host name") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = custom.isNotBlank(),
                onClick = {
                    if (Calibrator.selectCustomServer(custom)) onDismiss() else invalid = true
                },
            ) { Text("Use custom") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun IntervalDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text("Measure every…") },
        text = {
            Column {
                Calibrator.IntervalChoicesSec.forEach { sec ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                Calibrator.selectInterval(sec)
                                onDismiss()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = sec == Calibrator.intervalSec,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(unselectedColor = mutedColor()),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(intervalLabel(sec), fontFamily = CalMono, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Never faster than every 15 s per server, to stay polite. Only measures while the app is open.",
                    fontSize = 12.sp,
                    color = mutedColor(),
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun ClockZoneDialog(onDismiss: () -> Unit) {
    val now = remember { TimeSource.now() }
    val zones = remember { ZoneCatalog.sortedBy { zoneInfo(it, now).std.totalSeconds } }
    val phone = java.time.ZoneId.systemDefault()
    val phoneOffset = formatOffset(phone.rules.getOffset(now))

    @Composable
    fun Choice(key: String, title: String, detail: String) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    ClockZone.select(key)
                    onDismiss()
                }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = ClockZone.choice == key,
                onClick = null,
                colors = RadioButtonDefaults.colors(unselectedColor = mutedColor()),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontFamily = CalMono, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(detail, fontSize = 12.sp, color = mutedColor())
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = { Text("Show the clock in…") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Choice(ClockZone.UTC, "UTC", "Coordinated Universal Time")
                Choice(ClockZone.SYSTEM, "This phone", "${phone.id} · $phoneOffset")
                zones.forEach { def ->
                    Choice(def.zoneId.id, codeLabel(def), "${offsetLabel(def, now)} · ${def.stdName}")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

private fun intervalLabel(sec: Int): String = when (sec) {
    15 -> "15 s  (fastest)"
    64 -> "64 s  (default)"
    300 -> "5 min"
    900 -> "15 min"
    else -> "$sec s"
}

/** Positive means the phone is AHEAD of the server (the opposite sign of the NTP offset). Split at the point. */
private fun deltaParts(s: NtpSample?): Pair<String, String> {
    if (s == null) return "+–" to ".–––"
    val ms = Math.floorDiv(-s.offsetNs + 500_000L, 1_000_000L)
    val sign = if (ms < 0) "-" else "+"
    val a = abs(ms)
    return "$sign${a / 1000}" to String.format(Locale.ROOT, ".%03d", a % 1000)
}

private fun errorParts(s: NtpSample?): Pair<String, String> {
    if (s == null) return "±–" to ".–––"
    val ms = (s.errorNs + 500_000L) / 1_000_000L
    return "±${ms / 1000}" to String.format(Locale.ROOT, ".%03d", ms % 1000)
}

private fun directionText(s: NtpSample): String {
    val ms = Math.floorDiv(-s.offsetNs + 500_000L, 1_000_000L)
    return when {
        ms > 0 -> "phone is ahead"
        ms < 0 -> "phone is behind"
        else -> "phone is in sync"
    }
}

private fun spanText(ms: Long): String {
    val s = (ms.coerceAtLeast(0L) + 500L) / 1000L
    return if (s < 60) "$s s" else "${s / 60} min ${s % 60} s"
}
