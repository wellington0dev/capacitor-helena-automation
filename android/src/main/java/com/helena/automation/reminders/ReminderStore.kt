package com.helena.automation.reminders

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ReminderStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("helena_reminders_v1", Context.MODE_PRIVATE)

    @Synchronized fun list(): JSONArray = JSONArray(prefs.getString(KEY, "[]"))

    @Synchronized fun get(id: String): JSONObject? {
        val rows = list()
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i)
            if (row?.optString("id") == id) return row
        }
        return null
    }

    @Synchronized fun put(row: JSONObject) {
        val rows = list()
        val kept = JSONArray()
        for (i in 0 until rows.length()) {
            val current = rows.optJSONObject(i) ?: continue
            if (current.optString("id") != row.optString("id")) kept.put(current)
        }
        kept.put(row)
        check(prefs.edit().putString(KEY, kept.toString()).commit()) {
            "PERSISTENCE_FAILED: Could not persist reminder."
        }
    }

    @Synchronized fun remove(id: String): Boolean {
        val rows = list()
        val kept = JSONArray()
        var removed = false
        for (i in 0 until rows.length()) {
            val row = rows.optJSONObject(i) ?: continue
            if (row.optString("id") == id) removed = true else kept.put(row)
        }
        check(prefs.edit().putString(KEY, kept.toString()).commit()) {
            "PERSISTENCE_FAILED: Could not cancel reminder."
        }
        return removed
    }

    companion object { private const val KEY = "reminders" }
}
