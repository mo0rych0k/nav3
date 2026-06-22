package com.example.smaplenavigation3.modules.workmanager.core


import android.content.Context
import androidx.startup.Initializer
import androidx.work.Configuration
import androidx.work.WorkManager
import androidx.hilt.work.HiltWorkerFactory
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class WorkManagerInitializer : Initializer<WorkManager> {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkManagerInitializerEntryPoint {
        fun hiltWorkerFactory(): HiltWorkerFactory
    }
    override fun create(context: Context): WorkManager {
        val appContext = context.applicationContext

        // Fetch the worker factory using the entry point
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            WorkManagerInitializerEntryPoint::class.java
        )
        val workerFactory = entryPoint.hiltWorkerFactory()
        val config = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
        WorkManager.initialize(appContext, config)
        return WorkManager.getInstance(appContext)
    }
    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}