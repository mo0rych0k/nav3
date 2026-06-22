package com.example.smaplenavigation3.modules.workmanager.data.works

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds

@HiltWorker
class OneTimeLoadingWork(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        inputData.keyValueMap
        for (i in 1..5) {
            delay(1.seconds)
            setProgressAsync(workDataOf("progress" to i * 20)) // Update progress
        }

        return Result.success(workDataOf("result" to "Work Completed")) // Return result data
    }
}