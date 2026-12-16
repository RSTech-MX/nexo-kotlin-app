package com.rstech.inventory.presentation.auth.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.rstech.inventory.R
import com.rstech.inventory.presentation.auth.LoginUiState
import com.rstech.inventory.presentation.auth.LoginViewModel
import kotlinx.coroutines.launch

private val LoginGreen = Color(0xFF173D30)
private val LoginDark = Color(0xFF10271F)
private val LoginLime = Color(0xFFB7F25C)
private val LoginText = Color(0xFF17201C)
private val LoginMuted = Color(0xFF748079)
private val LoginBorder = Color(0xFFDCE5E0)
private val LoginDanger = Color(0xFFB54736)

@Composable
fun LoginDialog(
    onDismiss: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isGooglePickerOpen by remember { mutableStateOf(false) }
    var uiMessage by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }

    val isBusy = uiState is LoginUiState.Loading || isGooglePickerOpen
    val validEmail = remember(email) {
        email.trim().matches(
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"),
        )
    }
    val canLogin = validEmail && password.isNotBlank() && !isBusy

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is LoginUiState.Success -> {
                isGooglePickerOpen = false
                viewModel.resetState()
                onLoginSuccess()
            }

            is LoginUiState.PasswordResetSent -> {
                isGooglePickerOpen = false
                uiMessage = state.message
                messageIsError = false
                viewModel.resetState()
            }

            is LoginUiState.Error -> {
                isGooglePickerOpen = false
                uiMessage = state.message
                messageIsError = true
                viewModel.resetState()
            }

            else -> Unit
        }
    }

    fun launchGoogleSignIn() {
        val activity = context as? Activity
        if (activity == null) {
            uiMessage = "No se pudo abrir el selector de Google"
            messageIsError = true
            return
        }

        isGooglePickerOpen = true
        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(activity)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(
                        activity.getString(R.string.default_web_client_id),
                    )
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(
                    context = activity,
                    request = request,
                )
                val googleCredential = GoogleIdTokenCredential.createFrom(
                    result.credential.data,
                )
                isGooglePickerOpen = false
                viewModel.loginWithGoogle(googleCredential.idToken)
            } catch (_: GetCredentialCancellationException) {
                isGooglePickerOpen = false
            } catch (error: GetCredentialException) {
                isGooglePickerOpen = false
                uiMessage = error.localizedMessage
                    ?: "No se pudo iniciar sesión con Google"
                messageIsError = true
            } catch (error: Exception) {
                isGooglePickerOpen = false
                uiMessage = error.localizedMessage
                    ?: "Error inesperado con Google Sign-In"
                messageIsError = true
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isBusy) onDismiss()
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        icon = {
            Surface(
                modifier = Modifier.size(62.dp),
                shape = CircleShape,
                color = LoginGreen,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "N",
                        color = LoginLime,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Bienvenido de nuevo",
                    color = LoginText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Accede para continuar administrando tu negocio.",
                    color = LoginMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it.trimStart()
                        uiMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isBusy,
                    singleLine = true,
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("nombre@correo.com") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = LoginGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(15.dp),
                    colors = loginFieldColors(),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        uiMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isBusy,
                    singleLine = true,
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = LoginGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            enabled = !isBusy,
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Default.VisibilityOff
                                } else {
                                    Icons.Default.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                                tint = LoginGreen,
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (canLogin) {
                                viewModel.login(email.trim(), password)
                            }
                        },
                    ),
                    shape = RoundedCornerShape(15.dp),
                    colors = loginFieldColors(),
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = {
                            if (validEmail) {
                                uiMessage = null
                                viewModel.sendPasswordReset(email.trim())
                            } else {
                                uiMessage = "Escribe un correo válido para recuperar tu contraseña"
                                messageIsError = true
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            color = LoginGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                if (uiMessage != null) {
                    LoginMessage(
                        message = uiMessage!!,
                        isError = messageIsError,
                    )
                }

                LoginDivider()

                OutlinedButton(
                    onClick = ::launchGoogleSignIn,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = LoginBorder,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LoginGreen,
                    ),
                ) {
                    if (isGooglePickerOpen) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            color = LoginGreen,
                            strokeWidth = 2.3.dp,
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(25.dp),
                            shape = CircleShape,
                            color = Color(0xFFF1F4F2),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "G",
                                    color = Color(0xFF386BAA),
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = if (isGooglePickerOpen) {
                            "Abriendo Google…"
                        } else {
                            "Continuar con Google"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.login(email.trim(), password)
                },
                enabled = canLogin,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoginLime,
                    contentColor = LoginDark,
                    disabledContainerColor = Color(0xFFDDE9D9),
                    disabledContentColor = LoginMuted,
                ),
            ) {
                if (uiState is LoginUiState.Loading && !isGooglePickerOpen) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = LoginGreen,
                        strokeWidth = 2.3.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ingresando…", fontWeight = FontWeight.Bold)
                } else {
                    Text("Entrar a Nexo", fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy,
            ) {
                Text(
                    text = "Cancelar",
                    color = LoginGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LoginGreen,
    unfocusedBorderColor = LoginBorder,
    focusedLabelColor = LoginGreen,
    cursorColor = LoginGreen,
    focusedContainerColor = Color(0xFFF9FBFA),
    unfocusedContainerColor = Color(0xFFF9FBFA),
    disabledContainerColor = Color(0xFFF4F7F5),
)

@Composable
private fun LoginMessage(
    message: String,
    isError: Boolean,
) {
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isError) {
                    Color(0xFFFFECE8)
                } else {
                    Color(0xFFE7F2EB)
                },
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        color = if (isError) LoginDanger else LoginGreen,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun LoginDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = LoginBorder,
        )
        Text(
            text = "O",
            modifier = Modifier.padding(horizontal = 10.dp),
            color = LoginMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = LoginBorder,
        )
    }
}
