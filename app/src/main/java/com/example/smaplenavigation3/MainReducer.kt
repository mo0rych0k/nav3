package com.example.smaplenavigation3

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.Reducer
import com.example.smaplenavigation3.modules.home.HomeReducer.HomeIntent
import javax.inject.Inject

class MainReducer @Inject constructor() :
    Reducer<MainReducer.MainViewState, MainReducer.MainIntent, MainReducer.MainEvent> {

    @Immutable
    data class MainViewState(
        val isLoggedIn: Boolean = false,
    ) : Reducer.ViewState

    @Immutable
    sealed interface MainIntent : Reducer.ViewIntent {
        data class AuthStatusChanged(val isLoggedIn: Boolean) : MainIntent
    }

    @Immutable
    sealed interface MainEvent : Reducer.ViewEvent {}

    override fun reduce(
        previousState: MainViewState,
        intent: MainIntent,
    ): Pair<MainViewState, MainEvent?> = when(intent){
        is MainIntent.AuthStatusChanged ->
            previousState.copy(isLoggedIn = intent.isLoggedIn) to null
    }
}
