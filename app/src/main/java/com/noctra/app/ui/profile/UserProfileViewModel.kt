package com.noctra.app.ui.profile

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noctra.app.data.repository.UserProfileRepository
import com.noctra.app.utils.NetworkObserver
import com.noctra.app.utils.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.annotation.DrawableRes
import com.noctra.app.R

import com.noctra.app.data.repository.RewardLedgerRepository
import com.noctra.app.data.repository.RoutineSessionRepository
import com.noctra.app.data.repository.ShopRepository
import com.noctra.app.domain.usecase.CompanionEvolutionUseCase
import com.noctra.app.ui.streak.StreakRules

class UserProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userProfileRepository = UserProfileRepository()
    private val rewardLedgerRepository = RewardLedgerRepository()
    private val routineSessionRepository = RoutineSessionRepository()
    private val shopRepository = ShopRepository()
    private val evolutionUseCase = CompanionEvolutionUseCase()
    private val networkObserver = NetworkObserver(application)

    private val _profileData = MutableStateFlow(ProfileUiState())
    val profileData = _profileData.asStateFlow()

    init {
        // Live connectivity (push): disconnect → placeholder immediately;
        // reconnect while showing it → auto-reload.
        viewModelScope.launch {
            var lastOnline = com.noctra.app.utils.ConnectivityMonitor.isOnline.value
            com.noctra.app.utils.ConnectivityMonitor.isOnline.collect { online ->
                if (online == lastOnline) return@collect
                lastOnline = online
                if (!online) {
                    _profileData.value = _profileData.value.copy(isOffline = true, isLoading = false)
                } else if (_profileData.value.isOffline) {
                    retry(getApplication())
                }
            }
        }
    }

    fun loadProfile(context: Context) {
        viewModelScope.launch {
            _profileData.value = _profileData.value.copy(isLoading = true, isOffline = false)
            if (!networkObserver.checkNow()) {
                _profileData.value = _profileData.value.copy(isOffline = true, isLoading = false)
                return@launch
            }
            try {
                val userId = UserSession.getUserId(context) ?: return@launch
                val profile = userProfileRepository.getOrCreateProfile(userId)
                val ledger = rewardLedgerRepository.getRewardLedger(userId)

                val currentStreak = ledger?.currentStreak ?: 0
                val longestStreak = ledger?.longestStreak ?: 0
                val totalXp = ledger?.totalXp ?: 0
                val routinesCompleted = routineSessionRepository.countCompletedSessions(userId)

                val evolution = evolutionUseCase.execute(totalXp)
                val stageAvatarRes = getAvatarResForStage(evolution.stageLevel)

                // Resolve the equipped outfit asset for the profile avatar
                // (always rendered with the charged-stage animation, frozen).
                val outfitAsset = try {
                    shopRepository.getAllShopItems()
                        .find { it.itemId == profile.outfitEquipped }
                        ?.itemAsset ?: "default"
                } catch (e: Exception) {
                    "default"
                }
                
                val nextStageXp = when (evolution.stageLevel) {
                    1 -> 1500
                    2 -> 5000
                    3 -> 15000
                    4 -> 50000
                    else -> 0
                }
                
                val xpMessage = if (evolution.stageLevel < 5) {
                    "You need ${nextStageXp - totalXp} XP for your Shleepy to evolve"
                } else {
                    "Your Shleepy has reached its peak form!"
                }

                _profileData.value = ProfileUiState(
                    displayName = profile.displayName,
                    email = profile.email,
                    currentStreak = currentStreak,
                    // P7: from the ledger already read above — read-only.
                    streakAtRisk = StreakRules.isAtRisk(ledger),
                    longestStreak = longestStreak,
                    routinesCompleted = routinesCompleted,
                    stageNumber = evolution.stageLevel,
                    stageName = evolution.stageName,
                    xpToNextStageMessage = xpMessage,
                    stageAvatarRes = stageAvatarRes,
                    outfitAsset = outfitAsset,
                    isLoading = false,
                    hasLoaded = true
                )
            } catch (e: Exception) {
                if (!networkObserver.checkNow()) {
                    _profileData.value = _profileData.value.copy(isOffline = true, isLoading = false)
                } else {
                    e.printStackTrace()
                    _profileData.value = _profileData.value.copy(isLoading = false)
                }
            }
        }
    }

    @DrawableRes
    private fun getAvatarResForStage(stageNumber: Int): Int {
        return when (stageNumber) {
            1 -> R.drawable.ic_shleepy_stage_1  // Depleted
            2 -> R.drawable.ic_shleepy_stage_2  // Awakening
            3 -> R.drawable.ic_shleepy_stage_3  // Charged
            4 -> R.drawable.ic_shleepy_stage_4  // Overdrive
            5 -> R.drawable.ic_shleepy_stage_5  // Zen Master
            else -> R.drawable.ic_shleepy_stage_1
        }
    }

    fun updateDisplayName(context: Context, newName: String) {
        viewModelScope.launch {
            try {
                val userId = UserSession.getUserId(context) ?: return@launch
                userProfileRepository.updateDisplayName(userId, newName)
                // Update local state so the UI reflects the change immediately
                _profileData.value = _profileData.value.copy(displayName = newName)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun retry(context: Context) {
        _profileData.value = _profileData.value.copy(isOffline = false)
        loadProfile(context)
    }
}

data class ProfileUiState(
    val displayName: String = "",
    val email: String? = null,
    val currentStreak: Int = 0,
    /** P7: first miss set and streak above zero (StreakRules.isAtRisk). */
    val streakAtRisk: Boolean = false,
    val longestStreak: Int = 0,
    val routinesCompleted: Int = 0,
    val stageNumber: Int = 1,
    val stageName: String = "Depleted",
    val xpToNextStageMessage: String = "",
    @DrawableRes val stageAvatarRes: Int = R.drawable.ic_shleepy_stage_1,
    val outfitAsset: String = "default",
    val isOffline: Boolean = false,
    val isLoading: Boolean = true,
    val hasLoaded: Boolean = false
)
