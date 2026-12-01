package com.helena.automation.executor

import android.content.Context
import android.os.BatteryManager
import android.os.Build
import com.getcapacitor.JSObject
import com.helena.automation.storage.OperationStore
import java.time.Instant

class OperationExecutor(context: Context) {
    private val appContext = context.applicationContext
    private val store = OperationStore(appContext)

    fun execute(input: JSObject): JSObject = synchronized(appContext) {
        executeLocked(input)
    }

    private fun executeLocked(input: JSObject): JSObject {
        val id = input.getString("operationId")?.trim().orEmpty()
        require(id.matches(Regex("^[A-Za-z0-9._:-]{1,128}$"))) { "INVALID_OPERATION_ID: Invalid operationId." }
        val capability = input.getString("capabilityId")
        val operation = input.getString("operation")
        require(capability == "device.status" && operation == "getStatus") {
            "UNSUPPORTED_OPERATION: Only device.status/getStatus is implemented."
        }
        val params = input.optJSONObject("params")
        require(params == null || params.length() == 0) { "INVALID_ARGUMENTS: getStatus accepts no parameters." }
        store.get(id)?.let { existing ->
            require(existing.optString("capabilityId") == capability && existing.optString("operation") == operation) {
                "OPERATION_ID_CONFLICT: operationId was already used for a different operation."
            }
            return JSObject(existing.toString())
        }

        val now = Instant.now().toString()
        val batteryManager = appContext.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val status = JSObject()
            .put("manufacturer", Build.MANUFACTURER)
            .put("model", Build.MODEL)
            .put("androidVersion", Build.VERSION.RELEASE)
            .put("apiLevel", Build.VERSION.SDK_INT)
            .put("abi", Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown")
            .put("batteryPercent", if (level in 0..100) level else null)
        val record = JSObject()
            .put("operationId", id)
            .put("capabilityId", capability)
            .put("operation", operation)
            .put("state", "succeeded")
            .put("result", status)
            .put("createdAt", now)
            .put("completedAt", now)
        return JSObject(store.put(record).toString())
    }

    fun status(id: String): JSObject? = store.get(id)?.let { JSObject(it.toString()) }
}
