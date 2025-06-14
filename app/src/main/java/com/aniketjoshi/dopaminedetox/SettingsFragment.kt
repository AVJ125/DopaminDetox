package com.aniketjoshi.dopaminedetox

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController

class SettingsFragment : Fragment() {

    private lateinit var btnAccessibility: Button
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        btnAccessibility = view.findViewById(R.id.btnAccessibility)
        btnOverlay = view.findViewById(R.id.btnOverlay)
        btnUsageStats = view.findViewById(R.id.btnUsageStats)
        btnNotification = view.findViewById(R.id.btnNotification)
        btnSelectApps = view.findViewById(R.id.btnSelectApps)
        btnBack = view.findViewById(R.id.backButton)

        setupListeners()

        return view
    }

    private fun setupListeners() {
        btnAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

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