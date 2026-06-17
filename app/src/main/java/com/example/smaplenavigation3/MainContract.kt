package com.example.smaplenavigation3

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class MainViewState(
    val isLoggedIn: Boolean = false,
) : ViewState

sealed interface MainViewIntent : ViewIntent {
    data object Init : MainViewIntent
}

sealed interface MainViewEffect : ViewEffect

sealed interface MainInternalAction : InternalAction {
    data class AuthStatusChanged(val isLoggedIn: Boolean) : MainInternalAction
}
