package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R

@Composable
fun DownloadBookScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row (
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Page Turner App",
                    style = MaterialTheme.typography.headlineSmall
                )
                Image(
                    painter = painterResource(R.drawable.page_turner_logo),
                    contentDescription = "Logo for Page Turner App"
                )

            }

            HorizontalDivider(modifier = Modifier.height(32.dp))

            Text(
                text = "Enter a url for a HTML-formatted book:",
                fontWeight = FontWeight.Bold)

            // This state variable should be moved to the View Model
            var bookUrl by rememberSaveable { mutableStateOf("") }
            val onBookUrlChange = { newUrl :String -> bookUrl = newUrl}

            OutlinedTextField(
                value = bookUrl,
                onValueChange = onBookUrlChange,
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(0.9f)
            )




            Surface (
                modifier = Modifier
                    .padding(15.dp)
                    .fillMaxWidth(0.9f)
                    .height(120.dp)
                    .verticalScroll(rememberScrollState()),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    modifier = Modifier.padding(15.dp),
                    text="Error/Output Log",
                    fontWeight = FontWeight.Bold
                )
            }

            Button (
                onClick = { /** TODO: use view model to download book **/ }
            ){
                Text(
                    text= "Download Book",
                    fontWeight = FontWeight.Bold)
            }



        }
    }
}