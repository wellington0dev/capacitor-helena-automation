package com.helena.automation.storage

import android.content.Context
import com.getcapacitor.JSObject
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.Duration

/** Small bounded metadata store; operation results never contain file or notification contents. */
class OperationStore(context: Context) {
    private val prefs = context.getSharedPreferences("helena_automation_v1", Context.MODE_PRIVATE)

    @Synchronized fun get(id: String): JSONObject? {
        val rows = prune(records())
        val found = rows.firstOrNull { it.optString("operationId") == id }
        prefs.edit().putString(KEY, JSONArray(rows).toString()).commit()
        return found
    }

    @Synchronized fun put(record: JSObject): JSONObject {
        val rows = prune(records())
        val id = record.getString("operationId")
        rows.firstOrNull { it.optString("operationId") == id }?.let { return it }
        rows.add(JSONObject(record.toString()))
        while (rows.size > MAX_RECORDS) rows.removeAt(0)
        check(prefs.edit().putString(KEY, JSONArray(rows).toString()).commit()) {
            "PERSISTENCE_FAILED: Could not persist the operation record."
        }
        return JSONObject(record.toString())
    }

    private fun records(): MutableList<JSONObject> {
        val raw = prefs.getString(KEY, null) ?: return mutableListOf()
        return try {
            val array = JSONArray(raw)
            MutableList(array.length()) { array.getJSONObject(it) }
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    private fun prune(rows: MutableList<JSONObject>): MutableList<JSONObject> {
        val cutoff = Instant.now().minus(RETENTION)
        rows.removeAll { row ->
            try {
                Instant.parse(row.optString("completedAt")).isBefore(cutoff)
            } catch (_: Exception) {
                true
            }
        }
        return rows
    }

    companion object {
        private const val KEY = "operations"
        private const val MAX_RECORDS = 100
        private val RETENTION: Duration = Duration.ofDays(30)
    }
}
