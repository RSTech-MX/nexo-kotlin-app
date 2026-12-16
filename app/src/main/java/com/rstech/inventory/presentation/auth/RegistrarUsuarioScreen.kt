package com.rstech.inventory.presentation.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import kotlinx.coroutines.launch

private val RegisterGreen = Color(0xFF173D30)
private val RegisterDark = Color(0xFF10271F)
private val RegisterLime = Color(0xFFB7F25C)
private val RegisterBackground = Color(0xFFF4F7F5)
private val RegisterText = Color(0xFF17201C)
private val RegisterMuted = Color(0xFF748079)
private val RegisterBorder = Color(0xFFDCE5E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarUsuarioScreen(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var nombre by rememberSaveable { mutableStateOf("") }
    var nombreUsuario by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val isLoading = uiState is RegisterUiState.Loading
    val validEmail = remember(correo) {
        correo.trim().matches(
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"),
        )
    }
    val validAge = edad.toIntOrNull()?.let { it in 1..120 } == true
    val validPassword = password.length >= 6
    val passwordsMatch = password == confirmPassword && confirmPassword.isNotEmpty()
    val validUsername = nombreUsuario.length >= 3 &&
            nombreUsuario.none { character -> character.isWhitespace() }
    val canSubmit = nombre.trim().length >= 3 &&
            validUsername &&
            validAge &&
            validEmail &&
            validPassword &&
            passwordsMatch &&
            !isLoading

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is RegisterUiState.Success -> {
                viewModel.resetState()
                onRegisterSuccess()
            }

            is RegisterUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetState()
            }

            else -> Unit
        }
    }

    fun launchGoogleSignIn() {
        val activity = context as? Activity
        if (activity == null) {
            viewModel.onGoogleSignInError(
                "No se pudo iniciar el selector de cuentas en este contexto",
            )
            return
        }

        scope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(
                        context.getString(R.string.default_web_client_id),
                    )
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(
                    context = context,
                    request = request,
                )
                val googleCredential = GoogleIdTokenCredential.createFrom(
                    result.credential.data,
                )
                viewModel.loginWithGoogle(googleCredential.idToken)
            } catch (_: GetCredentialCancellationException) {
                // Closing the account selector is a normal user action.
            } catch (error: GetCredentialException) {
                viewModel.onGoogleSignInError(
                    error.localizedMessage
                        ?: "No se pudo obtener la credencial de Google",
                )
            } catch (error: Exception) {
                viewModel.onGoogleSignInError(
                    error.localizedMessage
                        ?: "Error inesperado con Google Sign-In",
                )
            }
        }
    }

    Scaffold(
        containerColor = RegisterBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Crear cuenta",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RegisterGreen,
                    scrolledContainerColor = RegisterGreen,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            RegisterHero()

            Text(
                text = "INFORMACIÓN PERSONAL",
                color = Color(0xFF4A755C),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp),
                ) {
                    RegisterField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = "Nombre completo",
                        placeholder = "Ej. Andrea Méndez",
                        icon = Icons.Default.Person,
                        enabled = !isLoading,
                        imeAction = ImeAction.Next,
                    )
                    RegisterField(
                        value = nombreUsuario,
                        onValueChange = { value ->
                            nombreUsuario = value.filterNot { it.isWhitespace() }
                        },
                        label = "Nombre de usuario",
                        placeholder = "andreame",
                        icon = Icons.Default.Person,
                        prefix = "@",
                        enabled = !isLoading,
                        imeAction = ImeAction.Next,
                    )
                    RegisterField(
                        value = edad,
                        onValueChange = { value ->
                            edad = value.filter { it.isDigit() }.take(3)
                        },
                        label = "Edad",
                        placeholder = "Ej. 28",
                        icon = Icons.Default.Person,
                        enabled = !isLoading,
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    )
                    RegisterField(
                        value = correo,
                        onValueChange = { correo = it.trimStart() },
                        label = "Correo electrónico",
                        placeholder = "nombre@correo.com",
                        icon = Icons.Default.Email,
                        enabled = !isLoading,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    )
                    PasswordRegisterField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Contraseña",
                        visible = passwordVisible,
                        onToggleVisibility = {
                            passwordVisible = !passwordVisible
                        },
                        enabled = !isLoading,
                        imeAction = ImeAction.Next,
                    )
                    PasswordRegisterField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Confirmar contraseña",
                        visible = confirmPasswordVisible,
                        onToggleVisibility = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        },
                        enabled = !isLoading,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() },
                        ),
                    )

                    RegistrationRequirements(
                        validUsername = validUsername,
                        validEmail = validEmail,
                        validPassword = validPassword,
                        passwordsMatch = passwordsMatch,
                    )
                }
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.registrarUsuario(
                        nombre = nombre.trim(),
                        nombre_usuario = nombreUsuario.trim(),
                        edadStr = edad,
                        correo = correo.trim(),
                        password = password,
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RegisterLime,
                    contentColor = RegisterDark,
                    disabledContainerColor = Color(0xFFDDE9D9),
                    disabledContentColor = RegisterMuted,
                ),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = RegisterGreen,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text("Creando cuenta…", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = "Crear mi cuenta",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            RegisterDivider()

            OutlinedButton(
                onClick = ::launchGoogleSignIn,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = RegisterBorder,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = RegisterGreen,
                ),
            ) {
                Surface(
                    modifier = Modifier.size(26.dp),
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
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = "Continuar con Google",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "¿Ya tienes una cuenta?",
                    color = RegisterMuted,
                    fontSize = 12.sp,
                )
                TextButton(onClick = onNavigateBack) {
                    Text(
                        text = "Inicia sesión",
                        color = RegisterGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RegisterHero() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = RegisterGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = RoundedCornerShape(18.dp),
                color = RegisterLime,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "N",
                        color = RegisterDark,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(modifier = Modifier.width(15.dp))
            Column {
                Text(
                    text = "Empieza con Nexo",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Sincroniza inventario, ventas y operaciones.",
                    color = Color(0xFFB7CCC4),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun RegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    imeAction: ImeAction,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null,
) {
    val prefixContent: (@Composable () -> Unit)? = if (prefix == null) {
        null
    } else {
        { Text(prefix) }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        prefix = prefixContent,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RegisterGreen,
                modifier = Modifier.size(20.dp),
            )
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        shape = RoundedCornerShape(15.dp),
        colors = registerFieldColors(),
    )
}

@Composable
private fun PasswordRegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    enabled: Boolean,
    imeAction: ImeAction,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = RegisterGreen,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            IconButton(
                onClick = onToggleVisibility,
                enabled = enabled,
            ) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Default.VisibilityOff
                    } else {
                        Icons.Default.Visibility
                    },
                    contentDescription = if (visible) {
                        "Ocultar contraseña"
                    } else {
                        "Mostrar contraseña"
                    },
                    tint = RegisterGreen,
                )
            }
        },
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(15.dp),
        colors = registerFieldColors(),
    )
}

@Composable
private fun registerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RegisterGreen,
    unfocusedBorderColor = RegisterBorder,
    focusedLabelColor = RegisterGreen,
    cursorColor = RegisterGreen,
    focusedContainerColor = Color(0xFFF9FBFA),
    unfocusedContainerColor = Color(0xFFF9FBFA),
    disabledContainerColor = Color(0xFFF4F7F5),
)

@Composable
private fun RegistrationRequirements(
    validUsername: Boolean,
    validEmail: Boolean,
    validPassword: Boolean,
    passwordsMatch: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = RegisterBackground,
                shape = RoundedCornerShape(15.dp),
            )
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = "Antes de crear tu cuenta:",
            color = RegisterText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        RegisterRequirement("Usuario de al menos 3 caracteres", validUsername)
        RegisterRequirement("Correo electrónico válido", validEmail)
        RegisterRequirement("Contraseña de al menos 6 caracteres", validPassword)
        RegisterRequirement("Las contraseñas coinciden", passwordsMatch)
    }
}

@Composable
private fun RegisterRequirement(
    text: String,
    completed: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(17.dp)
                .background(
                    color = if (completed) RegisterLime else RegisterBorder,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (completed) "✓" else "·",
                color = RegisterDark,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = if (completed) RegisterGreen else RegisterMuted,
            fontSize = 11.sp,
            fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun RegisterDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = RegisterBorder,
        )
        Text(
            text = "O CONTINÚA CON",
            modifier = Modifier.padding(horizontal = 12.dp),
            color = RegisterMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = RegisterBorder,
        )
    }
}
