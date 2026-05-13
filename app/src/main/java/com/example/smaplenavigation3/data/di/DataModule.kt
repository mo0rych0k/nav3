package com.example.smaplenavigation3.data.di

import com.example.smaplenavigation3.data.repository.UserAuthRepositoryImpl
import com.example.smaplenavigation3.domain.repository.UserAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindUserAuthRepository(impl: UserAuthRepositoryImpl): UserAuthRepository
}
