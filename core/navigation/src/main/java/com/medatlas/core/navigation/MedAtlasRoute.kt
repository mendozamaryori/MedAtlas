package com.medatlas.core.navigation

sealed class MedAtlasRoute(val route: String) {
    data object Splash : MedAtlasRoute("splash")
    data object Login : MedAtlasRoute("login")
    data object Main : MedAtlasRoute("main")
    data object Home : MedAtlasRoute("home")
    data object Anatomy : MedAtlasRoute("anatomy")
    data object Chat : MedAtlasRoute("chat")
    data object Profile : MedAtlasRoute("profile")
    data object Settings : MedAtlasRoute("settings")
    data object History : MedAtlasRoute("history")
    data object Achievements : MedAtlasRoute("achievements")
    data object Search : MedAtlasRoute("search")
    data object Certificates : MedAtlasRoute("certificates")
    data object Courses : MedAtlasRoute("courses")

    data object CourseDetail : MedAtlasRoute("course/{courseId}") {
        fun create(courseId: String) = "course/$courseId"
    }

    data object LessonDetail : MedAtlasRoute("lesson/{lessonId}") {
        fun create(lessonId: String) = "lesson/$lessonId"
    }

    data object Quiz : MedAtlasRoute("quiz/{courseId}") {
        fun create(courseId: String) = "quiz/$courseId"
    }
}
