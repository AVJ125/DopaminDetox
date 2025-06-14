package com.aniketjoshi.dopaminedetox

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.os.Handler
import android.os.Looper
import android.util.Log

class AppBlockAccessibilityService : AccessibilityService() {

    private var lastPackageName: String? = null
    private var isOverlayShown: Boolean = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return



        //Ignore if the app opened is the own app
        if (packageName=="com.aniketjoshi.dopaminedetox") return
        // Debounce repeated triggers from same app
        if (packageName == lastPackageName) return
        lastPackageName = packageName
        Log.d("Old app","Old app was $lastPackageName")
        Log.d("Current App","Current app is $packageName")
        handler.postDelayed({
            val isDetox = Utils.isDetoxApp(this, packageName)
            Log.d("OverlayDebug", "App switched to: $packageName | IsDetox: $isDetox")

            if (isDetox && !isOverlayShown) {
                OverlayBlocker.showOverlay(this)
                isOverlayShown = true
                Log.d("OverlayDebug", "Overlay shown for $packageName")
            } else if (!isDetox && isOverlayShown) {
                OverlayBlocker.removeOverlay(this)
                isOverlayShown = false
                Log.d("OverlayDebug", "Overlay removed for $packageName")
            }

        }, 300) // Slight delay to stabilize event firing
    }

    override fun onInterrupt() {}
}