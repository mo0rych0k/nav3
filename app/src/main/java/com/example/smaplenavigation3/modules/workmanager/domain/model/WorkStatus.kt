package com.example.smaplenavigation3.modules.workmanager.domain.model

data class WorkStatus(
    val id: String,
    val state: String,
    val progress: Int = 0
)
