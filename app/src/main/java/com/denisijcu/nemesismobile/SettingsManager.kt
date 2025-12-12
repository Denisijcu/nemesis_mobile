package com.denisijcu.nemesismobile



import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nemesis_config", Context.MODE_PRIVATE)

    // 1. LA URL DE LA BESTIA
    var apiUrl: String
        get() = prefs.getString("api_url", "https://denisijcu-nemesis-ai.hf.space/") ?: ""
        set(value) = prefs.edit().putString("api_url", value).apply()

    // 2. MODO SIGILO (STEALTH)
    var stealthMode: Boolean
        get() = prefs.getBoolean("stealth_mode", false)
        set(value) = prefs.edit().putBoolean("stealth_mode", value).apply()
}