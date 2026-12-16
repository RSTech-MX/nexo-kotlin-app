package com.rstech.inventory.presentation.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NoteDialogGreen = Color(0xFF173D30)
private val NoteDialogDark = Color(0xFF10271F)
private val NoteDialogLime = Color(0xFFB7F25C)
private val NoteDialogText = Color(0xFF17201C)
private val NoteDialogMuted = Color(0xFF748079)
private val NoteDialogBorder = Color(0xFFDCE5E0)

@Composable
fun NoteDialog(
    title: String,
    initialTitle: String,
    initialContent: String,
    initialColor: Long,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit,
) {
    var noteTitle by remember(initialTitle) { mutableStateOf(initialTitle) }
    var noteContent by remember(initialContent) { mutableStateOf(initialContent) }
    var selectedColor by remember(initialColor) { mutableStateOf(initialColor) }
    val editing = title.contains("Editar", ignoreCase = true)
    val availableColors = listOf(
        0xFFFFEB3B,
        0xFF8BC34A,
        0xFF03A9F4,
        0xFFFF9800,
        0xFFE91E63,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        icon = {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(19.dp),
                color = Color(selectedColor).copy(alpha = 0.28f),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(selectedColor).copy(alpha = 0.45f),
                ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = NoteDialogGreen,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = NoteDialogText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (editing) {
                        "Actualiza la información de tu recordatorio"
                    } else {
                        "Guarda una idea o tarea importante"
                    },
                    color = NoteDialogMuted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Título") },
                    placeholder = { Text("Ej. Llamar al proveedor") },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp),
                    colors = noteFieldColors(),
                )
                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Contenido") },
                    placeholder = { Text("Escribe los detalles del recordatorio") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(15.dp),
                    colors = noteFieldColors(),
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "COLOR DE LA NOTA",
                            color = Color(0xFF4A755C),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Elige un tono",
                            color = NoteDialogMuted,
                            fontSize = 10.sp,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        availableColors.forEach { colorValue ->
                            val isSelected = selectedColor == colorValue
                            Surface(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clickable { selectedColor = colorValue },
                                shape = CircleShape,
                                color = Color(colorValue),
                                border = BorderStroke(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) {
                                        NoteDialogGreen
                                    } else {
                                        Color.Black.copy(alpha = 0.08f)
                                    },
                                ),
                                shadowElevation = if (isSelected) 3.dp else 0.dp,
                            ) {
                                if (isSelected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Color seleccionado",
                                            tint = NoteDialogDark,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(selectedColor).copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(Color(selectedColor), CircleShape),
                    )
                    Spacer(modifier = Modifier.size(9.dp))
                    Text(
                        text = noteTitle.ifBlank { "Vista previa de tu nota" },
                        color = NoteDialogText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        },
        confirmButton = {
            Surface(
                onClick = { onSave(noteTitle, noteContent, selectedColor) },
                shape = RoundedCornerShape(13.dp),
                color = NoteDialogLime,
                contentColor = NoteDialogDark,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(7.dp))
                    Text(
                        text = if (editing) "Actualizar" else "Guardar",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = NoteDialogGreen,
                ),
            ) {
                Text("Cancelar", fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun noteFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NoteDialogGreen,
    unfocusedBorderColor = NoteDialogBorder,
    focusedLabelColor = NoteDialogGreen,
    cursorColor = NoteDialogGreen,
    focusedContainerColor = Color(0xFFF9FBFA),
    unfocusedContainerColor = Color(0xFFF9FBFA),
)