package com.example.smaplenavigation3.modules.auth

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class AuthViewState(
    val idle: Boolean = true,
) : ViewState

sealed interface AuthViewIntent : ViewIntent {
    data object SignInClicked : AuthViewIntent
}

sealed interface AuthViewEffect : ViewEffect {
    data object SignedIn : AuthViewEffect
}

sealed interface AuthInternalAction : InternalAction {
    data object SignInSucceeded : AuthInternalAction
}
