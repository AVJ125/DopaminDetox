package com.aniketjoshi.dopaminedetox.fragment

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.aniketjoshi.dopaminedetox.R

class HomeFragment : Fragment() {

    private var statsContainer: LinearLayout? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.home_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        statsContainer = view.findViewById(R.id.statsContainer)
        updateStatsDisplay()
    }

    override fun onResume() {
        super.onResume()
        updateStatsDisplay()
    }

    private fun updateStatsDisplay() {
        val context = requireContext()
        val sharedPrefs = context.getSharedPreferences("usage_stats", Context.MODE_PRIVATE)
        val detoxPrefs = context.getSharedPreferences("detox_prefs", Context.MODE_PRIVATE)
        val allEntries = sharedPrefs.all
        val currentPackageName = context.packageName

        statsContainer?.removeAllViews()
        var found = false

        for ((key, value) in allEntries) {
            if (key.endsWith("_total")) {
                val base = key.removeSuffix("_total")

                // Skip this app itself
                if (base == currentPackageName) continue

                // ✅ Only show apps selected for detox
                val isSelected = detoxPrefs.getBoolean(base, false)
                if (!isSelected) continue

                val total = value as Int
                val closed = sharedPrefs.getInt("${base}_closed", 0)

                val statView = TextView(context).apply {
                    text = "$base closed $closed/$total times"
                    textSize = 16f
                    setTextColor(Color.BLACK)
                    setPadding(0, 8, 0, 8)
                }

                statsContainer?.addView(statView)
                found = true
            }
        }

        if (!found) {
            val emptyView = TextView(context).apply {
                text = "No detox stats yet."
                textSize = 16f
                setTextColor(Color.GRAY)
            }
            statsContainer?.addView(emptyView)
        }
    }
}