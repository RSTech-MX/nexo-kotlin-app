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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rstech.inventory.presentation.users.UserItem

private val EditUserGreen = Color(0xFF173D30)
private val EditUserDark = Color(0xFF10271F)
private val EditUserLime = Color(0xFFB7F25C)
private val EditUserText = Color(0xFF17201C)
private val EditUserMuted = Color(0xFF748079)
private val EditUserBorder = Color(0xFFDCE5E0)
private val EditUserDanger = Color(0xFFB54736)

@Composable
fun EditUserDialog(
    user: UserItem,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, username: String, age: Int, active: Boolean) -> Unit,
) {
    var name by remember(user.id) { mutableStateOf(user.nombre) }
    var username by remember(user.id) { mutableStateOf(user.nombreUsuario) }
    var ageText by remember(user.id) { mutableStateOf(user.edad) }
    var active by remember(user.id) { mutableStateOf(user.activo) }
    var localError by remember(user.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        icon = {
            Surface(
                modifier = Modifier.size(62.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFE7F2EB),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = EditUserGreen,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Editar usuario",
                    color = EditUserText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Actualiza la información y el acceso de tu colaborador",
                    color = EditUserMuted,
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
                            tint = EditUserGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = editUserFieldColors(),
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
                            color = EditUserGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = editUserFieldColors(),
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
                            color = EditUserGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(15.dp),
                    colors = editUserFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) Color(0xFFEAF6E8) else Color(0xFFF4F7F5),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    color = if (active) EditUserLime else EditUserBorder,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = EditUserDark,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(modifier = Modifier.size(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Usuario activo",
                                color = EditUserText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (active) {
                                    "Puede ingresar y usar Nexo"
                                } else {
                                    "Su acceso a Nexo está suspendido"
                                },
                                color = EditUserMuted,
                                fontSize = 10.sp,
                            )
                        }
                        Switch(
                            checked = active,
                            onCheckedChange = { active = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EditUserDark,
                                checkedTrackColor = EditUserLime,
                                uncheckedThumbColor = EditUserMuted,
                                uncheckedTrackColor = EditUserBorder,
                                uncheckedBorderColor = EditUserBorder,
                            ),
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
                        color = EditUserDanger,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val age = ageText.toIntOrNull()
                    if (age == null || age <= 0) {
                        localError = "Ingresa una edad válida."
                        return@Button
                    }
                    onConfirm(name, username, age, active)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EditUserLime,
                    contentColor = EditUserDark,
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(7.dp))
                Text("Guardar cambios", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = EditUserGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
private fun editUserFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EditUserGreen,
    unfocusedBorderColor = EditUserBorder,
    focusedLabelColor = EditUserGreen,
    unfocusedLabelColor = EditUserMuted,
    focusedTextColor = EditUserText,
    unfocusedTextColor = EditUserText,
    cursorColor = EditUserGreen,
    focusedContainerColor = Color(0xFFF9FBFA),
    unfocusedContainerColor = Color(0xFFF9FBFA),
)