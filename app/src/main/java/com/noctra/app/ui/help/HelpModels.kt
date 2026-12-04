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

    /**
     * White card: optional bold title, optional body paragraph (inline
     * markers supported), optional plain bullet list (inline bold allowed).
     */
    data class Card(
        @param:StringRes val titleRes: Int? = null,
        @param:StringRes val bodyRes: Int? = null,
        val bullets: List<Int> = emptyList(),
    ) : Block()

    /** Card of rows with a green rounded-square badge + white check. */
    data class CheckList(
        @param:StringRes val titleRes: Int? = null,
        val items: List<Int> = emptyList(),
    ) : Block()

    /** Card of rows with a red rounded-square badge + white x. */
    data class CrossList(
        @param:StringRes val titleRes: Int? = null,
        val items: List<Int> = emptyList(),
    ) : Block()

    /** Card of two centered columns, each a round icon above small text. */
    data class IconPair(val left: IconColumn, val right: IconColumn) : Block()

    data class IconColumn(
        @param:StringRes val iconRes: Int,
        @param:StringRes val textRes: Int,
        /** Round coloured background behind the icon (e.g. yellow / purple oval). */
        @param:androidx.annotation.DrawableRes val bgRes: Int,
    )

    /**
     * ONE white card containing its children (A3: weights + missing-data
     * tables, both headings and the closing paragraph all in a single card).
     * Children are rendered inline — Heading/Paragraph/Table do not wrap
     * themselves again; anything else renders normally.
     */
    data class Group(
        @param:StringRes val titleRes: Int? = null,
        val children: List<Block> = emptyList(),
    ) : Block()

    /**
     * Table: optional bold header row, thin dividers between rows.
     * [centered] = centered columns variant; false = left-aligned variant.
     */
    data class Table(
        val header: List<Int> = emptyList(),
        val rows: List<List<Int>> = emptyList(),
        val centered: Boolean = true,
    ) : Block()
}
