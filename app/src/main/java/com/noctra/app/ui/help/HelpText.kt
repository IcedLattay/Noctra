package com.noctra.app.ui.help

import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.View

/**
 * Inline markup renderer for help copy stored in strings_help_center.xml.
 *
 * - `==text==`   yellow-highlighted chip, **bold**
 * - `**text**`   bold
 * - `[label ↗]`  external link style (purple, underlined)
 *
 * Parsing is a pure left-to-right scan in [parse] (unit-tested on the JVM
 * against every string in strings_help_center.xml); [render] only maps the
 * parsed segments onto spans. An unmatched or malformed marker is plain
 * text — it never throws. [render] takes the app's Poppins faces so every
 * span carries the family explicitly (null faces are allowed for JVM tests).
 *
 * Links: [render]'s optional `onLink` hook receives a link's label and returns
 * the tap handler for it — the fragment resolves that to the article's
 * configured action (open a URL / scroll in-article) in order of appearance.
 * A link whose handler comes back null (no action configured) stays styled
 * only: purple, underlined, never clickable, cannot crash or navigate.
 * [parse] strips the trailing ` ↗` from the label (the roundtrip tests assert
 * marker-free text); [render] re-appends it *inside* the link spans so the
 * external-link icon is visible next to the label.
 */
object HelpText {

    enum class Kind { PLAIN, CHIP, BOLD, LINK }

    data class Segment(val kind: Kind, val text: String)

    // Hex literals instead of Color.parseColor: the parser half of this object
    // must initialize on a plain JVM unit test where android.graphics stubs throw.
    private val CHIP_BG = 0xFFFDE68A.toInt()
    private val LINK_COLOR = 0xFF5C25F0.toInt()

    /**
     * Splits [raw] into styled segments. Scans left to right; at each index the
     * earliest next marker of any kind wins. A marker with no closing delimiter,
     * empty content, or (for a link) no trailing `↗` is treated as one plain
     * character and scanning continues after it, so malformed input is preserved
     * verbatim and the loop always advances.
     */
    fun parse(raw: String): List<Segment> {
        val out = ArrayList<Segment>()
        val plain = StringBuilder()
        fun flush() {
            if (plain.isNotEmpty()) {
                out.add(Segment(Kind.PLAIN, plain.toString()))
                plain.setLength(0)
            }
        }
        var i = 0
        while (i < raw.length) {
            when {
                raw.startsWith("==", i) -> {
                    val end = raw.indexOf("==", i + 2)
                    if (end > i + 2) {
                        flush()
                        out.add(Segment(Kind.CHIP, raw.substring(i + 2, end)))
                        i = end + 2
                    } else {
                        plain.append(raw[i])
                        i++
                    }
                }
                raw.startsWith("**", i) -> {
                    val end = raw.indexOf("**", i + 2)
                    if (end > i + 2) {
                        flush()
                        out.add(Segment(Kind.BOLD, raw.substring(i + 2, end)))
                        i = end + 2
                    } else {
                        plain.append(raw[i])
                        i++
                    }
                }
                raw[i] == '[' -> {
                    val end = raw.indexOf(']', i + 1)
                    val content = if (end >= 0) raw.substring(i + 1, end) else null
                    if (content != null && content.endsWith("↗")) {
                        flush()
                        out.add(Segment(Kind.LINK, content.removeSuffix(" ↗").ifEmpty { content }))
                        i = end + 1
                    } else {
                        plain.append(raw[i])
                        i++
                    }
                }
                else -> {
                    plain.append(raw[i])
                    i++
                }
            }
        }
        flush()
        return out
    }

    /**
     * Renders [raw] into spans. `onLink` is consulted once per LINK segment,
     * in order of appearance; returning a handler makes that segment tappable
     * (via [LinkSpan]), returning null keeps it a styled no-op.
     */
    fun render(
        raw: String,
        regular: Typeface? = null,
        bold: Typeface? = null,
        onLink: ((String) -> (() -> Unit)?)? = null,
    ): CharSequence {
        val builder = SpannableStringBuilder()
        for (segment in parse(raw)) {
            val start = builder.length
            // Links: parse stripped the " ↗" icon; render it back inside the
            // colored + underlined span (underlined raw, not a bullet).
            builder.append(
                if (segment.kind == Kind.LINK) segment.text + " ↗" else segment.text,
            )
            val end = builder.length
            val isBoldSegment = segment.kind == Kind.CHIP || segment.kind == Kind.BOLD
            val face = if (isBoldSegment) (bold ?: regular) else regular
            if (face != null) {
                builder.setSpan(
                    android.text.style.TypefaceSpan(face),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
            }
            when (segment.kind) {
                Kind.PLAIN -> Unit
                Kind.CHIP -> {
                    builder.setSpan(
                        BackgroundColorSpan(CHIP_BG),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                    // Chips are bold as well as highlighted (global style change).
                    builder.setSpan(
                        StyleSpan(Typeface.BOLD),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                }
                Kind.BOLD -> builder.setSpan(
                    StyleSpan(Typeface.BOLD),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
                Kind.LINK -> {
                    builder.setSpan(
                        ForegroundColorSpan(LINK_COLOR),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                    builder.setSpan(
                        UnderlineSpan(),
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                    onLink?.invoke(segment.text)?.let { handler ->
                        builder.setSpan(
                            LinkSpan(handler),
                            start,
                            end,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                        )
                    }
                }
            }
        }
        return builder
    }

    /**
     * Tap handler for a configured link. [updateDrawState] is deliberately a
     * no-op: the default implementation repaints with the theme's link color,
     * which would override the purple kept by the [ForegroundColorSpan] above.
     */
    private class LinkSpan(private val handler: () -> Unit) : ClickableSpan() {
        override fun onClick(widget: View) = handler()
        override fun updateDrawState(ds: TextPaint) = Unit
    }
}
