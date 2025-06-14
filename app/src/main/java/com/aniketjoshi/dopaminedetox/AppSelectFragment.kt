package com.aniketjoshi.dopaminedetox.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.aniketjoshi.dopaminedetox.R

class AppSelectFragment : Fragment() {

    private val appList = listOf("Instagram", "YouTube", "Facebook", "Twitter")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_app_selector, container, false)
        val layout = view.findViewById<LinearLayout>(R.id.appRecyclerView)

        appList.forEach { app ->
            val checkBox = CheckBox(requireContext())
            checkBox.text = app
            layout.addView(checkBox)
        }

        return view
    }
}