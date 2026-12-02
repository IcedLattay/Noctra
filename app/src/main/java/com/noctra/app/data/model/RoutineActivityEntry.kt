package com.noctra.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RoutineActivityEntry(
    @SerialName("activity_id") val activityId: String,
    val order: Int,
    // FR-1.2: the picked duration in seconds. Missing in routines saved before
    // durations were selectable (and when the user kept the old default) —
    // those fall back to activity_library.default_duration_minutes.
    // Null is never written, so such entries stay exactly as they were.
    @SerialName("duration_seconds") val durationSeconds: Int? = null
)
