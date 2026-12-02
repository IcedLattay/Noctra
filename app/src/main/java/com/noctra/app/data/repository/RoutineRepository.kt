package com.noctra.app.data.repository

import com.noctra.app.data.model.Activity
import com.noctra.app.data.model.RoutineActivityEntry
import com.noctra.app.data.model.RoutineConfiguration
import com.noctra.app.data.supabase.SupabaseClient
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonPrimitive
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray

/**
 * RoutineRepository
 *
 * Data Access Layer for:
 *   - activity_library  (read-only — seeded by backend)
 *   - routine_configurations  (read + write)
 *
 * Follows the exact pattern established in UserProfileRepository.
 * All functions are suspend — call from a coroutine scope (ViewModel or Use Case).
 */
class RoutineRepository {

    private val client = SupabaseClient.client

    // ─── Activity Library ────────────────────────────────────────────────────

    /**
     * Returns all 9 activities sorted by sort_order ascending.
     * This is the seeded, read-only catalog — never written by the client.
     */
    suspend fun getActivityLibrary(): List<Activity> {
        return client
            .from("activity_library")
            .select {
                order("sort_order", Order.ASCENDING)
            }
            .decodeList<Activity>()
    }

    /**
     * Returns a single activity by its UUID.
     * Used when hydrating an activity_sequence JSONB array into full Activity objects.
     */
    suspend fun getActivityById(activityId: String): Activity? {
        return client
            .from("activity_library")
            .select {
                filter { eq("activity_id", activityId) }
            }
            .decodeSingleOrNull<Activity>()
    }

    /**
     * Returns the full Activity objects for a given list of RoutineActivityEntry items,
     * preserving the order field from the sequence.
     *
     * FR-1.2: each step carries the duration stored on its entry; a step
     * without one falls back to its library default (see Activity.durationSeconds).
     *
     * Loads all activities then maps them — avoids N+1 queries.
     */
    suspend fun hydrateActivitySequence(
        entries: List<RoutineActivityEntry>
    ): List<Activity> = applyEntries(entries, getActivityLibrary())

    // ─── Routine Configuration ───────────────────────────────────────────────

    /**
     * Returns the active routine configuration for the given user, or null if
     * no configuration exists yet (e.g. fresh install, pre-onboarding).
     */
    suspend fun getActiveRoutine(userId: String): RoutineConfiguration? {
        return client
            .from("routine_configurations")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("is_active", true)
                }
            }
            .decodeSingleOrNull<RoutineConfiguration>()
    }

    /**
     * Parses the activity_sequence JsonArray from a RoutineConfiguration into
     * a typed list of RoutineActivityEntry objects.
     *
     * activity_sequence JSONB format:
     * [{"activity_id": "uuid", "order": 1, "duration_seconds": 190}, ...]
     * duration_seconds is optional (FR-1.2): routines saved before durations
     * were selectable don't have it.
     */
    fun parseActivitySequence(jsonArray: JsonArray): List<RoutineActivityEntry> =
        parseEntries(jsonArray)

    /**
     * Saves a new routine configuration for the user.
     *
     * Steps:
     *   1. Deactivate all existing configurations for this user.
     *   2. Insert the new configuration with is_active = true.
     *
     * This is intentionally two separate operations rather than an RPC because
     * the MVP runs without auth and RLS is disabled — atomic consistency is
     * acceptable at this scope.
     *
     * @param userId            The anonymous user UUID from UserSession.
     * @param activitySequence  Ordered list of activity entries (already sorted by .order).
     * @param totalDurationMinutes  Sum of every step's duration, rounded up (RoutineDurations).
     * @return The newly created RoutineConfiguration row.
     */
    suspend fun saveRoutineConfiguration(
        userId: String,
        activitySequence: List<RoutineActivityEntry>,
        totalDurationMinutes: Int
    ): RoutineConfiguration {
        // Step 1 — deactivate any existing active config
        deactivateExistingConfigs(userId)

        // Step 2 — build the JSONB array
        val sequenceJson = buildSequenceJson(activitySequence)

        // Step 3 — build the row as a JsonObject (NOT a mapOf with mixed types)
        val newConfig = buildJsonObject {
            put("user_id", userId)
            put("activity_sequence", sequenceJson)
            put("total_duration_minutes", totalDurationMinutes)
            put("is_active", true)
        }

        return client
            .from("routine_configurations")
            .insert(newConfig) {
                select()
            }
            .decodeSingle<RoutineConfiguration>()
    }

    /**
     * Updates an existing routine configuration (edit flow).
     * Deactivates all existing configs and inserts a new active one —
     * same as save, since we always create a new row rather than mutating in place.
     * This preserves the history of routine changes for potential future analytics.
     */
    suspend fun updateRoutineConfiguration(
        userId: String,
        activitySequence: List<RoutineActivityEntry>,
        totalDurationMinutes: Int
    ): RoutineConfiguration {
        // Reuse save — always creates a fresh row and deactivates old ones
        return saveRoutineConfiguration(userId, activitySequence, totalDurationMinutes)
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private suspend fun deactivateExistingConfigs(userId: String) {
        client
            .from("routine_configurations")
            .update(mapOf("is_active" to false)) {
                filter {
                    eq("user_id", userId)
                    eq("is_active", true)
                }
            }
    }

    /**
     * Serializes a List<RoutineActivityEntry> into the JSONB format expected
     * by the activity_sequence column:
     *   [{"activity_id": "uuid", "order": 1, "duration_seconds": 190}, ...]
     *
     * Returns a JsonArray that PostgREST will store as native JSONB.
     */
    private fun buildSequenceJson(entries: List<RoutineActivityEntry>): JsonArray =
        encodeEntries(entries)

    // Pure helpers — no network, so they can be unit tested.
    companion object {
        // Ignores keys this build doesn't know, so a routine saved by a newer
        // version never fails to load.
        private val sequenceJson = Json { ignoreUnknownKeys = true }

        internal fun parseEntries(jsonArray: JsonArray): List<RoutineActivityEntry> =
            jsonArray.map { sequenceJson.decodeFromJsonElement<RoutineActivityEntry>(it) }

        // A null duration is left out entirely (defaults are not encoded), so
        // a step without a picked duration is stored exactly as before.
        internal fun encodeEntries(entries: List<RoutineActivityEntry>): JsonArray =
            Json.parseToJsonElement(sequenceJson.encodeToString(entries)).jsonArray

        /**
         * Turns stored entries into playable steps in their saved order. The
         * stored duration wins; a missing one leaves the library default.
         * Entries whose activity is no longer in the library are skipped.
         */
        internal fun applyEntries(
            entries: List<RoutineActivityEntry>,
            library: List<Activity>
        ): List<Activity> {
            val activityMap = library.associateBy { it.activityId }
            return entries
                .sortedBy { it.order }
                .mapNotNull { entry ->
                    activityMap[entry.activityId]
                        ?.copy(selectedDurationSeconds = entry.durationSeconds)
                }
        }
    }
}