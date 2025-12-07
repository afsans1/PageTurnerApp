package com.example.mobile_dev_project.ui.screens

import android.util.Log
import android.view.View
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.delay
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
    onNavigate: (String) -> Unit,
    matchIndex: Int? = null,
) {
    val bookDir = remember(chapterFile) { chapterFile.parentFile?.parentFile }
    val chapters = remember(bookDir) { getChaptersForBook(bookDir!!) }

    val chapterFileList = remember(chapterFile) { getChaptersForBook(bookDir!!) }
    val initialPage = chapterFileList.indexOfFirst { it.name == chapterFile.name }.coerceAtLeast(0)
    val pagerState = rememberPagerState(pageCount = { chapterFileList.size }, initialPage = initialPage)
    val coroutineScope = rememberCoroutineScope()
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }
    
    // Get all chapters for the book from repository
    val allChaptersForBook = remember(chapter.bookId) {
        chapterRepository.getChaptersForBook(chapter.bookId)
    }.collectAsState(initial = emptyList())

    val context = LocalContext.current
    val ttsViewModel = remember { TtsViewModel(context) }

    if (chapters.isEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(id = R.dimen.padding_100))
                .background(primaryLight)
                .padding(dimensionResource(id = R.dimen.padding_10))
                .testTag("ReadingScreen"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = stringResource(R.string.no_chapters_found), fontSize = 20.sp)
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
                    onNavigate = onNavigate,
                    chapter= chapter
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
                // Use all chapters from repository if available, otherwise fall back to single chapter
                val chaptersList = allChaptersForBook.value.ifEmpty { listOf(chapter) }
                val currentChapter = findChapterByFile(currentChapterFile, chaptersList) ?: chapter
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

                                    // If a matchIndex is provided, scroll to it
                                    if (matchIndex != null) {

                                        Log.d("ReadingScreen", "Match index: $matchIndex")
                                        val plain = htmlToPlainText(htmlContent)

                                        // Give WebView time to finish layout
                                        delay(250)

                                        val script = buildScrollToMatch(matchIndex)
                                        view?.evaluateJavascript(script, null)
                                    }

                                    try {
                                        val saved = chapterRepository.getChapterByIdOnce(chapterId)
                                        val x = saved?.lastReadingPositionX ?: 0f
                                        val y = saved?.lastReadingPositionY ?: 0f
                                        
                                        // Always try to restore if we have a saved chapter (even if position is 0,0)
                                        if (saved != null) {
                                            // Small delay to ensure content is rendered
                                            delay(200)
                                            view?.post {
                                                // Try native scroll first
                                                view.scrollTo(x.toInt(), y.toInt())
                                                
                                                // Also use JavaScript as backup
                                                view.evaluateJavascript(
                                                    """
                                                    (function() {
                                                        const targetY = ${y.toInt()};
                                                        const targetX = ${x.toInt()};
                                                        let attempts = 0;
                                                        const maxAttempts = 50;
                                                        
                                                        const tryScroll = () => {
                                                            attempts++;
                                                            const body = document.body;
                                                            const html = document.documentElement;
                                                            const height = Math.max(
                                                                body.scrollHeight, body.offsetHeight,
                                                                html.clientHeight, html.scrollHeight, html.offsetHeight
                                                            );
                                                            
                                                            if (height > 0 && (document.readyState === "complete" || attempts > 10)) {
                                                                window.scrollTo(targetX, targetY);
                                                                // Verify scroll position was set
                                                                const currentY = window.scrollY || window.pageYOffset || document.documentElement.scrollTop;
                                                                if (Math.abs(currentY - targetY) > 10 && attempts < maxAttempts) {
                                                                    setTimeout(tryScroll, 100);
                                                                }
                                                            } else if (attempts < maxAttempts) {
                                                                setTimeout(tryScroll, 100);
                                                            }
                                                        };
                                                        tryScroll();
                                                    })();
                                                    """.trimIndent(), null
                                                )
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("ReadingScreen", "Error restoring scroll position for chapter $chapterId", e)
                                    }
                                }
                            }
                        }

                        loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
                    }
                }

                DisposableEffect(chapterId) {
                    var scrollListener: ((View, Int, Int, Int, Int) -> Unit)? = null
                    
                    scrollListener = { _, scrollX, scrollY, _, _ ->
                        val lastTime = lastScrollUpdateTime.getOrPut(chapterId) { 0L }
                        val now = System.currentTimeMillis()
                        // Throttle saves to every 500ms to avoid excessive database writes
                        if (now - lastTime > 500) {
                            lastScrollUpdateTime[chapterId] = now
                            coroutineScope.launch {
                                try {
                                    chapterRepository.saveChapterScrollPosition(
                                        chapterId,
                                        scrollX.toFloat(),
                                        scrollY.toFloat()
                                    )
                                } catch (e: Exception) {
                                    Log.e("ReadingScreen", "Error saving scroll position for chapter $chapterId", e)
                                }
                            }
                        }
                    }
                    
                    webView.setOnScrollChangeListener(scrollListener)

                    onDispose {
                        // Save final position when leaving the chapter
                        coroutineScope.launch {
                            try {
                                val finalX = webView.scrollX.toFloat()
                                val finalY = webView.scrollY.toFloat()
                                chapterRepository.saveChapterScrollPosition(
                                    chapterId,
                                    finalX,
                                    finalY
                                )
                            } catch (e: Exception) {
                                Log.e("ReadingScreen", "Error saving final scroll position for chapter $chapterId", e)
                            }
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
    chapter: Chapter,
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
        Text(text = stringResource(R.string.chapter_title, chapterNumber), fontSize = 30.sp)
        Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_10)))
        Icon(
            painter = painterResource(R.drawable.outline_menu_24),
            contentDescription = "hamburger menu icon",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable {
                    onNavigate(AppScreen.TableOfContents.createRoute(1))
                }
        )
        Icon(
            painter = painterResource(R.drawable.baseline_search_24),
            contentDescription = "magnifying glass search icon", modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable {
                    onNavigate(AppScreen.Search.createRoute(chapterId = chapter.chapterId))
                })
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
    // Try exact match first
    val exactMatch = chapters.firstOrNull { it.url == file.absolutePath }
    if (exactMatch != null) {
        return exactMatch
    }
    
    // Try matching by filename if exact path doesn't match
    val fileName = file.name
    val fileNameMatch = chapters.firstOrNull { 
        it.url.endsWith(fileName) || File(it.url).name == fileName
    }
    if (fileNameMatch != null) {
        return fileNameMatch
    }
    
    return null
}


fun buildScrollToMatch(matchIndex: Int): String {
    return """
        (function() {
            // used docs on createTreeWalker to go through html:
            // https://developer.mozilla.org/en-US/docs/Web/API/Document/createTreeWalker
            function walk(root, index) {
                var walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null);
                var count = 0;
                while (walker.nextNode()) {
                    var node = walker.currentNode;
                    var len = node.nodeValue.length;
                    if (count + len > $matchIndex) {
                        return { node: node, offset: $matchIndex - count };
                    }
                    count += len;
                }
                return null;
            }

            var result = walk(document.body, $matchIndex);
            if (!result) return;

            var node = result.node;
            var offset = result.offset;

            // Sets a range to match index, used to get position
            // https://developer.mozilla.org/en-US/docs/Web/API/Range
            
            var range = document.createRange();
            range.setStart(node, offset);
            range.setEnd(node, offset);

            var rect = range.getBoundingClientRect();
            var absoluteY = rect.top + window.scrollY;
            window.scrollTo({top: absoluteY + 50, behavior: 'smooth'});
        })();
    """.trimIndent()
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
