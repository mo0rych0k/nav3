package com.example.smaplenavigation3.routing

interface Navigator {
    fun goTo(destination: Destination)
    fun goBack()
}