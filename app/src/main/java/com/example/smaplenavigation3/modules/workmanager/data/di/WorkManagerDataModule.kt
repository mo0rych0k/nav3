package com.example.smaplenavigation3.modules.workmanager.data.di

import com.example.smaplenavigation3.modules.workmanager.data.repository.WorkManagerRepositoryImpl
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkManagerDataModule {
    @Binds
    @Singleton
    abstract fun bindRepository(impl: WorkManagerRepositoryImpl): WorkManagerRepository
}
