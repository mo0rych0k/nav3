package com.example.smaplenavigation3.routing

import androidx.navigation3.runtime.NavBackStack
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class NavigatorImplTest {

    @Test
    fun goTo_publicDestination_addsToBackStack() {
        // Arrange
        val backStack = NavBackStack<Destination>(HomeDestination)
        val navigator = NavigatorImpl(
            backStack = backStack,
            onNavigateToDestination = {
                fail("Should not be called for public destination")
                HomeDestination
            },
            isLoggedIn = { false }
        )

        // Act
        navigator.goTo(SettingsDestination)

        // Assert
        assertEquals(2, backStack.size)
    }

    @Test
    fun goTo_protectedDestination_whenLoggedIn_addsToBackStack() {
        // Arrange
        val backStack = NavBackStack<Destination>(HomeDestination)
        val navigator = NavigatorImpl(
            backStack = backStack,
            onNavigateToDestination = {
                fail("Should not be called when logged in")
                HomeDestination
            },
            isLoggedIn = { true }
        )

        // Act
        navigator.goTo(ProfileDestination)

        // Assert
        assertEquals(2, backStack.size)
    }

    @Test
    fun goTo_protectedDestination_whenLoggedOut_redirectsToAuth() {
        // Arrange
        val backStack = NavBackStack<Destination>(HomeDestination)
        val navigator = NavigatorImpl(
            backStack = backStack,
            onNavigateToDestination = { requirement ->
                assertEquals(RequirementDestination.RequirementLogin(ProfileDestination), requirement)
                AuthDestination(intended = requirement.intended)
            },
            isLoggedIn = { false }
        )

        // Act
        navigator.goTo(ProfileDestination)

        // Assert
        assertEquals(2, backStack.size)
    }

    @Test
    fun goBack_whenHasMultipleEntries_removesLast() {
        // Arrange
        val backStack = NavBackStack<Destination>(HomeDestination)
        val navigator = NavigatorImpl(
            backStack = backStack,
            onNavigateToDestination = {
                fail("Should not be called")
                HomeDestination
            },
            isLoggedIn = { true }
        )
        navigator.goTo(SettingsDestination)
        assertEquals(2, backStack.size)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(1, backStack.size)
    }

    @Test
    fun goBack_whenHasSingleEntry_doesNotRemoveLast() {
        // Arrange
        val backStack = NavBackStack<Destination>(HomeDestination)
        val navigator = NavigatorImpl(
            backStack = backStack,
            onNavigateToDestination = {
                fail("Should not be called")
                HomeDestination
            },
            isLoggedIn = { true }
        )
        assertEquals(1, backStack.size)

        // Act
        navigator.goBack()

        // Assert
        assertEquals(1, backStack.size)
    }
}
