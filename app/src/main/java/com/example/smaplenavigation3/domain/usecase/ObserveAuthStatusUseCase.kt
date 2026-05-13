package com.example.smaplenavigation3.domain.usecase

import com.example.smaplenavigation3.domain.repository.UserAuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthStatusUseCase @Inject constructor(
    private val repository: UserAuthRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.observeLoggedIn()
}
