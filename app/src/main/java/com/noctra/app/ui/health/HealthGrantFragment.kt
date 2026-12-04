package com.noctra.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import androidx.navigation.navGraphViewModels
import com.google.android.material.snackbar.Snackbar
import com.noctra.app.R
import com.noctra.app.databinding.FragmentHealthGrantBinding
import com.noctra.app.ui.routine.onboarding.OnboardingStepSave
import com.noctra.app.ui.routine.onboarding.OnboardingViewModel
import com.noctra.app.utils.HealthConnectPermissionHelper
import com.noctra.app.utils.UserSession

class HealthGrantFragment : Fragment() {

    private var _binding: FragmentHealthGrantBinding? = null
    private val binding get() = _binding!!
    private val onboardingViewModel: OnboardingViewModel by navGraphViewModels(R.id.nav_graph)
    private var stepSaving = false // true while the step-4 save is in flight

    /**
     * Launches Health Connect's system permission screen. The result is the set
     * of permissions the user actually granted (may be partial or empty).
     */
    private val requestPermissions = registerForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted: Set<String> ->
        handlePermissionResult(granted)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHealthGrantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGrant.setOnClickListener {
            if (stepSaving) return@setOnClickListener // step save in flight
            when {
                HealthConnectPermissionHelper.isAvailable(requireContext()) -> {
                    setGrantLoading(true)
                    launchPermissionRequest()
                }

                // Android < 14 without the Health Connect module:
                // the button becomes the install action until HC is present
                HealthConnectPermissionHelper.needsInstall(requireContext()) ->
                    startActivity(HealthConnectPermissionHelper.getInstallIntent())
            }
        }

        // If everything is already granted, this screen has no purpose —
        // advance to the setup instructions (once, on creation only)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val context = requireContext()
                if (!HealthConnectPermissionHelper.isAvailable(context)) return@launch
                val client = androidx.health.connect.client.HealthConnectClient
                    .getOrCreate(context)
                val granted = HealthConnectPermissionHelper.getGrantedPermissions(client)
                if (HealthConnectPermissionHelper.hasSleepPermission(granted) &&
                    HealthConnectPermissionHelper.hasHeartRatePermission(granted) &&
                    isAdded
                ) {
                    advanceAfterHealthFlow()
                }
            } catch (e: Exception) {
                // Stay put on failure — user can Grant manually
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshUiState()
        if (stepSaving) setGrantLoading(true) // keep "Opening…" until the step save finishes
    }

    // Loading state: dimmed + "Opening…" text + trailing spinner. The
    // button deliberately stays enabled — re-tapping a stalled Health
    // Connect request just re-opens it, so it can never wedge disabled.
    private fun setGrantLoading(loading: Boolean) {
        binding.btnGrant.alpha = if (loading) 0.6f else 1f
        binding.progressGrant.visibility = if (loading) View.VISIBLE else View.GONE
        if (loading) {
            binding.btnGrant.text = getString(R.string.health_grant_opening)
        }
    }

    // One-shot grant flow: the single popup result (all, partial, or
    // denied) is final for onboarding — advance immediately. No status
    // tracking, no re-requests, so the re-prompt suppression quirk can't
    // bite. Post-onboarding changes go through Health Settings.
    private fun refreshUiState() {
        val context = requireContext()
        HealthConnectPermissionHelper.logDiagnostics(context)
        setGrantLoading(false)

        when {
            HealthConnectPermissionHelper.isAvailable(context) -> {
                binding.btnGrant.isEnabled = true
                binding.btnGrant.text = getString(R.string.health_grant_button)
            }

            HealthConnectPermissionHelper.needsInstall(context) -> {
                binding.btnGrant.isEnabled = true
                binding.btnGrant.text = getString(R.string.health_grant_install)
            }

            else -> {
                // SDK_UNAVAILABLE: device can't run Health Connect at all
                binding.btnGrant.isEnabled = false
                binding.btnGrant.text = getString(R.string.health_grant_unsupported)
            }
        }
    }

    private fun launchPermissionRequest() {
        requestPermissions.launch(
            setOf(
                HealthConnectPermissionHelper.READ_SLEEP_PERMISSION,
                HealthConnectPermissionHelper.READ_HEART_RATE_PERMISSION
            )
        )
    }

    /**
     * The single popup result — all, partial, or denied — is final for
     * onboarding. Advance immediately; the sync pipeline redistributes
     * scoring around whatever is actually granted.
     */
    private fun handlePermissionResult(granted: Set<String>) {
        android.util.Log.d("HealthGrant", "HC result, granted=$granted")
        advanceAfterHealthFlow()
    }

    /**
     * The single permission result — all, partial, or denied — is final for
     * onboarding: record step 4 and continue to the setup instructions.
     * (This screen lives only in onboarding_graph; post-onboarding permission
     * management happens via Health Settings.)
     */
    private fun advanceAfterHealthFlow() {
        val userId = UserSession.getUserId(requireContext())
        if (userId == null) {
            findNavController().navigate(R.id.action_healthGrant_to_setupInstructions)
            return
        }
        // Wait for the save; on failure stay here so tapping Grant retries
        // (Health Connect answers at once when nothing is left to grant).
        if (stepSaving) return
        stepSaving = true
        _binding?.let { setGrantLoading(true) }
        viewLifecycleOwner.lifecycleScope.launch {
            val saved = onboardingViewModel.saveStep(userId, 4, withDraft = false)
            stepSaving = false
            if (saved) {
                findNavController().navigate(R.id.action_healthGrant_to_setupInstructions)
            } else {
                if (_binding == null) return@launch
                refreshUiState()
                Snackbar.make(
                    binding.root,
                    OnboardingStepSave.CONNECTION_ERROR,
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
