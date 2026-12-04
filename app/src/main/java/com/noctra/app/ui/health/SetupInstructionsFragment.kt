package com.noctra.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.snackbar.Snackbar
import com.noctra.app.R
import com.noctra.app.databinding.FragmentSetupInstructionsBinding
import com.noctra.app.ui.routine.onboarding.OnboardingStepSave
import com.noctra.app.ui.routine.onboarding.OnboardingViewModel
import com.noctra.app.utils.UserSession
import kotlinx.coroutines.launch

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

        // FR-5.2: both links open the Help Center home. helpCenterFragment is a
        // child of main_graph inside the single root nav_graph, so this resolves
        // from both presentations (onboarding and settingsMode) with no
        // MainActivity change. Back pops to this screen; the onboarding step is
        // untouched.
        binding.tvStep2HelpLink.setOnClickListener {
            // TODO(❓): retarget to the Gadgetbridge "How do I start sleep data
            // capturing?" article once that help-center article exists.
            findNavController().navigate(R.id.helpCenterFragment)
        }
        binding.tvHelpCenter.setOnClickListener {
            findNavController().navigate(R.id.helpCenterFragment)
        }

        binding.btnContinue.setOnClickListener {
            // settingsMode (opened from Health Settings): Continue just goes back —
            // never record an onboarding step and never navigate to the summary.
            if (arguments?.getBoolean("settingsMode", false) == true) {
                findNavController().popBackStack()
            } else {
                saveStepAndContinue(5)
            }
        }
    }

    // Wait for the save; on failure stay on this step so Continue retries
    private fun saveStepAndContinue(step: Int) {
        val userId = UserSession.getUserId(requireContext())
        if (userId == null) {
            findNavController().navigate(R.id.action_setupInstructions_to_onboardingSummary)
            return
        }
        val continueText = binding.btnContinue.text
        binding.btnContinue.isEnabled = false
        binding.btnContinue.text = "Saving..."
        viewLifecycleOwner.lifecycleScope.launch {
            if (onboardingViewModel.saveStep(userId, step, withDraft = false)) {
                findNavController().navigate(R.id.action_setupInstructions_to_onboardingSummary)
            } else {
                val b = _binding ?: return@launch
                b.btnContinue.isEnabled = true
                b.btnContinue.text = continueText
                Snackbar.make(b.root, OnboardingStepSave.CONNECTION_ERROR, Snackbar.LENGTH_LONG).show()
            }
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
         * Text lives in strings.xml; [SetupStep.checkable] is reserved and false for
         * every step here (the screen lists instructions, it does not track progress
         * — FR-5.3 cut, and no step ever shows a verified tick).
         */
        data class SetupStep(
            @param:StringRes val titleRes: Int,
            @param:StringRes val bodyRes: Int,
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
            ),
            SetupStep(
                titleRes = R.string.setup_step3_title,
                bodyRes = R.string.setup_step3_body,
            ),
        )
    }
}
