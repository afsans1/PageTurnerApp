package com.example.mobile_dev_project.ui.screens

import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.navigation.*
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.launch
import java.io.File


@Composable
fun ReadingScreen(
    chapterFile: File,
    bookTitle: String,
    onNavigate: (String) -> Unit
) {
    val bookDir = remember(chapterFile) { chapterFile.parentFile?.parentFile }
    val chapters = remember(bookDir) { getChaptersForBook(bookDir!!) }
    LaunchedEffect(chapterFile) {
        val bookDir = chapterFile.parentFile?.parentFile
        Log.d("ReadingScreen", "Resolved bookDir: ${bookDir?.absolutePath}")
        val chaptersDir = File(bookDir, "chapters")
        Log.d("ReadingScreen", "Looking for chapters in: ${chaptersDir.absolutePath}")
        val files = chaptersDir.listFiles()
        Log.d("ReadingScreen", "Found ${files?.size ?: 0} files")
    }

    val chapterFileList = remember(chapterFile) {
        val bookDir = chapterFile.parentFile?.parentFile
        getChaptersForBook(bookDir!!)
    }
    val initialPage = chapterFileList.indexOfFirst { it.name == chapterFile.name }.coerceAtLeast(0)
    val pagerState = rememberPagerState(pageCount = { chapterFileList.size }, initialPage = initialPage)

    val coroutineScope = rememberCoroutineScope()
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }

    if (chapters.isEmpty()) {
        //no chapters found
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
        //early return if no chapters
        return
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
            //added to make choose when the user can scroll
            var pagerScrollEnabled by remember { mutableStateOf(true) }

            //https://developer.android.com/develop/ui/compose/layouts/pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = pagerScrollEnabled
            ) { page ->
                val chapter = chapters[page]

                AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            webViewClient = WebViewClient()
                        }
                    },
                    update = { webView ->
                        val htmlContent = chapter.readText()
                        val baseUrl = "file://${chapter.parentFile?.absolutePath}/"
                        webView.loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
                        //https://developer.android.com/reference/android/view/View for listeners
                        //disables pager swipe while scrolling
                        webView.setOnScrollChangeListener { _, _, _, _, _ ->
                            pagerScrollEnabled = false
                        }

                        // Re-enable swipe after a delay or when scroll stops
                        webView.setOnTouchListener { _, _ ->
                            pagerScrollEnabled = true
                            false
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            ReadingScreenFooter(
                currentIndex = currentPage,
                totalChapters = chapters.size,
                onBack = {
                    if (currentPage > 0) {
                        //making the scrolling asynchronous so it doesnt block the ui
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

//method to get all the html files in the book directory if they exist
fun getChaptersForBook(bookDir: File): List<File> {
    val chaptersDir = File(bookDir, "chapters")
    return chaptersDir.listFiles()
        ?.filter { it.isFile && it.extension == "html" }
        ?: emptyList()
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun ReadingScreenPreview() {
//    val context = LocalContext.current
//    val bookDir = File(context.filesDir, "DownloadedFiles/JaneEyre")
//    MobileDevProjectTheme {
//        ReadingScreen(bookDir = bookDir, onNavigate = {})
//    }
//}
