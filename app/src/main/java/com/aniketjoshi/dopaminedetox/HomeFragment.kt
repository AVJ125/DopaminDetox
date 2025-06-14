package com.aniketjoshi.dopaminedetox.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aniketjoshi.dopaminedetox.*
import com.google.android.material.appbar.MaterialToolbar

class HomeFragment : Fragment() {

    private lateinit var appRecyclerView: RecyclerView
    private lateinit var appAdapter: AppAdapter
    private lateinit var appList: List<AppInfo>

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (!Settings.canDrawOverlays(requireContext())) {
            Toast.makeText(requireContext(), "Overlay permission not granted!", Toast.LENGTH_SHORT).show()
        } else {
            setupRecyclerView()
            requireContext().startService(Intent(requireContext(), AppMonitorService::class.java))
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.home_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.title = "Dopamine Detox"

        setupRecyclerView()
        Log.d("HomeFragment", "Starting AppMonitorService")
        requireContext().startService(Intent(requireContext(), AppMonitorService::class.java))
    }

    private fun setupRecyclerView() {
        val context = requireContext()
        appRecyclerView = requireView().findViewById(R.id.appRecyclerView)
        appRecyclerView.layoutManager = LinearLayoutManager(context)

        appList = AppListFetcher.getAllInstalledApps(context)
        appAdapter = AppAdapter(context, appList)
        appRecyclerView.adapter = appAdapter
    }
}