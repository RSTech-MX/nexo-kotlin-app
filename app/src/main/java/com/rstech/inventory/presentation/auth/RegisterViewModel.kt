package com.rstech.inventory.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rstech.inventory.domain.model.User
import com.rstech.inventory.domain.repository.AuthRepository
import com.rstech.inventory.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RegisterUiState {
    data object Idle : RegisterUiState
    data object Loading : RegisterUiState
    data object Success : RegisterUiState
    data class Error(val message: String) : RegisterUiState
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun registrarUsuario(
        nombre: String,
        nombre_usuario: String,
        edadStr: String,
        correo: String,
        password: String
    ) {
        val cleanName = nombre.trim()
        val cleanUsername = nombre_usuario.trim()
        val cleanEmail = correo.trim()
        val cleanPassword = password.trim()
        val edad = edadStr.trim().toIntOrNull()

        if (cleanName.isBlank()) {
            _uiState.value = RegisterUiState.Error("Ingresa tu nombre")
            return
        }
        if (cleanUsername.isBlank()) {
            _uiState.value = RegisterUiState.Error("Ingresa un nombre de usuario")
            return
        }
        if (edad == null || edad <= 0) {
            _uiState.value = RegisterUiState.Error("Ingresa una edad válida")
            return
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.value = RegisterUiState.Error("Ingresa un correo electrónico válido")
            return
        }
        if (cleanPassword.length < 6) {
            _uiState.value = RegisterUiState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading

            val user = User(
                name = cleanName,
                username = cleanUsername,
                age = edad,
                email = cleanEmail,
                plan = "free",
                role = "master",
                ownerId = "",
                active = true
            )

            userRepository.registerUser(user, cleanPassword)
                .onSuccess {
                    _uiState.value = RegisterUiState.Success
                }
                .onFailure { exception ->
                    val message = when {
                        exception.message?.contains("email-already-in-use", ignoreCase = true) == true ->
                            "El correo ya está registrado"
                        exception.message?.contains("weak-password", ignoreCase = true) == true ->
                            "La contraseña es muy débil"
                        else ->
                            exception.localizedMessage ?: "Error al registrar usuario"
                    }
                    _uiState.value = RegisterUiState.Error(message)
                }
        }
    }

    fun loginWithGoogle(idToken: String) {
        if (idToken.isBlank()) {
            _uiState.value = RegisterUiState.Error("No se obtuvo un token válido de Google")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading

            authRepository.loginWithGoogle(idToken)
                .onSuccess {
                    _uiState.value = RegisterUiState.Success
                }
                .onFailure { exception ->
                    _uiState.value = RegisterUiState.Error(
                        exception.localizedMessage ?: "Error al iniciar sesión con Google"
                    )
                }
        }
    }

    fun onGoogleSignInError(message: String) {
        _uiState.value = RegisterUiState.Error(message)
    }

    fun resetState() {
        _uiState.value = RegisterUiState.Idle
    }
}