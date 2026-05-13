package com.example.smaplenavigation3.routing

import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class NavigatorBridge @Inject constructor() : Navigator {

    private var impl: NavigatorImpl? = null

    fun attach(navigator: NavigatorImpl) {
        impl = navigator
    }

    override fun goTo(destination: Destination) {
        impl?.goTo(destination) ?: error("Navigator is not attached yet")
    }

    override fun goBack() {
        impl?.goBack() ?: error("Navigator is not attached yet")
    }
}
