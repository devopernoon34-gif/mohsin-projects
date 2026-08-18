package com.qappali.germanclassics.utils

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class ReadingManager(context: Context) {

    private val pref = context.getSharedPreferences("reading_stats", Context.MODE_PRIVATE)

    fun saveSession(pages: Int, duration: Long) {

        val list = getSessions().toMutableList()

        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val session = JSONObject()
        session.put("date", date)
        session.put("pages", pages)
        session.put("duration", "${duration / 60} min")

        list.add(session)

        val array = JSONArray()
        list.forEach { array.put(it) }

        pref.edit().putString("sessions", array.toString()).apply()
    }

    fun getSessions(): List<JSONObject> {

        val json = pref.getString("sessions", "[]") ?: "[]"
        val array = JSONArray(json)

        val list = mutableListOf<JSONObject>()

        for (i in 0 until array.length()) {
            list.add(array.getJSONObject(i))
        }

        return list
    }
}