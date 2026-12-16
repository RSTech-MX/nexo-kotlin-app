package com.rstech.inventory.presentation.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import java.util.Locale

private val NotesGreen = Color(0xFF173D30)
private val NotesDark = Color(0xFF10271F)
private val NotesLime = Color(0xFFB7F25C)
private val NotesBackground = Color(0xFFF4F7F5)
private val NotesText = Color(0xFF17201C)
private val NotesMuted = Color(0xFF748079)
private val NotesBorder = Color(0xFFDCE5E0)
private val NotesDanger = Color(0xFFB54736)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    viewModel: NotesViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
) {
    val notas by viewModel.notas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var noteToEdit by remember { mutableStateOf<NoteItem?>(null) }
    var noteToDelete by remember { mutableStateOf<NoteItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredNotes = remember(notas, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) {
            notas
        } else {
            notas.filter { note ->
                note.titulo.lowercase(Locale.ROOT).contains(query) ||
                        note.contenido.lowercase(Locale.ROOT).contains(query)
            }
        }
    }

    Scaffold(
        containerColor = NotesBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notas",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NotesGreen,
                    scrolledContainerColor = NotesGreen,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = NotesLime,
                contentColor = NotesDark,
                shape = RoundedCornerShape(18.dp),
                icon = {
                    Icon(Icons.Default.Add, contentDescription = null)
                },
                text = {
                    Text("Nueva nota", fontWeight = FontWeight.ExtraBold)
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (!isLoading && notas.isNotEmpty()) {
                NotesSummary(
                    totalNotes = notas.size,
                    visibleNotes = filteredNotes.size,
                )
                NotesSearch(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = "" },
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = NotesGreen)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Organizando tus notas…",
                                color = NotesMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }

                    notas.isEmpty() -> {
                        NotesEmptyState(
                            title = "Todavía no tienes notas",
                            message = "Crea recordatorios para mantener todo bajo control.",
                        )
                    }

                    filteredNotes.isEmpty() -> {
                        NotesEmptyState(
                            title = "Sin coincidencias",
                            message = "Prueba buscando otra palabra.",
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                top = 14.dp,
                                end = 18.dp,
                                bottom = 110.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "RECORDATORIOS",
                                        color = Color(0xFF4A755C),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "${filteredNotes.size} notas",
                                        color = NotesMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            items(filteredNotes, key = NoteItem::id) { note ->
                                NoteCard(
                                    note = note,
                                    onEdit = { noteToEdit = note },
                                    onDelete = { noteToDelete = note },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        NoteDialog(
            title = "Agregar nota",
            initialTitle = "",
            initialContent = "",
            initialColor = 0xFFFFEB3B,
            onDismiss = { showAddDialog = false },
            onSave = { title, content, color ->
                viewModel.agregarNota(title, content, color)
                showAddDialog = false
            },
        )
    }

    noteToEdit?.let { note ->
        NoteDialog(
            title = "Editar nota",
            initialTitle = note.titulo,
            initialContent = note.contenido,
            initialColor = note.color,
            onDismiss = { noteToEdit = null },
            onSave = { title, content, color ->
                viewModel.actualizarNota(note.id, title, content, color)
                noteToEdit = null
            },
        )
    }

    noteToDelete?.let { note ->
        DeleteNoteDialog(
            noteTitle = note.titulo,
            onDismiss = { noteToDelete = null },
            onConfirm = {
                viewModel.eliminarNota(note.id)
                noteToDelete = null
            },
        )
    }
}

@Composable
private fun NotesSummary(
    totalNotes: Int,
    visibleNotes: Int,
) {
    Card(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = NotesGreen),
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
                color = NotesLime,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "N",
                        color = NotesDark,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(modifier = Modifier.width(15.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tus recordatorios",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "$totalNotes notas guardadas",
                    color = Color(0xFFB7CCC4),
                    fontSize = 12.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "VISIBLES",
                    color = Color(0xFF9BC3B1),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = visibleNotes.toString(),
                    color = NotesLime,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun NotesSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        placeholder = { Text("Buscar en tus notas") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Limpiar búsqueda",
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NotesGreen,
            unfocusedBorderColor = NotesBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = NotesGreen,
        ),
    )
}

@Composable
fun NoteCard(
    note: NoteItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val noteColor = Color(note.color)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(154.dp)
                    .background(noteColor),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                color = noteColor.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = noteInitial(note.titulo),
                            color = NotesDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Spacer(modifier = Modifier.width(11.dp))
                    Text(
                        text = note.titulo.ifBlank { "Nota sin título" },
                        modifier = Modifier.weight(1f),
                        color = NotesText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar nota",
                            tint = NotesDanger,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = note.contenido.ifBlank { "Sin contenido" },
                    color = NotesMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NotesGreen,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Editar nota", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun NotesEmptyState(
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier.padding(34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = Color(0xFFE7F2EB),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = NotesGreen,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = NotesText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = message,
            color = NotesMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun DeleteNoteDialog(
    noteTitle: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(25.dp),
        containerColor = Color.White,
        icon = {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = CircleShape,
                color = Color(0xFFFFECE8),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = NotesDanger,
                    )
                }
            }
        },
        title = {
            Text(
                text = "Eliminar nota",
                color = NotesText,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Text(
                text = "¿Quieres eliminar “${noteTitle.ifBlank { "esta nota" }}”? " +
                        "Esta acción no se puede deshacer.",
                color = NotesMuted,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = NotesDanger,
                ),
            ) {
                Text("Eliminar", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = NotesGreen,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

private fun noteInitial(title: String): String {
    return title.trim().firstOrNull()?.uppercase() ?: "N"
}