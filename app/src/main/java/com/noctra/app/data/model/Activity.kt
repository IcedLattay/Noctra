package com.noctra.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Activity(
    @SerialName ("activity_id") val activityId: String,
    val label: String,
    val description: String,
    val instruction: String,
    @SerialName("activity_type") val activityType: String,
    @SerialName("default_duration_minutes") val defaultDurationMinutes: Int,
    @SerialName("icon_asset") val iconAsset: String,
    @SerialName("sort_order") val sortOrder: Int,
    // FR-1.2: the duration picked for this step, in seconds. Not a library
    // column — filled from the activity_sequence entry when a routine is
    // hydrated, or by the sequencing screen. Null = no pick (old routines).
    @Transient val selectedDurationSeconds: Int? = null
) {
    /** How long this step runs: the picked duration, else the library default. */
    val durationSeconds: Int
        get() = selectedDurationSeconds ?: defaultDurationMinutes * 60
}
