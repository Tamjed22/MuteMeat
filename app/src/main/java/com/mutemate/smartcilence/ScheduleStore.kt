package com.mutemate.smartsilence

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ScheduleStore {
    private const val PREF = "mutemate_data"
    private const val KEY = "schedules"

    fun load(context: Context): MutableList<SilentSchedule> {
        val raw = context.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, null)
        if (raw == null) {
            val defaults = mutableListOf(
                SilentSchedule(1, "Meeting Time", 10 * 60, 11 * 60 + 30, "SILENT", setOf(1,2,3,4,5)),
                SilentSchedule(2, "Sleep Time", 22 * 60, 6 * 60, "VIBRATE", setOf(1,2,3,4,5,6,7))
            )
            save(context, defaults)
            return defaults
        }
        return try {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val daysJson = o.getJSONArray("days")
                val days = (0 until daysJson.length()).map { daysJson.getInt(it) }.toSet()
                SilentSchedule(o.getLong("id"), o.getString("name"), o.getInt("start"), o.getInt("end"), o.getString("mode"), days, o.optBoolean("enabled", true))
            }
        } catch (_: Exception) { mutableListOf() }
    }

    fun save(context: Context, schedules: List<SilentSchedule>) {
        val arr = JSONArray()
        schedules.forEach { s ->
            val days = JSONArray(); s.days.sorted().forEach { days.put(it) }
            arr.put(JSONObject().put("id", s.id).put("name", s.name).put("start", s.startMinutes)
                .put("end", s.endMinutes).put("mode", s.mode).put("days", days).put("enabled", s.enabled))
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }
}
