package com.example.smaplenavigation3.modules.home

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import com.example.smaplenavigation3.modules.home.HomeReducer.HomeEvent
import com.example.smaplenavigation3.modules.home.HomeReducer.HomeIntent
import com.example.smaplenavigation3.modules.home.HomeReducer.HomeViewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    homeReducer: HomeReducer,
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
) : BaseViewModel<HomeViewState, HomeIntent, HomeEvent>(
    initialState = HomeViewState(),
    reducer = homeReducer,
) {
    init {
        viewModelScope.launch {
            observeAuthStatusUseCase().collect { isLoggedIn ->
                sendIntent(HomeIntent.AuthStatusChanged(isLoggedIn))
            }
        }
    }
}
