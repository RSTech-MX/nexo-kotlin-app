package com.rstech.inventory.presentation.users.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AddMemberGreen = Color(0xFF173D30)
private val AddMemberDark = Color(0xFF10271F)
private val AddMemberLime = Color(0xFFB7F25C)
private val AddMemberText = Color(0xFF17201C)
private val AddMemberMuted = Color(0xFF748079)
private val AddMemberBorder = Color(0xFFDCE5E0)
private val AddMemberDanger = Color(0xFFB54736)

@Composable
fun AddMemberDialog(
    isCreating: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        username: String,
        age: Int,
        email: String,
        password: String,
    ) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isCreating) onDismiss() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        icon = {
            Box(modifier = Modifier.size(64.dp)) {
                Surface(
                    modifier = Modifier
                        .size(62.dp)
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE7F2EB),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = AddMemberGreen,
                            modifier = Modifier.size(29.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(23.dp)
                        .align(Alignment.BottomEnd)
                        .background(AddMemberLime, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "+",
                        color = AddMemberDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Nuevo miembro del equipo",
                    color = AddMemberText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Crea su perfil y acceso para comenzar a trabajar en Nexo",
                    color = AddMemberMuted,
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
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                    },
                    label = { Text("Nombre completo") },
                    placeholder = { Text("Ej. Andrea López") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = AddMemberGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = addMemberFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        localError = null
                    },
                    label = { Text("Nombre de usuario") },
                    placeholder = { Text("Ej. andrea.lopez") },
                    leadingIcon = {
                        Text(
                            text = "@",
                            color = AddMemberGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = addMemberFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { input ->
                        ageText = input.filter(Char::isDigit)
                        localError = null
                    },
                    label = { Text("Edad") },
                    placeholder = { Text("Ej. 28") },
                    leadingIcon = {
                        Text(
                            text = "AÑ",
                            color = AddMemberGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(15.dp),
                    colors = addMemberFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = null
                    },
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("nombre@correo.com") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = AddMemberGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(15.dp),
                    colors = addMemberFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                    },
                    label = { Text("Contraseña (mín. 6 caracteres)") },
                    placeholder = { Text("••••••••") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = AddMemberGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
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
                                tint = AddMemberGreen,
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(15.dp),
                    colors = addMemberFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF3F8F5),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(AddMemberLime, CircleShape),
                        )
                        Spacer(modifier = Modifier.size(9.dp))
                        Text(
                            text = "El nuevo miembro se creará con acceso activo.",
                            color = AddMemberGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                val displayError = localError ?: errorMessage
                if (!displayError.isNullOrBlank()) {
                    Text(
                        text = displayError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFFFECE8),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        color = AddMemberDanger,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isCreating,
                onClick = {
                    val age = ageText.toIntOrNull()
                    if (age == null || age <= 0) {
                        localError = "Ingresa una edad válida."
                        return@Button
                    }
                    onConfirm(name, username, age, email, password)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AddMemberLime,
                    contentColor = AddMemberDark,
                    disabledContainerColor = Color(0xFFDDE9D9),
                    disabledContentColor = AddMemberMuted,
                ),
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = AddMemberGreen,
                        strokeWidth = 2.3.dp,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Creando…", fontWeight = FontWeight.Bold)
                } else {
                    Text("Crear miembro", fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isCreating,
                onClick = onDismiss,
            ) {
                Text(
                    text = "Cancelar",
                    color = if (isCreating) AddMemberMuted else AddMemberGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
private fun addMemberFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AddMemberGreen,
    unfocusedBorderColor = AddMemberBorder,
    focusedLabelColor = AddMemberGreen,
    unfocusedLabelColor = AddMemberMuted,
    focusedTextColor = AddMemberText,
    unfocusedTextColor = AddMemberText,
    cursorColor = AddMemberGreen,
    focusedContainerColor = Color(0xFFF9FBFA),
    unfocusedContainerColor = Color(0xFFF9FBFA),
)
