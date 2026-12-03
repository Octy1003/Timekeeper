package io.github.octy1003.timekeeper

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.ZoneId
import java.time.ZoneOffset

/** Which timezone the big Calibrate clock shows. "UTC", "SYSTEM" (this phone) or an IANA zone id. */
object ClockZone {
    const val UTC = "UTC"
    const val SYSTEM = "SYSTEM"

    var choice by mutableStateOf(UTC)
        private set

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("timekeeper", Context.MODE_PRIVATE)
        prefs = p
        choice = p.getString("calZone", UTC) ?: UTC
    }

    fun select(value: String) {
        choice = value
        prefs?.edit()?.putString("calZone", value)?.apply()
    }

    fun zone(): ZoneId = when (choice) {
        UTC -> ZoneOffset.UTC
        SYSTEM -> ZoneId.systemDefault()
        else -> runCatching { ZoneId.of(choice) }.getOrDefault(ZoneOffset.UTC)
    }
}
