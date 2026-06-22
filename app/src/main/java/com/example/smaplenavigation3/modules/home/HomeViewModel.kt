package com.example.smaplenavigation3.modules.home

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import com.example.smaplenavigation3.modules.analytics.AnalyticManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
) : BaseViewModel<HomeViewState, HomeViewIntent, HomeViewEffect, HomeInternalAction>(
    initialState = HomeViewState(),
) {
    private var isInitialized = false

    override fun onPostStart() {
        super.onPostStart()

        viewIntent
            .onEach {
                AnalyticManager.trackEvent(it::class.simpleName.orEmpty())
            }
            .launchIn(viewModelScope)

    }

    override fun handleIntent(intent: HomeViewIntent) {
        when (intent) {
            HomeViewIntent.Init -> {
                if (!isInitialized) {
                    isInitialized = true
                    viewModelScope.launch {
                        observeAuthStatusUseCase().collect { isLoggedIn ->
                            handleAction(HomeInternalAction.AuthStatusChanged(isLoggedIn))
                        }
                    }
                }
            }
            HomeViewIntent.ProfileClicked -> {
                if (viewState.value.isLoggedIn) {
                    emitEffect(HomeViewEffect.NavigateToProfile)
                } else {
                    emitEffect(HomeViewEffect.RequestAuthForProfile)
                }
            }
            HomeViewIntent.SettingsClicked -> {
                emitEffect(HomeViewEffect.NavigateToSettings)
            }
            HomeViewIntent.AuthScreenClicked -> {
                emitEffect(HomeViewEffect.NavigateToAuth)
            }
            HomeViewIntent.WorkManagerClicked -> {
                emitEffect(HomeViewEffect.NavigateToWorkManager)
            }
        }
    }

    override fun reduce(state: HomeViewState, action: HomeInternalAction): HomeViewState {
        return when (action) {
            is HomeInternalAction.AuthStatusChanged -> state.copy(isLoggedIn = action.isLoggedIn)
        }
    }
}
