package com.aniketjoshi.dopaminedetox

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

object Utils {
    fun isDetoxApp(context: Context, packageName: String): Boolean {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences("detox_prefs", Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean(packageName, false)
    }

    fun logAllDetoxApps(context: Context) {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences("detox_prefs", Context.MODE_PRIVATE)
        val allEntries = sharedPreferences.all

        Log.d("DETOX_PREFS", "=== Detox Enabled Apps ===")
        var found = false
        for ((key, value) in allEntries) {
            if (value is Boolean && value) {
                Log.d("DETOX_PREFS", key)
                found = true
            }
        }

        if (!found) {
            Log.d("DETOX_PREFS", "No detox apps found.")
        }
    }
}