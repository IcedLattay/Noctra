package com.noctra.app.ui.help

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R

/**
 * The ONE generic article screen (S4–S6 + A1–A5 + start-flow B1–B3).
 * Renders static [Block]s from [HelpContent]. Unknown/empty article id ⇒
 * zero blocks (never crashes).
 *
 * Every text view and span carries the app's Poppins faces explicitly so
 * nothing falls back to the default sans: regular body, Poppins Bold titles.
 */
class HelpArticleFragment : Fragment(R.layout.fragment_help_article) {

    private val regularFace: Typeface? by lazy {
        ResourcesCompat.getFont(requireContext(), R.font.poppinsregular)
    }
    private val boldFace: Typeface? by lazy {
        ResourcesCompat.getFont(requireContext(), R.font.poppinsbold)
    }

    /** Top-level section headings in render order — Quicklinks scroll targets. */
    private val sectionViews = mutableListOf<View>()

    /**
     * Tap actions for this article's `[label ↗]` links
     * (HelpContent.linkActionsFor), consumed by [nextLinkHandler] in the same
     * order the LINK segments are rendered.
     */
    private var linkActions: List<LinkAction> = emptyList()
    private var linkCursor = 0

    /** Views rendered from a string res — [LinkAction.ScrollTo] targets. */
    private val scrollTargets = mutableMapOf<Int, View>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        val appId = HelpContent.appOrDefault(requireArguments().getString("appId"))
        val articleId = requireArguments().getString("articleId").orEmpty()
        val appName = getString(HelpContent.appNameRes(appId))

        // A-series: per-article [category, title]; legacy S4–S6: base › app › title.
        // Start-flow articles append the app and break after the category line:
        // "Sleep Data Capturing ›" / "How do I start sleep data capturing? › <App>".
        val perArticle = HelpContent.breadcrumbFor(articleId)
        val endsWithApp = HelpContent.breadcrumbEndsWithApp(articleId)
        val segments: List<String> = if (perArticle != null) {
            perArticle.map { text(it, appName) } + if (endsWithApp) listOf(appName) else emptyList()
        } else {
            (listOf(getString(R.string.help_breadcrumb_base), appName) +
                HelpContent.titleResFor(articleId, appId)?.let { listOf(text(it, appName)) }.orEmpty())
        }
        val crumb = if (endsWithApp && segments.size >= 2) {
            segments.first() + " ›\n" + segments.drop(1).joinToString(" › ")
        } else {
            segments.joinToString(" › ")
        }
        view.findViewById<TextView>(R.id.tvBreadcrumb).text = crumb

        val container = view.findViewById<LinearLayout>(R.id.articleContainer)
        sectionViews.clear()
        linkActions = HelpContent.linkActionsFor(articleId, appId)
        linkCursor = 0
        scrollTargets.clear()
        HelpContent.blocksFor(articleId, appId).forEach { block ->
            container.addView(renderBlock(block, appName, inCard = false))
        }
    }

    private fun renderBlock(block: Block, appName: String, inCard: Boolean): View =
        when (block) {
            is Block.Title -> paragraph(block.textRes, appName, 19f, true, purpleDark(), 0)
            is Block.Heading -> paragraph(block.textRes, appName, 15f, true, black(), 16).also {
                if (!inCard) sectionViews.add(it) // Quicklinks scroll targets
                scrollTargets[block.textRes] = it // LinkAction.ScrollTo targets
            }
            is Block.SectionHeading -> paragraph(block.textRes, appName, 14f, true, grey(), 16)
            is Block.Paragraph -> paragraph(block.textRes, appName, 14f, false, muted(), 12)
            is Block.Lead -> paragraph(block.textRes, appName, 14f, true, black(), 16)
            is Block.Quicklinks -> renderQuicklinks(block, appName)
            is Block.Note -> {
                val note = layoutInflater.inflate(R.layout.view_help_note, articleWrap(), false)
                // The bold "Note:" label lives in the layout now; drop a leading
                // inline "**Note:**" from the body so the words don't repeat.
                // Displayed wording is unchanged: label + body == old inline prefix.
                val raw = text(block.textRes, appName)
                    .removePrefix("**Note:**")
                    .trimStart()
                note.findViewById<TextView>(R.id.tvNote)
                    .setLinkedText(raw, regularFace)
                note
            }
            is Block.Steps -> renderSteps(block, appName)
            is Block.Card -> renderCard(block.titleRes, appName) { content ->
                block.bodyRes?.let { content.addView(bodyText(it, appName)) }
                addBullets(content, block.bullets, appName)
            }
            is Block.CheckList -> renderCard(block.titleRes, appName) { content ->
                addBadgeRows(content, block.items, appName, check = true)
            }
            is Block.CrossList -> renderCard(block.titleRes, appName) { content ->
                addBadgeRows(content, block.items, appName, check = false)
            }
            is Block.IconPair -> renderCard(titleRes = null, appName = appName) { content ->
                content.addView(
                    layoutInflater.inflate(R.layout.view_help_icon_pair, content, false),
                )
                val pair = content.getChildAt(content.childCount - 1) as LinearLayout
                addIconColumn(pair, block.left, appName)
                addIconColumn(pair, block.right, appName)
            }
            is Block.Group -> renderCard(block.titleRes, appName) { content ->
                block.children.forEach { child ->
                    content.addView(renderBlock(child, appName, inCard = true))
                }
            }
            is Block.Table ->
                if (inCard) buildTable(block, appName)
                else renderCard(null, appName) { content -> content.addView(buildTable(block, appName)) }
        }

    /** White card with an optional bold title and a fill-lambda into its content column. */
    private fun renderCard(
        @StringRes titleRes: Int?,
        appName: String,
        fill: (LinearLayout) -> Unit,
    ): View {
        val card = layoutInflater.inflate(R.layout.view_help_card, articleWrap(), false)
        val title = card.findViewById<TextView>(R.id.tvCardTitle)
        if (titleRes != null) {
            title.visibility = View.VISIBLE
            title.typeface = Typeface.create(boldFace, Typeface.BOLD)
            title.text = text(titleRes, appName)
        }
        fill(card.findViewById(R.id.cardContent))
        return card
    }

    private fun bodyText(@StringRes res: Int, appName: String): TextView =
        paragraph(res, appName, 14f, false, dark(), 0)

    /**
     * Quicklinks card: small muted-grey label + bold dark-purple rows with a
     * chevron, separated by 1dp dividers. A tap smooth-scrolls the article's
     * ScrollView to the row's [Block.Quicklink.section] heading (window
     * coordinates, so nested card wrappers don't skew the offset).
     */
    private fun renderQuicklinks(block: Block.Quicklinks, appName: String): View {
        val card = layoutInflater.inflate(R.layout.view_help_quicklinks, articleWrap(), false)
        card.findViewById<TextView>(R.id.tvQuicklinksLabel).text = text(block.labelRes, appName)
        val rows = card.findViewById<LinearLayout>(R.id.quicklinksRows)
        val ripple = requireContext().obtainStyledAttributes(
            intArrayOf(android.R.attr.selectableItemBackground),
        ).let { attrs ->
            attrs.getResourceId(0, 0).also { attrs.recycle() }
        }
        block.rows.forEachIndexed { index, row ->
            if (index > 0) rows.addView(divider())
            val rowView = LinearLayout(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(10), 0, dp(10))
                setBackgroundResource(ripple)
            }
            val label = TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                textSize = 14f
                setTextColor(purpleDark())
                typeface = Typeface.create(boldFace, Typeface.BOLD)
            }
            label.text = text(row.textRes, appName)
            val chevron = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dp(18), dp(18))
                setImageResource(R.drawable.ic_chevron_right)
                setColorFilter(grey())
                contentDescription = null
            }
            rowView.addView(label)
            rowView.addView(chevron)
            rowView.setOnClickListener { scrollTo(sectionViews.getOrNull(row.section)) }
            rows.addView(rowView)
        }
        return card
    }

    /**
     * Quicklinks rows and in-article link taps: smooth-scroll [target] to the
     * top of the article's ScrollView (window coordinates, so nested card
     * wrappers don't skew the offset). Missing target ⇒ no-op.
     */
    private fun scrollTo(target: View?) {
        target ?: return
        val scroll = view?.findViewById<ScrollView>(R.id.articleScroll) ?: return
        val targetLoc = IntArray(2)
        val scrollLoc = IntArray(2)
        target.getLocationInWindow(targetLoc)
        scroll.getLocationInWindow(scrollLoc)
        scroll.smoothScrollTo(0, scroll.scrollY + (targetLoc[1] - scrollLoc[1]))
    }

    /** Opens [url] in the default browser; no-op when nothing can handle it. */
    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            // No browser available — the link stays harmless.
        }
    }

    /**
     * Resolves the next `[label ↗]` LINK segment of the article to its
     * configured action ([HelpContent.linkActionsFor], consumed in render
     * order). No action left ⇒ null, and the link keeps its style as a
     * harmless no-op.
     */
    private fun nextLinkHandler(label: String): (() -> Unit)? {
        val action = linkActions.getOrNull(linkCursor)
        linkCursor++
        return when (action) {
            is LinkAction.OpenUrl -> ({ openUrl(action.url) })
            is LinkAction.ScrollTo -> ({ scrollTo(scrollTargets[action.targetRes]) })
            null -> null
        }
    }

    /**
     * Renders [raw] with the article's link hook; installs LinkMovementMethod
     * only when a ClickableSpan was actually attached, so link-free text keeps
     * its previous touch behaviour.
     */
    private fun TextView.setLinkedText(raw: String, face: Typeface?) {
        setText(
            HelpText.render(raw, face, boldFace, ::nextLinkHandler),
            TextView.BufferType.SPANNABLE,
        )
        val hasLink =
            (text as? Spannable)?.getSpans(0, text.length, ClickableSpan::class.java)
                ?.isNotEmpty() == true
        if (hasLink) setMovementMethod(LinkMovementMethod.getInstance())
    }

    private fun addBullets(content: LinearLayout, bullets: List<Int>, appName: String) {
        bullets.forEach { res ->
            val bullet = TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { topMargin = dp(6) }
                textSize = 14f
                setTextColor(dark())
                typeface = regularFace
            }
            bullet.setLinkedText("• " + text(res, appName), regularFace)
            content.addView(bullet)
        }
    }

    private fun addBadgeRows(
        content: LinearLayout,
        items: List<Int>,
        appName: String,
        check: Boolean,
    ) {
        items.forEach { res ->
            val row = layoutInflater.inflate(R.layout.view_help_check_row, content, false)
            val badge = row.findViewById<ImageView>(R.id.ivBadge)
            badge.setBackgroundResource(
                if (check) R.drawable.bg_help_badge_green else R.drawable.bg_help_badge_red,
            )
            badge.setImageResource(if (check) R.drawable.ic_check else R.drawable.ic_cross)
            badge.setColorFilter(ContextCompat.getColor(requireContext(), android.R.color.white))
            row.findViewById<TextView>(R.id.tvBadgeLabel).setFormatted(res, appName)
            content.addView(row)
        }
    }

    private fun addIconColumn(pair: LinearLayout, column: Block.IconColumn, appName: String) {
        val view = layoutInflater.inflate(R.layout.view_help_icon_column, pair, false)
        val icon = view.findViewById<ImageView>(R.id.ivColumnIcon)
        icon.setImageResource(column.iconRes)
        icon.setBackgroundResource(column.bgRes)
        val label = view.findViewById<TextView>(R.id.tvColumnText)
        label.typeface = regularFace
        label.setLinkedText(text(column.textRes, appName), regularFace)
        pair.addView(
            view,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
    }

    /** Header row (bold) + rows with thin dividers; cells are plain text. */
    private fun buildTable(block: Block.Table, appName: String): View {
        val table = LinearLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            orientation = LinearLayout.VERTICAL
        }
        if (block.header.isNotEmpty()) table.addView(tableRow(block.header, appName, block.centered, header = true))
        block.rows.forEach { row ->
            table.addView(divider())
            table.addView(tableRow(row, appName, block.centered, header = false))
        }
        return table
    }

    private fun tableRow(
        cells: List<Int>,
        appName: String,
        centered: Boolean,
        header: Boolean,
    ): LinearLayout {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
        }
        cells.forEach { res ->
            val cell = TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = if (centered) Gravity.CENTER else Gravity.START
                textSize = 13f
                setTextColor(if (header) black() else dark())
                typeface = if (header) Typeface.create(boldFace, Typeface.BOLD) else regularFace
                setPadding(0, dp(4), 0, dp(4))
                text = text(res, appName)
            }
            row.addView(cell)
        }
        return row
    }

    private fun divider(topDp: Int = 0, bottomDp: Int = 0): View = View(requireContext()).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(1),
        ).apply {
            topMargin = dp(topDp)
            bottomMargin = dp(bottomDp)
        }
        setBackgroundColor(0xFFE4DEF5.toInt())
    }

    /**
     * Legacy path ([Block.Steps.groups] empty): identical to before — optional
     * purple [R.layout.view_help_steps_card] title + numbered rows, [startAt].
     * Groups path (start-flow Section 1): ONE card with near-black bold group
     * titles, a 1dp divider between groups, numbering restarting at 1 per group.
     */
    private fun renderSteps(block: Block.Steps, appName: String): View {
        val card = layoutInflater.inflate(R.layout.view_help_steps_card, articleWrap(), false)
        val title = card.findViewById<TextView>(R.id.tvStepsTitle)
        block.titleRes?.let {
            title.visibility = View.VISIBLE
            title.typeface = Typeface.create(boldFace, Typeface.BOLD)
            title.text = text(it, appName)
        }
        val steps = card.findViewById<LinearLayout>(R.id.stepsContainer)
        if (block.groups.isNotEmpty()) {
            block.groups.forEachIndexed { groupIndex, group ->
                if (groupIndex > 0) steps.addView(divider(topDp = 12, bottomDp = 12))
                val groupTitle = TextView(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                    ).apply { bottomMargin = dp(4) }
                    textSize = 14f
                    setTextColor(black())
                    typeface = Typeface.create(boldFace, Typeface.BOLD)
                }
                groupTitle.text = text(group.titleRes, appName)
                steps.addView(groupTitle)
                group.items.forEachIndexed { index, step ->
                    steps.addView(buildStepRow(step, index + 1, appName, steps))
                }
            }
        } else {
            block.items.forEachIndexed { index, step ->
                steps.addView(buildStepRow(step, block.startAt + index, appName, steps))
            }
        }
        return card
    }

    /** One numbered row (round badge + text + recursive nested children). */
    private fun buildStepRow(step: Block.Step, number: Int, appName: String, parent: LinearLayout): View {
        val row = layoutInflater.inflate(R.layout.item_help_step_row, parent, false)
        row.findViewById<TextView>(R.id.tvStepNumber).text = number.toString()
        row.findViewById<TextView>(R.id.tvStepText).setFormatted(step.textRes, appName)
        val children = row.findViewById<LinearLayout>(R.id.stepChildren)
        step.children.forEach { child -> addStepChild(children, child, depth = 1, appName) }
        return row
    }

    /**
     * Nested bullet: 14dp indent per depth (depth 1 = exactly the old
     * rendering, so S4–S6/A2/A5 rows are unchanged); [Block.Step.bulleted]
     * false renders an indented plain paragraph without the "• " marker.
     */
    private fun addStepChild(parent: LinearLayout, child: Block.Step, depth: Int, appName: String) {
        val view = TextView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            setPadding(dp(14 * depth), dp(4), 0, 0)
            textSize = 13f
            setTextColor(muted())
            typeface = regularFace
        }
        val marker = if (child.bulleted) "• " else ""
        view.setLinkedText(marker + text(child.textRes, appName), regularFace)
        scrollTargets[child.textRes] = view // bold "Getting an Authentication token…" targets
        parent.addView(view)
        child.children.forEach { sub -> addStepChild(parent, sub, depth + 1, appName) }
    }

    private fun paragraph(
        @StringRes res: Int,
        appName: String,
        sizeSp: Float,
        bold: Boolean,
        color: Int,
        topDp: Int,
    ): TextView = TextView(requireContext()).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = dp(topDp) }
        textSize = sizeSp
        setTextColor(color)
        setFormatted(res, appName, bold)
    }

    /**
     * [isBold] routes BOTH the plain segments and the `**bold**` spans to
     * Poppins Bold — the TypefaceSpan on a PLAIN segment would otherwise
     * override the TextView's typeface and silently drop titles to regular.
     */
    private fun TextView.setFormatted(@StringRes res: Int, appName: String, isBold: Boolean = false) {
        // create(face, BOLD) is idempotent on an already-bold face and
        // falls back to a synthetic bold if the font resource ever fails to load.
        val face = if (isBold) Typeface.create(boldFace, Typeface.BOLD) else regularFace
        typeface = face
        setLinkedText(text(res, appName), face)
    }

    /**
     * Formats a string with [appName] ONLY when it actually carries the
     * placeholder — cells like "50%" would make String.format throw.
     */
    private fun text(@StringRes res: Int, appName: String): String {
        val raw = getString(res)
        return if (raw.contains("%1\$s")) getString(res, appName) else raw
    }

    private fun purpleDark() = ContextCompat.getColor(requireContext(), R.color.noctra_purple_dark)
    private fun muted() = ContextCompat.getColor(requireContext(), R.color.noctra_text_muted)
    private fun grey() = ContextCompat.getColor(requireContext(), R.color.noctra_label_grey)
    private fun black() = android.graphics.Color.BLACK
    private fun dark() = 0xFF1C1C1E.toInt()

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun articleWrap(): LinearLayout = requireView().findViewById(R.id.articleContainer)
}
