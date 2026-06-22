package com.example.smaplenavigation3.modules.workmanager.domain.model

import kotlin.time.Duration

data class WorkConfigData(
    val name: String,
    val durationProgressStep: Duration,
    val resultsList: List<WorkResultConfigData>,
)

sealed interface WorkResultConfigData{
    data class Success(val result: String): WorkResultConfigData
    data class Failure(val error: String): WorkResultConfigData
    data object Retry: WorkResultConfigData
}