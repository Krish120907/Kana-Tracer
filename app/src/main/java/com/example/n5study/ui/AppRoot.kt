package com.example.n5study.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.n5study.ui.nav.Routes
import com.example.n5study.ui.nav.Tab
import com.example.n5study.ui.screens.HomeScreen
import com.example.n5study.ui.screens.PracticeScreen
import com.example.n5study.ui.screens.ProgressScreen
import com.example.n5study.ui.screens.SettingsScreen
import com.example.n5study.ui.screens.TestScreen
import com.example.n5study.ui.screens.learn.LearnScreen
import com.example.n5study.ui.screens.practice.FlashcardsScreen
import com.example.n5study.ui.screens.practice.GrammarDrillScreen
import com.example.n5study.ui.screens.practice.KanaTraceScreen
import com.example.n5study.ui.screens.practice.ListeningScreen
import com.example.n5study.ui.screens.practice.ReadingScreen

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon(), contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.HOME.route) { HomeScreen(onOpenSettings = { navController.navigate(Routes.SETTINGS) }) }
            composable(Tab.LEARN.route) { LearnScreen(onTraceKana = { index -> navController.navigate("${Routes.KANA_TRACE}/$index") }) }
            composable(Tab.PRACTICE.route) {
                PracticeScreen(
                    onOpenKanaTrace = { navController.navigate("${Routes.KANA_TRACE}/-1") },
                    onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) },
                    onOpenGrammarDrill = { navController.navigate(Routes.GRAMMAR_DRILL) },
                    onOpenReading = { navController.navigate(Routes.READING) },
                    onOpenListening = { navController.navigate(Routes.LISTENING) },
                )
            }
            composable(Tab.TEST.route) { TestScreen() }
            composable(Tab.PROGRESS.route) { ProgressScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.FLASHCARDS) { FlashcardsScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.GRAMMAR_DRILL) { GrammarDrillScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.READING) { ReadingScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.LISTENING) { ListeningScreen(onBack = { navController.popBackStack() }) }
            composable("${Routes.KANA_TRACE}/{index}", arguments = listOf(navArgument("index") { type = NavType.IntType; defaultValue = -1 })) {
                KanaTraceScreen(
                    initialIndex = it.arguments?.getInt("index") ?: -1,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun Tab.icon() = when (this) {
    Tab.HOME -> Icons.Filled.Home
    Tab.LEARN -> Icons.Filled.List
    Tab.PRACTICE -> Icons.Filled.Edit
    Tab.TEST -> Icons.Filled.Star
    Tab.PROGRESS -> Icons.Filled.CheckCircle
}
