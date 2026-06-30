package com.medatlas.core.di

import com.medatlas.data.mock.MockData
import com.medatlas.data.repository.RepositoryProvider
import com.medatlas.domain.repository.AiRepository
import com.medatlas.domain.repository.AnatomyRepository
import com.medatlas.domain.repository.AuthRepository
import com.medatlas.domain.repository.CourseRepository
import com.medatlas.domain.repository.ProgressRepository
import com.medatlas.domain.usecase.*
import com.medatlas.features.anatomy.AnatomyViewModel
import com.medatlas.features.authentication.LoginViewModel
import com.medatlas.features.authentication.SplashViewModel
import com.medatlas.features.chat.ChatViewModel
import com.medatlas.features.courses.HomeViewModel
import com.medatlas.features.profile.ProfileViewModel
import org.koin.dsl.module

val dataModule = module {
    single<AuthRepository> { RepositoryProvider.auth() }
    single<AnatomyRepository> { RepositoryProvider.anatomy() }
    single<AiRepository> { RepositoryProvider.ai() }
    single<CourseRepository> { RepositoryProvider.course() }
    single<ProgressRepository> { RepositoryProvider.progress() }
}

val domainModule = module {
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { GetModelsUseCase(get()) }
    factory { SearchOrgansUseCase(get()) }
    factory { AskAiUseCase(get()) }
    factory { GetChatHistoryUseCase(get()) }
    factory { GetCoursesUseCase(get()) }
    factory { GetUserProgressUseCase(get()) }
    factory { SaveProgressUseCase(get()) }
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
    factory { ProfileViewModel(getProgress = get(), logout = get(), onLogout = onLogout) }
}
