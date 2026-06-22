package com.example.smaplenavigation3.modules.workmanager.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface WorkManagerFlowKey : NavKey {
    @Serializable
    data object List : WorkManagerFlowKey

    @Serializable
    data class Detail(val id: String) : WorkManagerFlowKey

    @Serializable
    data object DynamicSimulation : WorkManagerFlowKey
}
