package com.aniketjoshi.dopaminedetox.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import com.aniketjoshi.dopaminedetox.AppAdapter
import com.aniketjoshi.dopaminedetox.AppCache
import com.aniketjoshi.dopaminedetox.AppInfo
import com.aniketjoshi.dopaminedetox.AppListFetcher
import com.aniketjoshi.dopaminedetox.R

class AppSelectFragment : Fragment() {

    private lateinit var appRecyclerView: RecyclerView
    private lateinit var appAdapter: AppAdapter
    private lateinit var appList: List<AppInfo>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_app_selector, container, false)

        // Back Button click handling
        val backButton = view.findViewById<ImageButton>(R.id.backButton)
        backButton.setOnClickListener {
            findNavController().popBackStack() // Navigates back to the previous fragment (Settings)
        }

        appRecyclerView = view.findViewById(R.id.appRecyclerView)
        appRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        appList = AppCache.getCachedApps()
        appAdapter = AppAdapter(requireContext(), appList)
        appRecyclerView.adapter = appAdapter

        return view
    }
}