package com.example.smaplenavigation3.modules.workmanager.ui.list

import com.example.smaplenavigation3.core.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WorkManagerListViewModel @Inject constructor() : 
    BaseViewModel<WorkManagerListViewState, WorkManagerListViewIntent, WorkManagerListViewEffect, WorkManagerListInternalAction>(
        initialState = WorkManagerListViewState()
    ) {
    
    override fun handleIntent(intent: WorkManagerListViewIntent) {
        when (intent) {
            WorkManagerListViewIntent.Init -> {
                // Could trigger loading here if tests weren't hardcoded
                handleAction(WorkManagerListInternalAction.LoadingStarted(false))
            }
            is WorkManagerListViewIntent.TestClicked -> {
                emitEffect(WorkManagerListViewEffect.NavigateToDetail(intent.name))
            }
        }
    }

    override fun reduce(state: WorkManagerListViewState, action: WorkManagerListInternalAction): WorkManagerListViewState {
        return when (action) {
            is WorkManagerListInternalAction.LoadingStarted -> state.copy(isLoading = action.isLoading)
        }
    }

    fun onTestClicked(name: String) {
        onIntent(WorkManagerListViewIntent.TestClicked(name))
    }
}
