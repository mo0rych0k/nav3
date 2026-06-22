package com.example.smaplenavigation3.modules.workmanager.ui.simulation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smaplenavigation3.modules.workmanager.domain.model.DynamicWorkerConfig
import com.example.smaplenavigation3.modules.workmanager.domain.model.SimulationWorkStatus
import com.example.smaplenavigation3.modules.analytics.AnalyticManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicSimulationScreen(
    onBack: () -> Unit,
    viewModel: DynamicSimulationViewModel = hiltViewModel()
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dynamic Worker Simulation") },
                navigationIcon = {
                    IconButton(onClick = {
                        AnalyticManager.trackEvent("workmanager_back_click")
                        if (!state.isConfiguring) {
                            viewModel.onIntent(DynamicSimulationViewIntent.BackToConfiguration)
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isConfiguring) {
            ConfigurationLayout(
                state = state,
                onAddWorker = { viewModel.onIntent(DynamicSimulationViewIntent.AddWorker) },
                onRemoveWorker = { id -> viewModel.onIntent(DynamicSimulationViewIntent.RemoveWorker(id)) },
                onUpdateWorker = { id, name, delayMs, statuses ->
                    viewModel.onIntent(DynamicSimulationViewIntent.UpdateWorker(id, name, delayMs, statuses))
                },
                onToggleMode = { viewModel.onIntent(DynamicSimulationViewIntent.ToggleExecutionMode) },
                onLaunch = { viewModel.onIntent(DynamicSimulationViewIntent.LaunchSimulation) },
                modifier = Modifier.padding(padding)
            )
        } else {
            MonitoringLayout(
                state = state,
                onBackToConfig = { viewModel.onIntent(DynamicSimulationViewIntent.BackToConfiguration) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
fun ConfigurationLayout(
    state: DynamicSimulationViewState,
    onAddWorker: () -> Unit,
    onRemoveWorker: (String) -> Unit,
    onUpdateWorker: (String, String, Long, List<String>) -> Unit,
    onToggleMode: () -> Unit,
    onLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Mode Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.isSequential) "Sequential Chain Mode" else "Parallel Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = if (state.isSequential) {
                            "Workers will execute one by one (A -> B -> C), passing results downstream."
                        } else {
                            "Workers will execute concurrently at the same time."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
                Switch(
                    checked = state.isSequential,
                    onCheckedChange = {
                        AnalyticManager.trackEvent("workmanager_toggle_mode")
                        onToggleMode()
                    }
                )
            }
        }

        // List of configured workers
        Text(
            text = "Configure Workers",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.workers, key = { it.id }) { worker ->
                WorkerConfigItem(
                    worker = worker,
                    onUpdate = { name, delayMs, statuses ->
                        onUpdateWorker(worker.id, name, delayMs, statuses)
                    },
                    onRemove = { onRemoveWorker(worker.id) }
                )
            }

            item {
                Button(
                    onClick = {
                        AnalyticManager.trackEvent("workmanager_add_worker_click")
                        onAddWorker()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outlineVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Worker")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Simulation Worker")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                AnalyticManager.trackEvent("workmanager_launch_simulation_click")
                onLaunch()
            },
            enabled = state.workers.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Launch Simulation", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerConfigItem(
    worker: DynamicWorkerConfig,
    onUpdate: (String, Long, List<String>) -> Unit,
    onRemove: () -> Unit
) {
    var name by remember(worker.id) { mutableStateOf(worker.name) }
    var delayText by remember(worker.id) { mutableStateOf(worker.delayMs.toString()) }
    var statusesText by remember(worker.id) { mutableStateOf(worker.statuses.joinToString(", ")) }

    fun notifyUpdate() {
        val delay = delayText.toLongOrNull() ?: 1000L
        val list = statusesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        onUpdate(name, delay, list)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Worker Configuration", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = {
                    AnalyticManager.trackEvent("workmanager_remove_worker_click")
                    onRemove()
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; notifyUpdate() },
                label = { Text("Worker Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = delayText,
                    onValueChange = { delayText = it; notifyUpdate() },
                    label = { Text("Delay (ms)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = statusesText,
                    onValueChange = { statusesText = it; notifyUpdate() },
                    label = { Text("Statuses (comma-separated)") },
                    modifier = Modifier.weight(2f),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun MonitoringLayout(
    state: DynamicSimulationViewState,
    onBackToConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Active Simulation Dashboard",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Mode: ${if (state.isSequential) "Sequential (Chained)" else "Parallel Execution"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // List of executing/completed workers
        LazyColumn(
            modifier = Modifier.weight(1.2f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Merge original configs to match live simulation statuses
            val mergedList = state.workers.map { config ->
                val status = state.simulationStatuses.firstOrNull { it.name == config.name }
                config to status
            }

            items(mergedList) { (config, status) ->
                WorkerProgressItem(config = config, status = status)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logs terminal panel
        Text("Simulation Console Logs", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.8f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
                .padding(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                reverseLayout = true
            ) {
                items(state.logs.reversed()) { log ->
                    Text(
                        text = log,
                        color = Color.Green,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                AnalyticManager.trackEvent("workmanager_stop_simulation_click")
                onBackToConfig()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Stop & Configure New Simulation")
        }
    }
}

@Composable
fun WorkerProgressItem(
    config: DynamicWorkerConfig,
    status: SimulationWorkStatus?
) {
    val stateLabel = status?.state ?: "ENQUEUED"
    val progressFloat = (status?.progress ?: 0) / 100f

    val badgeColor = when (stateLabel) {
        "RUNNING" -> MaterialTheme.colorScheme.primaryContainer
        "SUCCEEDED" -> Color(0xFFD4EDDA)
        "FAILED" -> Color(0xFFF8D7DA)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val badgeTextColor = when (stateLabel) {
        "RUNNING" -> MaterialTheme.colorScheme.onPrimaryContainer
        "SUCCEEDED" -> Color(0xFF155724)
        "FAILED" -> Color(0xFF721C24)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = config.name, style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (status != null) {
                Text(
                    text = "Current Step: ${status.currentStep}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progressFloat },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${status.progress}%",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.End)
                )
            } else {
                Text(
                    text = "Waiting for execution...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}
