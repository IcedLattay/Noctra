// com/noctra/app/ui/routine/onboarding/OnboardingViewModel.kt
package com.noctra.app.ui.routine.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noctra.app.data.model.Activity
import com.noctra.app.data.model.RoutineActivityEntry
import com.noctra.app.data.repository.RoutineRepository
import com.noctra.app.data.repository.UserProfileRepository
import com.noctra.app.domain.routine.RoutineDurations
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel : ViewModel() {

    private val profileRepository = UserProfileRepository()
    private val routineRepository = RoutineRepository()

    // Step 1
    private val _targetBedtime = MutableStateFlow("22:00") // default 10:00 PM
    val targetBedtime: StateFlow<String> = _targetBedtime.asStateFlow()

    // Step 2
    private val _selectedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val selectedActivities: StateFlow<List<Activity>> = _selectedActivities.asStateFlow()

    // Step 3 — ordered sequence (may differ from selectedActivities order)
    private val _orderedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val orderedActivities: StateFlow<List<Activity>> = _orderedActivities.asStateFlow()

    var isEditMode: Boolean = false

    // ─── Edit-mode save (FIX: Confirm in edit mode never saved) ──────────────

    sealed class SaveState {
        object Idle : SaveState()
        object Saving : SaveState()
        object Saved : SaveState()
        data class Error(val message: String) : SaveState()
    }

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    /**
     * Saves the edited routine to Supabase (deactivates the old config,
     * inserts the new one as active). Only used in edit mode — first-time
     * onboarding still saves through its own flow.
     */
    fun saveEditedRoutine(userId: String) {
        if (_saveState.value is SaveState.Saving) return // ignore double taps
        viewModelScope.launch {
            _saveState.value = SaveState.Saving
            try {
                routineRepository.updateRoutineConfiguration(
                    userId = userId,
                    activitySequence = getActivitySequence(),
                    totalDurationMinutes = getTotalDurationMinutes()
                )
                _saveState.value = SaveState.Saved
            } catch (e: Exception) {
                android.util.Log.e("OnboardingViewModel", "Failed to save edited routine", e)
                _saveState.value = SaveState.Error("Couldn't save your routine. Check your connection and try again.")
            }
        }
    }

    fun resetSaveState() {
        _saveState.value = SaveState.Idle
    }

    /**
     * This VM is scoped to the whole nav_graph, so it outlives the edit
     * screens. Clear the edit data when leaving edit mode so the next
     * "Edit Routine" re-loads fresh from the DB instead of showing
     * leftover (possibly unsaved) changes.
     */
    fun resetEditSession() {
        _selectedActivities.value = emptyList()
        _orderedActivities.value = emptyList()
        _saveState.value = SaveState.Idle
        isEditMode = false
    }

    // ─── Onboarding steps ───────────────────────────────────────────────────

    /**
     * Saves onboarding progress before the screen moves on. With [withDraft],
     * the bedtime + activity draft is saved first, then the step number.
     * Waits for the network and never throws a network error: returns false
     * so the screen can stay on the same step, show
     * [OnboardingStepSave.CONNECTION_ERROR] and let the user retry.
     * Used by every onboarding Next/Continue/Confirm button.
     */
    suspend fun saveStep(userId: String, step: Int, withDraft: Boolean): Boolean {
        val error = OnboardingStepSave.run(
            saveDraft = if (withDraft) ({ writeDraft(userId) }) else null,
            saveStep = { profileRepository.updateOnboardingStep(userId, step) }
        )
        if (error != null) {
            android.util.Log.e("OnboardingViewModel", "Failed to save onboarding step $step", error)
        }
        return error == null
    }

    /**
     * Fire-and-forget step save, kept for existing callers (the onboarding
     * buttons now use [saveStep]). A network failure is logged, never thrown:
     * before, a dropped connection here crashed the app.
     */
    fun updateStep(userId: String, step: Int) {
        viewModelScope.launch {
            val error = OnboardingStepSave.run(
                saveDraft = null,
                saveStep = { profileRepository.updateOnboardingStep(userId, step) }
            )
            if (error != null) {
                android.util.Log.e("OnboardingViewModel", "Failed to save onboarding step $step", error)
            }
        }
    }

    // ─── Draft persistence ────────────────────────────────────────────────
    // Each step saves its own data on advance so a resume (fresh process,
    // empty ViewModel) can restore real picks instead of blanks. The active
    // routine config is untouched — only the Summary writes that.

    private var draftRestored = false

    private suspend fun writeDraft(userId: String) {
        val ids = _orderedActivities.value
            .ifEmpty { _selectedActivities.value }
            .map { it.activityId }
        profileRepository.saveDraft(userId, _targetBedtime.value, ids)
    }

    /**
     * Fire-and-forget draft save, kept for existing callers (the onboarding
     * buttons now save the draft through [saveStep]). Best-effort: a network
     * failure is logged, never thrown.
     */
    fun saveDraft(userId: String) {
        viewModelScope.launch {
            val error = OnboardingStepSave.run(saveDraft = null, saveStep = { writeDraft(userId) })
            if (error != null) {
                android.util.Log.e("OnboardingViewModel", "Failed to save onboarding draft", error)
            }
        }
    }

    // Restores bedtime + activities from the draft once per ViewModel
    // lifetime. No-op when state already exists (normal forward flow) or
    // when no draft was ever saved. Never overwrites edit-mode preloads —
    // callers must skip this in edit mode.
    suspend fun restoreDraftIfEmpty(userId: String): Boolean {
        if (draftRestored) return false
        draftRestored = true

        if (_selectedActivities.value.isNotEmpty()) return false

        return try {
            val profile = profileRepository.getOrCreateProfile(userId)
            val draftIds = profile.draftActivityIds.orEmpty()
            val draftBedtime = profile.draftBedtime

            if (draftBedtime != null) {
                _targetBedtime.value = draftBedtime
            }

            if (draftIds.isEmpty()) return draftBedtime != null

            val library = routineRepository.getActivityLibrary()
            val byId = library.associateBy { it.activityId }
            val ordered = draftIds.mapNotNull { byId[it] }
            if (ordered.isEmpty()) return draftBedtime != null

            _selectedActivities.value = ordered.toList()
            _orderedActivities.value = ordered.toList()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun setBedtime(hhmm: String) {
        _targetBedtime.value = hhmm
    }

    // FR-1.1: emitted when the user taps a 4th activity at the 3-activity cap,
    // so the UI can show "max reached" instead of the tap doing nothing.
    private val _maxReachedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val maxReachedEvents: SharedFlow<Unit> = _maxReachedEvents.asSharedFlow()

    fun toggleActivity(activity: Activity) {
        val result = ActivitySelectionRules.toggle(
            current = _selectedActivities.value,
            item = activity,
            idOf = { it.activityId }
        )
        _selectedActivities.value = result.selection
        if (result.maxReached) _maxReachedEvents.tryEmit(Unit)
    }

    fun isActivitySelected(activity: Activity): Boolean =
        _selectedActivities.value.any { it.activityId == activity.activityId }

    fun confirmSelectionAndProceed() {
        // FR-1.2: keep any duration already picked on the sequencing screen
        // when the user goes back to the library and continues again.
        val picked = _orderedActivities.value.associate { it.activityId to it.selectedDurationSeconds }
        _orderedActivities.value = _selectedActivities.value.map { activity ->
            activity.copy(selectedDurationSeconds = picked[activity.activityId] ?: activity.selectedDurationSeconds)
        }
    }

    /**
     * FR-1.2: sets one step's duration. [seconds] must be one of the activity's
     * authored options (ActivityDurationOptions), or null to keep the library
     * default ("Current"), which saves no duration key for that step.
     */
    fun setDuration(activityId: String, seconds: Int?) {
        _orderedActivities.value = _orderedActivities.value.map { activity ->
            if (activity.activityId == activityId) activity.copy(selectedDurationSeconds = seconds)
            else activity
        }
    }

    fun reorderActivities(from: Int, to: Int) {
        val list = _orderedActivities.value.toMutableList()
        val item = list.removeAt(from)
        list.add(to, item)
        _orderedActivities.value = list
    }

    fun removeActivityAt(index: Int) {
        val newOrdered = _orderedActivities.value.toMutableList()
        val removed = newOrdered.removeAt(index)
        _orderedActivities.value = newOrdered

        // Remove from selected separately by ID, not by replacing with ordered list
        _selectedActivities.value = _selectedActivities.value
            .filter { it.activityId != removed.activityId }
    }

    // FR-1.2: a step carries duration_seconds only when the user picked one.
    fun getActivitySequence(): List<RoutineActivityEntry> =
        _orderedActivities.value.mapIndexed { index, activity ->
            RoutineActivityEntry(
                activityId = activity.activityId,
                order = index + 1,
                durationSeconds = activity.selectedDurationSeconds
            )
        }

    fun loadExistingRoutine(activities: List<Activity>, bedtime: String) {
        _targetBedtime.value = bedtime
        _selectedActivities.value = activities.toList()
        _orderedActivities.value = activities.toList()
    }

    /**
     * Debug preview only: loads the active routine into memory so the
     * arrange screen has something to show. Read-only — nothing is
     * written; callers must keep the confirm button hidden.
     */
    suspend fun previewActiveRoutine(userId: String): Boolean {
        if (_orderedActivities.value.isNotEmpty()) return true
        return try {
            val active = routineRepository.getActiveRoutine(userId) ?: return false
            val entries = routineRepository.parseActivitySequence(active.activitySequence)
            val activities = routineRepository.hydrateActivitySequence(entries)
            if (activities.isEmpty()) return false
            val profile = profileRepository.getOrCreateProfile(userId)
            loadExistingRoutine(activities, profile.targetBedtime ?: "22:00")
            true
        } catch (e: Exception) {
            false
        }
    }

    // FR-1.2: sum of every step's seconds, rounded up to whole minutes.
    fun getTotalDurationMinutes(): Int =
        RoutineDurations.totalMinutesOf(_orderedActivities.value)

    fun getEstimatedStartTime(): String {
        val parts = _targetBedtime.value.split(":")
        val bedtimeHour = parts[0].toInt()
        val bedtimeMin = parts[1].toInt()
        val totalMinutes = bedtimeHour * 60 + bedtimeMin - getTotalDurationMinutes()
        val h = (totalMinutes / 60).mod(24)
        val m = totalMinutes.mod(60)
        return "%02d:%02d".format(h, m)
    }
}