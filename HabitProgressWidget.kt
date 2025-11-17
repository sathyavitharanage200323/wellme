package com.example.wellme.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.wellme.R
import com.example.wellme.model.Habit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitProgressWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            val prefs = context.getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
            val json = prefs.getString("habits_data", null)
            var progress = 0
            if (json != null) {
                val type = object : TypeToken<MutableList<Habit>>() {}.type
                val habits = Gson().fromJson<MutableList<Habit>>(json, type)
                val done = habits.count { it.completed }
                progress = if (habits.isNotEmpty()) (done * 100) / habits.size else 0
            }

            val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
            views.setTextViewText(R.id.tvWidgetProgress, "Today's Progress: $progress%")
            manager.updateAppWidget(id, views)
        }
    }
}
