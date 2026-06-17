package com.example.smaplenavigation3.modules.workmanager.data.repository

import com.example.smaplenavigation3.modules.workmanager.domain.model.WorkStatus
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class WorkManagerRepositoryImpl @Inject constructor() : WorkManagerRepository {
    override fun getWorkStatus(id: String): Flow<WorkStatus> = flow {
        emit(WorkStatus(id, "RUNNING", 10))
        delay(1.seconds)
        emit(WorkStatus(id, "RUNNING", 50))
        delay(1.seconds)
        emit(WorkStatus(id, "SUCCEEDED", 100))
    }

    override suspend fun startWorker(name: String) {
        // Implementation for WorkManager will go here
    }
}
