package com.example.planneroktest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.planneroktest.ui.nav.NavGraph
import com.example.planneroktest.ui.nav.Routes
import com.example.planneroktest.ui.root.RootViewModel

@Composable
fun PlannerOkRoot() {
    val navController = rememberNavController()
    val vm: RootViewModel = hiltViewModel()
    val startRoute by vm.startRoute.collectAsState()

    LaunchedEffect(startRoute) {
        if (startRoute != null) {
            navController.navigate(startRoute!!) {
                popUpTo(Routes.Splash.route) { inclusive = true }
            }
        }
    }

    NavGraph(navController = navController, initialRoute = Routes.Splash.route)
}
