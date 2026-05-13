package com.example.smaplenavigation3.modules.profile

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.LogoutUseCase
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import com.example.smaplenavigation3.modules.profile.ProfileReducer.ProfileEvent
import com.example.smaplenavigation3.modules.profile.ProfileReducer.ProfileIntent
import com.example.smaplenavigation3.modules.profile.ProfileReducer.ProfileViewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    profileReducer: ProfileReducer,
    observeAuthStatusUseCase: ObserveAuthStatusUseCase,
    private val logoutUseCase: LogoutUseCase,
) : BaseViewModel<ProfileViewState, ProfileIntent, ProfileEvent>(
    initialState = ProfileViewState(),
    reducer = profileReducer,
) {
    init {
        viewModelScope.launch {
            observeAuthStatusUseCase().collect { isLoggedIn ->
                sendIntent(ProfileIntent.AuthStatusChanged(isLoggedIn))
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
            sendEventForEffect(ProfileIntent.SignOutCompleted)
        }
    }
}
