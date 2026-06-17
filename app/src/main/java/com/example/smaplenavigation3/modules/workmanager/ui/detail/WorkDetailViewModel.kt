package com.example.smaplenavigation3.modules.workmanager.ui.detail

import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.core.BaseViewModel
import com.example.smaplenavigation3.modules.workmanager.domain.repository.WorkManagerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkDetailViewModel @Inject constructor(
    private val repository: WorkManagerRepository
) : BaseViewModel<WorkDetailViewState, WorkDetailViewIntent, WorkDetailViewEffect, WorkDetailInternalAction>(
    initialState = WorkDetailViewState()
) {
    override fun handleIntent(intent: WorkDetailViewIntent) {
        when (intent) {
            is WorkDetailViewIntent.StartObservation -> {
                handleAction(WorkDetailInternalAction.SetTestId(intent.id))
                viewModelScope.launch {
                    repository.getWorkStatus(intent.id).collect { status ->
                        handleAction(WorkDetailInternalAction.UpdateStatus(status.state, status.progress))
                    }
                }
            }
        }
    }

    override fun reduce(state: WorkDetailViewState, action: WorkDetailInternalAction): WorkDetailViewState {
        return when (action) {
            is WorkDetailInternalAction.UpdateStatus -> state.copy(
                status = action.status,
                progress = action.progress
            )
            is WorkDetailInternalAction.SetTestId -> state.copy(testId = action.id)
        }
    }

    fun observeWork(id: String) {
        onIntent(WorkDetailViewIntent.StartObservation(id))
    }
}
