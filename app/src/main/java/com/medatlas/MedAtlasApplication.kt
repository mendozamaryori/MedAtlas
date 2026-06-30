package com.medatlas

import android.app.Application
import com.medatlas.core.di.dataModule
import com.medatlas.core.di.domainModule
import com.medatlas.core.di.presentationModule
import com.medatlas.data.firebase.FirestoreSeeder
import com.medatlas.data.mock.MockData
import com.medatlas.domain.repository.SettingsRepository
import com.medatlas.features.notifications.StudyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class MedAtlasApplication : Application() {
    lateinit var nav: NavCallbacks
        private set

    override fun onCreate() {
        super.onCreate()
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            Timber.plant(Timber.DebugTree())
        }
        nav = NavCallbacks()
        startKoin {
            androidContext(this@MedAtlasApplication)
            modules(
                dataModule,
                domainModule,
                // Se delega en `nav.*` para leer el callback vigente en el momento de
                // invocarlo (MainActivity los reasigna tras crear el NavController).
                presentationModule(
                    onSplashNavigate = { loggedIn -> nav.onSplashNavigate(loggedIn) },
                    onLoginSuccess = { nav.onLoginSuccess() },
                    onLogout = { nav.onLogout() },
                ),
            )
        }
        Timber.d("MedAtlas iniciado — ${MockData.demoUser.email}")
        seedContentIfNeeded()
        observeReminderSetting()
    }

    // Programa o cancela el recordatorio diario según la preferencia del usuario.
    private fun observeReminderSetting() {
        val settingsRepo = get<SettingsRepository>()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            settingsRepo.settings
                .map { it.notificationsEnabled }
                .distinctUntilChanged()
                .collect { enabled ->
                    if (enabled) StudyReminderScheduler.schedule(this@MedAtlasApplication)
                    else StudyReminderScheduler.cancel(this@MedAtlasApplication)
                }
        }
    }

    // Carga contenido inicial en Firestore si está vacío (solo con Firebase activo).
    private fun seedContentIfNeeded() {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { FirestoreSeeder.seedIfEmpty() }
                .onFailure { Timber.w(it, "No se pudo sembrar contenido inicial") }
        }
    }
}

class NavCallbacks {
    var onSplashNavigate: (Boolean) -> Unit = {}
    var onLoginSuccess: () -> Unit = {}
    var onLogout: () -> Unit = {}
}
