package com.example.smaplenavigation3

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
) : BaseViewModel<MainViewState, MainViewIntent, MainViewEffect, MainInternalAction>(
    initialState = MainViewState(),
) {
    private var isInitialized = false

    override fun handleIntent(intent: MainViewIntent) {
        when (intent) {
            MainViewIntent.Init -> {
                if (!isInitialized) {
                    isInitialized = true
                    viewModelScope.launch {
                        observeAuthStatusUseCase().collect { isLoggedIn ->
                            handleAction(MainInternalAction.AuthStatusChanged(isLoggedIn))
                        }
                    }
                }
            }
        }
    }

    override fun reduce(state: MainViewState, action: MainInternalAction): MainViewState {
        return when (action) {
            is MainInternalAction.AuthStatusChanged -> state.copy(isLoggedIn = action.isLoggedIn)
        }
    }
}
