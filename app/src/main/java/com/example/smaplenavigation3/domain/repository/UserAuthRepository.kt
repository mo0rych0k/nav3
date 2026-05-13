package com.example.smaplenavigation3.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserAuthRepository {
    fun observeLoggedIn(): Flow<Boolean>
    suspend fun setLoggedIn(value: Boolean)
}
