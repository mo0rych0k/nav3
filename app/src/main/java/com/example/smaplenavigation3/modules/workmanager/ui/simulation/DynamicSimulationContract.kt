package com.example.smaplenavigation3.modules.workmanager.ui.simulation

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState
import com.example.smaplenavigation3.modules.workmanager.domain.model.DynamicWorkerConfig
import com.example.smaplenavigation3.modules.workmanager.domain.model.SimulationWorkStatus

@Immutable
data class DynamicSimulationViewState(
    val workers: List<DynamicWorkerConfig> = listOf(
        DynamicWorkerConfig(name = "Worker-A", delayMs = 1500L, statuses = listOf("FETCHING", "SAVING")),
        DynamicWorkerConfig(name = "Worker-B", delayMs = 1000L, statuses = listOf("PROCESSING", "CACHING"))
    ),
    val isSequential: Boolean = false,
    val batchTag: String? = null,
    val simulationStatuses: List<SimulationWorkStatus> = emptyList(),
    val logs: List<String> = emptyList(),
    val isConfiguring: Boolean = true
) : ViewState

sealed interface DynamicSimulationViewIntent : ViewIntent {
    data object AddWorker : DynamicSimulationViewIntent
    data class RemoveWorker(val id: String) : DynamicSimulationViewIntent
    data class UpdateWorker(
        val id: String,
        val name: String,
        val delayMs: Long,
        val statuses: List<String>
    ) : DynamicSimulationViewIntent
    data object ToggleExecutionMode : DynamicSimulationViewIntent
    data object LaunchSimulation : DynamicSimulationViewIntent
    data object BackToConfiguration : DynamicSimulationViewIntent
    data class UpdateSimulationStatuses(val statuses: List<SimulationWorkStatus>) : DynamicSimulationViewIntent
}

sealed interface DynamicSimulationViewEffect : ViewEffect

sealed interface DynamicSimulationInternalAction : InternalAction {
    data class SetWorkers(val workers: List<DynamicWorkerConfig>) : DynamicSimulationInternalAction
    data class SetExecutionMode(val isSequential: Boolean) : DynamicSimulationInternalAction
    data class SimulationLaunched(val batchTag: String) : DynamicSimulationInternalAction
    data class UpdateStatuses(val statuses: List<SimulationWorkStatus>) : DynamicSimulationInternalAction
    data object ResetToConfiguration : DynamicSimulationInternalAction
}
