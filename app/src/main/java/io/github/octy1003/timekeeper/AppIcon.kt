package io.github.octy1003.timekeeper

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The launcher icon. The manifest has two launcher entries (IconDark and IconLight) and exactly one
 * of them is enabled; switching just swaps which one is on.
 */
object AppIcon {
    private const val DARK = "io.github.octy1003.timekeeper.IconDark"
    private const val LIGHT = "io.github.octy1003.timekeeper.IconLight"

    var light by mutableStateOf(false)
        private set

    fun init(context: Context) {
        light = try {
            context.packageManager.getComponentEnabledSetting(ComponentName(context.packageName, LIGHT)) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } catch (e: Exception) {
            false
        }
    }

    fun select(context: Context, wantLight: Boolean) {
        if (wantLight == light) return
        val pm = context.packageManager
        try {
            // turn the new entry on first, so there is never a moment without a launcher icon
            pm.setComponentEnabledSetting(
                ComponentName(context.packageName, if (wantLight) LIGHT else DARK),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            pm.setComponentEnabledSetting(
                ComponentName(context.packageName, if (wantLight) DARK else LIGHT),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
            light = wantLight
        } catch (e: Exception) {
            // the system refused: keep showing the icon that is really active
        }
    }
}
