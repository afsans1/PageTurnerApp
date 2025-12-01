package com.example.mobile_dev_project.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.SearchViewModel
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File


@Composable
fun SearchScreen(onNavigate: (String) -> Unit, searchViewModel: SearchViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var searchInput by rememberSaveable { mutableStateOf("") }
    val searchResults by searchViewModel.searchResults.collectAsState()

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
            bookId = 1, //hard coded to test
            onNavigate = onNavigate
        )

        // Text field to update the searched book
        CustomTextField(
            title = "Search Book",
            textState = searchInput,
            onTextChange = {
                if (searchInput.isNotEmpty()){
                    searchViewModel.searchChapters(
                        query=searchInput,
                        bookFile= File("")
                    )
                }
            }

        )

        // Column to display all results from SearchViewModel
        Column {
            searchResults.forEach {
                Row {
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
fun CustomTextField (title: String, textState: String, onTextChange: (String) -> Unit)
{
    OutlinedTextField (value = textState, onValueChange = { onTextChange(it) },
        singleLine = true,
        label = { Text(title) },
        textStyle = TextStyle (fontWeight = FontWeight.Bold, fontSize = 30.sp),
        modifier = Modifier.testTag("CustomTextField")
    )
}

@Composable
fun SearchScreenHeader(
    modifier: Modifier,
    bookId: Int,
    onNavigate: (String) -> Unit
) {

    var searchText by remember { mutableStateOf("") }

    Row(modifier = Modifier
        .fillMaxWidth()
        .height(dimensionResource(id = R.dimen.padding_100))
        .background(primaryLight)
        .testTag("SearchHeaderRow"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center){
    Icon(
        painter = painterResource(R.drawable.baseline_search_24),
        contentDescription = "magnifying glass search icon", modifier = Modifier.size(dimensionResource(id = R.dimen.padding_40))
    )
    //This code is from the Week-4-Jetpack-Compose-Navigation-And-Intents powerpoint slide 42
    CustomTextField(
        //change the title to be in resources
        title = "search", textState = "",
        onTextChange = { searchText = it },
    )
    Icon(
        painter = painterResource(R.drawable.outline_fullscreen_24),
        contentDescription = "fullscreen icon",
        modifier = Modifier
            .size(dimensionResource(id = R.dimen.padding_40))
            .clickable { onNavigate(AppScreen.Reading.route) }
    )
        Icon(
            painter = painterResource(R.drawable.outline_menu_24),
            contentDescription = "hamburger menu icon",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable {
                    onNavigate(AppScreen.TableOfContents.createRoute(bookId))
                    Log.d("TableOfContents", "Received bookId: $bookId")
                }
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
