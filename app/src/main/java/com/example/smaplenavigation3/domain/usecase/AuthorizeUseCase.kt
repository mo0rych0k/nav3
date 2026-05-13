package com.example.smaplenavigation3.domain.usecase

import com.example.smaplenavigation3.domain.repository.UserAuthRepository
import javax.inject.Inject

class AuthorizeUseCase @Inject constructor(
    private val repository: UserAuthRepository,
) {
    suspend operator fun invoke() {
        repository.setLoggedIn(true)
    }
}
