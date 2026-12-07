package com.noctra.app.ui.streak

import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.noctra.app.R
import com.noctra.app.ui.help.HelpContent

/**
 * P7 (SRS UC-2.1.3): the Streak Rules sheet, shared by the routine home, the
 * completion overlay and the Profile. Shows the four rule lines from
 * [StreakRules], a "Learn more" link to the help center's "How do streaks
 * work?" article, and Got it.
 *
 * Read-only: it reads nothing from the database and writes nothing. Got it,
 * a swipe down or back just closes it, leaving the screen as it was.
 */
object StreakRulesSheet {

    /**
     * Opens the sheet over [fragment]. [onClosed] runs when the sheet is
     * closed and the user stays on the same screen (Got it, swipe, back) —
     * NOT when they leave through "Learn more".
     */
    fun show(fragment: Fragment, onClosed: () -> Unit = {}): BottomSheetDialog {
        val inflater = fragment.layoutInflater
        val sheetView = inflater.inflate(R.layout.bottom_sheet_streak_rules, null)

        val rows = sheetView.findViewById<LinearLayout>(R.id.ll_streak_rules_rows)
        StreakRules.ruleLines().forEachIndexed { index, line ->
            val row = inflater.inflate(R.layout.item_streak_rule_row, rows, false)
            row.findViewById<TextView>(R.id.tv_streak_rule_number).text = "${index + 1}"
            row.findViewById<TextView>(R.id.tv_streak_rule_text).text = line
            rows.addView(row)
        }

        val dialog = BottomSheetDialog(fragment.requireContext())
        dialog.setContentView(sheetView)

        var leaving = false
        sheetView.findViewById<Button>(R.id.btn_streak_rules_got_it).setOnClickListener {
            dialog.dismiss()
        }
        sheetView.findViewById<View>(R.id.tv_streak_rules_learn_more).setOnClickListener {
            leaving = true
            dialog.dismiss()
            // helpArticleFragment is a top-level destination of nav_graph, so it
            // resolves from any tab (same as SetupInstructionsFragment's help
            // link). Back returns to the screen the sheet was opened from.
            fragment.findNavController().navigate(
                R.id.helpArticleFragment,
                bundleOf("articleId" to HelpContent.ARTICLE_STREAKS)
            )
        }
        dialog.setOnDismissListener { if (!leaving) onClosed() }
        dialog.show()
        return dialog
    }
}
