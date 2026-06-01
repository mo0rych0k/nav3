package com.example.smaplenavigation3.modules.auth

import com.example.smaplenavigation3.routing.AuthDestination
import com.example.smaplenavigation3.routing.EntryProviderInstaller
import com.example.smaplenavigation3.routing.Navigator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityRetainedComponent::class)
class AuthModule {
    @IntoSet
    @Provides
    fun provideEntryProviderInstaller(
        navigator: Navigator,
    ): EntryProviderInstaller = {
        entry<AuthDestination> { destination ->
            AuthFlow(
                onAuthCompleted = {
                    navigator.goBack()
                    destination.intended?.let { intended ->
                        navigator.goTo(intended)
                    }
                },
                onCancel = { navigator.goBack() },
            )
        }
    }
}
