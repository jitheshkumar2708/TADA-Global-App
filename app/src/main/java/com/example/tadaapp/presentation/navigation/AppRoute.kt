package com.example.tadaapp.presentation.navigation

sealed class AppRoute(val route: String) {
    object Booking : AppRoute("booking")
}