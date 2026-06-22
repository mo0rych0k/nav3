package com.example.smaplenavigation3.modules.workmanager.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.navigation3.ui.NavDisplay
import com.example.smaplenavigation3.modules.workmanager.ui.list.WorkManagerListScreen
import com.example.smaplenavigation3.modules.workmanager.ui.detail.WorkDetailScreen
import com.example.smaplenavigation3.modules.workmanager.ui.simulation.DynamicSimulationScreen

@Composable
fun WorkManagerFlow(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberWorkBackStack(WorkManagerFlowKey.List)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = {
            if (backStack.size > 1) backStack.removeLastOrNull() else onCancel()
        },
        entryProvider = entryProvider {
            entry<WorkManagerFlowKey.List> {
                WorkManagerListScreen(
                    onTestClicked = { id -> backStack.add(WorkManagerFlowKey.Detail(id)) },
                    onDynamicSimulationClicked = { backStack.add(WorkManagerFlowKey.DynamicSimulation) }
                )
            }

            entry<WorkManagerFlowKey.Detail> { key ->
                WorkDetailScreen(testId = key.id)
            }

            entry<WorkManagerFlowKey.DynamicSimulation> {
                DynamicSimulationScreen(
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}

@Composable
private fun rememberWorkBackStack(
    vararg elements: WorkManagerFlowKey,
): NavBackStack<WorkManagerFlowKey> =
    rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = NavKeySerializer<WorkManagerFlowKey>()),
    ) {
        NavBackStack(*elements)
    }
