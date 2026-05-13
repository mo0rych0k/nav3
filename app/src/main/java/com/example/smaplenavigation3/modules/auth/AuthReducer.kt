package com.example.smaplenavigation3.modules.auth

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.Reducer
import javax.inject.Inject

class AuthReducer @Inject constructor() :
    Reducer<AuthReducer.AuthViewState, AuthReducer.AuthIntent, AuthReducer.AuthEvent> {

    @Immutable
    data class AuthViewState(
        val idle: Boolean = true,
    ) : Reducer.ViewState

    @Immutable
    sealed interface AuthIntent : Reducer.ViewIntent {
        data object SignInSucceeded : AuthIntent
    }

    @Immutable
    sealed interface AuthEvent : Reducer.ViewEvent {
        data object SignedIn : AuthEvent
    }

    override fun reduce(
        previousState: AuthViewState,
        intent: AuthIntent,
    ): Pair<AuthViewState, AuthEvent?> = when (intent) {
        AuthIntent.SignInSucceeded -> previousState to AuthEvent.SignedIn
    }
}
