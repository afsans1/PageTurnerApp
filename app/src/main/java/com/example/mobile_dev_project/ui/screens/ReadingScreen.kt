package com.example.mobile_dev_project.ui.screens

import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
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
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.data.TtsViewModel


@Composable
fun ReadingScreen(
    chapterFile: File,
    chapter: Chapter,
    chapterRepository: ChapterRepository,
    onNavigate: (String) -> Unit
) {
    val bookDir = remember(chapterFile) { chapterFile.parentFile?.parentFile }
    val chapters = remember(bookDir) { getChaptersForBook(bookDir!!) }

    val chapterFileList = remember(chapterFile) { getChaptersForBook(bookDir!!) }
    val initialPage = chapterFileList.indexOfFirst { it.name == chapterFile.name }.coerceAtLeast(0)
    val pagerState = rememberPagerState(pageCount = { chapterFileList.size }, initialPage = initialPage)
    val coroutineScope = rememberCoroutineScope()
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }

    val context = LocalContext.current
    val ttsViewModel = remember { TtsViewModel(context) }

    if (chapters.isEmpty()) {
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
        return
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            bookDir?.let {
                ReadingScreenHeader(
                    bookName = it.name,
                    chapterNumber = currentPage + 1,
                    onNavigate = onNavigate
                )
            }

            // Track scroll save timestamps per chapter
            val lastScrollUpdateTime = remember { mutableStateMapOf<Int, Long>() }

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

                // One WebView per chapter
                val webView = remember(chapterId) {
                    WebView(context).apply {
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                coroutineScope.launch {
                                    val saved = chapterRepository.getChapterByIdOnce(chapterId)
                                    val x = saved?.lastReadingPositionX ?: 0f
                                    val y = saved?.lastReadingPositionY ?: 0f

                                    view?.post {
                                        view.evaluateJavascript(
                                            """
                                            (function() {
                                                const targetY = ${y.toInt()};
                                                const targetX = ${x.toInt()};
                                                const tryScroll = () => {
                                                    if (document.readyState === "complete" && document.body.scrollHeight > targetY) {
                                                        window.scrollTo(targetX, targetY);
                                                    } else {
                                                        setTimeout(tryScroll, 100);
                                                    }
                                                };
                                                tryScroll();
                                            })();
                                            """.trimIndent(), null
                                        )
                                    }
                                }
                            }
                        }

                        loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
                    }
                }

                DisposableEffect(chapterId) {
                    webView.setOnScrollChangeListener { _, scrollX, scrollY, _, _ ->
                        val lastTime = lastScrollUpdateTime.getOrPut(chapterId) { 0L }
                        val now = System.currentTimeMillis()
                        if (now - lastTime > 300) {
                            lastScrollUpdateTime[chapterId] = now
                            coroutineScope.launch {
                                chapterRepository.saveChapterScrollPosition(
                                    chapterId,
                                    scrollX.toFloat(),
                                    scrollY.toFloat()
                                )
                                Log.d("ReadingScreen", "Saved scroll for chapter $chapterId: $scrollX, $scrollY")
                            }
                        }
                    }

                    onDispose {
                        coroutineScope.launch {
                            chapterRepository.saveChapterScrollPosition(
                                chapterId,
                                webView.scrollX.toFloat(),
                                webView.scrollY.toFloat()
                            )
                            Log.d("ReadingScreen", "Final save for chapter $chapterId: ${webView.scrollX}, ${webView.scrollY}")
                        }
                        webView.setOnScrollChangeListener(null)
                    }
                }

                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize()
                )
            }

            ReadingScreenFooter(
                currentIndex = currentPage,
                totalChapters = chapters.size,
                onBack = {
                    if (currentPage > 0) coroutineScope.launch { pagerState.animateScrollToPage(currentPage - 1) }
                },
                onForward = {
                    if (currentPage < chapters.size - 1) coroutineScope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                }
            )
            Button(
                onClick = {
                    val currentChapterFile = chapters[currentPage]
                    val htmlContent = currentChapterFile.readText()
                    val cleaned = htmlToPlainText(htmlContent)
                    //adding limit so that it doesnt bug
                    val limited = cleaned.take(4000)
                    ttsViewModel.prepare(limited)
                    ttsViewModel.play()

                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Speak")
            }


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

fun getChaptersForBook(bookDir: File): List<File> {
    val chaptersDir = File(bookDir, "chapters")
    return chaptersDir.listFiles()?.filter { it.isFile && it.extension == "html" } ?: emptyList()
}

fun findChapterByFile(file: File, chapters: List<Chapter>): Chapter? {
    return chapters.firstOrNull { it.url == file.absolutePath }
}


//method to convert html to plain text
//this removes all text, unwanted symbols, extra spaces,ect
fun htmlToPlainText(html: String): String {
    return html
        .replace(Regex("(?s)<script.*?>.*?</script>"), " ")
        .replace(Regex("(?s)<style.*?>.*?</style>"), " ")
        .replace(Regex("<[^>]*>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("\\s+".toRegex(), " ")
        .trim()
}
