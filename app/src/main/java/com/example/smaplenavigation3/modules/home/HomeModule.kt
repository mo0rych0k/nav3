package com.example.smaplenavigation3.modules.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.smaplenavigation3.routing.AuthDestination
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.HomeDestination
import com.example.smaplenavigation3.routing.Navigator
import com.example.smaplenavigation3.routing.ProfileDestination
import com.example.smaplenavigation3.routing.SettingsDestination
import com.example.smaplenavigation3.utils.rememberFlowWithLifecycle
import com.example.smaplenavigation3.modules.analytics.AnalyticManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class HomeModule {
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(
        navigator: Navigator,
    ): EntryProviderInstaller = {
        entry<HomeDestination> {
            HomeScreen(
                navigator = navigator,
            )
        }
    }
}

private data class HomeMenuItem(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
private fun HomeScreen(
    navigator: Navigator,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val effects = rememberFlowWithLifecycle(viewModel.viewEffect)

    LaunchedEffect(Unit) {
        viewModel.onIntent(HomeViewIntent.Init)
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                HomeViewEffect.NavigateToProfile ->
                    navigator.goTo(ProfileDestination)

                HomeViewEffect.RequestAuthForProfile ->
                    navigator.goTo(ProfileDestination)

                HomeViewEffect.NavigateToSettings ->
                    navigator.goTo(SettingsDestination)

                HomeViewEffect.NavigateToAuth ->
                    navigator.goTo(AuthDestination(intended = null))

                HomeViewEffect.NavigateToWorkManager ->
                    navigator.goTo(com.example.smaplenavigation3.routing.WorkManagerDestination)
            }
        }
    }

    val menuItems = listOf(
        HomeMenuItem(
            label = "Профіль",
            onClick = {
                AnalyticManager.trackEvent("home_profile_click")
                viewModel.onIntent(HomeViewIntent.ProfileClicked)
            },
        ),
        HomeMenuItem(
            label = "Налаштування",
            onClick = {
                AnalyticManager.trackEvent("home_settings_click")
                viewModel.onIntent(HomeViewIntent.SettingsClicked)
            },
        ),
        HomeMenuItem(
            label = "Авторизація",
            onClick = {
                AnalyticManager.trackEvent("home_auth_click")
                viewModel.onIntent(HomeViewIntent.AuthScreenClicked)
            },
        ),
        HomeMenuItem(
            label = "WorkManager",
            onClick = {
                AnalyticManager.trackEvent("home_workmanager_click")
                viewModel.onIntent(HomeViewIntent.WorkManagerClicked)
            },
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = state.screenTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = if (state.isLoggedIn) "Статус: залогінений" else "Статус: не залогінений",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Оберіть екран",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(menuItems, key = { it.label }) { item ->
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = dropUnlessResumed(block = item.onClick),
                ) {
                    Text(item.label)
                }
            }
        }
    }
}
