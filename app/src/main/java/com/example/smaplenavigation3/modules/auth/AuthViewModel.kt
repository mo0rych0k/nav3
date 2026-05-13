package com.example.smaplenavigation3.modules.auth

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.domain.usecase.AuthorizeUseCase
import com.example.smaplenavigation3.modules.auth.AuthReducer.AuthEvent
import com.example.smaplenavigation3.modules.auth.AuthReducer.AuthIntent
import com.example.smaplenavigation3.modules.auth.AuthReducer.AuthViewState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    authReducer: AuthReducer,
    private val authorizeUseCase: AuthorizeUseCase,
) : BaseViewModel<AuthViewState, AuthIntent, AuthEvent>(
    initialState = AuthViewState(),
    reducer = authReducer,
) {

    fun signIn() {
        viewModelScope.launch {
            authorizeUseCase()
            sendEventForEffect(AuthIntent.SignInSucceeded)
        }
    }
}
