package com.example.smaplenavigation3.core

/**
 * Represents the state of the UI.
 */
interface ViewState

/**
 * Represents the user's intent or action from the UI.
 */
interface ViewIntent

/**
 * Represents a one-time side effect (e.g., navigation, showing a toast).
 */
interface ViewEffect

/**
 * Represents an internal action that results from business logic and triggers a state update.
 */
interface InternalAction
