package com.helena.automation.permissions

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.getcapacitor.JSArray
import com.getcapacitor.JSObject

object PermissionRegistry {
    @Suppress("UNUSED_PARAMETER")
    fun list(context: Context): JSArray {
        val result = JSArray()
        val notificationState = if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) "granted" else "prompt"
        result.put(JSObject().put("id", "notifications.post").put("state", notificationState)
            .put("rationale", "Local reminders require notification permission on Android 13 and newer."))
        result.put(JSObject().put("id", "notifications.observe").put("state", "unsupported")
            .put("rationale", "NotificationListenerService is not implemented in this plugin version."))
        return result
    }
}
