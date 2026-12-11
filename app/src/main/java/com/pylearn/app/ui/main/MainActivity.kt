package com.pylearn.app.ui.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pylearn.app.assistant.AssistantScreen
import com.pylearn.app.ui.components.AchievementBannerHost
import com.pylearn.app.ui.exercise.ExerciseScreen
import com.pylearn.app.ui.lesson.LessonScreen
import com.pylearn.app.ui.lessons.LessonsScreen
import com.pylearn.app.ui.profile.ProfileScreen
import com.pylearn.app.ui.results.ResultsScreen
import com.pylearn.app.ui.test.TestScreen
import com.pylearn.app.ui.theme.PyLearnTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PyLearnTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PyLearnApp()
                        AchievementBannerHost(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

private object Routes {
    const val MAIN = "main"
    const val LESSONS = "lessons/{topicId}"
    const val LESSON = "lesson/{lessonId}"
    const val EXERCISE = "exercise/{exerciseId}"
    const val TEST = "test/{topicId}"
    const val RESULTS = "results/{lessonId}/{topicId}"
    const val PROFILE = "profile"
    const val ASSISTANT = "assistant"
}

@Composable
fun PyLearnApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) {
            MainScreen(
                onTopicClick = { topicId -> navController.navigate("lessons/$topicId") },
                onContinue = { topicId, lessonId ->
                    // Кладём в стек список уроков темы, чтобы «назад» вёл к нему
                    navController.navigate("lessons/$topicId")
                    navController.navigate("lesson/$lessonId")
                },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onAssistantClick = { navController.navigate(Routes.ASSISTANT) }
            )
        }

        composable(
            route = Routes.LESSONS,
            arguments = listOf(navArgument("topicId") { type = NavType.IntType })
        ) {
            LessonsScreen(
                onLessonClick = { lessonId -> navController.navigate("lesson/$lessonId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
        ) {
            LessonScreen(
                onBack = { navController.popBackStack() },
                onExerciseClick = { exerciseId -> navController.navigate("exercise/$exerciseId") },
                onTestClick = { topicId -> navController.navigate("test/$topicId") },
                onLessonComplete = { lessonId, topicId ->
                    navController.navigate("results/$lessonId/$topicId")
                }
            )
        }

        composable(
            route = Routes.EXERCISE,
            arguments = listOf(navArgument("exerciseId") { type = NavType.IntType })
        ) {
            ExerciseScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.TEST,
            arguments = listOf(navArgument("topicId") { type = NavType.IntType })
        ) {
            TestScreen(
                onClose = { navController.popBackStack() },
                onFinish = { navController.popBackStack(Routes.MAIN, inclusive = false) }
            )
        }

        composable(
            route = Routes.RESULTS,
            arguments = listOf(
                navArgument("lessonId") { type = NavType.IntType },
                navArgument("topicId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getInt("topicId") ?: 1
            ResultsScreen(
                onNextLesson = { nextLessonId ->
                    // Оставляем в стеке список уроков темы: main -> lessons -> lesson(next)
                    navController.navigate("lesson/$nextLessonId") {
                        popUpTo(Routes.LESSONS) { inclusive = false }
                    }
                },
                onTakeTest = {
                    navController.navigate("test/$topicId") {
                        popUpTo(Routes.LESSONS) { inclusive = false }
                    }
                },
                onBackToTopics = { navController.popBackStack(Routes.MAIN, inclusive = false) }
            )
        }

        composable(Routes.ASSISTANT) {
            AssistantScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
