package com.noctra.app.data.repository

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FR-1.4 — the routine_sessions row a session start inserts.
 * Quick sessions are marked quick_mode = TRUE; normal sessions carry no marker
 * and send exactly the row they sent before Quick existed.
 */
class RoutineSessionStartRowTest {

    private fun row(quick: Boolean) = RoutineSessionRepository.startRow(
        userId = "user-1",
        routineConfigId = "config-1",
        sessionDate = "2026-12-03",
        startTimestamp = "2026-12-03T22:10:00",
        quickMode = quick
    )

    // AC: Begin behaves exactly as it does today; normal sessions carry no marker.

    @Test
    fun `a normal start sends exactly the five keys it always sent, and no quick_mode`() {
        val expected = Json.parseToJsonElement(
            """{"user_id":"user-1","routine_config_id":"config-1","session_date":"2026-12-03",""" +
                """"start_timestamp":"2026-12-03T22:10:00","status":"PENDING"}"""
        )
        assertEquals(expected, row(quick = false))
        assertFalse(row(quick = false).containsKey("quick_mode"))
    }

    // AC: Quick sessions are distinguishable in routine_sessions.

    @Test
    fun `a Quick start sends the same row plus quick_mode true`() {
        val quick = row(quick = true)
        assertTrue(quick.getValue("quick_mode").jsonPrimitive.boolean)
        assertEquals(JsonPrimitive(true), quick["quick_mode"])
        assertEquals(row(quick = false), quick.filterKeys { it != "quick_mode" }.let { kotlinx.serialization.json.JsonObject(it) })
        assertEquals(6, quick.size)
    }
}
