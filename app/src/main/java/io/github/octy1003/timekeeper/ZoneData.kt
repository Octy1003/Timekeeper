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

/**
 * One timezone code as shown in the app. Zones without daylight time (JST, IST...)
 * leave [dstAbbr] and [dstName] empty and get a block with a single half.
 * [aliases] are extra search words, like "PT" for the Pacific zone.
 */
data class ZoneDef(
    val stdAbbr: String,
    val dstAbbr: String?,
    val stdName: String,
    val dstName: String?,
    val zoneId: ZoneId,
    val cities: List<String>,
    val aliases: List<String> = emptyList(),
)

data class ZoneInfo(
    val isDst: Boolean,
    val std: ZoneOffset,
    /** null for zones without daylight time */
    val dst: ZoneOffset?,
    val nextSwitch: LocalDate?,
)

/** Works out which half is active, both offsets, and the date of the next switch. */
fun zoneInfo(def: ZoneDef, now: Instant): ZoneInfo {
    val rules = def.zoneId.rules
    if (def.dstAbbr == null) {
        return ZoneInfo(false, rules.getStandardOffset(now), null, null)
    }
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
