package com.noctra.app.ui.routine.execution

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.noctra.app.ui.routine.RoutineViewModel

/**
 * FR-2.2 (left over from FR-2.3): how routine execution screens leave for the
 * routine home when the session is gone or suspended.
 *
 * Two signals, both handled:
 *  - NavigationEvent.GoToHome — emitted on every expiry. It is a SharedFlow with no
 *    replay, so an emit that happens in MainActivity.onStart before the fragment's
 *    collector has re-subscribed can be dropped;
 *  - sessionState Exited / Suspended — a StateFlow, so it can't be missed. Suspended
 *    is the live 5–60 min return: the resume dialog then shows over the routine home,
 *    exactly as after a cold start.
 */
fun RoutineViewModel.shouldLeaveRoutineScreens(state: RoutineViewModel.SessionState): Boolean =
    !previewMode && (state == RoutineViewModel.SessionState.Exited ||
        state == RoutineViewModel.SessionState.Suspended)

/**
 * The routine screens: Back is blocked on them (MainActivity), and none of them can
 * work without a running session.
 */
val ROUTINE_SCREEN_IDS: Set<Int> = setOf(
    R.id.audioscapeActivityFragment,
    R.id.breathingActivityFragment,
    R.id.gratitudeJournalingActivityFragment,
    R.id.genericTimerActivityFragment,
    R.id.timesUpTransitionFragment,
    R.id.routineCompletionOverlayFragment
)

/**
 * "Not Now" on the resume dialog. The dialog only appears when no session is running,
 * so a routine screen still showing under it is empty (Android brought it back after
 * the app was closed): leave for the routine home, where Resume Routine is. Anywhere
 * else (routine home, Companion, other tabs, or no destination yet) stay.
 */
fun leaveForRoutineHomeAfterNotNow(currentDestinationId: Int?): Boolean =
    currentDestinationId != null && currentDestinationId in ROUTINE_SCREEN_IDS

/** Idempotent: both signals may arrive; only the first navigates. */
fun Fragment.navigateToRoutineHome() {
    if (!isAdded) return
    val nav = findNavController()
    if (nav.currentDestination?.id == R.id.routineHomeFragment) return
    nav.navigate(R.id.action_global_routineHomeFragment)
}
