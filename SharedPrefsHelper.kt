package com.example.wellme.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

object SharedPrefsHelper {

    const val PREFS_NAME = "app_prefs"

    /** Generic save for any object **/
    fun <T> saveData(context: Context, key: String, data: T) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = Gson().toJson(data)
        prefs.edit { putString(key, json) }
    }

    inline fun <reified T> getData(context: Context, key: String): T? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(key, null) ?: return null
        return Gson().fromJson(json, object : TypeToken<T>() {}.type)
    }

    /** Save a boolean **/
    fun saveBoolean(context: Context, key: String, value: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(key, value) }
    }

    /** Get a boolean **/
    fun getBoolean(context: Context, key: String, defaultValue: Boolean = false): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(key, defaultValue)
    }

    /** Clear all preferences **/
    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
