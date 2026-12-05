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

    /**
     * Numbered steps card; [startAt] continues numbering across cards.
     * [groups] = the start-flow merged variant: ONE card holding titled
     * groups separated by a 1dp divider (numbering restarts at 1 per group,
     * group titles render near-black bold). Legacy articles leave [groups]
     * empty and use [titleRes]/[items] exactly as before.
     */
    data class Steps(
        @param:StringRes val titleRes: Int? = null,
        val startAt: Int = 1,
        val items: List<Step> = emptyList(),
        val groups: List<StepGroup> = emptyList(),
    ) : Block()

    /** One titled group inside a merged [Steps] card. */
    data class StepGroup(
        @param:StringRes val titleRes: Int,
        val items: List<Step> = emptyList(),
    )

    data class Step(
        @param:StringRes val textRes: Int,
        /** Nested bullet lines; each may carry its own children (indent per depth). */
        val children: List<Step> = emptyList(),
        /**
         * true = "• " bullet line; false = indented plain paragraph under the
         * step (start-flow B3 step 4's trailing "Note: …" paragraph).
         */
        val bulleted: Boolean = true,
    ) {
        /** Flat call sites (S4–S6, A2, A5) keep passing plain string-res ids. */
        constructor(textRes: Int, children: List<Int>) :
            this(textRes, children = children.map { Step(it) })
    }

    /**
     * Quicklinks card: small grey label + one bold dark-purple row per
     * section (chevron + 1dp dividers); tapping a row smooth-scrolls to the
     * article's [Heading] with that 0-based [Quicklink.section] index.
     */
    data class Quicklinks(
        @param:StringRes val labelRes: Int,
        val rows: List<Quicklink> = emptyList(),
    ) : Block()

    data class Quicklink(
        @param:StringRes val textRes: Int,
        /** Index into the article's top-level Heading blocks (render order). */
        val section: Int,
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

/**
 * Action bound to one `[label ↗]` link of an article. Actions are matched to
 * the article's links in order of appearance (HelpContent.linkActionsFor);
 * a link with no configured action stays a styled no-op.
 */
sealed class LinkAction {
    /** Opens the default browser (ACTION_VIEW). */
    data class OpenUrl(val url: String) : LinkAction()

    /** Smooth-scrolls the article to the view rendered from [targetRes]. */
    data class ScrollTo(@param:StringRes val targetRes: Int) : LinkAction()
}
