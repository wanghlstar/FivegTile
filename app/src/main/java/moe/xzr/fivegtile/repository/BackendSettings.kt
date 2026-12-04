package moe.xzr.fivegtile.repository

import android.content.Context

enum class BackendPreference {
    AUTO,
    SHIZUKU,
    ROOT,
}

object BackendSettings {
    private const val PREFS = "fiveg_tile"
    private const val KEY = "backend"

    fun get(context: Context): BackendPreference {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, BackendPreference.AUTO.name)
        return runCatching { BackendPreference.valueOf(raw ?: "") }
            .getOrDefault(BackendPreference.AUTO)
    }

    fun set(context: Context, preference: BackendPreference) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, preference.name)
            .apply()
    }
}
