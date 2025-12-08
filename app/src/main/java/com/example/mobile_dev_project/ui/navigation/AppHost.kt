package com.example.mobile_dev_project.ui.navigation

import android.util.Log
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.screens.*
import androidx.compose.ui.platform.LocalContext
import java.io.File
import com.example.mobile_dev_project.data.SearchViewModel

@Composable
fun AppNavHost(
    downloadViewModel: DownloadViewModel,
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier) {
    val context = LocalContext.current

    val bookViewModel : BookViewModel = hiltViewModel()
    val searchViewModel : SearchViewModel = hiltViewModel()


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

                    // Access repository from the ViewModel
                    val chapterRepository = bookViewModel.chapterRepositoryPublic

                    ReadingScreen(
                        chapterFile = chapterFile,
                        chapter = chapter,
                        chapterRepository = chapterRepository,
                        onNavigate = { navController.navigate(it) }
                    )
                } else {
                    MissingSelectionDialog(
                        message = "Please pick a book to access this screen.",
                        onNavigateHome = {
                            navController.navigate(AppScreen.Home.route) {
                                popUpTo(AppScreen.Home.route)
                            }
                        },
                        onDismiss = { navController.popBackStack() }
                    )
                }
            } else {
                MissingSelectionDialog(
                    message = "Please pick a book to access this screen.",
                    onNavigateHome = {
                        navController.navigate(AppScreen.Home.route) {
                            popUpTo(AppScreen.Home.route)
                        }
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }
        }

        composable("reading_search/{chapterId}/{matchIndex}") { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getString("chapterId")?.toIntOrNull()
            val matchIndex = backStackEntry.arguments?.getString("matchIndex")?.toIntOrNull()

            if (chapterId != null && matchIndex != null) {
                val chapterState =
                    bookViewModel.getChapterById(chapterId).collectAsState(initial = null)
                val chapter = chapterState.value

                if (chapter != null) {
                    val chapterFile = File(chapter.url)
                    val chapterRepository = bookViewModel.chapterRepositoryPublic

                    ReadingScreen(
                        chapterFile = chapterFile,
                        chapter = chapter,
                        chapterRepository = chapterRepository,
                        onNavigate = { navController.navigate(it) },
                        matchIndex = matchIndex,
                    )
                } else {
                    MissingSelectionDialog(
                        message = "Please pick a book to access this screen.",
                        onNavigateHome = {
                            navController.navigate(AppScreen.Home.route) {
                                popUpTo(AppScreen.Home.route)
                            }
                        },
                        onDismiss = { navController.popBackStack() }
                    )
                }
            } else {
                MissingSelectionDialog(
                    message = "Please pick a book to access this screen.",
                    onNavigateHome = {
                        navController.navigate(AppScreen.Home.route) {
                            popUpTo(AppScreen.Home.route)
                        }
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }
        }


        composable("search/{chapterId}") { backStackEntry ->

            val chapterId = backStackEntry.arguments?.getString("chapterId")?.toIntOrNull()
                ?: run {
                    MissingSelectionDialog(
                        message = "Please pick a book to access this screen.",
                        onNavigateHome = {
                            navController.navigate(AppScreen.Home.route) {
                                popUpTo(AppScreen.Home.route)
                            }
                        },
                        onDismiss = { navController.popBackStack() }
                    )
                    return@composable
                }

            val chapterState = bookViewModel.getChapterById(chapterId).collectAsState(initial = null)
            val chapter = chapterState.value

            if (chapter != null){
                val bookChapters = bookViewModel.getChaptersForBook(chapter.bookId).collectAsState(initial=null).value

                SearchScreen(
                    chapter = chapter,
                    chapters = bookChapters ?: emptyList(),
                    onNavigate = { navController.navigate(it) },
                    searchViewModel = searchViewModel
                )
            } else {
                MissingSelectionDialog(
                    message = "Please pick a book to access this screen.",
                    onNavigateHome = {
                        navController.navigate(AppScreen.Home.route) {
                            popUpTo(AppScreen.Home.route)
                        }
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }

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
                MissingSelectionDialog(
                    message = "Please pick a book to access this screen.",
                    onNavigateHome = {
                        navController.navigate(AppScreen.Home.route) {
                            popUpTo(AppScreen.Home.route)
                        }
                    },
                    onDismiss = { navController.popBackStack() }
                )
            }
        }

    }
}

