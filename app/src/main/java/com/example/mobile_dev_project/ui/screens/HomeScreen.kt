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

/**
 * Main composable for the HomeScreen that displays the user's book collection.
 *
 * This screen shows:
 * - App header with title and logo
 * - Bookshelf grid displaying all saved books
 * - Add book button to download new books
 * - Download progress indicator (when downloading)
 *
 * The screen automatically downloads books from predefined URLs on first launch
 * and saves them to the database with their chapters.
 *
 * @param onNavigate Callback function to handle navigation to other screens
 * @param downloadViewModel Optional DownloadViewModel for downloading books. If null, auto-download is disabled.
 * @param viewModel BookViewModel for managing book data. Defaults to Hilt-injected instance.
 * @param widthSizeClass Window width size class to determine responsive layout (number of columns in grid)
 */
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
            HomeScreenHeader()

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            // Display progress messages during auto-download
            if (downloadViewModel != null) {
                DownloadProgressIndicator(downloadStatus = downloadStatus)
            }

            BookshelfGrid(
                books = books,
                columns = columns,
                modifier = Modifier.weight(1f),
                onBookClick = { book ->
                    viewModel.updateLastAccessed(book.id)
                    viewModel.selectBook(book.id)
                    onNavigate(AppScreen.TableOfContents.createRoute(book.id))
                }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            AddBookButton(
                onNavigate = { onNavigate(AppScreen.DownloadBook.route) }
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))
        }
    }
}

/**
 * Composable for the HomeScreen header containing app title and logo.
 *
 * Displays the app title "Page Turner App" centered with the app logo on the right side.
 * Uses primaryLight background color and has responsive height constraints.
 */
@Composable
fun HomeScreenHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(
                min = dimensionResource(id = R.dimen.height_header_min),
                max = dimensionResource(id = R.dimen.height_header_max)
            )
            .background(primaryLight)
            .padding(
                top = dimensionResource(id = R.dimen.padding_24),
                bottom = dimensionResource(id = R.dimen.padding_16)
            ),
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
    }
}

/**
 * Composable for the bookshelf grid displaying all books in a responsive grid layout.
 *
 * Displays books in a LazyVerticalGrid with a configurable number of columns.
 * Each book is displayed as a BookRow that can be clicked to navigate to the book's table of contents.
 *
 * @param books List of books to display in the grid
 * @param columns Number of columns in the grid (typically 1 for compact, 2 for expanded)
 * @param modifier Modifier to be applied to the grid container. Use Modifier.weight() for flexible sizing.
 * @param onBookClick Callback function invoked when a book is clicked, receives the clicked Book
 */
@Composable
fun BookshelfGrid(
    books: List<Book>,
    columns: Int,
    modifier: Modifier = Modifier,
    onBookClick: (Book) -> Unit
) {
    Surface (
        modifier = modifier
            .fillMaxWidth(0.8f)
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
                    onBookClick(book)
                }
            }
        }
    }
}

/**
 * Composable for the add book button that navigates to the download book screen.
 *
 * Displays a button that allows users to manually download new books.
 * The button takes up 50% of the screen width and is centered.
 *
 * @param onNavigate Callback function invoked when the button is clicked to navigate to download screen
 */
@Composable
fun AddBookButton(
    onNavigate: () -> Unit
) {
    Button(
        onClick = onNavigate,
        modifier = Modifier
            .fillMaxWidth(0.5f)
            .testTag("AddBookButton")
    ) {
        Text(stringResource(R.string.add_book))
    }
}

/**
 * Composable for displaying a single book row in the bookshelf grid.
 *
 * Shows the book's title, cover image, and last accessed/date created information.
 * The row is clickable and displays in a horizontal layout with the cover image
 * and title on the left (60% width) and the date information on the right (40% width).
 *
 * @param book The Book object to display
 * @param onClick Callback function invoked when the book row is clicked
 */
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
                        stringResource(R.string.date_created, book.dateCreated)
                    } else {
                        stringResource(R.string.last_accessed, book.lastAccessed)
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

/**
 * Composable that loads and displays a book cover image from local storage using Coil.
 *
 * Uses AsyncImage from Coil to load the image from the file system.
 * Shows a placeholder image while loading or if the image fails to load.
 *
 * Reference: https://developer.android.com/develop/ui/compose/graphics/images/loading
 *
 * @param coverUrl Local file path to the book cover image
 * @param modifier Modifier to be applied to the image
 */
@Composable
fun BookCoverImage(coverUrl: String, modifier: Modifier = Modifier) {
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

/**
 * Preview composable for HomeScreen used in Android Studio's design preview.
 *
 * Shows a preview of the HomeScreen with no download view model and compact width.
 */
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