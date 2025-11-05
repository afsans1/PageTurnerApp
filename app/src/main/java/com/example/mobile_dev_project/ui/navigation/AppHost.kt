package com.example.mobile_dev_project.ui.navigation

import android.util.Log
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.mobile_dev_project.data.Book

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

        composable(AppScreen.Reading.route) { backStackEntry ->
            val context = LocalContext.current
            val viewModel: BookViewModel = hiltViewModel()
            val bookId = backStackEntry.arguments?.getString("bookId")?.toIntOrNull()

            if (bookId != null) {
                val bookState = viewModel.getBookById(bookId).collectAsState(initial = null)
                val book = bookState.value
                if (book != null) {
                    Log.d("ReadingScreen", "Book title: ${book.title}")
                    Log.d("ReadingScreen", "Directory path: ${book.localDirectoryPath}")

                    val bookDir = File(book.localDirectoryPath)
                    Log.d("ReadingScreen", "Directory exists: ${bookDir.exists()}")

                    val chaptersDir = File(bookDir, "chapters")
                    Log.d("ReadingScreen", "Chapters dir exists: ${chaptersDir.exists()}")
                    Log.d("ReadingScreen", "Chapter files: ${chaptersDir.listFiles()?.joinToString { it.name }}")

                    ReadingScreen(bookDir = bookDir, onNavigate = { navController.navigate(it) })
                } else {
                    Log.e("ReadingScreen", "Book not found for ID: $bookId")
                }


                if (book != null) {
                    //removing the spaces
                    val safeTitle = book.title.replace(" ", "")
                    val bookDir = File(
                        context.getExternalFilesDir("Download"),
                        "DownloadedFiles/$safeTitle"
                    )
                    Log.d("ReadingScreen", "Resolved bookDir: ${bookDir.absolutePath}")
                    ReadingScreen(bookDir = bookDir, onNavigate = { navController.navigate(it) })
                } else {
                    Log.e("ReadingScreen", "Book not found for ID: $bookId")
                }
            } else {
                Log.e("ReadingScreen", "Invalid bookId in route")
            }
        }


        composable(AppScreen.Search.route) {
            SearchScreen(onNavigate = { navController.navigate(it) })
        }

        composable("table_of_contents/{bookId}") { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")?.toIntOrNull()
            if (bookId != null) {
                TableOfContentsScreen(
                    bookId = bookId,
                    onNavigate = { navController.navigate(it) }
                )
            } else {
                Log.e("TableOfContents", "Invalid bookId in route")
            }
        }
    }
}