package com.helena.automation.reminders

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ReminderValidatorTest {
    private val now = Instant.parse("2026-01-01T00:00:00Z")

    @Test fun acceptsWellFormedFutureReminder() {
        assertEquals(Instant.parse("2026-01-01T00:01:00Z").toEpochMilli(),
            ReminderValidator.validate("r-1", "Title", "Body", "2026-01-01T00:01:00Z", now))
    }

    @Test fun rejectsInvalidFieldsTimestampAndPastTime() {
        val cases = listOf(
            arrayOf("", "Title", "Body", "2026-01-01T00:01:00Z"),
            arrayOf("id", "", "Body", "2026-01-01T00:01:00Z"),
            arrayOf("id", "Title", "", "2026-01-01T00:01:00Z"),
            arrayOf("id", "Title", "Body", "tomorrow"),
            arrayOf("id", "Title", "Body", "2025-12-31T23:59:00Z")
        )
        cases.forEach { args ->
            val failure = runCatching {
                ReminderValidator.validate(args[0], args[1], args[2], args[3], now)
            }.exceptionOrNull()
            assertTrue("Expected invalid input rejection for ${args.toList()}", failure is IllegalArgumentException)
            assertTrue(failure?.message.orEmpty().contains("INVALID_ARGUMENTS"))
        }
    }
}
