package com.example.smaplenavigation3.routing

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
abstract class NavigationBindingModule {

    @Binds
    abstract fun bindNavigator(bridge: NavigatorBridge): Navigator
}
