package com.example.smaplenavigation3.modules.workmanager.domain.model

import java.util.UUID

data class DynamicWorkerConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val delayMs: Long = 1000L,
    val statuses: List<String> = listOf("INIT", "RUNNING", "COMPLETED")
)
