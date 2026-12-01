package io.github.octy1003.timekeeper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.abs

/**
 * The one place the app asks "what time is it?".
 * Calibrate will later set offsetMs = (server time - device time),
 * and every clock in the app gets the corrected time for free.
 */
object TimeSource {
    @Volatile var offsetMs: Long = 0L
    fun nowMillis(): Long = System.currentTimeMillis() + offsetMs
    fun now(): Instant = Instant.ofEpochMilli(nowMillis())
}

/** Ticks exactly on each second boundary of the (corrected) time. */
@Composable
fun rememberNow(): State<Instant> {
    val state = remember { mutableStateOf(TimeSource.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            state.value = TimeSource.now()
            delay(1000 - TimeSource.nowMillis() % 1000 + 1)
        }
    }
    return state
}

data class ZoneDef(
    val stdAbbr: String,
    val dstAbbr: String,
    val stdName: String,
    val dstName: String,
    val zoneId: ZoneId,
    val cities: List<String>,
)

val DefaultZones = listOf(
    ZoneDef(
        "CET", "CEST",
        "Central European Time", "Central European Summer Time",
        ZoneId.of("Europe/Berlin"),
        listOf("Berlin", "Madrid", "Rome", "Paris", "Budapest", "Warsaw", "Vienna", "Belgrade"),
    ),
    ZoneDef(
        "ACST", "ACDT",
        "Australian Central Standard Time", "Australian Central Daylight Time",
        ZoneId.of("Australia/Adelaide"),
        listOf("Adelaide", "Mount Gambier", "Port Lincoln", "Port Augusta", "Broken Hill"),
    ),
    ZoneDef(
        "PST", "PDT",
        "Pacific (Standard) Time", "Pacific (Daylight) Time",
        ZoneId.of("America/Los_Angeles"),
        listOf("Los Angeles, CA", "San Francisco, CA", "San Diego, CA", "Seattle, WA", "Portland, OR"),
    ),
)

data class ZoneInfo(
    val isDst: Boolean,
    val std: ZoneOffset,
    val dst: ZoneOffset,
    val nextSwitch: LocalDate?,
)

/** Works out which half is active, both offsets, and the date of the next switch. */
fun zoneInfo(def: ZoneDef, now: Instant): ZoneInfo {
    val rules = def.zoneId.rules
    val isDst = rules.isDaylightSavings(now)
    val current = rules.getOffset(now)
    val std = rules.getStandardOffset(now)
    val next = rules.nextTransition(now)
    val dst = when {
        isDst -> current
        next != null && next.offsetAfter != current -> next.offsetAfter
        else -> ZoneOffset.ofTotalSeconds(std.totalSeconds + 3600)
    }
    return ZoneInfo(isDst, std, dst, next?.dateTimeBefore?.toLocalDate())
}

/** UTC+1, UTC+9:30, UTC-8, UTC+0 */
fun formatOffset(offset: ZoneOffset): String {
    val total = offset.totalSeconds
    if (total == 0) return "UTC+0"
    val sign = if (total < 0) "-" else "+"
    val a = abs(total)
    val h = a / 3600
    val m = (a % 3600) / 60
    return "UTC$sign$h" + if (m != 0) ":%02d".format(m) else ""
}
