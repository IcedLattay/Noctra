package com.noctra.app.ui.routine.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivitySelectionRulesTest {

    private fun pick(vararg ids: String) = ids.toList()
    private fun toggle(current: List<String>, id: String) =
        ActivitySelectionRules.toggle(current, id) { it }

    // ── Guard: 1..3 (Continue / Confirm) ────────────────────────────────

    @Test
    fun `zero activities is not valid - Continue and Confirm stay disabled`() {
        assertFalse(ActivitySelectionRules.isValid(0))
    }

    @Test
    fun `one two and three activities are valid - Continue enabled at one`() {
        assertTrue(ActivitySelectionRules.isValid(1))
        assertTrue(ActivitySelectionRules.isValid(2))
        assertTrue(ActivitySelectionRules.isValid(3))
    }

    @Test
    fun `four activities is not valid`() {
        assertFalse(ActivitySelectionRules.isValid(4))
    }

    @Test
    fun `max is reached only at three`() {
        assertFalse(ActivitySelectionRules.isAtMax(2))
        assertTrue(ActivitySelectionRules.isAtMax(3))
    }

    // ── toggle ──────────────────────────────────────────────────────────

    @Test
    fun `selecting a single activity works`() {
        val r = toggle(emptyList(), "a")
        assertEquals(pick("a"), r.selection)
        assertFalse(r.maxReached)
    }

    @Test
    fun `fourth tap at three selected leaves list unchanged and reports max reached`() {
        val r = toggle(pick("a", "b", "c"), "d")
        assertEquals(pick("a", "b", "c"), r.selection)
        assertTrue(r.maxReached)
    }

    @Test
    fun `deselecting one at three re-enables selecting another`() {
        val afterDeselect = toggle(pick("a", "b", "c"), "b")
        assertEquals(pick("a", "c"), afterDeselect.selection)
        assertFalse(afterDeselect.maxReached)

        val afterSelect = toggle(afterDeselect.selection, "d")
        assertEquals(pick("a", "c", "d"), afterSelect.selection)
        assertFalse(afterSelect.maxReached)
    }

    @Test
    fun `three activity routine can be reduced to one and stays valid`() {
        var sel = pick("a", "b", "c")
        sel = toggle(sel, "c").selection
        sel = toggle(sel, "b").selection
        assertEquals(pick("a"), sel)
        assertTrue(ActivitySelectionRules.isValid(sel.size))
    }

    @Test
    fun `deselecting at max never reports max reached`() {
        assertFalse(toggle(pick("a", "b", "c"), "a").maxReached)
    }
}
