package com.example.wellme.ui.mood

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellme.R
import com.example.wellme.model.Mood
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodFragment : Fragment() {

    private lateinit var moodChart: LineChart
    private lateinit var moodHistoryList: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private val moods = mutableListOf<Mood>()
    private val prefsKey = "mood_data"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)

        moodChart = view.findViewById(R.id.moodChart)
        moodHistoryList = view.findViewById(R.id.moodHistoryList)

        loadMoods()

        setupMoodSelection(view)
        setupChart()
        updateChart()
        setupRecyclerView()

        return view
    }

    private fun setupMoodSelection(view: View) {
        view.findViewById<LinearLayout>(R.id.llSad).setOnClickListener { saveMood(0) }
        view.findViewById<LinearLayout>(R.id.llNeutral).setOnClickListener { saveMood(1) }
        view.findViewById<LinearLayout>(R.id.llHappy).setOnClickListener { saveMood(2) }
    }

    private fun saveMood(moodState: Int) {
        val date = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date())
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val newMood = Mood(moodState, date = date, time = time)
        moods.add(0, newMood)
        saveMoods()
        updateChart()
        moodAdapter.notifyItemInserted(0)
    }

    private fun setupChart() {
        moodChart.description.isEnabled = false
        moodChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        moodChart.axisRight.isEnabled = false
        moodChart.setDrawGridBackground(false)
        moodChart.axisLeft.setDrawLabels(false)
    }

    private fun updateChart() {
        val calendar = Calendar.getInstance()
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val day = calendar.time
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault()).format(day)
            labels.add(dayFormat)

            val moodForDay = moods.find { isSameDay(it.timestamp, day.time) }
            val moodValue = moodForDay?.moodState?.toFloat() ?: 1f // Default to neutral
            entries.add(Entry(6f - i, moodValue))
        }

        val dataSet = LineDataSet(entries, "Mood Over Time")
        dataSet.color = requireContext().getColor(R.color.primaryColor)
        dataSet.setCircleColor(requireContext().getColor(R.color.primaryColor))
        dataSet.circleHoleColor = requireContext().getColor(R.color.primaryColor)
        dataSet.setDrawValues(false)
        dataSet.lineWidth = 3f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        moodChart.data = LineData(dataSet)
        moodChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        moodChart.invalidate()
    }

    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moods) { position ->
            moods.removeAt(position)
            saveMoods()
            moodAdapter.notifyItemRemoved(position)
            updateChart()
        }
        moodHistoryList.layoutManager = LinearLayoutManager(requireContext())
        moodHistoryList.adapter = moodAdapter
    }

    private fun saveMoods() {
        val prefs = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(moods)
        prefs.edit().putString(prefsKey, json).apply()
    }

    private fun loadMoods() {
        val prefs = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        val json = prefs.getString(prefsKey, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Mood>>() {}.type
            moods.clear()
            moods.addAll(Gson().fromJson(json, type))
        }
    }
}
