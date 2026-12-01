package com.helena.automation

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.helena.automation.capabilities.CapabilityRegistry
import com.helena.automation.executor.OperationExecutor
import com.helena.automation.reminders.ReminderStore
import com.helena.automation.reminders.ReminderValidator
import com.getcapacitor.JSObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CapabilityRegistryTest {
    @Test fun onlyImplementedCapabilityIsAdvertisedAvailable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val capabilities = CapabilityRegistry.list(context)
        assertEquals(12, capabilities.length())
        assertTrue(capabilities.getJSONObject(0).getBoolean("available"))
        assertTrue(capabilities.getJSONObject(8).getBoolean("available"))
        assertTrue(capabilities.getJSONObject(9).getBoolean("available"))
        for (index in 1 until capabilities.length()) {
            if (index != 8 && index != 9) assertTrue(!capabilities.getJSONObject(index).getBoolean("available"))
        }
    }

    @Test fun reminderTimestampValidationAndPersistenceWorkOnDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("helena_reminders_v1", 0).edit().clear().commit()
        val future = java.time.Instant.now().plusSeconds(600).toString()
        ReminderValidator.validate("instrumentation-reminder", "Teste", "Lembrete", future)
        val row = org.json.JSONObject().put("id", "instrumentation-reminder").put("title", "Teste")
            .put("body", "Lembrete").put("at", future).put("state", "scheduled")
        val store = ReminderStore(context)
        store.put(row)
        assertEquals("scheduled", store.get("instrumentation-reminder")?.getString("state"))
        assertTrue(store.remove("instrumentation-reminder"))
        assertEquals(null, store.get("instrumentation-reminder"))
    }

    @Test fun deviceStatusOperationIsPersistedAndDeduplicated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("helena_automation_v1", 0).edit().clear().commit()
        val executor = OperationExecutor(context)
        val request = JSObject()
            .put("operationId", "instrumentation-dedup-test")
            .put("capabilityId", "device.status")
            .put("operation", "getStatus")
        val first = executor.execute(request)
        val second = executor.execute(request)
        assertEquals(first.toString(), second.toString())
        assertEquals("succeeded", executor.status("instrumentation-dedup-test")?.getString("state"))
    }

    @Test fun executorRejectsUnimplementedOperationsAndUnknownArguments() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val executor = OperationExecutor(context)
        val unknown = JSObject()
            .put("operationId", "instrumentation-unsupported-test")
            .put("capabilityId", "files.list")
            .put("operation", "list")
        val unsupported = try {
            executor.execute(unknown)
            null
        } catch (error: IllegalArgumentException) {
            error
        }
        assertNotNull(unsupported)
        assertTrue(unsupported!!.message.orEmpty().contains("UNSUPPORTED_OPERATION"))

        val extraArgument = JSObject()
            .put("operationId", "instrumentation-params-test")
            .put("capabilityId", "device.status")
            .put("operation", "getStatus")
            .put("params", JSObject().put("shell", "not allowed"))
        val invalid = try {
            executor.execute(extraArgument)
            null
        } catch (error: IllegalArgumentException) {
            error
        }
        assertNotNull(invalid)
        assertTrue(invalid!!.message.orEmpty().contains("INVALID_ARGUMENTS"))
    }
}
