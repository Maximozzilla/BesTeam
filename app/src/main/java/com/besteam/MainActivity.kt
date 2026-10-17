package com.besteam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.besteam.data.PmpRepository
import com.besteam.ui.AchievementsScreen
import com.besteam.ui.HomeScreen
import com.besteam.ui.LearningScreen
import com.besteam.ui.LessonScreen
import com.besteam.ui.MainViewModel
import com.besteam.ui.ModulesScreen
import com.besteam.ui.QuizScreen
import com.besteam.ui.theme.BesTeamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Loads saved scores, lessons, and achievements from disk. Safe to call repeatedly.
        PmpRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            BesTeamTheme {
                PmpApp()
            }
        }
    }
}

@Composable
fun PmpApp() {
    val navController = rememberNavController()
    val mainViewModel: MainViewModel = viewModel()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = mainViewModel,
                    onNavigateToModules = { navController.navigate("modules") },
                    onNavigateToLearning = { navController.navigate("learning") },
                    onNavigateToAchievements = { navController.navigate("achievements") }
                )
            }
            composable("modules") {
                ModulesScreen(
                    viewModel = mainViewModel,
                    onModuleSelected = { moduleId -> navController.navigate("quiz/$moduleId") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("learning") {
                LearningScreen(
                    viewModel = mainViewModel,
                    onLessonSelected = { lessonId -> navController.navigate("lesson/$lessonId") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "lesson/{lessonId}",
                arguments = listOf(navArgument("lessonId") { defaultValue = "" })
            ) { backStackEntry ->
                LessonScreen(
                    lessonId = backStackEntry.arguments?.getString("lessonId") ?: "",
                    onBack = { navController.popBackStack() }
                )
            }
            composable("achievements") {
                AchievementsScreen(
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "quiz/{moduleId}",
                arguments = listOf(navArgument("moduleId") { defaultValue = "" })
            ) { backStackEntry ->
                QuizScreen(
                    moduleId = backStackEntry.arguments?.getString("moduleId") ?: "",
                    onBack = { navController.popBackStack() },
                    onOpenLesson = { lessonId -> navController.navigate("lesson/$lessonId") }
                )
            }
        }
    }
}
