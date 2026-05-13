package com.example.smaplenavigation3.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.smaplenavigation3.domain.repository.UserAuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_auth")

@Singleton
class UserAuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : UserAuthRepository {
    private val loggedInKey = booleanPreferencesKey("logged_in")
    override fun observeLoggedIn(): Flow<Boolean> =
        context.authDataStore.data.map { preferences -> preferences[loggedInKey] ?: false }

    override suspend fun setLoggedIn(value: Boolean) {
        context.authDataStore.edit { preferences ->
            preferences[loggedInKey] = value
        }
    }
}
