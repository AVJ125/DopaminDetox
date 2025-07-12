package com.aniketjoshi.dopaminedetox

import android.app.AppOpsManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationManagerCompat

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

    fun hasUsageAccessPermission(context: Context): Boolean {
        try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    context.packageName
                )
            } else {
                appOps.checkOpNoThrow(
                    "android:get_usage_stats",
                    android.os.Process.myUid(),
                    context.packageName
                )
            }
            return mode == AppOpsManager.MODE_ALLOWED
        } catch (e: Exception) {
            Log.e("Utils", "Usage access check failed", e)
        }
        return false
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}