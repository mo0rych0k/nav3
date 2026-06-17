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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkManagerListScreen(
    onTestClicked: (String) -> Unit,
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
            items(state.tests) { test ->
                Button(
                    onClick = { viewModel.onTestClicked(test) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text(test)
                }
            }
        }
    }
}
