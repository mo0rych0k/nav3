package com.example.smaplenavigation3.core

interface Reducer<
        State : Reducer.ViewState,
        Intent : Reducer.ViewIntent,
        Event : Reducer.ViewEvent
        > {
    interface ViewState
    interface ViewIntent
    interface ViewEvent

    fun reduce(previousState: State, intent: Intent): Pair<State, Event?>
}