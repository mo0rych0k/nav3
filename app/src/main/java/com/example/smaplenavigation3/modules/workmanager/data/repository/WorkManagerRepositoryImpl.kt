package com.example.smaplenavigation3.modules.workmanager.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.smaplenavigation3.modules.workmanager.data.works.OneTimeLoadingWork
import com.example.smaplenavigation3.modules.workmanager.data.works.DynamicSimulationWorker
import com.example.smaplenavigation3.modules.workmanager.domain.model.DynamicWorkerConfig
import com.example.smaplenavigation3.modules.workmanager.domain.model.SimulationWorkStatus
import com.example.smaplenavigation3.modules.workmanager.domain.model.WorkStatus
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class WorkManagerRepositoryImpl @Inject constructor(
    private val workManager: WorkManager
) : WorkManagerRepository {

    override fun getWorkStatus(id: String): Flow<WorkStatus> = flow {
        emit(WorkStatus(id, "RUNNING", 10))
        delay(1.seconds)
        emit(WorkStatus(id, "RUNNING", 50))
        delay(1.seconds)
        emit(WorkStatus(id, "SUCCEEDED", 100))
    }

    override suspend fun startWorker(name: String) {
        val uploadWorkRequest: OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<OneTimeLoadingWork>()
                .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName = UNIQUE_WORK_LOADING,
            existingWorkPolicy = ExistingWorkPolicy.KEEP,
            request = uploadWorkRequest
        )
    }

    override suspend fun startDynamicSimulation(
        workers: List<DynamicWorkerConfig>,
        isSequential: Boolean
    ): String {
        val batchId = UUID.randomUUID().toString()
        val batchTag = "SIMULATION_BATCH_$batchId"

        val workRequests = workers.map { config ->
            OneTimeWorkRequestBuilder<DynamicSimulationWorker>()
                .setInputData(
                    workDataOf(
                        DynamicSimulationWorker.KEY_NAME to config.name,
                        DynamicSimulationWorker.KEY_CONFIG_ID to config.id,
                        DynamicSimulationWorker.KEY_DELAY to config.delayMs,
                        DynamicSimulationWorker.KEY_STATUSES to config.statuses.toTypedArray()
                    )
                )
                .addTag(batchTag)
                .addTag("WORKER_CONFIG_${config.id}")
                .build()
        }

        if (isSequential) {
            if (workRequests.isNotEmpty()) {
                var continuation = workManager.beginWith(workRequests.first())
                for (i in 1 until workRequests.size) {
                    continuation = continuation.then(workRequests[i])
                }
                continuation.enqueue()
            }
        } else {
            workManager.enqueue(workRequests)
        }

        return batchTag
    }

    override fun observeWorkByTag(tag: String): Flow<List<WorkInfo>> {
        return workManager.getWorkInfosByTagFlow(tag)
    }
}

private const val UNIQUE_WORK_LOADING = "UNIQUE_WORK_LOADING"
