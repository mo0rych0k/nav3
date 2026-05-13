package com.example.smaplenavigation3.modules.home

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.Reducer
import javax.inject.Inject

class HomeReducer @Inject constructor() :
    Reducer<HomeReducer.HomeViewState, HomeReducer.HomeIntent, HomeReducer.HomeEvent> {

    @Immutable
    data class HomeViewState(
        val screenTitle: String = "Головна",
        val isLoggedIn: Boolean = false,
    ) : Reducer.ViewState

    @Immutable
    sealed interface HomeIntent : Reducer.ViewIntent {
        data object NoOp : HomeIntent
        data class AuthStatusChanged(val isLoggedIn: Boolean) : HomeIntent
        data object ProfileClicked : HomeIntent
        data object SettingsClicked : HomeIntent
        data object AuthScreenClicked : HomeIntent
    }

    @Immutable
    sealed interface HomeEvent : Reducer.ViewEvent {
        data object NavigateToProfile : HomeEvent
        data object RequestAuthForProfile : HomeEvent
        data object NavigateToSettings : HomeEvent
        data object NavigateToAuth : HomeEvent
    }

    override fun reduce(
        previousState: HomeViewState,
        intent: HomeIntent,
    ): Pair<HomeViewState, HomeEvent?> = when (intent) {
        HomeIntent.NoOp -> previousState to null
        is HomeIntent.AuthStatusChanged ->
            previousState.copy(isLoggedIn = intent.isLoggedIn) to null
        HomeIntent.ProfileClicked -> when {
            previousState.isLoggedIn -> previousState to HomeEvent.NavigateToProfile
            else -> previousState to HomeEvent.RequestAuthForProfile
        }
        HomeIntent.SettingsClicked -> previousState to HomeEvent.NavigateToSettings
        HomeIntent.AuthScreenClicked -> previousState to HomeEvent.NavigateToAuth
    }
}
