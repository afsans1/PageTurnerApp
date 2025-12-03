package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.SearchResult
import com.example.mobile_dev_project.data.SearchViewModel
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.primaryLight
import java.io.File
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.fontResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


@Composable
fun SearchScreen(chapterId: Int, chapter: Chapter, chapters: List<Chapter>, onNavigate: (String) -> Unit, searchViewModel: SearchViewModel) {
    val coroutineScope = rememberCoroutineScope()

    var searchInput by rememberSaveable { mutableStateOf("") }
    val searchResults by searchViewModel.searchResults.collectAsState()
    var searched by rememberSaveable { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("SearchSurface")
    ) {
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("SearchColumn"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,

        ) {
        SearchScreenHeader(
            modifier = Modifier,
            onNavigate = onNavigate,
            chapter = chapter
        )

        // Text field to update the searched book
        Row (horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            // This code is from the Week-4-Jetpack-Compose-Navigation-And-Intents powerpoint slide 42
            CustomTextField(
                title = "Search Book",
                textState = searchInput,

                onTextChange = { newText ->
                    searchInput = newText
                    searched = false
                    searchViewModel.clearSearchResults()
                },
                searchInput,
                searchViewModel,
                chapter,
                chapters,
                coroutineScope,
            )
            Icon(
                painter = painterResource(R.drawable.baseline_search_24),
                contentDescription = "search icon",
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.padding_40))
                    .clickable {
                        coroutineScope.launch{
                            if (searchInput.isNotEmpty()) {
                                searched = true
                                searchViewModel.searchBook(
                                    query = searchInput,
                                    chapters = chapters
                                )
                            }
                        }

                    }
                    .padding(5.dp)
            )
        }


        // Column to display all results from SearchViewModel
        val scrollState = rememberScrollState()

        Column (
            modifier = Modifier
                .fillMaxHeight(0.5f)
                .verticalScroll(scrollState)
        ) {
        if (searchResults.isEmpty() && searchInput.isEmpty()) {
            Text("Enter a search term to view results")
        }
            else if(searched == true && searchResults.isNotEmpty()){
                Text("No results founds.")

        }

        searchResults.forEach {
                Row (
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .fillMaxHeight(0.15f)
                        .padding(5.dp)
                        .border(1.dp, Color.Black)
                        .clickable{
                            onNavigate(AppScreen.Reading.createRoute(it.chapterId))
                        }
                ) {
                    Text(it.snippet)
                }
            }
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(id = R.dimen.padding_100))
            .background(primaryLight)
            .padding(dimensionResource(id = R.dimen.padding_10))
            .testTag("SearchFooter"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically){
        }
    }
}

//This code is from the Week-4-Jetpack-Compose-Navigation-And-Intents powerpoint slide 40
@Composable
fun CustomTextField (title: String, textState: String, onTextChange: (String) -> Unit, searchInput: String, searchViewModel: SearchViewModel, chapter: Chapter, chapters: List<Chapter>, coroutineScope: CoroutineScope)
{
    OutlinedTextField (value = textState, onValueChange = { onTextChange(it) },
        singleLine = true,
        label = { Text(title) },
        textStyle = TextStyle (fontWeight = FontWeight.Bold, fontSize = 30.sp),
        modifier = Modifier.testTag("CustomTextField").fillMaxWidth(0.7f)
            //Used the following link to figure out how to do an action when Enter button is clicked:
            // https://developer.android.com/develop/ui/compose/touch-input/keyboard-input/commands
        .onPreviewKeyEvent {
            if (it.type == KeyEventType.KeyUp && it.key == Key.Enter) {
                coroutineScope.launch{
                    if (searchInput.isNotEmpty()) {
                        searchViewModel.searchBook(
                            query = searchInput,
                            chapters = chapters
                        )
                    }
                }
                true
            } else {
                false
            }
        }
    )
}

@Composable
fun SearchScreenHeader(
    modifier: Modifier,
    onNavigate: (String) -> Unit,
    chapter: Chapter
) {

    Row(modifier = Modifier
        .fillMaxWidth()
        .height(dimensionResource(id = R.dimen.padding_100))
        .background(primaryLight)
        .testTag("SearchHeaderRow"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center){

    Icon(
        painter = painterResource(R.drawable.outline_fullscreen_24),
        contentDescription = "fullscreen icon",
        modifier = Modifier
            .size(dimensionResource(id = R.dimen.padding_40))
            .clickable { onNavigate(AppScreen.Reading.createRoute(chapter.chapterId)) }
    )
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun SearchScreenPreview() {
//    MobileDevProjectTheme {
//        SearchScreen(onNavigate = {}, null)
//    }
//}
