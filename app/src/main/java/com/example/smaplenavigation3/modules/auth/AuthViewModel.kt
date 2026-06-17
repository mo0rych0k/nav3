package com.example.smaplenavigation3.modules.auth

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.AuthorizeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authorizeUseCase: AuthorizeUseCase,
) : BaseViewModel<AuthViewState, AuthViewIntent, AuthViewEffect, AuthInternalAction>(
    initialState = AuthViewState(),
) {

    override fun handleIntent(intent: AuthViewIntent) {
        when (intent) {
            AuthViewIntent.SignInClicked -> {
                viewModelScope.launch {
                    authorizeUseCase()
                    handleAction(AuthInternalAction.SignInSucceeded)
                    emitEffect(AuthViewEffect.SignedIn)
                }
            }
        }
    }

    override fun reduce(state: AuthViewState, action: AuthInternalAction): AuthViewState {
        return when (action) {
            AuthInternalAction.SignInSucceeded -> state.copy(idle = false)
        }
    }

    /**
     * Helper function to sign in.
     */
    fun signIn() {
        onIntent(AuthViewIntent.SignInClicked)
    }
}
