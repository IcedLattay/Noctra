package com.noctra.app.ui.help

import androidx.annotation.StringRes

/**
 * Static content model for the help center (spec: leader's mockups, S1–S6).
 * Everything here is local — there is no server, no fetch path, and nothing
 * is ever persisted (not even the selected brand: it travels in nav args only).
 */
sealed class Block {
    /** Big article heading (last breadcrumb segment mirrors it). */
    data class Title(@param:StringRes val textRes: Int) : Block()

    data class Heading(@param:StringRes val textRes: Int) : Block()

    data class SectionHeading(@param:StringRes val textRes: Int) : Block()

    /** Normal paragraph — supports ==highlight==, **bold** and [link ↗] markers. */
    data class Paragraph(@param:StringRes val textRes: Int) : Block()

    /** Bold lead-in line. */
    data class Lead(@param:StringRes val textRes: Int) : Block()

    /** Yellow "! Note:" callout card. */
    data class Note(@param:StringRes val textRes: Int) : Block()

    /** Numbered steps card; [startAt] continues numbering across cards. */
    data class Steps(
        @param:StringRes val titleRes: Int? = null,
        val startAt: Int = 1,
        val items: List<Step> = emptyList(),
    ) : Block()

    data class Step(
        @param:StringRes val textRes: Int,
        /** String-res ids of nested bullet lines. */
        val children: List<Int> = emptyList(),
    )
}
