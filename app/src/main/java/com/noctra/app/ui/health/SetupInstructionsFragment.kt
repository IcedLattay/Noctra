package com.noctra.app.ui.health

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.navigation.navGraphViewModels
import com.noctra.app.R
import com.noctra.app.databinding.FragmentSetupInstructionsBinding
import com.noctra.app.ui.routine.onboarding.OnboardingViewModel
import com.noctra.app.utils.UserSession

class SetupInstructionsFragment : Fragment() {

    private var _binding: FragmentSetupInstructionsBinding? = null
    private val binding get() = _binding!!
    private val onboardingViewModel: OnboardingViewModel by navGraphViewModels(R.id.nav_graph)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSetupInstructionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bind the three cards from the step list (FR-5.2 / DC-11 structure).
        val cardBindings = listOf(
            binding.tvStep1Title to binding.tvStep1Body,
            binding.tvStep2Title to binding.tvStep2Body,
            binding.tvStep3Title to binding.tvStep3Body,
        )
        steps.forEachIndexed { index, step ->
            val (titleView, bodyView) = cardBindings[index]
            titleView.setText(step.titleRes)
            bodyView.setText(step.bodyRes)
        }

        // Step 2's optional deep link (text, optional deep link, optional checkable
        // flag). Manual instructions always stay visible alongside it; a missing
        // handler must never block (constraint: no failure path blocks onboarding).
        // checkable = false for every step — Noctra never shows a verified tick for
        // a precondition it did not check (constraint #4).
        val pairStep = steps[1]
        binding.tvStep2DeepLink.visibility =
            if (pairStep.deepLink != null) View.VISIBLE else View.GONE
        binding.tvStep2DeepLink.setOnClickListener {
            openDeepLink(pairStep.deepLink)
        }

        binding.btnContinue.setOnClickListener {
            saveStep(5)
            // TODO(FR-5.2 task 2): navigate to the onboarding summary. Navigation is
            // intentionally unwired — onboarding_graph.xml is outside this task's scope.
            // What task 2 must add before this screen is reachable end-to-end:
            //  1. Register SetupInstructionsFragment in onboarding_graph.xml and add an
            //     action from it to OnboardingSummaryFragment.
            //  2. Rewire HealthGrantFragment: updateStep(4) and navigate here (it currently
            //     records step 5 and opens the summary itself).
            //  3. Change health_grant_step_indicator from "Step 5 of 5" to "Step 4 of 5"
            //     (both screens read "Step 5 of 5" until this lands).
            //  4. Retire HealthEducationFragment, its graph actions, both skip controls,
            //     and delete SkipHealthBottomSheet.
            //  5. MainActivity cold-start resume remap (3 -> Health Grant,
            //     4 -> Setup instructions).
            //  6. HealthSettingsFragment entry point to this screen.
        }
    }

    private fun openDeepLink(action: String?) {
        if (action == null) return
        try {
            startActivity(Intent(action))
        } catch (_: ActivityNotFoundException) {
            // No app can handle this action — the manual instructions on the card
            // remain the primary content. Never block onboarding.
        }
    }

    private fun saveStep(step: Int) {
        UserSession.getUserId(requireContext())?.let { userId ->
            onboardingViewModel.updateStep(userId, step)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        /**
         * FR-5.2 / DC-11 content structure — one generic list of steps shipped with
         * the build. The static layout mirrors this list 1:1 (step 1 = index 0 …).
         * Text lives in strings.xml; [SetupStep.deepLink] is an optional intent
         * action; [SetupStep.checkable] is reserved and false for every step here
         * (the screen lists instructions, it does not track progress — FR-5.3 cut).
         */
        data class SetupStep(
            @param:StringRes val titleRes: Int,
            @param:StringRes val bodyRes: Int,
            val deepLink: String? = null,
            val checkable: Boolean = false,
        )

        val steps: List<SetupStep> = listOf(
            SetupStep(
                titleRes = R.string.setup_step1_title,
                bodyRes = R.string.setup_step1_body,
            ),
            SetupStep(
                titleRes = R.string.setup_step2_title,
                bodyRes = R.string.setup_step2_body,
                deepLink = Settings.ACTION_BLUETOOTH_SETTINGS,
            ),
            SetupStep(
                titleRes = R.string.setup_step3_title,
                bodyRes = R.string.setup_step3_body,
            ),
        )
    }
}
