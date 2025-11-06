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

        composable("reading/{chapterId}") { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getString("chapterId")?.toIntOrNull()
            val bookViewModel: BookViewModel = hiltViewModel()

            if (chapterId != null) {
                val chapterState = bookViewModel.getChapterById(chapterId).collectAsState(initial = null)
                val chapter = chapterState.value

                if (chapter != null) {
                    val chapterFile = File(chapter.url) //use url field from Chapter

                    // Access repositories from the ViewModel
                    val bookRepository = bookViewModel.bookRepositoryPublic
                    val chapterRepository = bookViewModel.chapterRepositoryPublic

                    ReadingScreen(
                        chapterFile = chapterFile,
                        bookTitle = "Chapter: ${chapter.title}",
                        chapter = chapter,
                        bookRepository = bookRepository,
                        chapterRepository = chapterRepository,
                        onNavigate = { navController.navigate(it) }
                    )
                }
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

