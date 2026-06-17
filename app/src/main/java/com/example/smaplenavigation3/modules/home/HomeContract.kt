package com.example.smaplenavigation3.modules.home

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class HomeViewState(
    val screenTitle: String = "Головна",
    val isLoggedIn: Boolean = false,
) : ViewState

sealed interface HomeViewIntent : ViewIntent {
    data object Init : HomeViewIntent
    data object ProfileClicked : HomeViewIntent
    data object SettingsClicked : HomeViewIntent
    data object AuthScreenClicked : HomeViewIntent
    data object WorkManagerClicked : HomeViewIntent
}

sealed interface HomeViewEffect : ViewEffect {
    data object NavigateToProfile : HomeViewEffect
    data object RequestAuthForProfile : HomeViewEffect
    data object NavigateToSettings : HomeViewEffect
    data object NavigateToAuth : HomeViewEffect
    data object NavigateToWorkManager : HomeViewEffect
}

sealed interface HomeInternalAction : InternalAction {
    data class AuthStatusChanged(val isLoggedIn: Boolean) : HomeInternalAction
}
