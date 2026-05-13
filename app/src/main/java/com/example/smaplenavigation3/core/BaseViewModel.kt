package com.example.smaplenavigation3.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smaplenavigation3.BuildConfig
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


abstract class BaseViewModel
<State : Reducer.ViewState, Intent : Reducer.ViewIntent, Event : Reducer.ViewEvent>(
    initialState: State,
    private val reducer: Reducer<State, Intent, Event>
) : ViewModel() {

    private val _state: MutableStateFlow<State> = MutableStateFlow(initialState)

    val state: StateFlow<State> = _state
        .onStart {
            viewModelScope.launch {
                initialDataLoad()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initialState
        )

    private val _intent: MutableSharedFlow<Intent> = MutableSharedFlow()
    val intent: SharedFlow<Intent>
        get() = _intent.asSharedFlow()

    private val _event = Channel<Event>(capacity = Channel.CONFLATED)
    val event = _event.receiveAsFlow()

    val timeCapsule: TimeCapsule<State> = TimeTravelCapsule { storedState ->
        _state.tryEmit(storedState)
    }

    init {
        timeCapsule.addState(initialState)
    }

    open suspend fun initialDataLoad() {}

    fun sendEvent(event: Event) {
        _event.trySend(event)
    }

    fun sendIntent(intent: Intent) {
        val (newState, _) = reducer.reduce(_state.value, intent)

        val success = _state.tryEmit(newState)

        if (BuildConfig.DEBUG && success) {
            timeCapsule.addState(newState)
        }
    }

    fun sendEventForEffect(intent: Intent) {
        val (newState, event) = reducer.reduce(_state.value, intent)

        val success = _state.tryEmit(newState)

        if (BuildConfig.DEBUG && success) {
            timeCapsule.addState(newState)
        }

        event?.let {
            sendEvent(it)
        }
    }
}
