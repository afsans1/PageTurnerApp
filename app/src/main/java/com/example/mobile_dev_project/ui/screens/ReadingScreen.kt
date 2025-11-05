package com.example.mobile_dev_project.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight
import java.io.File
import com.example.mobile_dev_project.ui.navigation.*


@Composable
fun ReadingScreen(
    bookDir: File,
    onNavigate: (String) -> Unit
) {
    //getting all the html chapters
    val chapters = remember(bookDir) { getChaptersForBook(bookDir) }
    //keeping track the current chapter index
    var currentChapterIndex by remember { mutableStateOf(0) }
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
                    .clickable{onNavigate(AppScreen.Search.route)}
                    .testTag("exitButton")
            )
        }
        //early return if no chapters
        return
    }
    //keeping track of current chapter
    val currentChapter = chapters[currentChapterIndex]
    val scrollState = rememberScrollState()
    //this was added to make the user swipe a lot more for it to actually change chapters
    //https://developer.android.com/develop/ui/compose/touch-input/pointer-input/drag-swipe-fling
    val swipeThreshold = 100f
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ReadingScreenHeader(
                bookName = bookDir.name,
                chapterNumber = currentChapterIndex + 1,
                onNavigate = onNavigate
            )

            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                    }
                },
                //https://composables.com/docs/androidx.compose.ui/ui/composable-functions/AndroidView
                //this update lambda runs multiple times due to recomposition
                update = { webView ->
                    val htmlContent = currentChapter.readText()
                    val baseUrl = "file://${currentChapter.parentFile?.absolutePath}/"

                    webView.loadDataWithBaseURL(
                        baseUrl,
                        htmlContent,
                        "text/html",
                        "UTF-8",
                        null
                    )
                },

                modifier = Modifier
                    .weight(1f)
                    .padding(dimensionResource(id = R.dimen.padding_10))
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {},
                            onHorizontalDrag = { change, dragAmount ->
                                if (dragAmount > swipeThreshold) {
                                    if (currentChapterIndex > 0) currentChapterIndex--
                                } else if (dragAmount < -swipeThreshold) {
                                    if (currentChapterIndex < chapters.size - 1) currentChapterIndex++
                                }
                            }
                        )
                    }
            )


            ReadingScreenFooter(
                //updating current chapter index based on which button is pressed(scrolling needs to be added)
                currentIndex = currentChapterIndex,
                totalChapters = chapters.size,
                onBack = { if (currentChapterIndex > 0) currentChapterIndex-- },
                onForward = { if (currentChapterIndex < chapters.size - 1) currentChapterIndex++ }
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
        Text(text = "$bookName: Chapter $chapterNumber", fontSize = 30.sp)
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ReadingScreenPreview() {
    val context = LocalContext.current
    val bookDir = File(context.filesDir, "DownloadedFiles/JaneEyre")
    MobileDevProjectTheme {
        ReadingScreen(bookDir = bookDir, onNavigate = {})
    }
}
