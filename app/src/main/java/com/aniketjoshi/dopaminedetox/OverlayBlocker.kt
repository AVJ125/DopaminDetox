package com.aniketjoshi.dopaminedetox

import android.content.Context
import android.content.Intent
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import android.graphics.PixelFormat
import android.util.Log
import androidx.core.view.isVisible

object OverlayBlocker {
    private var overlayView: View? = null
    private var countdownTimer: CountDownTimer? = null

    fun showOverlay(context: Context) {
        Log.d("Overlay", "Overlay started working")

        // Already visible
        if (overlayView != null) return

        // Check overlay permission
        if (!Settings.canDrawOverlays(context)) return

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.overlay_block, null)
        overlayView = view

        // Configure layout params
        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        layoutParams.gravity = Gravity.CENTER

        val closeBtn = view.findViewById<Button>(R.id.close_button)
        val continueBtn = view.findViewById<Button>(R.id.continue_button)
        val countdownText = view.findViewById<TextView>(R.id.timer_text)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_dial)

        // Init states
        continueBtn.isVisible = false
        progressBar.max = 20

        // Start countdown
        countdownTimer = object : CountDownTimer(20000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000).toInt()
                countdownText.text = "$seconds sec"
                progressBar.progress = seconds
            }

            override fun onFinish() {
                countdownText.text = "0 sec"
                progressBar.progress = 0
                continueBtn.isVisible = true
            }
        }.start()

        closeBtn.setOnClickListener {


            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(homeIntent)
            removeOverlay(context)
        }

        continueBtn.setOnClickListener {
            val app = AppMonitorService.lastPackageName
            if (app!=null){
                AppMonitorService().updateUsageStats(context, app,didClose = false)
            }

            removeOverlay(context)
        }

        windowManager.addView(view, layoutParams)
    }

    fun removeOverlay(context: Context) {
        countdownTimer?.cancel()

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }
}