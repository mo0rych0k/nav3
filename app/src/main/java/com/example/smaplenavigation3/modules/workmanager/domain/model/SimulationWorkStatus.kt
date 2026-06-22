package com.example.smaplenavigation3.modules.workmanager.domain.model

data class SimulationWorkStatus(
    val id: String,
    val name: String,
    val state: String,
    val currentStep: String,
    val progress: Int,
    val log: String
)
