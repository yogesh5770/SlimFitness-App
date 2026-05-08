package com.slimfitness.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkoutAdapter(
    private val categories: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<WorkoutAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emoji: TextView = view.findViewById(R.id.categoryEmoji)
        val name: TextView = view.findViewById(R.id.categoryName)
        val subtitle: TextView = view.findViewById(R.id.categorySub)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val fullName = categories[position]
        
        // Extract emoji and name (Assuming format "💥 CHEST")
        val emoji = if (fullName.length > 2) fullName.substring(0, 2).trim() else "🔥"
        val name = if (fullName.length > 2) fullName.substring(2).trim() else fullName

        holder.emoji.text = emoji
        holder.name.text = name
        
        holder.subtitle.text = when {
            name.contains("CHEST") -> "Push Day Essentials"
            name.contains("BACK") -> "Pull Day Foundation"
            name.contains("LEGS") -> "Strong Lower Body"
            name.contains("SHOULDERS") -> "Boulder Shoulders"
            name.contains("BICEPS") -> "Arm Sculpting"
            name.contains("TRICEPS") -> "Pushing Power"
            name.contains("ABS") -> "Core Stability"
            else -> "Elite Training Profile"
        }

        holder.itemView.setOnClickListener { onItemClick(fullName) }
    }

    override fun getItemCount() = categories.size
}
