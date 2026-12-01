package com.helena.automation.capabilities

import android.content.Context
import android.os.Build
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject

object CapabilityRegistry {
    @Suppress("UNUSED_PARAMETER")
    fun list(context: Context): JSArray {
        val supported = setOf("device.status", "automation.schedule", "automation.cancel")
        val ids = listOf(
            "device.status", "files.list", "files.read", "files.copy", "files.move",
            "files.organize", "notifications.observe", "notifications.post",
            "automation.schedule", "automation.cancel", "apps.open", "share.receive"
        )
        return JSArray().apply {
            ids.forEach { id ->
                val operations = when (id) {
                    "device.status" -> listOf("getStatus")
                    "automation.schedule" -> listOf("scheduleReminder", "listReminders")
                    "automation.cancel" -> listOf("cancelReminder")
                    else -> emptyList()
                }
                val permissions = when (id) {
                    "files.list", "files.read", "files.copy", "files.move", "files.organize" -> listOf("user-selected-uri")
                    "notifications.observe" -> listOf("notifications.observe")
                    "notifications.post" -> listOf("notifications.post")
                    "automation.schedule" -> listOf("notifications.post")
                    else -> emptyList()
                }
                val restrictions = buildList {
                    add("Android API ${Build.VERSION.SDK_INT}; plugin minimum API 24")
                    when (id) {
                        "files.list", "files.read", "files.copy", "files.move", "files.organize" ->
                            add("Access is limited to user-selected Storage Access Framework URIs.")
                        "notifications.observe" ->
                            add("Requires a NotificationListenerService and explicit user approval in Settings.")
                        "notifications.post" ->
                            add("Runtime permission is required on Android 13+; notification channels on Android 8+.")
                        "automation.schedule", "automation.cancel" ->
                            add("One-time WorkManager reminders are persistent but run at an approximate time; notifications require user-granted POST_NOTIFICATIONS on Android 13+.")
                        "apps.open" ->
                            add("Android package visibility rules may restrict application discovery.")
                        "share.receive" ->
                            add("Requires a host activity intent filter and URI grant handling.")
                    }
                    if (id !in supported) add("Not implemented in this plugin version")
                }
                put(JSObject()
                    .put("id", id)
                    .put("version", 1)
                    .put("available", id in supported)
                    .put("requiredPermissions", JSArray(permissions))
                    .put("grantedPermissions", JSArray())
                    .put("restrictions", JSArray(restrictions))
                    .put("operations", JSArray(operations)))
            }
        }
    }
}
