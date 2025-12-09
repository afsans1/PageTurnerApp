package com.example.mobile_dev_project.ui.navigation

import android.util.Log
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.screens.*
import androidx.compose.ui.platform.LocalContext
import java.io.File
import com.example.mobile_dev_project.data.SearchViewModel
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.res.stringResource
import com.example.mobile_dev_project.R
import kotlinx.coroutines.flow.first
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment

// Shared state for immersive mode
object ImmersiveModeState {
    var isImmersiveMode = mutableStateOf(false)
}

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val routePrefix: String,
    val selected: Boolean,
    val onClick: () -> Unit
)

private fun buildNavItems(
    homeLabel: String,
    downloadLabel: String,
    readingLabel: String,
    tocLabel: String,
    onHome: () -> Unit,
    onDownload: () -> Unit,
    onToc: () -> Unit,
    onReading: () -> Unit,
    currentRoute: String?
): List<NavItem> {
    return listOf(
        NavItem(
            label = homeLabel,
            icon = Icons.Filled.Home,
            routePrefix = AppScreen.Home.route,
            selected = currentRoute?.startsWith(AppScreen.Home.route) == true,
            onClick = onHome
        ),
        NavItem(
            label = downloadLabel,
            icon = Icons.Filled.Download,
            routePrefix = AppScreen.DownloadBook.route,
            selected = currentRoute?.startsWith(AppScreen.DownloadBook.route) == true,
            onClick = onDownload
        ),
        NavItem(
            label = readingLabel,
            icon = Icons.Filled.Book,
            routePrefix = "reading",
            selected = currentRoute?.startsWith("reading") == true,
            onClick = onReading
        ),
        NavItem(
            label = tocLabel,
            icon = Icons.Filled.List,
            routePrefix = "table_of_contents",
            selected = currentRoute?.startsWith("table_of_contents") == true,
            onClick = onToc
        ),
    )
}

@Composable
fun AppNavHost(
    downloadViewModel: DownloadViewModel,
    navController: NavHostController,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier) {
    val context = LocalContext.current

    val bookViewModel : BookViewModel = hiltViewModel()
    val searchViewModel : SearchViewModel = hiltViewModel()


    val selectedBookId by bookViewModel.selectedBookId.collectAsState()

    val chaptersForSelectedBook = selectedBookId?.let { id ->
        bookViewModel.getChaptersForBook(id).collectAsState(initial = emptyList()).value
    } ?: emptyList()

    var missingMessage by remember { mutableStateOf("") }
    var showMissingDialog by remember { mutableStateOf(false) }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val homeLabel = stringResource(id = R.string.nav_home)
    val downloadLabel = stringResource(id = R.string.nav_download)
    val readingLabel = stringResource(id = R.string.nav_reading)
    val tocLabel = stringResource(id = R.string.nav_toc)

    val missingMessageText = stringResource(id = R.string.missing_selection_message)
    val missingTitleText = stringResource(id = R.string.missing_selection_title)
    val missingConfirmText = stringResource(id = R.string.missing_selection_go_home)
    val missingDismissText = stringResource(id = R.string.missing_selection_close)

    val navItems = remember(
        selectedBookId,
        chaptersForSelectedBook,
        currentRoute,
        homeLabel,
        downloadLabel,
        readingLabel,
        tocLabel,
        missingMessageText
    ) {
        buildNavItems(
            homeLabel = homeLabel,
            downloadLabel = downloadLabel,
            readingLabel = readingLabel,
            tocLabel = tocLabel,
            onHome = {
                navController.navigate(AppScreen.Home.route) {
                    popUpTo(AppScreen.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            },
            onDownload = {
                navController.navigate(AppScreen.DownloadBook.route) {
                    launchSingleTop = true
                }
            },
            onToc = {
                val bookId = selectedBookId
                if (bookId == null) {
                    missingMessage = missingMessageText
                    showMissingDialog = true
                } else {
                    navController.navigate(AppScreen.TableOfContents.createRoute(bookId)) {
                        launchSingleTop = true
                    }
                }
            },
            onReading = {
                val chapterId = chaptersForSelectedBook.firstOrNull()?.chapterId
                if (selectedBookId == null || chapterId == null) {
                    missingMessage = missingMessageText
                    showMissingDialog = true
                } else {
                    navController.navigate(AppScreen.Reading.createRoute(chapterId))
                }
            },
            currentRoute = currentRoute
        )
    }

    // Check if we should hide navigation bar (immersive mode on reading screen)
    val isReadingRoute = currentRoute?.startsWith("reading") == true
    val shouldHideNavBar = isReadingRoute && ImmersiveModeState.isImmersiveMode.value

    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                if (!shouldHideNavBar) {
                    NavigationBar {
                        navItems.forEach { item ->
                            NavigationBarItem(
                                selected = item.selected,
                                onClick = item.onClick,
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            AppNavHostContent(
                navController = navController,
                downloadViewModel = downloadViewModel,
                bookViewModel = bookViewModel,
                searchViewModel = searchViewModel,
                widthSizeClass = widthSizeClass,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    } else {
        Row(modifier = modifier.fillMaxSize()) {
            if (!shouldHideNavBar) {
                NavigationRail {
                    navItems.forEach { item ->
                        NavigationRailItem(
                            selected = item.selected,
                            onClick = item.onClick,
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
            AppNavHostContent(
                navController = navController,
                downloadViewModel = downloadViewModel,
                bookViewModel = bookViewModel,
                searchViewModel = searchViewModel,
                widthSizeClass = widthSizeClass,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showMissingDialog) {
        MissingSelectionDialog(
            title = missingTitleText,
            message = missingMessage,
            confirmText = missingConfirmText,
            dismissText = missingDismissText,
            onNavigateHome = {
                showMissingDialog = false
                navController.navigate(AppScreen.Home.route) {
                    popUpTo(AppScreen.Home.route)
                }
            },
            onDismiss = { showMissingDialog = false }
        )
    }
}

@Composable
private fun AppNavHostContent(
    navController: NavHostController,
    downloadViewModel: DownloadViewModel,
    bookViewModel: BookViewModel,
    searchViewModel: SearchViewModel,
    widthSizeClass: WindowWidthSizeClass,
    modifier: Modifier
) {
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
            if (chapterId != null) {
                var chapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
                var isLoading by remember(chapterId) { mutableStateOf(true) }
                var showError by remember(chapterId) { mutableStateOf(false) }

                LaunchedEffect(chapterId) {
                    try {
                        // Wait for the first emission from the flow
                        chapter = bookViewModel.getChapterById(chapterId).first()
                        isLoading = false
                        if (chapter == null) {
                            showError = true
                        }
                    } catch (e: Exception) {
                        isLoading = false
                        showError = true
                    }
                }

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    chapter != null -> {
                        // Ensure selected book is set when arriving directly to reading
                        bookViewModel.selectBook(chapter!!.bookId)
                        val chapterFile = File(chapter!!.url) //use url field from Chapter

                        // Access repository from the ViewModel
                        val chapterRepository = bookViewModel.chapterRepositoryPublic

                        ReadingScreen(
                            chapterFile = chapterFile,
                            chapter = chapter!!,
                            chapterRepository = chapterRepository,
                            onNavigate = { navController.navigate(it) }
                        )
                    }
                    showError -> {
                        MissingSelectionDialog(
                            title = stringResource(id = R.string.missing_selection_title),
                            message = stringResource(id = R.string.missing_selection_message),
                            confirmText = stringResource(id = R.string.missing_selection_go_home),
                            dismissText = stringResource(id = R.string.missing_selection_close),
                            onNavigateHome = {
                                navController.navigate(AppScreen.Home.route) {
                                    popUpTo(AppScreen.Home.route)
                                }
                            },
                            onDismiss = { navController.popBackStack() }
                        )
                    }
                }
            } else {
                MissingSelectionDialog(
                    title = stringResource(id = R.string.missing_selection_title),
                    message = stringResource(id = R.string.missing_selection_message),
                    confirmText = stringResource(id = R.string.missing_selection_go_home),
                    dismissText = stringResource(id = R.string.missing_selection_close),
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
                var chapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
                var isLoading by remember(chapterId) { mutableStateOf(true) }
                var showError by remember(chapterId) { mutableStateOf(false) }

                LaunchedEffect(chapterId) {
                    try {
                        chapter = bookViewModel.getChapterById(chapterId).first()
                        isLoading = false
                        if (chapter == null) {
                            showError = true
                        }
                    } catch (e: Exception) {
                        isLoading = false
                        showError = true
                    }
                }

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    chapter != null -> {
                        // Ensure selected book is set when arriving directly to reading search
                        bookViewModel.selectBook(chapter!!.bookId)
                        val chapterFile = File(chapter!!.url)
                        val chapterRepository = bookViewModel.chapterRepositoryPublic

                        ReadingScreen(
                            chapterFile = chapterFile,
                            chapter = chapter!!,
                            chapterRepository = chapterRepository,
                            onNavigate = { navController.navigate(it) },
                        matchChapterId = chapterId,
                            matchIndex = matchIndex,
                        )
                    }
                    showError -> {
                        MissingSelectionDialog(
                            title = stringResource(id = R.string.missing_selection_title),
                            message = stringResource(id = R.string.missing_selection_message),
                            confirmText = stringResource(id = R.string.missing_selection_go_home),
                            dismissText = stringResource(id = R.string.missing_selection_close),
                            onNavigateHome = {
                                navController.navigate(AppScreen.Home.route) {
                                    popUpTo(AppScreen.Home.route)
                                }
                            },
                            onDismiss = { navController.popBackStack() }
                        )
                    }
                }
            } else {
                MissingSelectionDialog(
                    title = stringResource(id = R.string.missing_selection_title),
                    message = stringResource(id = R.string.missing_selection_message),
                    confirmText = stringResource(id = R.string.missing_selection_go_home),
                    dismissText = stringResource(id = R.string.missing_selection_close),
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
                        title = stringResource(id = R.string.missing_selection_title),
                        message = stringResource(id = R.string.missing_selection_message),
                        confirmText = stringResource(id = R.string.missing_selection_go_home),
                        dismissText = stringResource(id = R.string.missing_selection_close),
                        onNavigateHome = {
                            navController.navigate(AppScreen.Home.route) {
                                popUpTo(AppScreen.Home.route)
                            }
                        },
                        onDismiss = { navController.popBackStack() }
                    )
                    return@composable
                }

            var chapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
            var isLoading by remember(chapterId) { mutableStateOf(true) }
            var showError by remember(chapterId) { mutableStateOf(false) }

            LaunchedEffect(chapterId) {
                try {
                    chapter = bookViewModel.getChapterById(chapterId).first()
                    isLoading = false
                    if (chapter == null) {
                        showError = true
                    }
                } catch (e: Exception) {
                    isLoading = false
                    showError = true
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                chapter != null -> {
                    // Ensure selected book is set when arriving directly to search
                    bookViewModel.selectBook(chapter!!.bookId)
                    val bookChapters = bookViewModel.getChaptersForBook(chapter!!.bookId).collectAsState(initial=emptyList()).value

                    SearchScreen(
                        chapter = chapter!!,
                        chapters = bookChapters,
                        onNavigate = { navController.navigate(it) },
                        searchViewModel = searchViewModel
                    )
                }
                showError -> {
                    MissingSelectionDialog(
                        title = stringResource(id = R.string.missing_selection_title),
                        message = stringResource(id = R.string.missing_selection_message),
                        confirmText = stringResource(id = R.string.missing_selection_go_home),
                        dismissText = stringResource(id = R.string.missing_selection_close),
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
                    title = stringResource(id = R.string.missing_selection_title),
                    message = stringResource(id = R.string.missing_selection_message),
                    confirmText = stringResource(id = R.string.missing_selection_go_home),
                    dismissText = stringResource(id = R.string.missing_selection_close),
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

