package com.example.cacaotesouro.navigation

sealed class AppRoutes(val route: String) {
    object Home : AppRoutes("home")
    object Clue1 : AppRoutes("clue1")
    object Clue2 : AppRoutes("clue2")
    object Clue3 : AppRoutes("clue3")
    object Treasure : AppRoutes("treasure")
}

