package com.example.smaplenavigation3.modules.profile

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class ProfileViewState(
    val isLoggedIn: Boolean = false,
) : ViewState

sealed interface ProfileViewIntent : ViewIntent {
    data object Init : ProfileViewIntent
    data object SignOutClicked : ProfileViewIntent
}

sealed interface ProfileViewEffect : ViewEffect {
    data object NavigateBackAfterSignOut : ProfileViewEffect
}

sealed interface ProfileInternalAction : InternalAction {
    data class AuthStatusChanged(val isLoggedIn: Boolean) : ProfileInternalAction
    data object SignOutCompleted : ProfileInternalAction
}
