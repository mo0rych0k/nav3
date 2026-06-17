package com.example.smaplenavigation3.modules.profile

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.LogoutUseCase
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
    private val logoutUseCase: LogoutUseCase,
) : BaseViewModel<ProfileViewState, ProfileViewIntent, ProfileViewEffect, ProfileInternalAction>(
    initialState = ProfileViewState(),
) {
    private var isInitialized = false

    override fun handleIntent(intent: ProfileViewIntent) {
        when (intent) {
            ProfileViewIntent.Init -> {
                if (!isInitialized) {
                    isInitialized = true
                    viewModelScope.launch {
                        observeAuthStatusUseCase().collect { isLoggedIn ->
                            handleAction(ProfileInternalAction.AuthStatusChanged(isLoggedIn))
                        }
                    }
                }
            }
            ProfileViewIntent.SignOutClicked -> {
                viewModelScope.launch {
                    logoutUseCase()
                    handleAction(ProfileInternalAction.SignOutCompleted)
                    emitEffect(ProfileViewEffect.NavigateBackAfterSignOut)
                }
            }
        }
    }

    override fun reduce(state: ProfileViewState, action: ProfileInternalAction): ProfileViewState {
        return when (action) {
            is ProfileInternalAction.AuthStatusChanged -> state.copy(isLoggedIn = action.isLoggedIn)
            ProfileInternalAction.SignOutCompleted -> state
        }
    }

    /**
     * Helper function to sign out.
     */
    fun signOut() {
        onIntent(ProfileViewIntent.SignOutClicked)
    }
}
