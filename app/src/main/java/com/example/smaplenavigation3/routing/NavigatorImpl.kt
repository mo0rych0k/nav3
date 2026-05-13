package com.example.smaplenavigation3.routing

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack

class NavigatorImpl(
    private val backStack: NavBackStack<Destination>,
    private val onNavigateToDestination: (requirement: RequirementDestination) -> Destination,
    private val isLoggedIn: () -> Boolean
) : Navigator {

    override fun goTo(destination: Destination) {
        if (destination.requiresLogin && !isLoggedIn()) {
            val requirementDestination =
                onNavigateToDestination(
                    /*requirement*/
                    RequirementDestination.RequirementLogin(destination)
                )
            backStack.add(requirementDestination)
        } else {
            backStack.add(destination)
        }
    }

    override fun goBack() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }
}
