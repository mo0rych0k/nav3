package com.example.smaplenavigation3.modules.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.Navigator
import com.example.smaplenavigation3.routing.ProfileDestination
import com.example.smaplenavigation3.utils.rememberFlowWithLifecycle
import com.example.smaplenavigation3.modules.analytics.AnalyticManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class ProfileModule {
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<ProfileDestination> {
            ProfileScreen(navigator = navigator)
        }
    }
}

@Composable
private fun ProfileScreen(
    navigator: Navigator,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val effects = rememberFlowWithLifecycle(viewModel.viewEffect)

    LaunchedEffect(Unit) {
        viewModel.onIntent(ProfileViewIntent.Init)
    }

    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                ProfileViewEffect.NavigateBackAfterSignOut -> navigator.goBack()
            }
        }
    }
    val profileColor = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(profileColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Профіль",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = if (state.isLoggedIn) "Залогінений" else "Не залогінений",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("profile_back_click")
                navigator.goBack()
            },
        ) {
            Text("Назад")
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("profile_sign_out_click")
                viewModel.signOut()
            },
        ) {
            Text("Вийти")
        }
    }
}
