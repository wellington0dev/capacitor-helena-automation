package com.helena.automation

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.getcapacitor.annotation.Permission
import com.getcapacitor.annotation.PermissionCallback
import com.helena.automation.capabilities.CapabilityRegistry
import com.helena.automation.executor.OperationExecutor
import com.helena.automation.permissions.PermissionRegistry
import com.helena.automation.reminders.ReminderStore
import com.helena.automation.reminders.ReminderValidator
import com.helena.automation.reminders.ReminderWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import java.util.concurrent.TimeUnit
import org.json.JSONObject
@CapacitorPlugin(
    name = "HelenaAutomation",
    permissions = [Permission(alias = "notifications", strings = [Manifest.permission.POST_NOTIFICATIONS])],
)
class HelenaAutomationPlugin : Plugin() {
    @PluginMethod
    fun getCapabilities(call: PluginCall) {
        call.resolve(JSObject().put("capabilities", CapabilityRegistry.list(context)))
    }

    @PluginMethod
    fun getPermissions(call: PluginCall) {
        call.resolve(JSObject().put("permissions", PermissionRegistry.list(context)))
    }

    @PluginMethod
    fun requestPermission(call: PluginCall) {
        val id = call.getString("permissionId")
        if (id != "notifications.post") {
            call.reject("UNSUPPORTED_PERMISSION: Unknown permission identifier.", "UNSUPPORTED_PERMISSION")
        } else if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            call.resolve(JSObject().put("id", id).put("state", "granted"))
        } else {
            requestPermissionForAlias("notifications", call, "notificationPermissionCallback")
        }
    }

    @PermissionCallback
    fun notificationPermissionCallback(call: PluginCall) {
        val granted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        call.resolve(JSObject().put("id", "notifications.post").put("state", if (granted) "granted" else "denied"))
    }

    @PluginMethod
    fun execute(call: PluginCall) {
        try {
            val allowedKeys = setOf("operationId", "capabilityId", "operation", "params")
            val suppliedKeys = call.data.keys().asSequence().toSet()
            require(suppliedKeys.all { it in allowedKeys }) {
                "INVALID_ARGUMENTS: Unexpected operation fields: ${suppliedKeys - allowedKeys}."
            }
            val rawParams = call.data.opt("params")
            require(rawParams == null || rawParams == JSONObject.NULL ||
                (rawParams is JSONObject && rawParams.length() == 0)) {
                "INVALID_ARGUMENTS: This operation accepts no parameters."
            }
            val input = JSObject().apply {
                put("operationId", call.getString("operationId"))
                put("capabilityId", call.getString("capabilityId"))
                put("operation", call.getString("operation"))
                put("params", call.data.optJSONObject("params"))
            }
            call.resolve(OperationExecutor(context).execute(input))
        } catch (error: Exception) {
            val message = error.message ?: "Operation failed."
            val code = message.substringBefore(':').takeIf { it.matches(Regex("^[A-Z_]+$")) } ?: "OPERATION_FAILED"
            call.reject(message.substringAfter(": ", message), code, error)
        }
    }

    @PluginMethod
    fun getOperationStatus(call: PluginCall) {
        val id = call.getString("operationId")
        if (id.isNullOrBlank()) {
            call.reject("INVALID_OPERATION_ID: operationId is required.", "INVALID_OPERATION_ID")
            return
        }
        val record = OperationExecutor(context).status(id)
        if (record == null) call.reject("NOT_FOUND: Operation was not found.", "NOT_FOUND")
        else call.resolve(JSObject().put("operation", record))
    }

    @PluginMethod
    fun cancelOperation(call: PluginCall) {
        call.reject("UNSUPPORTED_OPERATION: This plugin version has no cancellable asynchronous operations.", "UNSUPPORTED_OPERATION")
    }

    @PluginMethod
    fun listAutomations(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun createAutomation(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun updateAutomation(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun deleteAutomation(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun enableAutomation(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun disableAutomation(call: PluginCall) = unsupported(call)
    @PluginMethod
    fun getAutomationHistory(call: PluginCall) = unsupported(call)

    @PluginMethod
    fun scheduleReminder(call: PluginCall) {
        try {
            val id = call.getString("id")
            val title = call.getString("title")
            val body = call.getString("body")
            val at = call.getString("at")
            val time = ReminderValidator.validate(id, title, body, at)
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                call.reject("NOTIFICATION_PERMISSION_REQUIRED: Allow notifications for Helena in Android settings, then retry.", "NOTIFICATION_PERMISSION_REQUIRED")
                return
            }
            val reminder = JSObject().put("id", id).put("title", title).put("body", body)
                .put("at", at).put("state", "scheduled")
            ReminderStore(context).put(org.json.JSONObject(reminder.toString()))
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay((time - System.currentTimeMillis()).coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putString(ReminderWorker.KEY_ID, id)
                    .putString(ReminderWorker.KEY_TITLE, title).putString(ReminderWorker.KEY_BODY, body).build())
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork("helena-reminder-$id", androidx.work.ExistingWorkPolicy.REPLACE, request)
            call.resolve(JSObject().put("reminder", reminder))
        } catch (error: Exception) {
            rejectError(call, error)
        }
    }

    @PluginMethod
    fun listReminders(call: PluginCall) {
        call.resolve(JSObject().put("reminders", ReminderStore(context).list()))
    }

    @PluginMethod
    fun cancelReminder(call: PluginCall) {
        val id = call.getString("id")
        if (id.isNullOrBlank()) {
            call.reject("INVALID_ARGUMENTS: id is required.", "INVALID_ARGUMENTS")
            return
        }
        if (ReminderStore(context).get(id) == null) {
            call.reject("NOT_FOUND: Reminder was not found.", "NOT_FOUND")
            return
        }
        WorkManager.getInstance(context).cancelUniqueWork("helena-reminder-$id")
        ReminderStore(context).remove(id)
        call.resolve()
    }

    private fun unsupported(call: PluginCall) {
        call.reject("UNSUPPORTED_OPERATION: Local automation rules are not implemented yet.", "UNSUPPORTED_OPERATION")
    }

    private fun rejectError(call: PluginCall, error: Exception) {
        val message = error.message ?: "Operation failed."
        val code = message.substringBefore(':').takeIf { it.matches(Regex("^[A-Z_]+$")) } ?: "OPERATION_FAILED"
        call.reject(message.substringAfter(": ", message), code, error)
    }
}
