package com.noctra.app.ui.help

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan

/**
 * Inline markup renderer for help copy stored in strings_help_center.xml.
 *
 * - `==text==`   yellow-highlighted chip
 * - `**text**`   bold
 * - `[label ↗]`  external link style (purple, underlined)
 *
 * Links: no URL was supplied for any link in the spec, so a link is styled
 * only and never becomes clickable — tapping it does nothing, cannot crash,
 * and cannot navigate. TODO(help-center): attach real URLs when provided.
 */
object HelpText {

    private val token = Regex("""(==[^=]+==)|(\*\*.+?\*\*)|(\[[^\]]+↗\])""")

    private val CHIP_BG = Color.parseColor("#FDE68A")
    private val LINK_COLOR = Color.parseColor("#5C25F0")

    fun render(raw: String): CharSequence {
        val builder = SpannableStringBuilder()
        var last = 0
        for (match in token.findAll(raw)) {
            builder.append(raw, last, match.range.first)
            val start = builder.length
            val text = match.value
            when {
                text.startsWith("==") -> {
                    builder.append(text, start + 2, text.length - 2)
                    builder.setSpan(
                        BackgroundColorSpan(CHIP_BG),
                        start,
                        builder.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                }
                text.startsWith("**") -> {
                    builder.append(text, start + 2, text.length - 2)
                    builder.setSpan(
                        StyleSpan(android.graphics.Typeface.BOLD),
                        start,
                        builder.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                }
                else -> { // [label ↗]
                    builder.append(text, start + 1, text.length - 3)
                    builder.setSpan(
                        ForegroundColorSpan(LINK_COLOR),
                        start,
                        builder.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                    builder.setSpan(
                        UnderlineSpan(),
                        start,
                        builder.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
                    )
                }
            }
            last = match.range.last + 1
        }
        builder.append(raw, last, raw.length)
        return builder
    }
}
