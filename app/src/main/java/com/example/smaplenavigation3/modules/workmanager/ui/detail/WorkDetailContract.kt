package com.example.smaplenavigation3.modules.workmanager.ui.detail

import androidx.compose.runtime.Immutable
import com.example.smaplenavigation3.core.InternalAction
import com.example.smaplenavigation3.core.ViewEffect
import com.example.smaplenavigation3.core.ViewIntent
import com.example.smaplenavigation3.core.ViewState

@Immutable
data class WorkDetailViewState(
    val testId: String = "",
    val status: String = "Unknown",
    val progress: Int = 0
) : ViewState

sealed interface WorkDetailViewIntent : ViewIntent {
    data class StartObservation(val id: String) : WorkDetailViewIntent
}

sealed interface WorkDetailViewEffect : ViewEffect

sealed interface WorkDetailInternalAction : InternalAction {
    data class UpdateStatus(val status: String, val progress: Int) : WorkDetailInternalAction
    data class SetTestId(val id: String) : WorkDetailInternalAction
}
