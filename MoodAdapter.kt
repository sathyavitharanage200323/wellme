package com.example.wellme.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellme.R
import com.example.wellme.model.Mood

class MoodAdapter(
    private val moodList: List<Mood>,
    private val onDelete: (position: Int) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivMoodIcon: ImageView = itemView.findViewById(R.id.ivMoodIcon)
        val tvMoodDate: TextView = itemView.findViewById(R.id.tvMoodDate)
        val tvMoodTime: TextView = itemView.findViewById(R.id.tvMoodTime)
        val btnDeleteMood: ImageButton = itemView.findViewById(R.id.btnDeleteMood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moodList[position]
        holder.tvMoodDate.text = mood.date
        holder.tvMoodTime.text = mood.time

        when (mood.moodState) {
            0 -> holder.ivMoodIcon.setImageResource(R.drawable.ic_mood_sad)
            1 -> holder.ivMoodIcon.setImageResource(R.drawable.ic_mood_neutral)
            2 -> holder.ivMoodIcon.setImageResource(R.drawable.ic_mood_happy)
        }

        holder.btnDeleteMood.setOnClickListener {
            onDelete(position)
        }
    }

    override fun getItemCount(): Int = moodList.size
}
