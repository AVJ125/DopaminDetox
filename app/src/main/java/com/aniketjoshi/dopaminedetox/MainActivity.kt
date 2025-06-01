package com.aniketjoshi.dopaminedetox

import android.content.pm.PackageManager
import android.os.Bundle
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var appRecyclerView: RecyclerView
    private lateinit var appAdapter: AppAdapter
    private lateinit var appList: List<AppInfo>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appRecyclerView = findViewById(R.id.appRecyclerView)
        appRecyclerView.layoutManager = LinearLayoutManager(this)

        appList = getInstalledApps()
        appAdapter = AppAdapter(this, appList)
        appRecyclerView.adapter = appAdapter
    }

    private fun getInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfos = pm.queryIntentActivities(intent, 0)
        return resolveInfos.map {
            val appName = it.loadLabel(pm).toString()
            val icon = it.loadIcon(pm)
            val packageName = it.activityInfo.packageName

            AppInfo(appName, packageName, icon, false)
        }.sortedBy { it.appName.lowercase() }
    }
}