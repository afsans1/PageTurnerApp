package com.example.mobile_dev_project.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import coil.compose.AsyncImage
import java.io.File
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.data.DownloadStatus
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    downloadViewModel: DownloadViewModel? = null,
    viewModel: BookViewModel = hiltViewModel(),
    widthSizeClass: WindowWidthSizeClass
) {
    val books by viewModel.allBooks.collectAsState()
    books.forEach { book ->
        Log.d("BookList", "Book ID: ${book.id}, Title: ${book.title}")
    }

    // Collect download status from Flow to observe live updates
    // Using Flow to observe live updates from DownloadViewModel as per requirements
    val downloadStatusState = downloadViewModel?.downloadStatus?.collectAsState()
        ?: remember { mutableStateOf(DownloadStatus.Idle) }
    val downloadStatus by downloadStatusState

    val bookUrls = stringArrayResource(R.array.books)
    val bookTitles= stringArrayResource(R.array.book_titles)

    // LaunchedEffect ensures the code runs once - auto-downloads books on first launch
    LaunchedEffect(Unit){
        downloadViewModel?.let { dvm ->
            // Go through each book url and download it
            bookUrls.forEachIndexed { index, url ->
                dvm.download(url, bookTitles[index])
            }

            // Collect the downloaded book and chapters
            // Used lecture on Kotlin Flow as well as this documentation:
            // https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/collect-latest.html
            dvm.downloadedBook.collectLatest { downloadedBook ->
                downloadedBook?.let { book ->
                    val chapters = dvm.downloadedChapters.value
                    if (chapters.isNotEmpty()) {
                        // Save book to database first to get the book ID
                        Log.i("HomeScreen", "Adding book to database: ${book.title} - ${book.author} - ${book.url}")
                        val bookId = viewModel.addBook(book)

                        // Update chapters with the book ID and save to database
                        val bookIdInt = bookId.toInt()
                        Log.i("HomeScreen", "Adding ${chapters.size} chapters to database for book ID: $bookIdInt")
                        val chaptersWithBookId = chapters.map { chapter ->
                            Chapter(
                                chapterId = chapter.chapterId,
                                bookId = bookIdInt,
                                title = chapter.title,
                                order = chapter.order,
                                url = chapter.url,
                                lastReadingPositionX = chapter.lastReadingPositionX,
                                lastReadingPositionY = chapter.lastReadingPositionY
                            )
                        }
                        viewModel.addChapters(chaptersWithBookId)

                        // Clear so that there are no duplicates added
                        dvm.clearDownload()
                    }

                }
            }
        }
    }


    val columns = when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> 1
        else -> 2
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = dimensionResource(id = R.dimen.height_header_min),
                        max = dimensionResource(id = R.dimen.height_header_max))
                    .background(primaryLight)
                    .padding(
                        top = dimensionResource(id = R.dimen.padding_24),
                        bottom = dimensionResource(id = R.dimen.padding_16)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.title),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("AppTitle")
                    )
                }
                Image(
                    painter = painterResource(R.drawable.page_turner_logo),
                    contentDescription = stringResource(R.string.logo_desc),
                    modifier = Modifier
                        .padding(end = dimensionResource(id = R.dimen.padding_16))
                        .testTag("LogoImage")
                )
                Button(onClick = { onNavigate("tts_test") }) {
                    Text("Test TTS")
                }

            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            // Display progress messages during auto-download
            if (downloadViewModel != null) {
                DownloadProgressIndicator(downloadStatus = downloadStatus)
            }

            // Responsive Bookshelf Grid
            Surface (
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .weight(1f)
                    .testTag("BookshelfGrid"),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_25)),
                tonalElevation = 2.dp
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(id = R.dimen.spacer_12)),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(id = R.dimen.spacer_12)
                    ),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(id = R.dimen.spacer_12)
                    )
                ) {
                    items(books) { book ->
                        BookRow(book = book) {
                            // Update lastAccessed when book is clicked
                            viewModel.updateLastAccessed(book.id)
                            onNavigate(AppScreen.TableOfContents.createRoute(book.id))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            Button(
                onClick = { onNavigate(AppScreen.DownloadBook.route) },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .testTag("AddBookButton")
            ) {
                Text(stringResource(R.string.add_book))
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))
        }
    }
}

@Composable
fun BookRow(book: Book, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_25)),
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_12)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_8)))
                BookCoverImage(
                    coverUrl = book.coverUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.image_height_200))
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.spacer_12)))

            Box(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Log.d("BookRow", "Navigating to bookId: ${book.id}")
                Text(
                    text = if (book.lastAccessed == book.dateCreated) {
                        "Date Created: ${book.dateCreated}"
                    } else {
                        "Last Accessed: ${book.lastAccessed}"
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

/**
 * Composable that loads and displays a book cover image from local storage using Coil
 */
@Composable
fun BookCoverImage(coverUrl: String, modifier: Modifier = Modifier) {
    /* Got from a codelab researched by me:
    https://developer.android.com/develop/ui/compose/graphics/images/loading */
    AsyncImage(
        model = File(coverUrl),
        contentDescription = "Book Cover",
        modifier = modifier,
        contentScale = ContentScale.Crop,
        error = painterResource(R.drawable.bookplaceholder),
        placeholder = painterResource(R.drawable.bookplaceholder)
    )
}

/**
 * Composable that displays progress messages during book download/parsing
 * Uses Flow to observe live updates from DownloadViewModel
 * Only shows messages during active operations (downloading, unzipping, parsing, saving)
 * Does not show error or success messages
 */
@Composable
fun DownloadProgressIndicator(downloadStatus: DownloadStatus) {
    // Only show progress during active operations, not for errors or success
    val showProgress = downloadStatus is DownloadStatus.Downloading ||
            downloadStatus is DownloadStatus.Unzipping ||
            downloadStatus is DownloadStatus.Parsing ||
            downloadStatus is DownloadStatus.Saving

    if (showProgress) {
        val statusMessage = when (downloadStatus) {
            is DownloadStatus.Downloading -> downloadStatus.message
            is DownloadStatus.Unzipping -> downloadStatus.message
            is DownloadStatus.Parsing -> downloadStatus.message
            is DownloadStatus.Saving -> downloadStatus.message
            else -> ""
        }

        val showLoading = true // Always show loading indicator during active operations

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(horizontal = dimensionResource(id = R.dimen.padding_16))
                .testTag("DownloadProgressIndicator"),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_16)),
            border = BorderStroke(
                dimensionResource(id = R.dimen.padding_1),
                MaterialTheme.colorScheme.outline
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.padding_16)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (showLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(id = R.dimen.padding_40))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.padding_8)))
                }

                Text(
                    text = statusMessage,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MobileDevProjectTheme {
        HomeScreen(
            onNavigate = {},
            downloadViewModel = null,
            widthSizeClass = WindowWidthSizeClass.Compact)
    }
}