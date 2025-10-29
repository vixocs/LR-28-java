package com.example.a26_rpmy

sealed class SealedScreens(val route: String) {
    object Main: SealedScreens(route = "main")
    object Details: SealedScreens(route = "details/{name}/{list}") {
        fun createRout(name: String, list: List<String>) = "details/$name/${list.joinToString(",")}"
    }
}