package com.aniketjoshi.dopaminedetox

import android.content.Context

object AppCache {
    private var appList: List<AppInfo>? = null

    fun preloadApps(context: Context) {
        if (appList == null) {
            appList = AppListFetcher.getAllInstalledApps(context)
        }
    }

    fun getCachedApps(): List<AppInfo> {
        return appList ?: emptyList()
    }

    fun clear() {
        appList = null
    }
}