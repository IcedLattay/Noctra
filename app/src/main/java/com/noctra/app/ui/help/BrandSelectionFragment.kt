package com.noctra.app.ui.help

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R

/**
 * S2 — brand selection, shared by two flows (nav arg "flow", default "cause"):
 * - cause: brand → cause list → S4–S6 (breadcrumb/subtitle from layout XML);
 * - start: brand → the per-app "How do I start sleep data capturing?" article.
 * Routes only — stores NOTHING (nav arg only, never persisted).
 */
class BrandSelectionFragment : Fragment(R.layout.fragment_brand_selection) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        val flow = arguments?.getString("flow")
            ?: HelpContent.FLOW_CAUSE // missing arg ⇒ legacy cause flow

        if (flow == HelpContent.FLOW_START) {
            // Single-line breadcrumb + subtitle derived from existing strings
            // (no new string resources); layout values stay for the cause flow.
            view.findViewById<TextView>(R.id.tvBrandBreadcrumb).text = getString(
                R.string.help_cat_sleep_data,
            ) + " › " + getString(R.string.help_row_start_capturing)
            view.findViewById<TextView>(R.id.tvBrandSubtitle)
                .setText(R.string.help_s2_sub_start)
        }

        val brands = listOf(
            R.string.help_brand_garmin,
            R.string.help_brand_amazfit,
            R.string.help_brand_samsung_galaxy,
            R.string.help_brand_fitbit_pixel,
            R.string.help_brand_huawei,
            R.string.help_brand_xiaomi,
        )

        val container = view.findViewById<LinearLayout>(R.id.helpBrands)
        brands.forEach { brandRes ->
            val row = layoutInflater.inflate(R.layout.item_help_brand_card, container, false)
            row.findViewById<TextView>(R.id.tvLabel).setText(brandRes)
            row.setOnClickListener {
                val appId = HelpContent.appIdForBrand(brandRes)
                if (flow == HelpContent.FLOW_START) {
                    findNavController().navigate(
                        R.id.action_brandSelection_to_helpArticle,
                        bundleOf(
                            "articleId" to HelpContent.ARTICLE_START,
                            "appId" to appId,
                        ),
                    )
                } else {
                    findNavController().navigate(
                        R.id.action_brandSelection_to_causeList,
                        bundleOf("appId" to appId),
                    )
                }
            }
            container.addView(row)
        }
    }
}
