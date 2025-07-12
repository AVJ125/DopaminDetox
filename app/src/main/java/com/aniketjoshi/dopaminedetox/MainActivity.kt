package com.aniketjoshi.dopaminedetox

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        AppCache.preloadApps(applicationContext)
        // ✅ Automatically start service if permissions are already granted
        if (Settings.canDrawOverlays(this) &&
            Utils.hasUsageAccessPermission(this) &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || Utils.hasNotificationPermission(this))
        ) {
            Log.d("MainActivity", "All permissions granted. Starting AppMonitorService.")
            startService(Intent(this, AppMonitorService::class.java))
        } else {
            Log.d("MainActivity", "Not all permissions granted. Service will not start yet.")
        }

        // Set up Navigation Component with Bottom Navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        val navController = navHostFragment.navController
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.setupWithNavController(navController)
    }
}