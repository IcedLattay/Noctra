package com.noctra.app.ui.help

import androidx.annotation.StringRes
import com.noctra.app.R

/** Target for a row on the S1 home. Rows without a target are no-ops. */
sealed class HelpRowTarget {
    /** The only wired row in this change: brand selection (S2). */
    object BrandSelection : HelpRowTarget()

    /** Not built (S7–S9, other categories, …) — tapping must do nothing. */
    object NoOp : HelpRowTarget()
}

data class HelpRow(@param:StringRes val labelRes: Int, val target: HelpRowTarget)

data class HelpCategory(
    @param:StringRes val titleRes: Int,
    val highlighted: Boolean,
    val rows: List<HelpRow>,
)

/**
 * Static help-center content. [blocksFor] never returns null: an unknown
 * article id yields an empty list, so the article screen renders nothing
 * rather than crashing ("must not crash on an empty or missing article").
 */
object HelpContent {

    const val ARTICLE_PERMISSIONS = "permissions" // S4 (one shared article)
    const val ARTICLE_CONNECTION = "connection" // S5 (per app)
    const val ARTICLE_SYNC = "sync" // S6 (per app)

    const val APP_GADGETBRIDGE = "gadgetbridge"
    const val APP_SAMSUNG = "samsung_health"
    const val APP_GOOGLE = "google_health"
    private val APP_IDS = setOf(APP_GADGETBRIDGE, APP_SAMSUNG, APP_GOOGLE)

    /** Defensive: unknown/empty nav arg falls back to Gadgetbridge, never crashes. */
    fun appOrDefault(appId: String?): String =
        if (appId != null && appId in APP_IDS) appId else APP_GADGETBRIDGE

    @StringRes
    fun appNameRes(appId: String): Int = when (appOrDefault(appId)) {
        APP_SAMSUNG -> R.string.help_app_samsung
        APP_GOOGLE -> R.string.help_app_google
        else -> R.string.help_app_gadgetbridge
    }

    /**
     * Brand → app routing (S2). ROUTING ONLY — nothing is stored anywhere.
     * TODO(❓): routing inferred from the mockup text; confirm Garmin/Amazfit/
     * Huawei/Xiaomi → Gadgetbridge, Samsung Galaxy → Samsung Health,
     * Fitbit / Pixel → Google Health.
     */
    fun appIdForBrand(@StringRes brandRes: Int): String = when (brandRes) {
        R.string.help_brand_samsung_galaxy -> APP_SAMSUNG
        R.string.help_brand_fitbit_pixel -> APP_GOOGLE
        else -> APP_GADGETBRIDGE // Garmin, Amazfit, Huawei, Xiaomi / Redmi
    }

    /** S1 — all 7 categories; only the marked row has a target. */
    val categories: List<HelpCategory> = listOf(
        HelpCategory(
            R.string.help_cat_sleep_data,
            highlighted = true,
            rows = listOf(
                HelpRow(R.string.help_row_no_sleep_data, HelpRowTarget.BrandSelection),
                HelpRow(R.string.help_row_start_capturing, HelpRowTarget.NoOp), // S7–S9 not in this change
                HelpRow(R.string.help_row_dont_setup, HelpRowTarget.NoOp), // article not built
            ),
        ),
        HelpCategory(
            R.string.help_cat_streaks,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_miss_night, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_dream_tokens, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_what_buy, HelpRowTarget.NoOp),
            ),
        ),
        HelpCategory(
            R.string.help_cat_routine,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_set_routine, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_edit_routine, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_quick_routine, HelpRowTarget.NoOp),
            ),
        ),
        HelpCategory(
            R.string.help_cat_notifications,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_wind_down, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_morning_nudge, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_change_times, HelpRowTarget.NoOp),
            ),
        ),
        HelpCategory(
            R.string.help_cat_insights,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_score_calc, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_no_data_mean, HelpRowTarget.NoOp),
            ),
        ),
        HelpCategory(
            R.string.help_cat_companion,
            highlighted = false,
            rows = listOf(HelpRow(R.string.help_row_levelling, HelpRowTarget.NoOp)),
        ),
        HelpCategory(
            R.string.help_cat_account,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_sign_out, HelpRowTarget.NoOp),
                HelpRow(R.string.help_row_data_stored, HelpRowTarget.NoOp),
            ),
        ),
    )

    fun titleResFor(articleId: String?, appId: String): Int? = when (articleId) {
        ARTICLE_PERMISSIONS -> R.string.help_s4_title
        ARTICLE_CONNECTION -> R.string.help_s5_title
        ARTICLE_SYNC -> R.string.help_s6_title
        else -> null
    }

    fun blocksFor(articleId: String?, appId: String): List<Block> = when (articleId) {
        ARTICLE_PERMISSIONS -> permissionBlocks() // identical under all 3 apps
        ARTICLE_CONNECTION -> connectionBlocks(appOrDefault(appId))
        ARTICLE_SYNC -> syncBlocks(appOrDefault(appId))
        else -> emptyList() // missing/unknown article: render nothing, never crash
    }

    // S4 — ONE shared article, only the breadcrumb's {app} segment differs.
    private fun permissionBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_s4_title),
        Block.Paragraph(R.string.help_s4_intro),
        Block.Paragraph(R.string.help_s4_para),
        Block.Note(R.string.help_note_shared),
        Block.Steps(
            titleRes = R.string.help_card_through_noctra,
            startAt = 1,
            items = listOf(
                Block.Step(R.string.help_s4_noctra_1),
                Block.Step(R.string.help_s4_noctra_2),
                Block.Step(R.string.help_s4_noctra_3),
                Block.Step(R.string.help_s4_noctra_4),
                Block.Step(R.string.help_s4_noctra_5),
            ),
        ),
        Block.Steps(
            titleRes = R.string.help_card_through_device,
            startAt = 1,
            items = listOf(
                Block.Step(R.string.help_s4_device_1),
                Block.Step(R.string.help_s4_device_2),
                Block.Step(R.string.help_s4_device_3),
            ),
        ),
        Block.Steps(
            titleRes = R.string.help_card_after,
            startAt = 1,
            items = listOf(
                Block.Step(R.string.help_s4_after_1),
                Block.Step(R.string.help_s4_after_2),
            ),
        ),
    )

    private fun connectionBlocks(appId: String): List<Block> {
        val appSteps = when (appId) {
            APP_SAMSUNG -> listOf(
                Block.Step(R.string.help_s5_ss_1),
                Block.Step(R.string.help_s5_ss_2),
                Block.Step(R.string.help_s5_ss_3),
                Block.Step(R.string.help_s5_ss_4),
            )
            APP_GOOGLE -> listOf(
                Block.Step(R.string.help_s5_gg_1),
                Block.Step(R.string.help_s5_gg_2),
                Block.Step(
                    R.string.help_s5_gg_3,
                    children = listOf(R.string.help_s5_gg_3a, R.string.help_s5_gg_3b),
                ),
                Block.Step(
                    R.string.help_s5_gg_4,
                    children = listOf(
                        R.string.help_s5_gg_4a,
                        R.string.help_step_lookup_app,
                        R.string.help_step_open_fitness,
                        R.string.help_step_write_check_bold,
                    ),
                ),
            )
            else -> listOf( // Gadgetbridge
                Block.Step(R.string.help_s5_gb_1),
                Block.Step(R.string.help_s5_gb_2),
                Block.Step(R.string.help_s5_gb_3),
                Block.Step(R.string.help_s5_gb_4),
                Block.Step(R.string.help_s5_gb_5),
                Block.Step(R.string.help_step_lookup_app),
                Block.Step(R.string.help_s5_gb_7),
            )
        }

        val deviceSteps = when (appId) {
            APP_GOOGLE -> listOf(
                Block.Step(R.string.help_s4_device_1),
                Block.Step(R.string.help_step_lookup_app),
                Block.Step(R.string.help_step_open_fitness),
                Block.Step(R.string.help_step_write_check_bold),
            )
            else -> listOf( // Gadgetbridge + Samsung Health share these 3 steps
                Block.Step(R.string.help_s4_device_1),
                Block.Step(R.string.help_step_lookup_app),
                Block.Step(R.string.help_step_write_check_bold),
            )
        }

        return listOf(
            Block.Title(R.string.help_s5_title),
            Block.Paragraph(R.string.help_s5_intro),
            Block.Paragraph(R.string.help_s5_para),
            Block.Note(R.string.help_note_shared),
            Block.Steps(titleRes = R.string.help_card_through_app, startAt = 1, items = appSteps),
            Block.Steps(titleRes = R.string.help_card_through_device, startAt = 1, items = deviceSteps),
            Block.Steps(
                titleRes = R.string.help_card_after,
                startAt = 1,
                items = listOf(
                    Block.Step(R.string.help_s5_after_1),
                    Block.Step(
                        R.string.help_s5_after_2,
                        children = listOf(
                            R.string.help_s5_after_2a,
                            R.string.help_s5_after_2b,
                            R.string.help_s5_after_2c,
                            R.string.help_s5_after_2d,
                        ),
                    ),
                ),
            ),
        )
    }

    // S6 — steps card → Note → steps card (numbering continues: 1 | 2,3(,4)).
    private fun syncBlocks(appId: String): List<Block> {
        val firstStep = when (appId) {
            APP_SAMSUNG -> R.string.help_s6_ss_1
            else -> R.string.help_s6_open_1 // Gadgetbridge + Google Health
        }
        val secondCard = when (appId) {
            APP_SAMSUNG -> listOf(
                Block.Step(R.string.help_s6_open_3),
                Block.Step(R.string.help_s6_swipe_2),
                Block.Step(R.string.help_s6_check_4),
            )
            APP_GOOGLE -> listOf(
                Block.Step(R.string.help_s6_swipe_2),
                Block.Step(R.string.help_s6_check_4),
            )
            else -> listOf( // Gadgetbridge
                Block.Step(R.string.help_s6_gb_2),
                Block.Step(R.string.help_s6_check_4),
            )
        }
        return listOf(
            Block.Title(R.string.help_s6_title),
            Block.Paragraph(R.string.help_s6_intro),
            Block.Steps(startAt = 1, items = listOf(Block.Step(firstStep))),
            Block.Note(R.string.help_note_sync),
            Block.Steps(startAt = 2, items = secondCard),
        )
    }
}
