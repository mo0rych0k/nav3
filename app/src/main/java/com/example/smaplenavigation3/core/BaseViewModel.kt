package com.example.smaplenavigation3.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.BuildConfig
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base class for all ViewModels in the MVI architecture.
 *
 * @param S The type of the [ViewState].
 * @param I The type of the [ViewIntent].
 * @param E The type of the [ViewEffect].
 * @param A The type of the [InternalAction].
 */
abstract class BaseViewModel<S : ViewState, I : ViewIntent, E : ViewEffect, A : InternalAction>(
    initialState: S
) : ViewModel() {

    private val _viewState = MutableStateFlow(initialState)

    /** The current state of the UI. This is read-only and always up-to-date. */
    val viewState: StateFlow<S> = _viewState.asStateFlow()

    private val _viewIntent = MutableSharedFlow<I>()

    /** A flow of intents that have been sent to this ViewModel. Useful for logging or analytics. */
    val viewIntent: SharedFlow<I> = _viewIntent.asSharedFlow()

    private val _viewEffect = Channel<E>(capacity = Channel.BUFFERED)

    /** A flow of one-time side effects (e.g., navigation, showing a toast). */
    val viewEffect: Flow<E> = _viewEffect.receiveAsFlow()

    /** Time capsule for debugging state changes. */
    val timeCapsule: TimeCapsule<S> = TimeTravelCapsule { storedState ->
        _viewState.update { storedState }
    }

    init {
        if (BuildConfig.DEBUG) {
            timeCapsule.addState(initialState)
        }
        viewModelScope.launch {
            onPostStart()
        }
    }

    /**
     * Called immediately after the ViewModel is initialized and UI state flow is ready.
     * Can be overridden by subclasses to perform setup logic.
     *
     * Note: Because this is called asynchronously in the coroutine constructor/init block, 
     * subclass properties initialized in their own constructors will be fully available 
     * when this executes.
     */
    protected open fun onPostStart() {}

    /** Entry point for user intents from the UI. */
    fun onIntent(intent: I) {
        logIntent(intent)
        handleIntent(intent)
    }

    protected abstract fun handleIntent(intent: I)

    /**
     * Pure function that takes the current state and an internal action and returns a new state.
     */
    protected abstract fun reduce(state: S, action: A): S

    /** Updates the state by applying an [InternalAction]. The state update is atomic. */
    protected fun handleAction(action: A) {
        _viewState.update { currentState ->
            val newState = reduce(currentState, action)
            if (BuildConfig.DEBUG && newState != currentState) {
                timeCapsule.addState(newState)
            }
            newState
        }
    }

    /** Sends a one-time side effect to the UI. */
    protected fun emitEffect(effect: E) {
        viewModelScope.launch { _viewEffect.send(effect) }
    }

    /**
     * Directly updates the state using a transformation function. Useful for simple state changes
     * that don't require an [InternalAction].
     */
    protected fun updateState(transform: (S) -> S) {
        _viewState.update { currentState ->
            val newState = transform(currentState)
            if (BuildConfig.DEBUG && newState != currentState) {
                timeCapsule.addState(newState)
            }
            newState
        }
    }

    /** Logs an intent for debugging or analytics purposes. */
    protected fun logIntent(intent: I) {
        viewModelScope.launch { _viewIntent.emit(intent) }
    }
}
