package com.example.smaplenavigation3.modules.workmanager.domain.repository

import androidx.work.WorkInfo
import com.example.smaplenavigation3.modules.workmanager.domain.model.DynamicWorkerConfig
import com.example.smaplenavigation3.modules.workmanager.domain.model.WorkStatus
import kotlinx.coroutines.flow.Flow

interface WorkManagerRepository {
    fun getWorkStatus(id: String): Flow<WorkStatus>
    suspend fun startWorker(name: String)
    suspend fun startDynamicSimulation(workers: List<DynamicWorkerConfig>, isSequential: Boolean): String
    fun observeWorkByTag(tag: String): Flow<List<WorkInfo>>
}
