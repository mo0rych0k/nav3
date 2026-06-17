package com.example.smaplenavigation3.modules.workmanager.ui.list

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class WorkManagerListViewState(
    val tests: List<String> = listOf("Simple Worker", "Periodic Worker", "Expedited Worker"),
    val isLoading: Boolean = false
) : ViewState

sealed interface WorkManagerListViewIntent : ViewIntent {
    data object Init : WorkManagerListViewIntent
    data class TestClicked(val name: String) : WorkManagerListViewIntent
}

sealed interface WorkManagerListViewEffect : ViewEffect {
    data class NavigateToDetail(val id: String) : WorkManagerListViewEffect
}

sealed interface WorkManagerListInternalAction : InternalAction {
    data class LoadingStarted(val isLoading: Boolean) : WorkManagerListInternalAction
}
