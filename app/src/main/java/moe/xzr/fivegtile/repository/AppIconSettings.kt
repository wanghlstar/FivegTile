package moe.xzr.fivegtile.repository

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconSettings {
    private const val PREFS = "fiveg_tile"
    private const val KEY_HIDE_ICON = "hide_launcher_icon"

    fun isHidden(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_HIDE_ICON, false)

    fun setHidden(context: Context, hidden: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIDE_ICON, hidden)
            .apply()
        apply(context, hidden)
    }

    fun apply(context: Context, hidden: Boolean) {
        val state = if (hidden) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        val alias = ComponentName(
            context.packageName,
            "${context.packageName}.LauncherActivity",
        )
        runCatching {
            context.packageManager.setComponentEnabledSetting(
                alias,
                state,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
