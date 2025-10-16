package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight


@Composable
fun ReadingScreen(onNavigate: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,

            ){
            ReadingScreenHeader(modifier = Modifier, onNavigate = onNavigate)
            Row(
                modifier = Modifier.
                horizontalScroll(rememberScrollState()).
                verticalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center ){
                Text(
                    text = "Lorem ipsum dolor sit amet. \nSed autem fugiat et repudiandae quia est \nlaudantium atque cum tempore tenetur At \nnatus voluptatem. \nCum magni amet ut itaque quia qui voluptatem quisquam \na asperiores aliquid qui eveniet fugit. \n",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier
                        .padding(dimensionResource(id = R.dimen.padding_30))
                        .testTag("text1"),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Left
                )

                Text(
                    text =  "Et deserunt debitis eum dolor \nnon maxime iusto aut optio nisi est \nvoluptates similique. Sed porro doloremque \nsit nihil voluptate est quos fugit \nqui porro distinctio eum deleniti quae.",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier
                        .padding(dimensionResource(id = R.dimen.padding_30))
                        .testTag("text2"),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Left
                )
            }

            ReadingScreenFooter(modifier = Modifier)
        }
    }
}

@Composable
fun ReadingScreenHeader(modifier: Modifier, onNavigate: (String) -> Unit ){
    Row(modifier = Modifier
        .fillMaxWidth()
        .height(dimensionResource(id = R.dimen.padding_100))
        .background(primaryLight)
        .padding(dimensionResource(id = R.dimen.padding_10)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        Text(text = "Book Name: Chapter #", fontSize = 30.sp)
        Spacer(Modifier.width(dimensionResource(id = R.dimen.padding_10)))
        Icon(
            painter = painterResource(R.drawable.outline_x_circle_24),
            contentDescription = "exit icon",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_40))
                .clickable{onNavigate(AppScreen.Search.route)}
                .testTag("exitButton")
        )
    }
}

@Composable
fun ReadingScreenFooter(modifier: Modifier ) {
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
                .testTag("backArrow"),
        )
        Icon(
            painter = painterResource(R.drawable.outline_arrow_forward_24),
            contentDescription = "forward arrow",
            modifier = Modifier
                .size(dimensionResource(id = R.dimen.padding_60))
                .testTag("frontArrow"),
        )
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ReadingScreenPreview() {
    MobileDevProjectTheme {
        ReadingScreen(onNavigate = {})
    }
}