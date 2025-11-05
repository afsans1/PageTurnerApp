package com.example.mobile_dev_project.ui.navigation

import android.util.Log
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
            val bookTitle = it.arguments?.getString("bookTitle")
            //removing the spaces in the title to get the correct directory
            val noSpaces = bookTitle?.replace(" ", "")
            Log.d("ReadingScreen", "Loading book: $noSpaces")
            if (noSpaces != null) {
                val bookDir = File(context.getExternalFilesDir("Download"), "DownloadedFiles/$noSpaces")
                Log.d("ReadingScreen", "Book directory path: ${bookDir.absolutePath}")
                ReadingScreen(bookDir = bookDir, onNavigate = { navController.navigate(it) })
            }
        }


        composable(AppScreen.Search.route) {
            SearchScreen(onNavigate = { navController.navigate(it) })
        }

        composable(AppScreen.TableOfContents.route) {
            TableOfContentsScreen(onNavigate = { navController.navigate(it) })
        }
    }
}