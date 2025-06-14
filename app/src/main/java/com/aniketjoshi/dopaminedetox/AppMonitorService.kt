package com.aniketjoshi.dopaminedetox

import android.app.*
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import android.content.pm.ServiceInfo
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE

class AppMonitorService : Service() {

    private var isRunning = true

    companion object {
        var lastPackageName: String? = null
        private const val CHANNEL_ID = "detox_monitor_channel"
        private const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("AppMonitor", "Service has started")

        Thread {
            while (isRunning) {
                checkForegroundApp()
                Thread.sleep(1000)
            }
        }.start()

        return START_STICKY
    }

    private fun checkForegroundApp() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 10000

        val usageStatsList: List<UsageStats> = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        val topApp = usageStatsList
            .filter { it.lastTimeUsed != 0L }
            .maxByOrNull { it.lastTimeUsed }

        val currentPackageName = topApp?.packageName

        Log.d("AppMonitor", "Current foreground app: $currentPackageName")
        Log.d("AppMonitor", "Last foreground app: $lastPackageName")

        if (currentPackageName != null && currentPackageName != lastPackageName) {
            lastPackageName = currentPackageName

            if (Utils.isDetoxApp(this, currentPackageName)) {
                Log.d("AppMonitor", "Blocking app: $currentPackageName")
                Handler(Looper.getMainLooper()).post {
                    OverlayBlocker.showOverlay(applicationContext)
                }
            } else {
                Log.d("AppMonitor", "Allowed app: $currentPackageName — removing overlay.")
                Handler(Looper.getMainLooper()).post {
                    OverlayBlocker.removeOverlay(applicationContext)
                    lastPackageName = null
                }
            }
        }
    }

    private fun startForegroundWithNotification() {
        // Create notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Dopamine Detox Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors apps in the background to block distractions"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        // Create notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Dopamine Detox is Active")
            .setContentText("Monitoring your focus in the background...")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        Log.d("AppMonitor", "Service stopped")
    }

    override fun onBind(intent: Intent?): IBinder? = null
}