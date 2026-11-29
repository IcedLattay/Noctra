package com.noctra.app.utils

import android.content.SharedPreferences
import com.noctra.app.data.utils.RoutinePersistenceHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * FR-2.1 — the three persisted timing fields (in-session elapsed, away-since,
 * step-start) sit next to the existing session id / step index / last-activity
 * timestamp, and clear() removes all of them.
 *
 * The helper is an object backed by SharedPreferences; the project has no
 * Robolectric/Mockito, so an in-memory fake is injected into its `prefs` field.
 */
class RoutinePersistenceHelperTest {

    @Before
    fun setUp() {
        val field = RoutinePersistenceHelper::class.java.getDeclaredField("prefs")
        field.isAccessible = true
        field.set(RoutinePersistenceHelper, FakePrefs())
    }

    @Test
    fun `new fields default to zero`() {
        assertEquals(0L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(0L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `new fields round trip`() {
        RoutinePersistenceHelper.setInSessionElapsedMillis(754_000L)
        RoutinePersistenceHelper.setAwaySince(1_700_000_000_000L)
        RoutinePersistenceHelper.setStepStart(1_700_000_005_000L)

        assertEquals(754_000L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(1_700_000_000_000L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(1_700_000_005_000L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `new fields coexist with existing fields without clobbering`() {
        RoutinePersistenceHelper.setActiveSessionId("abc")
        RoutinePersistenceHelper.setCurrentStepIndex(2)
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)

        assertEquals("abc", RoutinePersistenceHelper.getActiveSessionId())
        assertEquals(2, RoutinePersistenceHelper.getCurrentStepIndex())
        assertEquals(111L, RoutinePersistenceHelper.getLastActivityTimestamp())
        assertEquals(222L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(333L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(444L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `clearAwaySince only clears away-since`() {
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)

        RoutinePersistenceHelper.clearAwaySince()

        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(222L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(444L, RoutinePersistenceHelper.getStepStart())
    }

    @Test
    fun `clear removes every field including the three new ones`() {
        RoutinePersistenceHelper.setActiveSessionId("abc")
        RoutinePersistenceHelper.setCurrentStepIndex(2)
        RoutinePersistenceHelper.setLastActivityTimestamp(111L)
        RoutinePersistenceHelper.setInSessionElapsedMillis(222L)
        RoutinePersistenceHelper.setAwaySince(333L)
        RoutinePersistenceHelper.setStepStart(444L)
        assertTrue(RoutinePersistenceHelper.hasActiveSession())

        RoutinePersistenceHelper.clear()

        assertEquals(null, RoutinePersistenceHelper.getActiveSessionId())
        assertEquals(0, RoutinePersistenceHelper.getCurrentStepIndex())
        assertEquals(0L, RoutinePersistenceHelper.getLastActivityTimestamp())
        assertEquals(0L, RoutinePersistenceHelper.getInSessionElapsedMillis())
        assertEquals(0L, RoutinePersistenceHelper.getAwaySince())
        assertEquals(0L, RoutinePersistenceHelper.getStepStart())
        assertFalse(RoutinePersistenceHelper.hasActiveSession())
    }

    // ─── In-memory SharedPreferences fake ────────────────────────────────

    private class FakePrefs : SharedPreferences {
        val map = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = map
        override fun getString(key: String, defValue: String?) = map[key] as String? ?: defValue
        override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String, defValue: Int) = map[key] as Int? ?: defValue
        override fun getLong(key: String, defValue: Long) = map[key] as Long? ?: defValue
        override fun getFloat(key: String, defValue: Float) = map[key] as Float? ?: defValue
        override fun getBoolean(key: String, defValue: Boolean) = map[key] as Boolean? ?: defValue
        override fun contains(key: String) = map.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private val removals = mutableSetOf<String>()
            private var clearAll = false

            override fun putString(key: String, value: String?) = apply { pending[key] = value }
            override fun putStringSet(key: String, values: MutableSet<String>?) = apply { pending[key] = values }
            override fun putInt(key: String, value: Int) = apply { pending[key] = value }
            override fun putLong(key: String, value: Long) = apply { pending[key] = value }
            override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
            override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
            override fun remove(key: String) = apply { removals += key }
            override fun clear() = apply { clearAll = true }

            override fun commit(): Boolean { applyChanges(); return true }
            override fun apply() = applyChanges()

            private fun applyChanges() {
                if (clearAll) map.clear()
                removals.forEach { map.remove(it) }
                pending.forEach { (k, v) -> if (v == null) map.remove(k) else map[k] = v }
            }
        }
    }
}
