package com.medatlas.features.authentication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
    val confirmPassword: String = "",
    val isRegisterMode: Boolean = false,
    val passwordVisible: Boolean = false,
    override val isLoading: Boolean = false,
    override val errorMessage: String? = null,
) : UiState {
    val emailValid: Boolean get() = email.isBlank() || RegisterUseCase.EMAIL_REGEX.matches(email.trim())
    val passwordValid: Boolean get() = password.isBlank() || password.length >= 6
    val confirmValid: Boolean get() = !isRegisterMode || confirmPassword.isBlank() || confirmPassword == password
    val canSubmit: Boolean
        get() = if (isRegisterMode) {
            name.isNotBlank() && email.isNotBlank() && password.length >= 6 &&
                RegisterUseCase.EMAIL_REGEX.matches(email.trim()) && confirmPassword == password
        } else {
            email.isNotBlank() && password.isNotBlank()
        }
}

sealed interface LoginEvent {
    data class NameChanged(val v: String) : LoginEvent
    data class EmailChanged(val v: String) : LoginEvent
    data class PasswordChanged(val v: String) : LoginEvent
    data class ConfirmPasswordChanged(val v: String) : LoginEvent
    data object ToggleMode : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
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
            is LoginEvent.ConfirmPasswordChanged -> _state.update { it.copy(confirmPassword = e.v, errorMessage = null) }
            LoginEvent.ToggleMode -> _state.update {
                it.copy(isRegisterMode = !it.isRegisterMode, errorMessage = null, password = "", confirmPassword = "")
            }
            LoginEvent.TogglePasswordVisibility -> _state.update { it.copy(passwordVisible = !it.passwordVisible) }
            LoginEvent.Submit -> submit()
            LoginEvent.GoogleLogin -> scope.launch { onSuccess() }
        }
    }

    private fun submit() {
        val s = _state.value
        if (s.isRegisterMode && s.password != s.confirmPassword) {
            _state.update { it.copy(errorMessage = "Las contraseñas no coinciden") }
            return
        }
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
    val scroll = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Filled.LocalHospital,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(MedAtlasConstants.APP_NAME, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            if (state.isRegisterMode) "Crea tu cuenta para empezar" else "Bienvenido de nuevo",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        if (state.isRegisterMode) {
            OutlinedTextField(
                state.name,
                { viewModel.onEvent(LoginEvent.NameChanged(it)) },
                label = { Text("Nombre completo") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            state.email,
            { viewModel.onEvent(LoginEvent.EmailChanged(it)) },
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            isError = !state.emailValid,
            supportingText = if (!state.emailValid) { { Text("Correo no válido") } } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            state.password,
            { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { viewModel.onEvent(LoginEvent.TogglePasswordVisibility) }) {
                    Icon(
                        if (state.passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (state.passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                    )
                }
            },
            visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = !state.passwordValid,
            supportingText = if (state.isRegisterMode) {
                { Text(if (!state.passwordValid) "Mínimo 6 caracteres" else "Usa al menos 6 caracteres") }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.isRegisterMode) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                state.confirmPassword,
                { viewModel.onEvent(LoginEvent.ConfirmPasswordChanged(it)) },
                label = { Text("Confirmar contraseña") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = !state.confirmValid,
                supportingText = if (!state.confirmValid) { { Text("Las contraseñas no coinciden") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        state.errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(20.dp))
        Button(
            { viewModel.onEvent(LoginEvent.Submit) },
            Modifier.fillMaxWidth().height(50.dp),
            enabled = !state.isLoading && state.canSubmit,
        ) {
            if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text(if (state.isRegisterMode) "Crear cuenta" else "Ingresar")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton({ viewModel.onEvent(LoginEvent.GoogleLogin) }, Modifier.fillMaxWidth()) { Text("Continuar con Google") }
        Spacer(Modifier.height(8.dp))
        TextButton({ viewModel.onEvent(LoginEvent.ToggleMode) }) {
            Text(if (state.isRegisterMode) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate")
        }
    }
}
