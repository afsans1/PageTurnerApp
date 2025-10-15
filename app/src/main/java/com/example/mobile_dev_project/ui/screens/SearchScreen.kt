package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.primaryLight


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
                .background(primaryLight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center){
                Icon(
                    painter = painterResource(R.drawable.baseline_search_24),
                    contentDescription = "magnifying glass search icon", modifier = Modifier.size(40.dp)
                )
                //This code is from the Week-4-Jetpack-Compose-Navigation-And-Intents powerpoint slide 42
                CustomTextField(
                    //change the title to be in resources
                    title = "search", textState = "",
                    onTextChange = { searchText = it },
                )
                Icon(
                    painter = painterResource(R.drawable.outline_fullscreen_24),
                    contentDescription = "fullscreen icon", modifier = Modifier.size(40.dp)
                )
                Icon(
                    painter = painterResource(R.drawable.outline_menu_24),
                    contentDescription = "hamburger meun icon", modifier = Modifier.size(40.dp)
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


