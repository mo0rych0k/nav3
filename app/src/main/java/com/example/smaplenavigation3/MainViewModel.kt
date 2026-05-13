package com.example.smaplenavigation3


import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.ObserveAuthStatusUseCase
import com.example.smaplenavigation3.MainReducer.MainEvent
import com.example.smaplenavigation3.MainReducer.MainViewState
import com.example.smaplenavigation3.MainReducer.MainIntent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    homeReducer: MainReducer,
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
) : BaseViewModel<MainViewState, MainIntent, MainEvent>(
    initialState = MainViewState(),
    reducer = homeReducer,
) {
    init {
        viewModelScope.launch {
            observeAuthStatusUseCase().collect { isLoggedIn ->
                sendIntent(MainIntent.AuthStatusChanged(isLoggedIn))
            }
        }
    }
}