package com.example.mobile_dev_project.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookRepository
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.ui.navigation.*
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ReadingScreen(
    chapterFile: File,
    chapter: Chapter,
    chapterRepository: ChapterRepository,
    onNavigate: (String) -> Unit
) {
    val bookDir = remember(chapterFile) { chapterFile.parentFile?.parentFile }
    val chapters = remember(bookDir) { getChaptersForBook(bookDir!!) }

    val chapterFileList = remember(chapterFile) {
        val bookDir = chapterFile.parentFile?.parentFile
        getChaptersForBook(bookDir!!)
    }

    val initialPage = chapterFileList.indexOfFirst { it.name == chapterFile.name }.coerceAtLeast(0)
    val pagerState = rememberPagerState(pageCount = { chapterFileList.size }, initialPage = initialPage)
    val coroutineScope = rememberCoroutineScope()
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }

    if (chapters.isEmpty()) {
        // no chapters found
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(id = R.dimen.padding_100))
                .background(primaryLight)
                .padding(dimensionResource(id = R.dimen.padding_10)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "No chapters found. Exit back to Home.", fontSize = 20.sp)
            Icon(
                painter = painterResource(R.drawable.outline_x_circle_24),
                contentDescription = "exit icon",
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.padding_40))
                    .clickable { onNavigate(AppScreen.Home.route) }
                    .testTag("exitButton")
            )
        }
        return // early return if no chapters
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (bookDir != null) {
                ReadingScreenHeader(
                    bookName = bookDir.name,
                    chapterNumber = currentPage + 1,
                    onNavigate = onNavigate
                )
            }

            //tracks scroll restoration per chapter
            val restoredScrollMap = remember { mutableStateMapOf<Int, Boolean>() }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = true
            ) { page ->
                val currentChapterFile = chapters[page]
                val currentChapter = findChapterByFile(currentChapterFile, listOf(chapter)) ?: chapter
                val htmlContent = currentChapterFile.readText()
                val baseUrl = "file://${currentChapterFile.parentFile?.absolutePath}/"
                val chapterId = currentChapter.chapterId

                val context = LocalContext.current
                val lastScrollUpdateTime = remember { mutableStateOf(0L) }

                //remember one WebView per chapter (fixes scroll & horizontal swiping)
                val webView = remember(chapterId) {
                    WebView(context).apply {
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (!restoredScrollMap.getOrDefault(chapterId, false)) {
                                    coroutineScope.launch {
                                        val saved = chapterRepository.getChapterByIdOnce(chapterId)
                                        val x = saved?.lastReadingPositionX ?: 0f
                                        val y = saved?.lastReadingPositionY ?: 0f
                                        view?.postDelayed({
                                            view.evaluateJavascript(
                                                "window.scrollTo(${x.toInt()}, ${y.toInt()});",
                                                null
                                            )
                                            restoredScrollMap[chapterId] = true
                                        }, 300) //delay 300ms to wait for DOM render
                                    }
                                }
                            }
                        }

                        //loads HTML
                        loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
                    }
                }

                //saves scroll position (throttled every 300ms)
                DisposableEffect(chapterId) {
                    webView.setOnScrollChangeListener { _, scrollX, scrollY, _, _ ->
                        val now = System.currentTimeMillis()
                        if (now - lastScrollUpdateTime.value > 300) {
                            lastScrollUpdateTime.value = now
                            coroutineScope.launch {
                                chapterRepository.saveChapterScrollPosition(
                                    chapterId,
                                    scrollX.toFloat(),
                                    scrollY.toFloat()
                                )
                            }
                        }
                    }
                    onDispose {
                        webView.setOnScrollChangeListener(null)
                    }
                }

                //uses the remembered WebView directly (no duplicates)
                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize()
                )
            }

            ReadingScreenFooter(
                currentIndex = currentPage,
                totalChapters = chapters.size,
                onBack = {
                    if (currentPage > 0) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(currentPage - 1)
                        }
                    }
                },
                onForward = {
                    if (currentPage < chapters.size - 1) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(currentPage + 1)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ReadingScreenHeader(
    bookName: String,
    chapterNumber: Int,
    onNavigate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(id = R.dimen.padding_100))
            .background(primaryLight)
            .padding(dimensionResource(id = R.dimen.padding_10)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = "Chapter $chapterNumber", fontSize = 30.sp)
        Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_10)))
        Icon(
            painter = painterResource(R.drawable.outline_x_circle_24),
            contentDescription = "exit icon",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable { onNavigate(AppScreen.Search.route) }
                .testTag("exitButton")
        )
    }
}

@Composable
fun ReadingScreenFooter(
    currentIndex: Int,
    totalChapters: Int,
    onBack: () -> Unit,
    onForward: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(id = R.dimen.padding_100))
            .background(primaryLight)
            .padding(dimensionResource(id = R.dimen.padding_10)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.outline_arrow_back_24),
            contentDescription = "back arrow",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_60))
                .clickable(onClick = onBack)
                .testTag("backArrow"),
        )
        Text(text = "${currentIndex + 1} / $totalChapters", fontSize = 18.sp)
        Icon(
            painter = painterResource(R.drawable.outline_arrow_forward_24),
            contentDescription = "forward arrow",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_60))
                .clickable(onClick = onForward)
                .testTag("frontArrow"),
        )
    }
}

// Returns a list of all HTML chapter files from the given book directory.
// Assumes chapters are stored in a subdirectory named "chapters".
// Filters out non-HTML files and directories.
fun getChaptersForBook(bookDir: File): List<File> {
    val chaptersDir = File(bookDir, "chapters")
    return chaptersDir.listFiles()
        ?.filter { it.isFile && it.extension == "html" }
        ?: emptyList()
}

// Matches a given chapter file to its corresponding Chapter object from the database.
// Compares using the absolute file path stored in Chapter.url.
// Returns null if no match is found.
fun findChapterByFile(file: File, chapters: List<Chapter>): Chapter? {
    return chapters.firstOrNull { it.url == file.absolutePath }
}
