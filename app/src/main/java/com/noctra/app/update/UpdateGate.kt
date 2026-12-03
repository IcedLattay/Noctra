package com.noctra.app.update

/**
 * FR-2.4 — the single definition of "updates are withheld right now".
 *
 * No update check, offer or install prompt may appear while a routine session is
 * actively running. "Actively running" is the live session being InProgress (timers
 * counting, user engaged) — including while the user is outside Noctra during Warm
 * Shower. It is NOT merely "a resume cache exists" (RoutinePersistenceHelper
 * .hasActiveSession()): that is also true on cold start, while the resume dialog is
 * up and after "Not Now", all of which FR-2.4 releases.
 *
 * §2.7 (UpdateChecker / UpdateFlowDialogFragment) therefore depends on §2.1 session
 * state through this one function.
 *
 * Precedence: the resume dialog wins. From the moment it is offered until it is
 * dismissed, updates also wait ([resumeDialogPending]) so the two never stack.
 *
 * The DownloadManager transfer is not covered by this gate — background downloads
 * are never deferred.
 */
object UpdateGate {

    fun isWithheld(
        sessionInProgress: Boolean,
        previewMode: Boolean,
        resumeDialogPending: Boolean
    ): Boolean = (sessionInProgress && !previewMode) || resumeDialogPending
}
