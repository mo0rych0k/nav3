package com.example.smaplenavigation3.routing


import android.os.Parcelable
import androidx.navigation3.runtime.NavKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
sealed class Destination(val requiresLogin: Boolean = false) : Parcelable, NavKey

@Serializable
@Parcelize
data object HomeDestination : Destination()

@Serializable
@Parcelize
data class AuthDestination(val intended: Destination?) : Destination()

@Serializable
@Parcelize
data object ProfileDestination : Destination(requiresLogin = true)

@Serializable
@Parcelize
data object SettingsDestination : Destination()


sealed interface RequirementDestination{
    val intended: Destination?
    data class RequirementLogin(override val intended: Destination?) : RequirementDestination
}
