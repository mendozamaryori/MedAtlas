package com.medatlas.core.di

import com.medatlas.data.mock.MockData
import com.medatlas.data.repository.PreferencesCertificateRepository
import com.medatlas.data.repository.PreferencesFavoritesRepository
import com.medatlas.data.repository.PreferencesSettingsRepository
import com.medatlas.data.repository.RepositoryProvider
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CertificateRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.FavoritesRepository
import com.medatlas.domain.repository.LessonRepository
import com.medatlas.domain.repository.ProgressRepository
import com.medatlas.domain.repository.QuizRepository
import com.medatlas.domain.repository.SettingsRepository
import com.medatlas.domain.usecase.*
import com.medatlas.features.anatomy.AnatomyViewModel
import com.medatlas.features.authentication.LoginViewModel
import com.medatlas.features.authentication.SplashViewModel
import com.medatlas.features.chat.ChatViewModel
import com.medatlas.features.courses.CourseDetailViewModel
import com.medatlas.features.courses.CoursesViewModel
import com.medatlas.features.courses.HomeViewModel
import com.medatlas.features.courses.LessonViewModel
import com.medatlas.features.courses.SearchViewModel
import com.medatlas.features.profile.AchievementsViewModel
import com.medatlas.features.profile.CertificatesViewModel
import com.medatlas.features.profile.HistoryViewModel
import com.medatlas.features.profile.ProfileViewModel
import com.medatlas.features.profile.SettingsViewModel
import com.medatlas.features.quiz.QuizViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<AuthRepository> { RepositoryProvider.auth() }
    single<AnatomyRepository> { RepositoryProvider.anatomy() }
    single<AiRepository> { RepositoryProvider.ai() }
    single<CourseRepository> { RepositoryProvider.course(androidContext()) }
    single<LessonRepository> { RepositoryProvider.lessons(androidContext()) }
    single<ProgressRepository> { RepositoryProvider.progress() }
    single<SettingsRepository> { PreferencesSettingsRepository(androidContext()) }
    single<FavoritesRepository> { PreferencesFavoritesRepository(androidContext()) }
    single<QuizRepository> { RepositoryProvider.quiz() }
    single<CertificateRepository> { PreferencesCertificateRepository(androidContext()) }
}

val domainModule = module {
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { GetCurrentUserUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { GetModelsUseCase(get()) }
    factory { SearchOrgansUseCase(get()) }
    factory { AskAiUseCase(get()) }
    factory { GetChatHistoryUseCase(get()) }
    factory { GetCoursesUseCase(get()) }
    factory { GetUserProgressUseCase(get()) }
    factory { SaveProgressUseCase(get()) }
    factory { GetLessonsUseCase(get()) }
    factory { GetLessonUseCase(get()) }
    factory { GetAllLessonsUseCase(get()) }
    factory { CompleteLessonUseCase(get()) }
    factory { GetFavoritesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
    factory { GetQuizQuestionsUseCase(get()) }
    factory { SaveQuizResultUseCase(get()) }
    factory { GetQuizResultsUseCase(get()) }
    factory { GetAchievementsUseCase(get(), get()) }
    factory { IssueCertificateUseCase(get()) }
    factory { GetIssuedCertificatesUseCase(get()) }
}

fun presentationModule(
    onSplashNavigate: (Boolean) -> Unit,
    onLoginSuccess: () -> Unit,
    onLogout: () -> Unit,
) = module {
    factory { SplashViewModel(isLoggedIn = { get<AuthRepository>().isLoggedIn() }, onNavigate = onSplashNavigate) }
    factory { LoginViewModel(loginUseCase = get(), registerUseCase = get(), onSuccess = onLoginSuccess) }
    factory { HomeViewModel(getCourses = get(), getProgress = get(), userId = MockData.demoUser.uid) }
    factory { AnatomyViewModel(getModels = get(), search = get()) }
    factory { ChatViewModel(userId = MockData.demoUser.uid, history = get(), ask = get()) }
    factory { ProfileViewModel(getCurrentUser = get(), getProgress = get(), logout = get(), onLogout = onLogout) }
    factory { SettingsViewModel(settingsRepo = get(), logout = get(), onLogout = onLogout) }
    factory { CoursesViewModel(getCourses = get(), getFavorites = get(), toggleFavorite = get()) }
    factory {
        CourseDetailViewModel(
            getCourses = get(),
            getLessons = get(),
            getProgress = get(),
            getFavorites = get(),
            toggleFavorite = get(),
            userId = MockData.demoUser.uid,
        )
    }
    factory {
        LessonViewModel(
            getLesson = get(),
            getProgress = get(),
            getModels = get(),
            completeLesson = get(),
            ask = get(),
            userId = MockData.demoUser.uid,
        )
    }
    factory { QuizViewModel(getQuestions = get(), saveResult = get(), userId = MockData.demoUser.uid) }
    factory { HistoryViewModel(getProgress = get(), getResults = get(), getCourses = get(), userId = MockData.demoUser.uid) }
    factory { AchievementsViewModel(getAchievements = get(), userId = MockData.demoUser.uid) }
    factory { SearchViewModel(getCourses = get(), getAllLessons = get(), getModels = get()) }
    factory {
        CertificatesViewModel(
            getCourses = get(),
            getAllLessons = get(),
            getProgress = get(),
            getCurrentUser = get(),
            getIssued = get(),
            issueCertificate = get(),
            userId = MockData.demoUser.uid,
        )
    }
}
