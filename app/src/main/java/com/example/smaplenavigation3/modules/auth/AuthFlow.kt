package com.example.smaplenavigation3.modules.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.navigation3.ui.NavDisplay

/**
 * Self-contained auth flow with its own [NavBackStack].
 *
 * The outer [NavDisplay] (in [com.example.smaplenavigation3.MainActivity]) only
 * sees a single [com.example.smaplenavigation3.routing.AuthDestination] entry while
 * navigation inside the flow (Choice → SignIn → ForgotPassword → Register → ConfirmEmail)
 * is fully isolated to this composable.
 *
 * When the inner stack has only one entry, [NavDisplay] disables its own back handler
 * and the system back gesture is naturally forwarded to the outer [NavDisplay],
 * which pops the whole auth case via [onCancel].
 */
@Composable
fun AuthFlow(
    onAuthCompleted: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberAuthBackStack(AuthFlowKey.Choice)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            } else {
                onCancel()
            }
        },
        entryProvider = entryProvider {
            entry<AuthFlowKey.Choice> {
                AuthChoiceScreen(
                    onSignInClicked = { backStack.add(AuthFlowKey.SignIn) },
                    onRegisterClicked = { backStack.add(AuthFlowKey.Register) },
                )
            }

            entry<AuthFlowKey.SignIn> {
                AuthSignInScreen(
                    onSignedIn = onAuthCompleted,
                    onForgotPasswordClicked = {
                        backStack.add(AuthFlowKey.ForgotPassword)
                    },
                )
            }

            entry<AuthFlowKey.ForgotPassword> {
                AuthForgotPasswordScreen(
                    onSubmitted = { backStack.removeLastOrNull() },
                )
            }

            entry<AuthFlowKey.Register> {
                AuthRegisterScreen(
                    onRegistered = { backStack.add(AuthFlowKey.ConfirmEmail) },
                )
            }

            entry<AuthFlowKey.ConfirmEmail> {
                AuthConfirmEmailScreen(
                    onConfirmed = onAuthCompleted,
                )
            }
        },
    )
}

@Composable
private fun rememberAuthBackStack(
    vararg elements: AuthFlowKey,
): NavBackStack<AuthFlowKey> =
    rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = NavKeySerializer()),
    ) {
        NavBackStack(*elements)
    }
