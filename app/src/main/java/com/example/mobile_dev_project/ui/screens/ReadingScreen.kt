package com.example.mobile_dev_project.ui.screens

import android.annotation.SuppressLint
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsetsController
import android.webkit.WebView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import androidx.compose.ui.platform.LocalView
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
import com.example.mobile_dev_project.ui.navigation.ImmersiveModeState
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.data.TTSRepository
import com.example.mobile_dev_project.data.TtsViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import com.example.mobile_dev_project.data.TtsState
import kotlin.math.roundToInt


@SuppressLint("ClickableViewAccessibility")
@Composable
fun ReadingScreen(
    chapterFile: File,
    chapter: Chapter,
    chapterRepository: ChapterRepository,
    onNavigate: (String) -> Unit,
    matchIndex: Int? = null,
    matchChapterId: Int? = null,
    ttsViewModel: TtsViewModel? = null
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
    val view = LocalView.current
    val repo = remember { TTSRepository(context) }
    val providedTtsViewModel = ttsViewModel ?: remember { TtsViewModel(repo) }

    // Immersive mode state - sync with shared state
    var isImmersiveMode by remember { mutableStateOf(false) }
    
    // Update shared state when immersive mode changes
    LaunchedEffect(isImmersiveMode) {
        ImmersiveModeState.isImmersiveMode.value = isImmersiveMode
    }
    
    // Clean up immersive mode when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            isImmersiveMode = false
            ImmersiveModeState.isImmersiveMode.value = false
        }
    }

    // Hide/show system bars based on immersive mode
    LaunchedEffect(isImmersiveMode) {
        val window = (context as? android.app.Activity)?.window ?: return@LaunchedEffect
        val windowInsetsController = WindowCompat.getInsetsController(window, view)
        
        if (isImmersiveMode) {
            // Hide system bars
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            // Show system bars
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }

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
            verticalArrangement = if (isImmersiveMode) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            AnimatedVisibility(visible = !isImmersiveMode) {
                bookDir?.let {
                    ReadingScreenHeader(
                        bookName = it.name,
                        onNavigate = onNavigate,
                        chapter= chapter
                    )
                }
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
                        settings.javaScriptEnabled = true

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                coroutineScope.launch {

                                    // If a matchIndex is provided, scroll to it
                                    if (matchIndex != null && matchChapterId == chapterId) {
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
                    var touchListener: View.OnTouchListener? = null
                    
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
                    
                    // Add touch listener for immersive mode toggle
                    var touchDownTime = 0L
                    var touchDownX = 0f
                    var touchDownY = 0f
                    
                    touchListener = View.OnTouchListener { view, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                touchDownTime = System.currentTimeMillis()
                                touchDownX = event.x
                                touchDownY = event.y
                            }
                            MotionEvent.ACTION_UP -> {
                                val touchDuration = System.currentTimeMillis() - touchDownTime
                                val deltaX = kotlin.math.abs(event.x - touchDownX)
                                val deltaY = kotlin.math.abs(event.y - touchDownY)
                                
                                // Only toggle if it's a quick tap (not a scroll or long press)
                                // and movement is minimal (less than 10 pixels)
                                if (touchDuration < 200 && deltaX < 10 && deltaY < 10) {
                                    isImmersiveMode = !isImmersiveMode
                                    // Call performClick for accessibility
                                    view.performClick()
                                }
                            }
                        }
                        false // Allow WebView to handle other touch events
                    }
                    
                    webView.setOnScrollChangeListener(scrollListener)
                    webView.setOnTouchListener(touchListener)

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
                        webView.setOnTouchListener(null)
                    }
                }

                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize()
                )
            }

            AnimatedVisibility(visible = !isImmersiveMode) {
                Column {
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
                    val currentChapterFile = chapters[currentPage]
                    val htmlContent = currentChapterFile.readText()
                    val cleaned = htmlToPlainText(htmlContent)
                    val limited = cleaned.take(4000)

                    Button(
                        onClick = {
                            providedTtsViewModel.prepare(limited)
                            providedTtsViewModel.play()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("SpeakButton")
                    ) {
                        Text("Speak")
                    }

                    TtsControlBar(
                        ttsViewModel = providedTtsViewModel,
                        preparedText = limited,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("TtsBar")
                    )
                }
            }
        }
    }
}

@Composable
private fun TtsControlBar(
    ttsViewModel: TtsViewModel,
    preparedText: String,
    modifier: Modifier = Modifier
) {
    val ttsState by ttsViewModel.state.collectAsState()
    val rate by ttsViewModel.rate.collectAsState()
    val pitch by ttsViewModel.pitch.collectAsState()

    val isPlaying = ttsState is TtsState.Playing
    val isIdle = ttsState is TtsState.Idle
    val isReady = ttsState is TtsState.Ready

    AnimatedVisibility(visible = !isIdle && !isReady) {
        Column(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Display current TTS state to the left of play button
                val stateText = when (ttsState) {
                    is TtsState.Playing -> stringResource(R.string.tts_state_playing)
                    is TtsState.Paused -> stringResource(R.string.tts_state_paused)
                    is TtsState.Error -> stringResource(R.string.tts_state_error)
                    is TtsState.Preparing -> stringResource(R.string.tts_state_preparing)
                    is TtsState.Ended -> stringResource(R.string.tts_state_ended)
                    else -> stringResource(R.string.tts_state_unknown)
                }
                Text(
                    text = stringResource(R.string.tts_state_label, stateText),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (isPlaying) {
                        ttsViewModel.pause()
                    } else {
                        if (isIdle) {
                            ttsViewModel.prepare(preparedText)
                        }
                        ttsViewModel.play()
                    }
                }, modifier = Modifier.testTag("TtsPlayPause")) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }
                IconButton(onClick = { ttsViewModel.stop() }, modifier = Modifier.testTag("TtsStop")) {
                    Icon(imageVector = Icons.Filled.Stop, contentDescription = "Stop")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            val speedSliderValue = (rate - 1f).coerceIn(-0.5f, 1f) // -50% to +100%
            Text(text = "Speed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    value = speedSliderValue,
                    onValueChange = { delta ->
                        val newRate = (1f + delta).coerceIn(0.5f, 2f)
                        ttsViewModel.setRate(newRate)
                    },
                    valueRange = -0.5f..1f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("TtsSpeedSlider")
                )
                Text(
                    text = "${((1f + speedSliderValue) * 100).roundToInt()}%",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .testTag("TtsSpeedValue"),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(text = "Pitch", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    value = pitch.coerceIn(0.5f, 2f),
                    onValueChange = { newPitch ->
                        val clamped = newPitch.coerceIn(0.5f, 2f)
                        ttsViewModel.setPitch(clamped)
                    },
                    valueRange = 0.5f..2f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("TtsPitchSlider")
                )
                Text(
                    text = "${(pitch * 100).roundToInt()}%",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .testTag("TtsPitchValue"),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun ReadingScreenHeader(
    bookName: String,
    chapter: Chapter,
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
        Text(text = chapter.title, fontSize = 15.sp)
        Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_10)))
        Icon(
            painter = painterResource(R.drawable.outline_menu_24),
            contentDescription = "hamburger menu icon",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable {
                    onNavigate(AppScreen.TableOfContents.createRoute(chapter.bookId))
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

        function highlightAndScroll() {
            var result = walk(document.body, $matchIndex);
            if (!result) return;

            var node = result.node;
            var offset = result.offset;
            var text = node.nodeValue;
            if (!text || text.length === 0) return;

            var start = offset;
            var end = offset;
            while (start > 0 && /\w/.test(text[start - 1])) start--;
            while (end < text.length && /\w/.test(text[end])) end++;

            var before = text.slice(0, start);
            var word = text.slice(start, end);
            var after = text.slice(end);

            if (!word) return;

            var span = document.createElement('span');
            span.textContent = word;
            span.style.backgroundColor = 'yellow';
            span.style.color = 'black';
            span.style.fontWeight = 'bold';
            span.style.display = 'inline';

            var parent = node.parentNode;
            if (before) parent.insertBefore(document.createTextNode(before), node);
            parent.insertBefore(span, node);
            if (after) parent.insertBefore(document.createTextNode(after), node);
            parent.removeChild(node);

            span.scrollIntoView({behavior: 'smooth', block: 'center'});
        }

        var attempts = 0;
        function tryScroll() {
            attempts++;
            highlightAndScroll();
            // Retry in case layuot isn't ready
            if (attempts < 10) {
                setTimeout(tryScroll, 100);
            }
        }

        tryScroll();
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
