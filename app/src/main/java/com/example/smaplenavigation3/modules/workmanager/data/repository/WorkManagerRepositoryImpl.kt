package com.example.smaplenavigation3.modules.workmanager.data.repository

import com.example.smaplenavigation3.modules.workmanager.domain.model.WorkStatus
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class WorkManagerRepositoryImpl @Inject constructor() : WorkManagerRepository {
    override fun getWorkStatus(id: String): Flow<WorkStatus> = flow {
        emit(WorkStatus(id, "RUNNING", 10))
        delay(1000)
        emit(WorkStatus(id, "RUNNING", 50))
        delay(1000)
        emit(WorkStatus(id, "SUCCEEDED", 100))
    }

    override fun startWorker(name: String) {
        // Implementation for WorkManager will go here
    }
}
