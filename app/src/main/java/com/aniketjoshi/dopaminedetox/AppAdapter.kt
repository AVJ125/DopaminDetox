package com.aniketjoshi.dopaminedetox

import android.content.Context
import android.content.SharedPreferences
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppAdapter(
    private val context: Context,
    private val appList: List<AppInfo>
) : RecyclerView.Adapter<AppAdapter.AppViewHolder>() {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("detox_prefs", Context.MODE_PRIVATE)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = appList[position]

        holder.appName.text = app.appName
        holder.appIcon.setImageDrawable(app.icon)

        // Remove old listener
        holder.checkBox.setOnCheckedChangeListener(null)

        // Load saved state from SharedPreferences
        val savedChecked = sharedPreferences.getBoolean(app.packageName, false)
        app.isSelected = savedChecked
        holder.checkBox.isChecked = savedChecked

        // Set new listener
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            app.isSelected = isChecked
            sharedPreferences.edit().putBoolean(app.packageName, isChecked).apply()
        }
    }

    override fun getItemCount(): Int = appList.size

    class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val appIcon: ImageView = itemView.findViewById(R.id.appIcon)
        val appName: TextView = itemView.findViewById(R.id.appName)
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
    }
}