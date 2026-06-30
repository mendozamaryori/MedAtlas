package com.medatlas.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.medatlas.features.authentication.LoginScreen
import com.medatlas.features.authentication.LoginViewModel
import com.medatlas.features.authentication.SplashScreen
import com.medatlas.features.authentication.SplashViewModel
import com.medatlas.features.courses.CourseDetailScreen
import com.medatlas.features.courses.CourseDetailViewModel
import com.medatlas.features.courses.CoursesCatalogScreen
import com.medatlas.features.courses.CoursesViewModel
import com.medatlas.features.courses.LessonScreen
import com.medatlas.features.courses.LessonViewModel
import com.medatlas.features.courses.SearchScreen
import com.medatlas.features.courses.SearchViewModel
import com.medatlas.features.profile.AchievementsScreen
import com.medatlas.features.profile.AchievementsViewModel
import com.medatlas.features.profile.CertificatesScreen
import com.medatlas.features.profile.CertificatesViewModel
import com.medatlas.features.profile.HistoryScreen
import com.medatlas.features.profile.HistoryViewModel
import com.medatlas.features.profile.SettingsScreen
import com.medatlas.features.profile.SettingsViewModel
import com.medatlas.features.quiz.QuizScreen
import com.medatlas.features.quiz.QuizViewModel
import org.koin.compose.koinInject

@Composable
fun MedAtlasNavHost(navController: NavHostController, userId: String) {
    val slideIn: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.EnterTransition = {
        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeIn(tween(300))
    }
    val slideOut: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.ExitTransition = {
        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeOut(tween(300))
    }
    val popIn: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.EnterTransition = {
        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeIn(tween(300))
    }
    val popOut: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.ExitTransition = {
        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeOut(tween(300))
    }
    NavHost(
        navController,
        startDestination = MedAtlasRoute.Splash.route,
        enterTransition = slideIn,
        exitTransition = slideOut,
        popEnterTransition = popIn,
        popExitTransition = popOut,
    ) {
        composable(MedAtlasRoute.Splash.route) {
            SplashScreen(koinInject<SplashViewModel>())
        }
        composable(MedAtlasRoute.Login.route) {
            LoginScreen(koinInject<LoginViewModel>())
        }
        composable(MedAtlasRoute.Main.route) {
            MainScaffold(
                userId = userId,
                onSettings = { navController.navigate(MedAtlasRoute.Settings.route) },
                onOpenCourses = { navController.navigate(MedAtlasRoute.Courses.route) },
                onOpenCourse = { navController.navigate(MedAtlasRoute.CourseDetail.create(it)) },
                onHistory = { navController.navigate(MedAtlasRoute.History.route) },
                onAchievements = { navController.navigate(MedAtlasRoute.Achievements.route) },
                onSearch = { navController.navigate(MedAtlasRoute.Search.route) },
                onCertificates = { navController.navigate(MedAtlasRoute.Certificates.route) },
            )
        }
        composable(MedAtlasRoute.Settings.route) { SettingsScreen(koinInject<SettingsViewModel>()) }
        composable(MedAtlasRoute.History.route) {
            HistoryScreen(
                viewModel = koinInject<HistoryViewModel>(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(MedAtlasRoute.Achievements.route) {
            AchievementsScreen(
                viewModel = koinInject<AchievementsViewModel>(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(MedAtlasRoute.Certificates.route) {
            CertificatesScreen(
                viewModel = koinInject<CertificatesViewModel>(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(MedAtlasRoute.Search.route) {
            SearchScreen(
                viewModel = koinInject<SearchViewModel>(),
                onOpenCourse = { navController.navigate(MedAtlasRoute.CourseDetail.create(it)) },
                onOpenLesson = { navController.navigate(MedAtlasRoute.LessonDetail.create(it)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(MedAtlasRoute.Courses.route) {
            CoursesCatalogScreen(
                viewModel = koinInject<CoursesViewModel>(),
                onOpenCourse = { navController.navigate(MedAtlasRoute.CourseDetail.create(it)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            MedAtlasRoute.CourseDetail.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
        ) { entry ->
            CourseDetailScreen(
                viewModel = koinInject<CourseDetailViewModel>(),
                courseId = entry.arguments?.getString("courseId").orEmpty(),
                onOpenLesson = { navController.navigate(MedAtlasRoute.LessonDetail.create(it)) },
                onStartQuiz = { navController.navigate(MedAtlasRoute.Quiz.create(it)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            MedAtlasRoute.Quiz.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
        ) { entry ->
            QuizScreen(
                viewModel = koinInject<QuizViewModel>(),
                courseId = entry.arguments?.getString("courseId").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            MedAtlasRoute.LessonDetail.route,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType }),
        ) { entry ->
            LessonScreen(
                viewModel = koinInject<LessonViewModel>(),
                lessonId = entry.arguments?.getString("lessonId").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
