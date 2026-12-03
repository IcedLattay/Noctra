package com.noctra.app.ui.help

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R

/**
 * S4/S5/S6 — the ONE generic article screen. Renders static [Block]s from
 * [HelpContent]. Unknown/empty article id ⇒ zero blocks (never crashes).
 */
class HelpArticleFragment : Fragment(R.layout.fragment_help_article) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        val appId = HelpContent.appOrDefault(requireArguments().getString("appId"))
        val articleId = requireArguments().getString("articleId").orEmpty()
        val appName = getString(HelpContent.appNameRes(appId))

        val segments = mutableListOf(getString(R.string.help_breadcrumb_base), appName)
        HelpContent.titleResFor(articleId, appId)
            ?.let { segments.add(getString(it, appName)) }
        view.findViewById<TextView>(R.id.tvBreadcrumb).text = segments.joinToString(" › ")

        val container = view.findViewById<LinearLayout>(R.id.articleContainer)
        HelpContent.blocksFor(articleId, appId).forEach { block ->
            container.addView(renderBlock(block, appName))
        }
    }

    private fun renderBlock(block: Block, appName: String): View = when (block) {
        is Block.Title -> paragraph(block.textRes, appName, 19f, true, purpleDark(), 0)
        is Block.Heading -> paragraph(block.textRes, appName, 15f, true, black(), 16)
        is Block.SectionHeading -> paragraph(block.textRes, appName, 14f, true, grey(), 16)
        is Block.Paragraph -> paragraph(block.textRes, appName, 14f, false, muted(), 12)
        is Block.Lead -> paragraph(block.textRes, appName, 14f, true, black(), 16)
        is Block.Note -> {
            val note = layoutInflater.inflate(R.layout.view_help_note, articleWrap(), false)
            note.findViewById<TextView>(R.id.tvNote).setFormatted(block.textRes, appName)
            note
        }
        is Block.Steps -> renderSteps(block, appName)
    }

    private fun renderSteps(block: Block.Steps, appName: String): View {
        val card = layoutInflater.inflate(R.layout.view_help_steps_card, articleWrap(), false)
        val title = card.findViewById<TextView>(R.id.tvStepsTitle)
        block.titleRes?.let {
            title.visibility = View.VISIBLE
            title.text = getString(it, appName)
        }
        val steps = card.findViewById<LinearLayout>(R.id.stepsContainer)
        block.items.forEachIndexed { index, step ->
            val row = layoutInflater.inflate(R.layout.item_help_step_row, steps, false)
            row.findViewById<TextView>(R.id.tvStepNumber).text =
                (block.startAt + index).toString()
            row.findViewById<TextView>(R.id.tvStepText).setFormatted(step.textRes, appName)
            val children = row.findViewById<LinearLayout>(R.id.stepChildren)
            step.children.forEach { childRes ->
                val child = TextView(requireContext()).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                    )
                    setPadding(dp(14), dp(4), 0, 0)
                    textSize = 13f
                    setTextColor(muted())
                }
                child.text = HelpText.render("• " + getString(childRes, appName))
                children.addView(child)
            }
            steps.addView(row)
        }
        return card
    }

    private fun paragraph(
        res: Int,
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
        if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        setFormatted(res, appName)
    }

    private fun TextView.setFormatted(res: Int, appName: String) {
        setText(HelpText.render(getString(res, appName)), TextView.BufferType.SPANNABLE)
    }

    private fun purpleDark() = ContextCompat.getColor(requireContext(), R.color.noctra_purple_dark)
    private fun muted() = ContextCompat.getColor(requireContext(), R.color.noctra_text_muted)
    private fun grey() = ContextCompat.getColor(requireContext(), R.color.noctra_label_grey)
    private fun black() = android.graphics.Color.BLACK

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun articleWrap(): LinearLayout = requireView().findViewById(R.id.articleContainer)
}
