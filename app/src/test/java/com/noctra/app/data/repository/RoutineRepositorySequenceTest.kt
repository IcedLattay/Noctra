package com.noctra.app.data.repository

import com.noctra.app.data.model.Activity
import com.noctra.app.data.model.RoutineActivityEntry
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class RoutineRepositorySequenceTest {

    private val breathingId = "9eb4d9f7-0443-4912-afae-0fd12f1f0361"
    private val pmrId = "befe6fb9-9322-4c9d-8314-bcdfd411e1f9"

    private val library = listOf(
        Activity(breathingId, "Slow-Paced Breathing", "", "", "PHYS", 5, "ic_breathing", 1),
        Activity(pmrId, "Progressive Muscle Relaxation", "", "", "PHYS", 8, "ic_pmr", 4)
    )

    private fun json(s: String): JsonArray = Json.parseToJsonElement(s).jsonArray

    // AC: a routine saved before this change (no duration key) hydrates to
    // activity_library.default_duration_minutes and behaves exactly as today.

    @Test
    fun `old entry without a duration key falls back to the library default`() {
        val entries = RoutineRepository.parseEntries(json(
            """[{"activity_id":"$breathingId","order":1},{"activity_id":"$pmrId","order":2}]"""
        ))
        assertNull(entries[0].durationSeconds)

        val steps = RoutineRepository.applyEntries(entries, library)
        assertEquals(listOf(breathingId, pmrId), steps.map { it.activityId })
        assertEquals(listOf(null, null), steps.map { it.selectedDurationSeconds })
        assertEquals(listOf(300, 480), steps.map { it.durationSeconds }) // 5 and 8 min, as today
        assertEquals(library, steps)                                     // identical to the old hydration
    }

    // AC: hydrateActivitySequence prefers the stored value; stored in seconds.

    @Test
    fun `stored duration in seconds wins over the library default`() {
        val entries = RoutineRepository.parseEntries(json(
            """[{"activity_id":"$pmrId","order":2,"duration_seconds":160},
                {"activity_id":"$breathingId","order":1,"duration_seconds":190}]"""
        ))
        val steps = RoutineRepository.applyEntries(entries, library)
        assertEquals(listOf(breathingId, pmrId), steps.map { it.activityId }) // saved order
        assertEquals(listOf(190, 160), steps.map { it.durationSeconds })
    }

    @Test
    fun `a picked duration is written in seconds and an unpicked one writes no key`() {
        val encoded = RoutineRepository.encodeEntries(listOf(
            RoutineActivityEntry(breathingId, 1, durationSeconds = 190),
            RoutineActivityEntry(pmrId, 2)
        ))
        assertEquals("190", encoded[0].jsonObject["duration_seconds"].toString())
        assertFalse(encoded[1].jsonObject.containsKey("duration_seconds"))
        assertEquals(
            """{"activity_id":"$pmrId","order":2}""",
            encoded[1].toString() // byte-identical to an entry saved before this change
        )
    }

    @Test
    fun `encode then parse round-trips`() {
        val original = listOf(
            RoutineActivityEntry(breathingId, 1, durationSeconds = 95),
            RoutineActivityEntry(pmrId, 2)
        )
        assertEquals(original, RoutineRepository.parseEntries(RoutineRepository.encodeEntries(original)))
    }

    @Test
    fun `unknown keys are ignored`() {
        val entries = RoutineRepository.parseEntries(json(
            """[{"activity_id":"$breathingId","order":1,"duration_seconds":95,"something_new":true}]"""
        ))
        assertEquals(95, entries.single().durationSeconds)
    }

    @Test
    fun `entries for activities no longer in the library are skipped`() {
        val entries = listOf(RoutineActivityEntry("gone", 1), RoutineActivityEntry(pmrId, 2, 80))
        assertEquals(listOf(pmrId), RoutineRepository.applyEntries(entries, library).map { it.activityId })
    }
}
