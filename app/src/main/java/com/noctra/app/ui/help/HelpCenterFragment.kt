package com.noctra.app.ui.help

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.google.android.material.card.MaterialCardView

/** S1 — Help Center home: 4 cards / 7 rows (leader's updated mockup). */
class HelpCenterFragment : Fragment(R.layout.fragment_help_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }

        val container = view.findViewById<LinearLayout>(R.id.helpCategories)
        val inflater = layoutInflater
        val purpleText = Color.parseColor("#522ABE")

        HelpContent.categories.forEach { category ->
            val card = inflater.inflate(R.layout.item_help_category, container, false)
            val title = card.findViewById<TextView>(R.id.tvCategoryTitle)
            title.setText(category.titleRes)

            if (category.highlighted) {
                (card as? MaterialCardView)?.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.noctra_purple_faint)
                )
                title.setTextColor(purpleText)
            }

            val rowsContainer = card.findViewById<LinearLayout>(R.id.helpRows)
            category.rows.forEach { row ->
                val rowView = inflater.inflate(R.layout.item_help_row, rowsContainer, false)
                val label = rowView.findViewById<TextView>(R.id.tvLabel)
                label.setText(row.labelRes)
                if (category.highlighted) label.setTextColor(purpleText)

                when (val target = row.target) {
                    is HelpRowTarget.BrandSelection -> rowView.setOnClickListener {
                        findNavController().navigate(
                            R.id.action_helpCenter_to_brandSelection,
                            bundleOf("flow" to target.flow),
                        )
                    }
                    is HelpRowTarget.Article -> rowView.setOnClickListener {
                        findNavController().navigate(
                            R.id.action_helpCenter_to_helpArticle,
                            bundleOf("articleId" to target.articleId),
                        )
                    }
                    is HelpRowTarget.NoOp -> {
                        // Not built (S7–S9 / other categories): tap must do nothing.
                        rowView.isClickable = false
                        rowView.isFocusable = false
                    }
                }
                rowsContainer.addView(rowView)
            }
            container.addView(card)
        }
    }
}
