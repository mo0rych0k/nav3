package com.example.smaplenavigation3.modules.settings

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.Navigator
import com.example.smaplenavigation3.routing.SettingsDestination
import com.example.smaplenavigation3.modules.analytics.AnalyticManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class SettingsModule {
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(navigator: Navigator): EntryProviderInstaller = {
        entry<SettingsDestination> {
            SettingsScreen(onBack = { navigator.goBack() })
        }
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val surface = MaterialTheme.colorScheme.secondaryContainer
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = "Налаштування",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = dropUnlessResumed {
                AnalyticManager.trackEvent("settings_back_click")
                onBack()
            },
        ) {
            Text("Назад")
        }
    }
}
