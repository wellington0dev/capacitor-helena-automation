package com.helena.automation.reminders

import java.time.Instant

object ReminderValidator {
    fun validate(id: String?, title: String?, body: String?, at: String?, now: Instant = Instant.now()): Long {
        require(!id.isNullOrBlank() && id.length <= 128 && id.matches(Regex("^[A-Za-z0-9._:-]+$"))) {
            "INVALID_ARGUMENTS: id must be 1-128 safe characters."
        }
        require(!title.isNullOrBlank() && title.length <= 100) {
            "INVALID_ARGUMENTS: title must contain 1-100 characters."
        }
        require(!body.isNullOrBlank() && body.length <= 500) {
            "INVALID_ARGUMENTS: body must contain 1-500 characters."
        }
        val instant = try { Instant.parse(at) } catch (_: Exception) {
            throw IllegalArgumentException("INVALID_ARGUMENTS: at must be an ISO-8601 timestamp.")
        }
        require(instant.isAfter(now)) { "INVALID_ARGUMENTS: at must be in the future." }
        return instant.toEpochMilli()
    }
}
