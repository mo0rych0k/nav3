package com.example.smaplenavigation3.modules.workmanager.ui.di

import com.example.smaplenavigation3.modules.workmanager.ui.WorkManagerFlow
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.Navigator
import com.example.smaplenavigation3.routing.WorkManagerDestination
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class WorkManagerUiModule {
    @IntoSet
    @Provides
    fun provideWorkManagerEntry(
        navigator: Navigator,
    ): EntryProviderInstaller = {
        entry<WorkManagerDestination> {
            WorkManagerFlow(
                onCancel = { navigator.goBack() }
            )
        }
    }
}
