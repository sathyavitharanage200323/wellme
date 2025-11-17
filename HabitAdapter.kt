package com.example.wellme.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellme.R
import com.example.wellme.model.Habit

class HabitAdapter(
    private val habits: MutableList<Habit>,
    private val onChecked: () -> Unit,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbHabit: CheckBox = view.findViewById(R.id.cbHabit)
        val ivEdit: ImageView = view.findViewById(R.id.ivEdit)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun getItemCount() = habits.size

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.cbHabit.text = habit.name
        holder.cbHabit.isChecked = habit.completed

        holder.cbHabit.setOnCheckedChangeListener { _, isChecked ->
            habit.completed = isChecked
            onChecked()
        }

        holder.ivEdit.setOnClickListener { onEdit(position) }
        holder.ivDelete.setOnClickListener { onDelete(position) }
    }
}
