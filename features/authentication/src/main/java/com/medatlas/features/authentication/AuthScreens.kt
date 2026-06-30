package com.medatlas.features.authentication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.medatlas.core.common.AppResult
import com.medatlas.core.common.MedAtlasConstants
import com.medatlas.core.common.UiState
import com.medatlas.domain.usecase.LoginUseCase
import com.medatlas.domain.usecase.RegisterUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// --- Splash ---
data class SplashState(override val isLoading: Boolean = true) : UiState
sealed interface SplashEvent { data object Start : SplashEvent }

class SplashViewModel(
    private val isLoggedIn: suspend () -> Boolean,
    private val onNavigate: (Boolean) -> Unit,
) {
    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    fun onEvent(event: SplashEvent) {
        if (event is SplashEvent.Start) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                delay(MedAtlasConstants.SPLASH_DELAY_MS)
                _state.update { it.copy(isLoading = false) }
                onNavigate(isLoggedIn())
            }
        }
    }
}

@Composable
fun SplashScreen(viewModel: SplashViewModel) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.onEvent(SplashEvent.Start) }
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(MedAtlasConstants.APP_NAME, style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text("Anatomía para estudiantes de Medicina")
        if (state.isLoading) {
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

// --- Login / Registro ---
data class LoginState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
) : UiState

sealed interface LoginEvent {
    data class NameChanged(val v: String) : LoginEvent
    data class EmailChanged(val v: String) : LoginEvent
    data class PasswordChanged(val v: String) : LoginEvent
    data object ToggleMode : LoginEvent
    data object Submit : LoginEvent
    data object GoogleLogin : LoginEvent
}

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val onSuccess: () -> Unit,
) {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

    fun onEvent(e: LoginEvent) {
        when (e) {
            is LoginEvent.NameChanged -> _state.update { it.copy(name = e.v, errorMessage = null) }
            is LoginEvent.EmailChanged -> _state.update { it.copy(email = e.v, errorMessage = null) }
            is LoginEvent.PasswordChanged -> _state.update { it.copy(password = e.v, errorMessage = null) }
            LoginEvent.ToggleMode -> _state.update { it.copy(isRegisterMode = !it.isRegisterMode, errorMessage = null) }
            LoginEvent.Submit -> submit()
            LoginEvent.GoogleLogin -> scope.launch { onSuccess() }
        }
    }

    private fun submit() {
        val s = _state.value
        scope.launch {
            _state.update { it.copy(isLoading = true) }
            val result = if (s.isRegisterMode) {
                registerUseCase(s.name, s.email, s.password)
            } else {
                loginUseCase(s.email, s.password)
            }
            when (result) {
                is AppResult.Success -> { _state.update { it.copy(isLoading = false) }; onSuccess() }
                is AppResult.Error -> _state.update { it.copy(isLoading = false, errorMessage = result.exception.message) }
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    val state by viewModel.state.collectAsState()
    Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(if (state.isRegisterMode) "Crear cuenta" else "Iniciar sesión", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        if (state.isRegisterMode) {
            OutlinedTextField(state.name, { viewModel.onEvent(LoginEvent.NameChanged(it)) }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(state.email, { viewModel.onEvent(LoginEvent.EmailChanged(it)) }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(state.password, { viewModel.onEvent(LoginEvent.PasswordChanged(it)) }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(16.dp))
        Button({ viewModel.onEvent(LoginEvent.Submit) }, Modifier.fillMaxWidth(), enabled = !state.isLoading) {
            if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp))
            else Text(if (state.isRegisterMode) "Registrarme" else "Ingresar")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton({ viewModel.onEvent(LoginEvent.GoogleLogin) }, Modifier.fillMaxWidth()) { Text("Continuar con Google") }
        Spacer(Modifier.height(8.dp))
        TextButton({ viewModel.onEvent(LoginEvent.ToggleMode) }) {
            Text(if (state.isRegisterMode) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate")
        }
    }
}
