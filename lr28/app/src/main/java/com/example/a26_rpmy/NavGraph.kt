package com.example.a26_rpmy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier
){
    NavHost(
        navController = navController,
        startDestination = SealedScreens.Main.route,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ){
        composable(SealedScreens.Main.route){
            MainScreen(navController)
        }
        composable(
            route = SealedScreens.Details.route,
            arguments = listOf(
                navArgument("name"){ type = NavType.StringType },
                navArgument("list"){ type = NavType.StringType }
            )
        ){ backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val listString = backStackEntry.arguments?.getString("list") ?: ""
            val list = if (listString.isNotEmpty()) {
                listString.split(",")
            } else {
                emptyList()
            }
            ItemInfo(navController, name, ArrayList(list))
        }
    }
}