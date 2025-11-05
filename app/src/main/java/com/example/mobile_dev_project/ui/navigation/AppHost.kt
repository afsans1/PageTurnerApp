package com.example.mobile_dev_project.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.screens.*
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
fun AppNavHost(
    downloadViewModel: DownloadViewModel,
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier) {
    val context = LocalContext.current

    val bookViewModel : BookViewModel = hiltViewModel()


    NavHost(
        navController = navController,
        startDestination = AppScreen.Home.route,
        modifier = modifier
    ) {

        composable(AppScreen.Home.route) {
            HomeScreen(onNavigate = {
                navController.navigate(it) },
                downloadViewModel = downloadViewModel,
                widthSizeClass = widthSizeClass)
        }

        composable(AppScreen.DownloadBook.route) {
            DownloadBookScreen(bookViewModel, onNavigate = { navController.navigate(it) }, downloadViewModel)
        }

        composable(AppScreen.Reading.route) {
            val bookName = "TheGreatGatsby"
            val bookDir = File(context.getExternalFilesDir("Download"), "DownloadedFiles/$bookName")
            ReadingScreen(
                bookDir = bookDir,
                onNavigate = { navController.navigate(it) }
            )
        }

        composable(AppScreen.Search.route) {
            SearchScreen(onNavigate = { navController.navigate(it) })
        }

        composable(AppScreen.TableOfContents.route) {
            TableOfContentsScreen(onNavigate = { navController.navigate(it) })
        }
    }
}