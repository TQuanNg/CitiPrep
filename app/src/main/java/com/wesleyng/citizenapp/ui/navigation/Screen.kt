package com.wesleyng.citizenapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.wesleyng.citizenapp.R

sealed class Screen(
    val route: String,
    val title: String,
    val titleResId: Int,
    val icon: ImageVector? = null
) {
    object Splash : Screen(
        route = "splash",
        title = "Splash",
        titleResId = R.string.title_splash
    )

    object Onboarding : Screen(
        route = "onboarding",
        title = "Welcome",
        titleResId = R.string.title_onboarding
    )

    object Home : Screen(
        route = "home",
        title = "Home",
        titleResId = R.string.title_home,
        icon = Icons.Default.Home
    )

    object Quiz : Screen(
        route = "quiz",
        title = "Quiz",
        titleResId = R.string.title_quiz
    )

    object QuizSelect : Screen(
        route = "quiz_select",
        title = "Select Quiz",
        titleResId = R.string.title_quiz_select
    )

    object QuizQuestion : Screen(
        route = "quiz_question/{questionCount}",
        title = "Quiz Question",
        titleResId = R.string.title_quiz_question
    ) {
        fun createRoute(questionCount: Int) = "quiz_question/$questionCount"
    }

    object QuizResult : Screen(
        route = "quiz_result/{correct}/{incorrect}/{total}",
        title = "Quiz Result",
        titleResId = R.string.title_quiz_result
    ) {
        fun createRoute(correct: Int, incorrect: Int, total: Int) =
            "quiz_result/$correct/$incorrect/$total"
    }

    object WritingTest : Screen(
        route = "writing_test",
        title = "Writing Test",
        titleResId = R.string.title_writing_test
    )

    object WritingTestResult : Screen(
        route = "writing_test_result/{correct}/{incorrect}/{total}",
        title = "Writing Test Result",
        titleResId = R.string.title_writing_test_result
    ) {
        fun createRoute(correct: Int, incorrect: Int, total: Int) =
            "writing_test_result/$correct/$incorrect/$total"
    }

    object Flashcards : Screen(
        route = "flashcards",
        title = "Flashcards",
        titleResId = R.string.title_flashcards
    )

    object Dictionary : Screen(
        route = "dictionary",
        title = "Dictionary",
        titleResId = R.string.title_dictionary,
        icon = Icons.Default.Book
    )

    object Question : Screen(
        route = "question",
        title = "Questions",
        titleResId = R.string.title_questions,
        icon = Icons.Default.Quiz
    )

    object Settings : Screen(
        route = "settings",
        title = "Settings",
        titleResId = R.string.title_settings
    )

    object Resources : Screen(
        route = "resources",
        title = "Resources",
        titleResId = R.string.title_dashboard
    )

    object Dashboard : Screen(
        route = "dashboard",
        title = "Dashboard",
        titleResId = R.string.title_dashboard,
        icon = Icons.Default.BarChart
    )

    companion object {
        val bottomNavScreens = listOf(Home, Dictionary, Question, Dashboard)
        val allScreens = listOf(
            Splash,
            Onboarding,
            Home,
            Quiz,
            QuizSelect,
            QuizQuestion,
            QuizResult,
            WritingTest,
            WritingTestResult,
            Flashcards,
            Dictionary,
            Question,
            Settings,
            Resources,
            Dashboard
        )
    }
}