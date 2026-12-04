package com.noctra.app.ui.routine.onboarding

import io.github.jan.supabase.exceptions.HttpRequestException
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.url
import io.ktor.http.HttpMethod
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.net.SocketException
import kotlin.coroutines.cancellation.CancellationException

/**
 * The onboarding step save must never crash on a network failure
 * (bug: PATCH user_profiles failed with "Connection reset" and the app died).
 */
class OnboardingStepSaveTest {

    // The exact exception from the device log: supabase-kt wraps the socket error
    private fun connectionReset() = HttpRequestException(
        "Connection reset",
        HttpRequestBuilder().apply {
            method = HttpMethod.Patch
            url("https://example.test/rest/v1/user_profiles?user_id=eq.test")
        }
    )

    @Test
    fun `draft and step both saved, draft first`() = runBlocking {
        val calls = mutableListOf<String>()
        val error = OnboardingStepSave.run(
            saveDraft = { calls += "draft" },
            saveStep = { calls += "step" }
        )
        assertNull(error)
        assertEquals(listOf("draft", "step"), calls)
    }

    @Test
    fun `connection reset on the step save is returned, not thrown`() = runBlocking {
        val thrown = connectionReset()
        val error = OnboardingStepSave.run(
            saveDraft = {},
            saveStep = { throw thrown }
        )
        assertSame(thrown, error)
    }

    @Test
    fun `plain socket exception is handled the same way`() = runBlocking {
        val error = OnboardingStepSave.run(
            saveDraft = null,
            saveStep = { throw SocketException("Connection reset") }
        )
        assertTrue(error is SocketException)
    }

    @Test
    fun `draft failure skips the step save`() = runBlocking {
        var stepCalled = false
        val error = OnboardingStepSave.run(
            saveDraft = { throw connectionReset() },
            saveStep = { stepCalled = true }
        )
        assertTrue(error is HttpRequestException)
        assertEquals(false, stepCalled)
    }

    @Test
    fun `no draft saves only the step`() = runBlocking {
        val calls = mutableListOf<String>()
        val error = OnboardingStepSave.run(
            saveDraft = null,
            saveStep = { calls += "step" }
        )
        assertNull(error)
        assertEquals(listOf("step"), calls)
    }

    @Test
    fun `cancellation is passed on, not treated as a save failure`() {
        try {
            runBlocking {
                OnboardingStepSave.run(
                    saveDraft = null,
                    saveStep = { throw CancellationException("screen closed") }
                )
            }
            fail("CancellationException should be rethrown")
        } catch (e: CancellationException) {
            assertEquals("screen closed", e.message)
        }
    }

    @Test
    fun `message matches the agreed copy`() {
        assertEquals(
            "Couldn't save — check your connection and try again.",
            OnboardingStepSave.CONNECTION_ERROR
        )
    }
}
