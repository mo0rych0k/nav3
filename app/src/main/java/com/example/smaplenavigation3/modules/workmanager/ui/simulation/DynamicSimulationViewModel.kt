package com.example.smaplenavigation3.modules.workmanager.ui.simulation

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.modules.workmanager.data.works.DynamicSimulationWorker
import com.example.smaplenavigation3.modules.workmanager.domain.model.DynamicWorkerConfig
import com.example.smaplenavigation3.modules.workmanager.domain.model.SimulationWorkStatus
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DynamicSimulationViewModel @Inject constructor(
    private val repository: WorkManagerRepository
) : BaseViewModel<DynamicSimulationViewState, DynamicSimulationViewIntent, DynamicSimulationViewEffect, DynamicSimulationInternalAction>(
    initialState = DynamicSimulationViewState()
) {
    private var observationJob: Job? = null

    override fun handleIntent(intent: DynamicSimulationViewIntent) {
        when (intent) {
            DynamicSimulationViewIntent.AddWorker -> {
                val currentList = viewState.value.workers.toMutableList()
                val nextChar = ('A'.code + currentList.size).toChar()
                currentList.add(
                    DynamicWorkerConfig(
                        name = "Worker-$nextChar",
                        delayMs = 1000L,
                        statuses = listOf("STEP-1", "STEP-2")
                    )
                )
                handleAction(DynamicSimulationInternalAction.SetWorkers(currentList))
            }
            is DynamicSimulationViewIntent.RemoveWorker -> {
                val currentList = viewState.value.workers.filter { it.id != intent.id }
                handleAction(DynamicSimulationInternalAction.SetWorkers(currentList))
            }
            is DynamicSimulationViewIntent.UpdateWorker -> {
                val currentList = viewState.value.workers.map {
                    if (it.id == intent.id) {
                        it.copy(name = intent.name, delayMs = intent.delayMs, statuses = intent.statuses)
                    } else it
                }
                handleAction(DynamicSimulationInternalAction.SetWorkers(currentList))
            }
            DynamicSimulationViewIntent.ToggleExecutionMode -> {
                handleAction(DynamicSimulationInternalAction.SetExecutionMode(!viewState.value.isSequential))
            }
            DynamicSimulationViewIntent.LaunchSimulation -> {
                viewModelScope.launch {
                    val batchTag = repository.startDynamicSimulation(
                        workers = viewState.value.workers,
                        isSequential = viewState.value.isSequential
                    )
                    handleAction(DynamicSimulationInternalAction.SimulationLaunched(batchTag))

                    // Cancel any previous observation
                    observationJob?.cancel()
                    observationJob = launch {
                        repository.observeWorkByTag(batchTag)
                            .map { workInfos ->
                                workInfos.map { workInfo ->
                                    val progressData = workInfo.progress
                                    val configIdTag = workInfo.tags.firstOrNull { it.startsWith("WORKER_CONFIG_") }
                                    val configId = configIdTag?.removePrefix("WORKER_CONFIG_")
                                        ?: progressData.getString(DynamicSimulationWorker.KEY_PROGRESS_CONFIG_ID)
                                        ?: workInfo.id.toString()

                                    val name = progressData.getString(DynamicSimulationWorker.KEY_PROGRESS_NAME)
                                        ?: "Worker"
                                    val currentStep = progressData.getString(DynamicSimulationWorker.KEY_PROGRESS_STATE)
                                        ?: "PENDING"
                                    val progressPercent = progressData.getInt(DynamicSimulationWorker.KEY_PROGRESS_PERCENT, 0)
                                    val log = progressData.getString(DynamicSimulationWorker.KEY_PROGRESS_LOG)
                                        ?: ""

                                    SimulationWorkStatus(
                                        id = configId,
                                        name = name,
                                        state = workInfo.state.name,
                                        currentStep = currentStep,
                                        progress = progressPercent,
                                        log = log
                                    )
                                }
                            }
                            .collect { statuses ->
                                onIntent(DynamicSimulationViewIntent.UpdateSimulationStatuses(statuses))
                            }
                    }
                }
            }
            DynamicSimulationViewIntent.BackToConfiguration -> {
                observationJob?.cancel()
                observationJob = null
                handleAction(DynamicSimulationInternalAction.ResetToConfiguration)
            }
            is DynamicSimulationViewIntent.UpdateSimulationStatuses -> {
                handleAction(DynamicSimulationInternalAction.UpdateStatuses(intent.statuses))
            }
        }
    }

    override fun reduce(
        state: DynamicSimulationViewState,
        action: DynamicSimulationInternalAction
    ): DynamicSimulationViewState {
        return when (action) {
            is DynamicSimulationInternalAction.SetWorkers -> state.copy(workers = action.workers)
            is DynamicSimulationInternalAction.SetExecutionMode -> state.copy(isSequential = action.isSequential)
            is DynamicSimulationInternalAction.SimulationLaunched -> state.copy(
                batchTag = action.batchTag,
                isConfiguring = false,
                simulationStatuses = emptyList(),
                logs = listOf("Simulation launched! Batch tag: ${action.batchTag}")
            )
            is DynamicSimulationInternalAction.UpdateStatuses -> {
                // Collect logs from progress status changes
                val newLogs = state.logs.toMutableList()
                action.statuses.forEach { status ->
                    if (status.log.isNotEmpty()) {
                        val formattedLog = "[${status.name}] ${status.state}: ${status.log}"
                        if (!newLogs.contains(formattedLog)) {
                            newLogs.add(formattedLog)
                        }
                    }
                }
                state.copy(
                    simulationStatuses = action.statuses,
                    logs = newLogs
                )
            }
            DynamicSimulationInternalAction.ResetToConfiguration -> state.copy(
                isConfiguring = true,
                batchTag = null,
                simulationStatuses = emptyList(),
                logs = emptyList()
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        observationJob?.cancel()
    }
}
