package com.aniketjoshi.dopaminedetox

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {

    private lateinit var appRecyclerView: RecyclerView
    private lateinit var appAdapter: AppAdapter
    private lateinit var appList: List<AppInfo>

    // New activity result launcher for overlay permission
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Overlay permission not granted!", Toast.LENGTH_SHORT).show()
        } else {
            setupRecyclerView()
            startService(Intent(this, AppMonitorService::class.java)) // ✅ Start monitoring
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_accessibility -> {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    startActivity(intent)
                    true
                }
                R.id.action_overlay -> {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    overlayPermissionLauncher.launch(intent)
                    true
                }
                R.id.action_usage_stats -> {
                    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                    startActivity(intent)
                    true
                }
                R.id.action_notification -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        Toast.makeText(this, "Notification permission not needed", Toast.LENGTH_SHORT).show()
                    }
                    true
                }

                else -> false
            }
        }

        // Setup RecyclerView anyway (maybe overlay is already granted)
        setupRecyclerView()

        // ✅ Start service manually too in case permission already granted

        Log.d("MainActivity", "Starting AppMonitorService")
        startService(Intent(this, AppMonitorService::class.java))
    }

    private fun setupRecyclerView() {
        appRecyclerView = findViewById(R.id.appRecyclerView)
        appRecyclerView.layoutManager = LinearLayoutManager(this)

        appList = AppListFetcher.getAllInstalledApps(this)
        appAdapter = AppAdapter(this, appList)
        appRecyclerView.adapter = appAdapter
    }
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
        }
    }
    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponent = ComponentName(this, AppBlockAccessibilityService::class.java)
        val enabledServices =
            Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabledServices?.split(":")?.any {
            ComponentName.unflattenFromString(it) == expectedComponent
        } == true
    }

    private fun showEnableAccessibilityDialog() {
        AlertDialog.Builder(this)
            .setTitle("Enable Accessibility")
            .setMessage("To block selected apps, please enable the Accessibility Service.")
            .setPositiveButton("Enable") { _, _ ->
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}