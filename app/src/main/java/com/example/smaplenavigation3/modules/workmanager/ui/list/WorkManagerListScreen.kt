package com.example.smaplenavigation3.modules.workmanager.ui.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smaplenavigation3.utils.rememberFlowWithLifecycle
import com.example.smaplenavigation3.modules.analytics.AnalyticManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkManagerListScreen(
    onTestClicked: (String) -> Unit,
    onDynamicSimulationClicked: () -> Unit,
    viewModel: WorkManagerListViewModel = hiltViewModel()
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val effects = rememberFlowWithLifecycle(viewModel.viewEffect)

    LaunchedEffect(Unit) {
        viewModel.onIntent(WorkManagerListViewIntent.Init)
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is WorkManagerListViewEffect.NavigateToDetail -> onTestClicked(effect.id)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("WorkManager Tests") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            item {
                Card(
                    onClick = {
                        AnalyticManager.trackEvent("workmanager_list_dynamic_simulation_click")
                        onDynamicSimulationClicked()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Dynamic Worker Simulation",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Configure custom background workers (delays, custom sequential states) and execute them sequentially or in parallel.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }

            items(state.tests) { test ->
                Button(
                    onClick = {
                        AnalyticManager.trackEvent("workmanager_list_test_click")
                        viewModel.onTestClicked(test)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(test)
                }
            }
        }
    }
}
