package com.example.smaplenavigation3.modules.workmanager.data.works

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@HiltWorker
class DynamicSimulationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val name = inputData.getString(KEY_NAME) ?: "Worker-${id}"
        val configId = inputData.getString(KEY_CONFIG_ID) ?: ""
        val delayTime = inputData.getLong(KEY_DELAY, 1000L)
        val statuses = inputData.getStringArray(KEY_STATUSES) ?: emptyArray()

        // Read dynamic input passed from a preceding worker (if chained)
        val parentOutput = inputData.getString(KEY_PARENT_OUTPUT)
        val startLog = if (parentOutput != null) {
            "Started with input: $parentOutput"
        } else {
            "Started simulation"
        }

        // Initialize progress
        setProgress(
            workDataOf(
                KEY_PROGRESS_CONFIG_ID to configId,
                KEY_PROGRESS_STATE to "INIT",
                KEY_PROGRESS_PERCENT to 0,
                KEY_PROGRESS_NAME to name,
                KEY_PROGRESS_LOG to startLog
            )
        )
        delay(delayTime.milliseconds)

        statuses.forEachIndexed { index, status ->
            val progressPercent = ((index + 1) * 100) / statuses.size
            setProgress(
                workDataOf(
                    KEY_PROGRESS_CONFIG_ID to configId,
                    KEY_PROGRESS_STATE to status,
                    KEY_PROGRESS_PERCENT to progressPercent,
                    KEY_PROGRESS_NAME to name,
                    KEY_PROGRESS_LOG to "Step completed: $status ($progressPercent%)"
                )
            )
            delay(delayTime.milliseconds)
        }

        // Return output data that subsequent workers in the chain can consume
        val outputMessage = "Result from $name: finished statuses ${statuses.joinToString()}"
        val outputData = workDataOf(
            KEY_PARENT_OUTPUT to outputMessage,
            "last_status" to (statuses.lastOrNull() ?: "SUCCESS")
        )

        return Result.success(outputData)
    }

    companion object {
        const val KEY_NAME = "key_name"
        const val KEY_CONFIG_ID = "key_config_id"
        const val KEY_DELAY = "key_delay"
        const val KEY_STATUSES = "key_statuses"
        const val KEY_PARENT_OUTPUT = "key_parent_output"

        // Keys for progress updates
        const val KEY_PROGRESS_CONFIG_ID = "progress_config_id"
        const val KEY_PROGRESS_STATE = "progress_state"
        const val KEY_PROGRESS_PERCENT = "progress_percent"
        const val KEY_PROGRESS_NAME = "progress_name"
        const val KEY_PROGRESS_LOG = "progress_log"
    }
}
