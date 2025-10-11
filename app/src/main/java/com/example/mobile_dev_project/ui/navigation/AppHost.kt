package com.example.mobile_dev_project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mobile_dev_project.ui.screens.*

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = AppScreen.Home.route) {

        composable(AppScreen.Home.route) {
            HomeScreen(onNavigate = { navController.navigate(it) })
        }

        composable(AppScreen.DownloadBook.route) {
            DownloadBookScreen()
        }

//        composable(AppScreen.Reading.route) {
//            ReadingScreen()
//        }
//
//        composable(AppScreen.Search.route) {
//            SearchScreen()
//        }
//
//        composable(AppScreen.TableOfContents.route) {
//            TableOfContentsScreen()
//        }
    }
}