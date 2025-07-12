package com.aniketjoshi.dopaminedetox.fragment

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aniketjoshi.dopaminedetox.AppMonitorService
import com.aniketjoshi.dopaminedetox.R
import com.aniketjoshi.dopaminedetox.Utils

class SettingsFragment : Fragment() {

    private lateinit var btnOverlay: Button
    private lateinit var btnUsageStats: Button
    private lateinit var btnNotification: Button
    private lateinit var btnSelectApps: Button
    private lateinit var btnBack: ImageView

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(requireContext(), "Notification permission denied", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Notification permission granted", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onResume() {
        super.onResume()
        maybeStartMonitoringService()
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        btnOverlay = view.findViewById(R.id.btnOverlay)
        btnUsageStats = view.findViewById(R.id.btnUsageStats)
        btnNotification = view.findViewById(R.id.btnNotification)
        btnSelectApps = view.findViewById(R.id.btnSelectApps)
        btnBack = view.findViewById(R.id.backButton)

        setupListeners()

        return view
    }
    private fun maybeStartMonitoringService() {
        val context = requireContext()
        val hasOverlay = Settings.canDrawOverlays(context)
        val hasUsageAccess = Utils.hasUsageAccessPermission(context)
        val hasNotifications = Utils.hasNotificationPermission(context)

        if (hasOverlay && hasUsageAccess && hasNotifications) {
            context.startService(Intent(context, AppMonitorService::class.java))
        }
    }
    private fun setupListeners() {


        btnOverlay.setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${requireContext().packageName}")
            )
            startActivity(intent)
        }

        btnUsageStats.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        btnNotification.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                Toast.makeText(requireContext(), "Permission not needed on this version", Toast.LENGTH_SHORT).show()
            }
        }

        btnSelectApps.setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_appSelectionFragment)
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}