package com.aniketjoshi.dopaminedetox

import android.app.* import android.app.usage.UsageStats import android.app.usage.UsageStatsManager import android.content.Context import android.content.Intent import android.os.* import android.util.Log import androidx.core.app.NotificationCompat

class AppMonitorService : Service() {

    private var isRunning = true
    private var currentDetoxApp: String? = null
    private var lastInteractionTime: Long = 0
    private val DETOX_TIMEOUT_MS = 20000L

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

    fun updateUsageStats(context: Context, packageName: String, didClose: Boolean) {
        val sharedPrefs = context.getSharedPreferences("usage_stats", Context.MODE_PRIVATE)
        val total = sharedPrefs.getInt("${packageName}_total", 0) + 1
        val closed = sharedPrefs.getInt("${packageName}_closed", 0) + if (didClose) 1 else 0

        sharedPrefs.edit()
            .putInt("${packageName}_total", total)
            .putInt("${packageName}_closed", closed)
            .apply()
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

        // Check if user exited detox app without continuing


        if (currentPackageName != null && currentPackageName != lastPackageName) {
            if (currentDetoxApp != null && currentDetoxApp != currentPackageName) {
                val timeSinceShown = System.currentTimeMillis() - lastInteractionTime
                if (timeSinceShown < DETOX_TIMEOUT_MS) {
                    Log.d("AppMonitor", "User exited $currentDetoxApp early — counted as win")
                    val app = AppMonitorService.lastPackageName
                    if (app != null) {
                        Log.d("APPMONITOR","FUCK SAKE MAN COME ONE")
                        updateUsageStats(this, app, didClose = true)
                    }
                }


                currentDetoxApp = null
            }

            lastPackageName = currentPackageName

            if (Utils.isDetoxApp(this, currentPackageName)) {
                Log.d("AppMonitor", "Blocking app: $currentPackageName")
                currentDetoxApp = currentPackageName
                lastInteractionTime = System.currentTimeMillis()


                Handler(Looper.getMainLooper()).post {
                    OverlayBlocker.showOverlay(applicationContext)
                }
            } else {
                Log.d("AppMonitor", "Allowed app: $currentPackageName — removing overlay.")
                Handler(Looper.getMainLooper()).post {
                    OverlayBlocker.removeOverlay(applicationContext) // <- now handles win logic inside
                    lastPackageName = null
                }
            }
        }
    }

    private fun startForegroundWithNotification() {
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

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Dopamine Detox is Active")
            .setContentText("Monitoring your focus in the background...")
            .setOngoing(true)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        Log.d("AppMonitor", "Service stopped")
    }

    override fun onBind(intent: Intent?): IBinder? = null

}

