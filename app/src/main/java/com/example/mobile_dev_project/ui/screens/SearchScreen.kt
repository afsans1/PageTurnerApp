package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.ui.theme.primaryLight
import com.example.mobile_dev_project.R
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight


@Composable @Preview
fun SearchScreen() {
    var searchText by remember { mutableStateOf("") }
    Surface(
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,

            ) {
            Row(modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(primaryLight)
                .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center){
                Icon(
                    painter = painterResource(R.drawable.baseline_search_24),
                    contentDescription = "magnifying glass search icon", modifier = Modifier.size(60.dp)
                )
                //This code is from the Week-4-Jetpack-Compose-Navigation-And-Intents powerpoint slide 42
                CustomTextField(
                    //change the title to be in resources
                    title = "search", textState = "",
                    onTextChange = { searchText = it }
                )
                Icon(
                    painter = painterResource(R.drawable.outline_fullscreen_24),
                    contentDescription = "fullscreen icon", modifier = Modifier.size(60.dp)
                )

            }
            Text(
                text = "Lorem ipsum dolor sit amet. Sed autem fugiat et repudiandae quia est laudantium atque cum tempore tenetur At natus voluptatem. Cum magni amet ut itaque quia qui voluptatem quisquam a asperiores aliquid qui eveniet fugit. \n" +
                        "Et deserunt debitis eum dolor non maxime iusto aut optio nisi est voluptates similique. Sed porro doloremque sit nihil voluptate est quos fugit qui porro distinctio eum deleniti quae.",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(30.dp),
                fontSize = 20.sp
            )

            Row(modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(primaryLight)
                .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically){
                Icon(
                    painter = painterResource(R.drawable.outline_arrow_back_24),
                    contentDescription = "back arrow", modifier = Modifier.size(60.dp)
                )
                Icon(
                    painter = painterResource(R.drawable.outline_arrow_forward_24),
                    contentDescription = "forward arrow", modifier = Modifier.size(60.dp)
                )
            }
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
        textStyle = TextStyle (fontWeight = FontWeight.Bold, fontSize = 30.sp)
    )
}


