package com.example.smaplenavigation3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.navigation3.ui.NavDisplay
import com.example.smaplenavigation3.routing.AuthDestination
import com.example.smaplenavigation3.routing.Destination
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.HomeDestination
import com.example.smaplenavigation3.routing.NavigatorBridge
import com.example.smaplenavigation3.routing.NavigatorImpl
import com.example.smaplenavigation3.routing.RequirementDestination
import com.example.smaplenavigation3.ui.theme.SmapleNavigation3Theme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    @Inject
    lateinit var entryProviderScopes: Set<@JvmSuppressWildcards EntryProviderInstaller>

    @Inject
    lateinit var navigatorBridge: NavigatorBridge

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmapleNavigation3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    @Composable
    fun AppNavigation(
        modifier: Modifier = Modifier,
    ) {
        val backStack = rememberNavBackStack<Destination>(HomeDestination)
        val state by mainViewModel.viewState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            mainViewModel.onIntent(MainViewIntent.Init)
        }

        val navigator = remember(backStack) {
            NavigatorImpl(
                backStack = backStack,
                onNavigateToDestination = { requirement ->
                    when(requirement){
                        is RequirementDestination.RequirementLogin -> {
                            AuthDestination(intended = requirement.intended)
                        }
                    }
                },
                isLoggedIn = {state.isLoggedIn},
            )
        }

        LaunchedEffect(navigator) {
            navigatorBridge.attach(navigator)
        }

        NavDisplay(
            backStack = backStack,
            onBack = { navigator.goBack() },
            modifier = modifier,
            entryProvider = entryProvider {
                for (installer in entryProviderScopes) {
                    installer.invoke(this)
                }
            },
        )
    }
}

@Composable
public fun <T: NavKey> rememberNavBackStack(
    vararg elements: T
): NavBackStack<T> {
    return rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = NavKeySerializer())
    ) {
        NavBackStack(*elements)
    }
}
