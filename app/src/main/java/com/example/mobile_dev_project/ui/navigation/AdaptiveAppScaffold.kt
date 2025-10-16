package com.example.mobile_dev_project.ui.navigation

import android.widget.RemoteViews
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun AdaptiveAppScaffold(
    widthSizeClass: WindowWidthSizeClass,
    navController: NavHostController
) {
    when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            Scaffold (
                bottomBar = { BottomNavigationBar(navController) }
            ){ innerPadding ->
                AppNavHost(
                    navController = navController,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        WindowWidthSizeClass.Medium -> {
            Row {
                NavigationRailComponent(navController)
                AppNavHost(
                    navController = navController,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        WindowWidthSizeClass.Expanded -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    DrawerNavigationContent(navController)
                }
            ) {
                AppNavHost(
                    navController = navController,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        else -> {

        }
    }
}