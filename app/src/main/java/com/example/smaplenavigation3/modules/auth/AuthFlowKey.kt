package com.example.smaplenavigation3.modules.auth

import android.os.Parcelable
import androidx.navigation3.runtime.NavKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * NavKeys for the isolated auth flow's own NavBackStack.
 * These are intentionally separate from top-level [com.example.smaplenavigation3.routing.Destination]s
 * so that the auth flow is fully encapsulated and cannot leak into the main back stack.
 */
@Serializable
sealed class AuthFlowKey : Parcelable, NavKey {

    @Serializable
    @Parcelize
    data object Choice : AuthFlowKey()

    @Serializable
    @Parcelize
    data object SignIn : AuthFlowKey()

    @Serializable
    @Parcelize
    data object ForgotPassword : AuthFlowKey()

    @Serializable
    @Parcelize
    data object Register : AuthFlowKey()

    @Serializable
    @Parcelize
    data object ConfirmEmail : AuthFlowKey()
}
