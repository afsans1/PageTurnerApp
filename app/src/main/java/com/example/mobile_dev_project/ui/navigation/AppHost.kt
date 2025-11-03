package com.example.mobile_dev_project.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.MobileDevProjectApp
import com.example.mobile_dev_project.ui.screens.*

@Composable
fun AppNavHost(
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier) {

    // Instantiate all view models using dependency injection
    val bookViewModel: BookViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as MobileDevProjectApp
                val repository = app.container.bookRepository
                BookViewModel(repository)
            }
        }
    )

    val downloadViewModel: DownloadViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MobileDevProjectApp
                // Get repository object from application container
                val repository = app.container.fileRepository
                DownloadViewModel(repository)
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = AppScreen.Home.route,
        modifier = modifier
    ) {

        composable(AppScreen.Home.route) {
            HomeScreen(onNavigate = {
                navController.navigate(it) },
                bookViewModel = bookViewModel,
                downloadViewModel = downloadViewModel,
                widthSizeClass = widthSizeClass)
        }

        composable(AppScreen.DownloadBook.route) {
            DownloadBookScreen(bookViewModel, onNavigate = { navController.navigate(it) }, downloadViewModel= downloadViewModel)
        }

        composable(AppScreen.Reading.route) {
            ReadingScreen(onNavigate = { navController.navigate(it) })
        }

        composable(AppScreen.Search.route) {
            SearchScreen(onNavigate = { navController.navigate(it) })
        }

        composable(AppScreen.TableOfContents.route) {
            TableOfContentsScreen(onNavigate = { navController.navigate(it) })
        }
    }
}

