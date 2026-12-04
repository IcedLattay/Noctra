package com.noctra.app.ui.help

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R

/** S3 — cause list per app: 3 numbered rows, no note (the note lives on S4/S5). */
class CauseListFragment : Fragment(R.layout.fragment_cause_list) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        val appId = HelpContent.appOrDefault(requireArguments().getString("appId"))
        val appName = getString(HelpContent.appNameRes(appId))

        view.findViewById<TextView>(R.id.tvBreadcrumb).text =
            getString(R.string.help_breadcrumb_base) + " › " + appName
        view.findViewById<TextView>(R.id.tvIntro).text =
            getString(R.string.help_s3_intro, appName)
        view.findViewById<TextView>(R.id.tvLead).setText(R.string.help_s3_lead)

        val causes = listOf(
            Triple("01", R.string.help_cause_permissions, HelpContent.ARTICLE_PERMISSIONS),
            Triple("02", R.string.help_cause_connection, HelpContent.ARTICLE_CONNECTION),
            Triple("03", R.string.help_cause_sync, HelpContent.ARTICLE_SYNC),
        )

        val container = view.findViewById<LinearLayout>(R.id.helpCauses)
        causes.forEach { (number, labelRes, articleId) ->
            val row = layoutInflater.inflate(R.layout.item_help_row, container, false)
            row.findViewById<TextView>(R.id.tvNumber).apply {
                text = number
                visibility = View.VISIBLE
            }
            row.findViewById<TextView>(R.id.tvLabel).text = getString(labelRes, appName)
            row.setOnClickListener {
                findNavController().navigate(
                    R.id.action_causeList_to_helpArticle,
                    bundleOf("articleId" to articleId, "appId" to appId),
                )
            }
            container.addView(row)
        }
    }
}
