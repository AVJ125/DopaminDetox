package com.aniketjoshi.dopaminedetox

import android.content.Context
import android.content.pm.PackageManager

object AppListFetcher {
    fun getAllInstalledApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        val launchableApps = apps.filter {
            pm.getLaunchIntentForPackage(it.packageName) != null
        }

        val sharedPrefs = context.getSharedPreferences("detox_prefs", Context.MODE_PRIVATE)

        return launchableApps.map {
            val appName = pm.getApplicationLabel(it).toString()
            val icon = pm.getApplicationIcon(it)
            val isSelected = sharedPrefs.getBoolean(it.packageName, false)

            AppInfo(
                appName = appName,
                packageName = it.packageName,
                icon = icon,
                isSelected = isSelected
            )
        }.sortedBy { it.appName.lowercase() }
    }
}