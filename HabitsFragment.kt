package com.example.wellme.ui.habits

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellme.R
import com.example.wellme.model.Habit
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar
import java.util.Date

class HabitsFragment : Fragment() {

    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private lateinit var adapter: HabitAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var btnAdd: FloatingActionButton
    private lateinit var chart: PieChart

    private val allHabits = mutableListOf<Habit>()
    private val dailyHabits = mutableListOf<Habit>()
    private val prefsKey = "habits_data"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        recyclerView = view.findViewById(R.id.recyclerHabits)
        progressBar = view.findViewById(R.id.progressBar)
        tvProgress = view.findViewById(R.id.tvProgress)
        btnAdd = view.findViewById(R.id.btnAddHabit)
        chart = view.findViewById(R.id.pieChart)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadHabits()
        filterHabitsForToday()

        adapter = HabitAdapter(dailyHabits, { updateProgress() },
            onEdit = { position -> showEditDialog(position) },
            onDelete = { position -> deleteHabit(position) })

        recyclerView.adapter = adapter

        btnAdd.setOnClickListener { showAddDialog() }

        setupChart()
        updateChart()
        updateProgress()

        return view
    }

    private fun setupChart() {
        chart.description.isEnabled = false
        chart.isDrawHoleEnabled = true
        chart.setHoleColor(Color.TRANSPARENT)
        chart.setEntryLabelColor(Color.BLACK)
    }

    private fun updateChart() {
        val doneCount = dailyHabits.count { it.completed }.toFloat()
        val notDoneCount = (dailyHabits.size - doneCount).toFloat()

        val entries = listOf(
            PieEntry(doneCount, "Done"),
            PieEntry(notDoneCount, "Not Done")
        )

        val dataSet = PieDataSet(entries, "Habit Status")
        dataSet.colors = ColorTemplate.JOYFUL_COLORS.toList()
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f

        val data = PieData(dataSet)
        chart.data = data
        chart.invalidate()
    }

    private fun showAddDialog() {
        val input = EditText(requireContext())
        input.hint = "Enter habit name"

        AlertDialog.Builder(requireContext())
            .setTitle("Add Habit")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val newHabit = Habit(name)
                    allHabits.add(newHabit)
                    filterHabitsForToday()
                    adapter.notifyDataSetChanged()
                    saveHabits()
                    updateProgress()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDialog(position: Int) {
        val habit = dailyHabits[position]
        val input = EditText(requireContext())
        input.setText(habit.name)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                habit.name = input.text.toString()
                adapter.notifyItemChanged(position)
                saveHabits()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteHabit(position: Int) {
        val habitToDelete = dailyHabits[position]
        allHabits.remove(habitToDelete)
        dailyHabits.removeAt(position)
        adapter.notifyItemRemoved(position)
        saveHabits()
        updateProgress()
    }

    private fun updateProgress() {
        val total = dailyHabits.size
        val done = dailyHabits.count { it.completed }
        val percent = if (total > 0) (done * 100) / total else 0

        progressBar.progress = percent
        tvProgress.text = "Progress: $percent%"

        updateChart()
        saveHabits()
    }

    private fun saveHabits() {
        val prefs = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(allHabits)
        prefs.edit().putString(prefsKey, json).apply()
    }

    private fun loadHabits() {
        val prefs = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        val json = prefs.getString(prefsKey, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            allHabits.clear()
            allHabits.addAll(Gson().fromJson(json, type))
        }
    }

    private fun filterHabitsForToday() {
        val cal = Calendar.getInstance()
        val todayStart = cal.apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
        val tomorrowStart = cal.apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis

        dailyHabits.clear()
        dailyHabits.addAll(allHabits.filter { it.date >= todayStart && it.date < tomorrowStart })
    }
}
