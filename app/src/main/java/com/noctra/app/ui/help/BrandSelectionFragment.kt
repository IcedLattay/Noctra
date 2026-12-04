package com.noctra.app.ui.help

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.noctra.app.R

/** S2 — brand selection. Routes to S3; stores NOTHING (nav arg only, never persisted). */
class BrandSelectionFragment : Fragment(R.layout.fragment_brand_selection) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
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
            val row = layoutInflater.inflate(R.layout.item_help_row, container, false)
            row.findViewById<TextView>(R.id.tvLabel).setText(brandRes)
            row.setOnClickListener {
                val appId = HelpContent.appIdForBrand(brandRes)
                findNavController().navigate(
                    R.id.action_brandSelection_to_causeList,
                    bundleOf("appId" to appId),
                )
            }
            container.addView(row)
        }
    }
}
