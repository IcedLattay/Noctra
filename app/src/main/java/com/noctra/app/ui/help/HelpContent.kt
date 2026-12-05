package com.noctra.app.ui.help

import androidx.annotation.StringRes
import com.noctra.app.R

/** Target for a row on the S1 home. Rows without a target are no-ops. */
sealed class HelpRowTarget {
    /**
     * The brand-selection flow (S2); [HelpRowTarget.BrandSelection.flow]
     * picks the cause flow (brand → S3 → S4–S6) or the start flow
     * (brand → the "start" article for that brand's companion app).
     */
    data class BrandSelection(val flow: String) : HelpRowTarget()

    /** One of the built articles (A1–A5 + start) — carries the article id. */
    data class Article(val articleId: String) : HelpRowTarget()

    /** Not built (other categories) — tapping must do nothing. */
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

    // A1–A5 — the five new articles (static, no app segment).
    const val ARTICLE_DONT_SETUP = "dont_setup" // A1
    const val ARTICLE_STREAKS = "streaks" // A2
    const val ARTICLE_SCORE = "score" // A3
    const val ARTICLE_TOKENS_LEVEL = "tokens_level" // A4
    const val ARTICLE_CHANGE_ROUTINE = "change_routine" // A5

    /** "How do I start sleep data capturing?" — one per-app article (B1–B3). */
    const val ARTICLE_START = "start"

    /** Brand-picker flow values (nav argument "flow"). */
    const val FLOW_CAUSE = "cause" // brand → cause list → S4–S6
    const val FLOW_START = "start" // brand → the start article for that app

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

    /**
     * S1 — the home after the leader's mockup change: 4 cards / 7 rows.
     * Notifications, Your Shleepy Companion and Account are removed.
     */
    val categories: List<HelpCategory> = listOf(
        HelpCategory(
            R.string.help_cat_sleep_data,
            highlighted = true,
            rows = listOf(
                HelpRow(R.string.help_row_no_sleep_data, HelpRowTarget.BrandSelection(FLOW_CAUSE)),
                HelpRow(R.string.help_row_start_capturing, HelpRowTarget.BrandSelection(FLOW_START)),
                HelpRow(R.string.help_row_dont_setup, HelpRowTarget.Article(ARTICLE_DONT_SETUP)),
            ),
        ),
        HelpCategory(
            R.string.help_cat_streaks,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_streaks_work, HelpRowTarget.Article(ARTICLE_STREAKS)),
                HelpRow(R.string.help_row_tokens_level, HelpRowTarget.Article(ARTICLE_TOKENS_LEVEL)),
            ),
        ),
        HelpCategory(
            R.string.help_cat_routine,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_change_routine, HelpRowTarget.Article(ARTICLE_CHANGE_ROUTINE)),
            ),
        ),
        HelpCategory(
            R.string.help_cat_insights,
            highlighted = false,
            rows = listOf(
                HelpRow(R.string.help_row_score_calc, HelpRowTarget.Article(ARTICLE_SCORE)),
            ),
        ),
    )

    fun titleResFor(articleId: String?, appId: String): Int? = when (articleId) {
        ARTICLE_PERMISSIONS -> R.string.help_s4_title
        ARTICLE_CONNECTION -> R.string.help_s5_title
        ARTICLE_SYNC -> R.string.help_s6_title
        else -> null
    }

    /**
     * Per-article breadcrumb for the A-series articles: [category, title],
     * null = legacy S4–S6 breadcrumb (base › app › title, handled by the
     * fragment). Unknown/empty id also returns null → empty breadcrumb, no crash.
     */
    fun breadcrumbFor(articleId: String?): List<Int>? = when (articleId) {
        ARTICLE_DONT_SETUP -> listOf(R.string.help_cat_sleep_data, R.string.help_row_dont_setup)
        // TODO(❓): the mockup shows this article under "Sleep Data Capturing",
        // not "Streaks & Rewards" — copied exactly as the leader wrote it.
        ARTICLE_STREAKS -> listOf(R.string.help_cat_sleep_data, R.string.help_row_streaks_work)
        ARTICLE_SCORE -> listOf(R.string.help_cat_insights, R.string.help_row_score_calc)
        ARTICLE_TOKENS_LEVEL -> listOf(R.string.help_cat_streaks, R.string.help_row_tokens_level)
        ARTICLE_CHANGE_ROUTINE -> listOf(R.string.help_cat_routine, R.string.help_row_change_routine)
        ARTICLE_START -> listOf(R.string.help_cat_sleep_data, R.string.help_row_start_capturing)
        else -> null
    }

    /**
     * true = the article's breadcrumb ends with the app segment and breaks
     * into two lines: "Sleep Data Capturing ›" / "…title… › <App>" (start flow).
     */
    fun breadcrumbEndsWithApp(articleId: String?): Boolean = articleId == ARTICLE_START

    fun blocksFor(articleId: String?, appId: String): List<Block> = when (articleId) {
        ARTICLE_PERMISSIONS -> permissionBlocks() // identical under all 3 apps
        ARTICLE_CONNECTION -> connectionBlocks(appOrDefault(appId))
        ARTICLE_SYNC -> syncBlocks(appOrDefault(appId))
        ARTICLE_DONT_SETUP -> dontSetupBlocks()
        ARTICLE_STREAKS -> streaksBlocks()
        ARTICLE_SCORE -> scoreBlocks()
        ARTICLE_TOKENS_LEVEL -> tokensLevelBlocks()
        ARTICLE_CHANGE_ROUTINE -> changeRoutineBlocks()
        ARTICLE_START -> startBlocks(appOrDefault(appId))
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

    // A1 — What if I don't set up sleep data capturing?
    private fun dontSetupBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_dont_setup),
        Block.Paragraph(R.string.help_a1_intro),
        Block.CheckList(
            titleRes = R.string.help_a1_works_title,
            items = listOf(
                R.string.help_a1_works_1,
                R.string.help_a1_works_2,
                R.string.help_a1_works_3,
            ),
        ),
        Block.CrossList(
            titleRes = R.string.help_a1_wont_title,
            items = listOf(
                R.string.help_a1_wont_1,
                R.string.help_a1_wont_2,
                R.string.help_a1_wont_3,
                R.string.help_a1_wont_4,
                R.string.help_a1_wont_5,
            ),
        ),
        Block.Paragraph(R.string.help_a1_footer),
    )

    // A2 — How do streaks work?
    private fun streaksBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_streaks_work),
        Block.Paragraph(R.string.help_a2_intro),
        Block.Steps(
            titleRes = R.string.help_a2_rules_title,
            startAt = 1,
            items = listOf(
                Block.Step(R.string.help_a2_rule_1),
                Block.Step(R.string.help_a2_rule_2),
                Block.Step(R.string.help_a2_rule_3),
                Block.Step(R.string.help_a2_rule_4),
            ),
        ),
        Block.Card(
            titleRes = R.string.help_a2_miss_title,
            bullets = listOf(
                R.string.help_a2_miss_1,
                R.string.help_a2_miss_2,
                R.string.help_a2_miss_3,
            ),
        ),
        Block.Paragraph(R.string.help_a2_footer),
    )

    // A3 — How is my sleep score calculated? Everything after the intro sits
    // in ONE white card (the leader's clarification), rendered as one Group.
    private fun scoreBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_score_calc),
        Block.Paragraph(R.string.help_a3_intro),
        Block.Group(
            children = listOf(
                Block.Heading(R.string.help_a3_weights_title),
                Block.Table(
                    header = listOf(R.string.help_a3_header_area, R.string.help_a3_header_weight),
                    rows = listOf(
                        listOf(R.string.help_a3_row_duration, R.string.help_a3_val_50),
                        listOf(R.string.help_a3_row_hr, R.string.help_a3_val_30),
                        listOf(R.string.help_a3_row_restless, R.string.help_a3_val_20),
                    ),
                    centered = true,
                ),
                Block.Heading(R.string.help_a3_missing_title),
                Block.Table(
                    header = listOf(R.string.help_a3_header_missing, R.string.help_a3_header_score),
                    rows = listOf(
                        // TODO(❓): first row of this table was flagged with the
                        // leader — copied as written ("50 / 30 / 20").
                        listOf(R.string.help_a3_row_duration, R.string.help_a3_score_duration),
                        listOf(R.string.help_a3_row_hr, R.string.help_a3_score_hr),
                        listOf(R.string.help_a3_row_restless, R.string.help_a3_score_hr),
                        listOf(R.string.help_a3_miss_both, R.string.help_a3_score_both),
                    ),
                    centered = false,
                ),
                Block.Paragraph(R.string.help_a3_tail),
            ),
        ),
    )

    // A4 — How do Dream Tokens and Shleepy's level work?
    private fun tokensLevelBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_tokens_level),
        Block.Paragraph(R.string.help_a4_intro),
        Block.IconPair(
            left = Block.IconColumn(R.drawable.ic_help_moon_star, R.string.help_a4_left_icon, R.drawable.bg_summary_icon_yellow),
            right = Block.IconColumn(R.drawable.ic_trending_up, R.string.help_a4_right_icon, R.drawable.bg_summary_icon_purple),
        ),
        Block.Card(titleRes = R.string.help_a4_earn_title, bodyRes = R.string.help_a4_earn_body),
        Block.Card(titleRes = R.string.help_a4_buy_title, bodyRes = R.string.help_a4_buy_body),
        Block.Group(
            titleRes = R.string.help_a4_level_title,
            children = listOf(
                Block.Paragraph(R.string.help_a4_level_body),
                Block.Table(
                    header = listOf(R.string.help_a4_header_stage, R.string.help_a4_header_xp),
                    rows = listOf(
                        listOf(R.string.help_a4_stage_depleted, R.string.help_a4_xp_depleted),
                        listOf(R.string.help_a4_stage_awakening, R.string.help_a4_xp_awakening),
                        listOf(R.string.help_a4_stage_charged, R.string.help_a4_xp_charged),
                        listOf(R.string.help_a4_stage_overdrive, R.string.help_a4_xp_overdrive),
                        listOf(R.string.help_a4_stage_zen, R.string.help_a4_xp_zen),
                    ),
                    centered = true,
                ),
                Block.Paragraph(R.string.help_a4_level_tail),
            ),
        ),
        Block.Paragraph(R.string.help_a4_footer),
    )

    // A5 — Changing your routine
    private fun changeRoutineBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_change_routine),
        Block.Paragraph(R.string.help_a5_intro),
        Block.Card(
            titleRes = R.string.help_a5_edit_title,
            bodyRes = R.string.help_a5_edit_body,
            bullets = listOf(
                R.string.help_a5_edit_b1,
                R.string.help_a5_edit_b2,
                R.string.help_a5_edit_b3,
            ),
        ),
        Block.Card(titleRes = R.string.help_a5_quick_title, bodyRes = R.string.help_a5_quick_body),
        Block.Card(titleRes = R.string.help_a5_rewards_title, bodyRes = R.string.help_a5_rewards_body),
    )

    // ── "How do I start sleep data capturing?" (brand flow → per-app article) ──
    //
    // Common shape: Title → grey intro → Quicklinks → Section headings, each
    // followed by a merged Steps card (titled groups + divider). Quicklinks
    // [section] indexes the top-level Block.Heading blocks in render order.
    // "[label ↗]" links resolve through linkActionsFor() below; a link with
    // no configured action stays a styled no-op.

    private fun startBlocks(appId: String): List<Block> = when (appId) {
        APP_SAMSUNG -> samsungStartBlocks()
        APP_GOOGLE -> googleStartBlocks()
        else -> gadgetbridgeStartBlocks() // Garmin, Amazfit, Huawei, Xiaomi / Redmi
    }

    // ── link wiring (3 external URLs, 3 in-article scrolls) ────────────────────

    const val URL_F_DROID = "https://f-droid.org"
    const val URL_GB_PAIRING =
        "https://gadgetbridge.org/basics/pairing/huami-xiaomi-server/"
    const val URL_XIAOMI_TOKENS =
        "https://github.com/PiotrMachowski/Xiaomi-cloud-tokens-extractor"

    /**
     * Tap actions for an article's `[label ↗]` links, in order of appearance
     * (HelpArticleFragment consumes them with a cursor while rendering).
     * Only the Gadgetbridge start article has links today.
     */
    fun linkActionsFor(articleId: String?, appId: String): List<LinkAction> = when {
        articleId != ARTICLE_START -> emptyList()
        appOrDefault(appId) != APP_GADGETBRIDGE -> emptyList()
        else -> listOf(
            LinkAction.OpenUrl(URL_F_DROID),                          // s1_1 F-Droid
            LinkAction.ScrollTo(R.string.help_start_s3_pair),         // s1_3 → Section 2
            LinkAction.ScrollTo(R.string.help_start_gb_s2_2a),        // s2_2 → …from Zepp
            LinkAction.ScrollTo(R.string.help_start_gb_s2_2b),        // s2_2 → …from Mi Fitness
            LinkAction.OpenUrl(URL_GB_PAIRING),                       // s2_2a2
            LinkAction.OpenUrl(URL_XIAOMI_TOKENS),                    // s2_2b2
        )
    }

    // B1 — Google Health (Fitbit / Pixel).
    private fun googleStartBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_start_capturing),
        Block.Paragraph(R.string.help_start_intro_gg),
        Block.Quicklinks(
            R.string.help_start_quicklinks_label,
            rows = listOf(
                Block.Quicklink(R.string.help_start_s1_install_app, section = 0),
                Block.Quicklink(R.string.help_start_s2_connect, section = 1),
            ),
        ),
        Block.Heading(R.string.help_start_s1_install_app),
        Block.Steps(
            groups = listOf(
                Block.StepGroup(
                    R.string.help_start_grp_install_gg,
                    items = listOf(Block.Step(R.string.help_start_gg_s1_g1_1)),
                ),
                Block.StepGroup(
                    R.string.help_start_grp_pair_gg,
                    items = listOf(
                        Block.Step(R.string.help_start_gg_s1_g2_1),
                        Block.Step(R.string.help_start_gg_s1_g2_2),
                    ),
                ),
            ),
        ),
        Block.Heading(R.string.help_start_s2_connect),
        Block.Note(R.string.help_start_note_hc),
        Block.Steps(
            items = listOf(
                Block.Step(R.string.help_start_gg_s2_1),
                Block.Step(R.string.help_start_gg_s2_2),
                Block.Step(R.string.help_start_gg_s2_3),
                Block.Step(R.string.help_start_gg_s2_4),
                Block.Step(R.string.help_start_gg_s2_5),
            ),
        ),
    )

    // B2 — Samsung Health (Samsung Galaxy).
    private fun samsungStartBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_start_capturing),
        Block.Paragraph(R.string.help_start_intro_ss),
        Block.Quicklinks(
            R.string.help_start_quicklinks_label,
            rows = listOf(
                Block.Quicklink(R.string.help_start_s1_install_apps, section = 0),
                Block.Quicklink(R.string.help_start_s2_connect, section = 1),
            ),
        ),
        Block.Heading(R.string.help_start_s1_install_apps),
        Block.Steps(
            groups = listOf(
                Block.StepGroup(
                    R.string.help_start_grp_install_ss,
                    items = listOf(Block.Step(R.string.help_start_ss_s1_g1_1)),
                ),
                Block.StepGroup(
                    R.string.help_start_grp_install_wear,
                    items = listOf(
                        Block.Step(R.string.help_start_ss_s1_g2_1),
                        Block.Step(R.string.help_start_ss_s1_g2_2),
                        Block.Step(R.string.help_start_ss_s1_g2_3),
                    ),
                ),
            ),
        ),
        Block.Heading(R.string.help_start_s2_connect),
        Block.Note(R.string.help_start_note_hc),
        Block.Steps(
            items = listOf(
                Block.Step(R.string.help_start_ss_s2_1),
                Block.Step(R.string.help_start_ss_s2_2),
                Block.Step(R.string.help_start_ss_s2_3),
                Block.Step(R.string.help_start_ss_s2_4),
            ),
        ),
    )

    // B3 — Gadgetbridge (Garmin, Amazfit, Huawei, Xiaomi / Redmi).
    private fun gadgetbridgeStartBlocks(): List<Block> = listOf(
        Block.Title(R.string.help_row_start_capturing),
        Block.Paragraph(R.string.help_start_intro_gb),
        Block.Quicklinks(
            R.string.help_start_quicklinks_label,
            rows = listOf(
                Block.Quicklink(R.string.help_start_s1_install_app, section = 0),
                Block.Quicklink(R.string.help_start_s3_pair, section = 1),
                Block.Quicklink(R.string.help_start_s3_connect, section = 2),
            ),
        ),
        Block.Heading(R.string.help_start_s1_install_app),
        Block.Steps(
            groups = listOf(
                Block.StepGroup(
                    R.string.help_start_grp_install_gb,
                    items = listOf(
                        Block.Step(R.string.help_start_gb_s1_1),
                        Block.Step(R.string.help_start_gb_s1_2),
                        Block.Step(R.string.help_start_gb_s1_3),
                    ),
                ),
            ),
        ),
        Block.Heading(R.string.help_start_s3_pair),
        Block.Steps(
            groups = listOf(
                Block.StepGroup(
                    R.string.help_start_grp_token,
                    items = listOf(
                        Block.Step(
                            R.string.help_start_gb_s2_1,
                            children = listOf(
                                Block.Step(R.string.help_start_gb_s2_1a),
                                Block.Step(R.string.help_start_gb_s2_1b),
                            ),
                        ),
                        Block.Step(
                            R.string.help_start_gb_s2_2,
                            children = listOf(
                                Block.Step(
                                    R.string.help_start_gb_s2_2a,
                                    children = listOf(
                                        Block.Step(R.string.help_start_gb_s2_2a1),
                                        Block.Step(R.string.help_start_gb_s2_2a2),
                                    ),
                                ),
                                Block.Step(
                                    R.string.help_start_gb_s2_2b,
                                    children = listOf(
                                        Block.Step(R.string.help_start_gb_s2_2b1),
                                        Block.Step(R.string.help_start_gb_s2_2b2),
                                    ),
                                ),
                            ),
                        ),
                        Block.Step(R.string.help_start_gb_s2_3),
                        Block.Step(
                            R.string.help_start_gb_s2_4,
                            children = listOf(
                                // Indented plain paragraph — NOT a bullet, NOT a Note box.
                                Block.Step(R.string.help_start_gb_s2_4_note, bulleted = false),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        Block.Heading(R.string.help_start_s3_connect),
        Block.Note(R.string.help_start_note_hc),
        Block.Steps(
            items = listOf(
                Block.Step(R.string.help_start_gb_s3_1),
                Block.Step(R.string.help_start_gb_s3_2),
                Block.Step(R.string.help_start_gb_s3_3),
                Block.Step(R.string.help_start_gb_s3_4),
                Block.Step(R.string.help_start_gb_s3_5),
                Block.Step(R.string.help_start_gb_s3_6),
                Block.Step(R.string.help_start_gb_s3_7),
            ),
        ),
    )
}
