package com.wesleyng.citizenapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.wesleyng.citizenapp.ui.screen.splash.SplashScreen
import com.wesleyng.citizenapp.ui.screen.onboarding.OnboardingScreen
import com.wesleyng.citizenapp.ui.screen.home.HomeScreen
import com.wesleyng.citizenapp.ui.screen.dictionary.DictionaryScreen
import com.wesleyng.citizenapp.ui.screen.question.QuestionScreen
import com.wesleyng.citizenapp.ui.screen.flashcard.FlashcardScreen
import com.wesleyng.citizenapp.ui.screen.quiz.QuizSelectScreen
import com.wesleyng.citizenapp.ui.screen.quiz.QuizQuestionScreen
import com.wesleyng.citizenapp.ui.screen.quiz.QuizResultScreen
import com.wesleyng.citizenapp.ui.screen.settings.SettingsScreen
import com.wesleyng.citizenapp.ui.screen.dashboard.DashboardScreen
import com.wesleyng.citizenapp.ui.screen.writing.WritingScreen
import com.wesleyng.citizenapp.ui.screen.writing.WritingTestResultScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        // Onboarding Screen
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }


        // Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToFlashcards = { navController.navigate(Screen.Flashcards.route) },
                onNavigateToQuiz = { navController.navigate(Screen.Quiz.route) },
                onNavigateToWriting = { navController.navigate(Screen.WritingTest.route) }
            )
        }

        // Dictionary Screen
        composable(Screen.Dictionary.route) {
            DictionaryScreen(navController)
        }

        // Question Screen
        composable(Screen.Question.route) {
            QuestionScreen()
        }

        // Dashboard Screen
        composable(Screen.Dashboard.route) {
            DashboardScreen()
        }

        // Quiz Select Screen (entry point)
        composable(Screen.Quiz.route) {
            QuizSelectScreen(
                onNavigateToQuiz = { questionCount ->
                    navController.navigate(Screen.QuizQuestion.createRoute(questionCount))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Quiz Question Screen (with parameter)
        composable(
            route = Screen.QuizQuestion.route,
            arguments = listOf(
                navArgument("questionCount") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val questionCount = backStackEntry.arguments?.getInt("questionCount") ?: 10
            QuizQuestionScreen(
                questionCount = questionCount,
                onNavigateToResult = { correct, incorrect, total ->
                    navController.navigate(
                        Screen.QuizResult.createRoute(correct, incorrect, total)
                    ) {
                        popUpTo(Screen.Quiz.route) { inclusive = false }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Quiz Result Screen
        composable(
            route = Screen.QuizResult.route,
            arguments = listOf(
                navArgument("correct") { type = NavType.IntType },
                navArgument("incorrect") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val correct = backStackEntry.arguments?.getInt("correct") ?: 0
            val incorrect = backStackEntry.arguments?.getInt("incorrect") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0

            QuizResultScreen(
                correctAnswers = correct,
                incorrectAnswers = incorrect,
                totalQuestions = total,
                onNavigateToHome = {
                    // Go to Home and clear everything up to Home (or start destination) to avoid popping to a missing dest
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onRetakeQuiz = {
                    // Return to quiz entry and clear result/question screens
                    navController.navigate(Screen.Quiz.route) {
                        popUpTo(Screen.Quiz.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Writing Test Screen
        composable(Screen.WritingTest.route) {
            WritingScreen(
                onNavigateToResult = { correct, incorrect, total ->
                    navController.navigate(
                        Screen.WritingTestResult.createRoute(correct, incorrect, total)
                    ) {
                        popUpTo(Screen.WritingTest.route) { inclusive = false }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Writing Test Result Screen
        composable(
            route = Screen.WritingTestResult.route,
            arguments = listOf(
                navArgument("correct") { type = NavType.IntType },
                navArgument("incorrect") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val correct = backStackEntry.arguments?.getInt("correct") ?: 0
            val incorrect = backStackEntry.arguments?.getInt("incorrect") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0

            WritingTestResultScreen(
                correctAnswers = correct,
                incorrectAnswers = incorrect,
                totalQuestions = total,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onRetakeTest = {
                    navController.navigate(Screen.WritingTest.route) {
                        popUpTo(Screen.WritingTest.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Flashcards Screen
        composable(Screen.Flashcards.route) {
            FlashcardScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen()
        }

        // Resources Screen
        composable(Screen.Resources.route) {
            // ResourcesScreen(
            //     navController = navController,
            //     onNavigateBack = { navController.popBackStack() }
            // )
        }
    }
}