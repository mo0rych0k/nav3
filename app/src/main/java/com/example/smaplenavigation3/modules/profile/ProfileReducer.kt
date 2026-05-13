package com.example.smaplenavigation3.modules.profile

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.Reducer
import javax.inject.Inject

class ProfileReducer @Inject constructor() :
    Reducer<ProfileReducer.ProfileViewState, ProfileReducer.ProfileIntent, ProfileReducer.ProfileEvent> {

    @Immutable
    data class ProfileViewState(
        val isLoggedIn: Boolean = false,
    ) : Reducer.ViewState

    @Immutable
    sealed interface ProfileIntent : Reducer.ViewIntent {
        data class AuthStatusChanged(val isLoggedIn: Boolean) : ProfileIntent
        data object SignOutCompleted : ProfileIntent
    }

    @Immutable
    sealed interface ProfileEvent : Reducer.ViewEvent {
        data object NavigateBackAfterSignOut : ProfileEvent
    }

    override fun reduce(
        previousState: ProfileViewState,
        intent: ProfileIntent,
    ): Pair<ProfileViewState, ProfileEvent?> = when (intent) {
        is ProfileIntent.AuthStatusChanged ->
            previousState.copy(isLoggedIn = intent.isLoggedIn) to null
        ProfileIntent.SignOutCompleted ->
            previousState to ProfileEvent.NavigateBackAfterSignOut
    }
}
