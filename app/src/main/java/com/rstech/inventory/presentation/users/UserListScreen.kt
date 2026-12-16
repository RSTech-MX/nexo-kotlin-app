package com.rstech.inventory.presentation.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.rstech.inventory.presentation.users.components.AddMemberDialog
import com.rstech.inventory.presentation.users.components.DeleteUserDialog
import com.rstech.inventory.presentation.users.components.EditUserDialog
import com.rstech.inventory.presentation.users.components.UpgradePlanTeamPrompt
import com.rstech.inventory.presentation.users.components.UserManagementCard
import com.rstech.inventory.presentation.users.components.UsersBackground
import com.rstech.inventory.presentation.users.components.UsersDark
import com.rstech.inventory.presentation.users.components.UsersGreen
import com.rstech.inventory.presentation.users.components.UsersLime
import com.rstech.inventory.presentation.users.components.UsersLoadingState
import com.rstech.inventory.presentation.users.components.UsersMessageState
import com.rstech.inventory.presentation.users.components.UsersMuted
import com.rstech.inventory.presentation.users.components.UsersSearch
import com.rstech.inventory.presentation.users.components.UsersSummary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    viewModel: UserListViewModel,
    onNavigateBack: () -> Unit,
    onUserClick: (UserItem) -> Unit,
    onNavigateToPlan: () -> Unit = {},
) {
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isMaster by viewModel.isMaster.collectAsState()
    val plan by viewModel.plan.collectAsState()
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCreatingMember by viewModel.isCreatingMember.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var userToDelete by remember { mutableStateOf<UserItem?>(null) }
    var userToEdit by remember { mutableStateOf<UserItem?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    val hasRoleAccess = isAdmin == true || isMaster
    val isUnlimited = plan.equals("unlimited", ignoreCase = true)
    val canManageTeam = hasRoleAccess && (isUnlimited || isAdmin == true)
    val canDeleteUsers = hasRoleAccess

    LaunchedEffect(statusMessage, errorMessage) {
        if (!showAddMemberDialog) {
            val feedback = statusMessage ?: errorMessage
            if (!feedback.isNullOrBlank()) {
                snackbarHostState.showSnackbar(feedback)
                viewModel.clearMessages()
            }
        }
    }

    val filteredUsers = remember(users, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) {
            users
        } else {
            users.filter { user ->
                user.nombre.lowercase(Locale.ROOT).contains(query) ||
                        user.nombreUsuario.lowercase(Locale.ROOT).contains(query) ||
                        user.edad.lowercase(Locale.ROOT).contains(query)
            }
        }
    }

    Scaffold(
        containerColor = UsersBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestión de equipo",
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
                    containerColor = UsersGreen,
                    scrolledContainerColor = UsersGreen,
                ),
            )
        },
        floatingActionButton = {
            if (canManageTeam && !isLoading) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.clearMessages()
                        showAddMemberDialog = true
                    },
                    containerColor = UsersLime,
                    contentColor = UsersDark,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Agregar miembro",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isLoading -> UsersLoadingState()

                !hasRoleAccess -> UsersMessageState(
                    title = "Acceso restringido",
                    message = "Solo el dueño (Master) o administrador puede administrar el equipo.",
                    icon = Icons.Default.Lock,
                )

                isMaster && !isUnlimited -> UpgradePlanTeamPrompt(onNavigateToPlan = onNavigateToPlan)

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        UsersSummary(
                            totalUsers = users.size,
                            isMaster = isMaster,
                            isAdmin = isAdmin == true,
                        )
                        UsersSearch(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            onClear = { searchQuery = "" },
                        )
                        Row(
                            modifier = Modifier.padding(
                                start = 18.dp,
                                end = 18.dp,
                                top = 15.dp,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "EQUIPO",
                                color = Color(0xFF4A755C),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${filteredUsers.size} miembros",
                                color = UsersMuted,
                                fontSize = 11.sp,
                            )
                        }

                        when {
                            users.isEmpty() -> UsersMessageState(
                                title = "Aún no tienes miembros",
                                message = "Usa el botón “Agregar miembro” para sumar colaboradores a tu negocio.",
                                icon = Icons.Default.Person,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )

                            filteredUsers.isEmpty() -> UsersMessageState(
                                title = "Sin coincidencias",
                                message = "Prueba buscando por nombre, usuario o edad.",
                                icon = Icons.Default.Search,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )

                            else -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 18.dp,
                                    top = 10.dp,
                                    end = 18.dp,
                                    bottom = 92.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(filteredUsers, key = UserItem::id) { user ->
                                    UserManagementCard(
                                        user = user,
                                        canDelete = canDeleteUsers,
                                        onOpen = {
                                            viewModel.clearMessages()
                                            onUserClick(user)
                                        },
                                        onEdit = { userToEdit = user },
                                        onDelete = { userToDelete = user },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    userToDelete?.let { user ->
        DeleteUserDialog(
            userName = user.nombre,
            onDismiss = { userToDelete = null },
            onConfirm = {
                viewModel.deleteUser(user.id)
                userToDelete = null
            },
        )
    }

    userToEdit?.let { targetUser ->
        EditUserDialog(
            user = targetUser,
            errorMessage = errorMessage,
            onDismiss = {
                viewModel.clearMessages()
                userToEdit = null
            },
            onConfirm = { name, username, age, active ->
                viewModel.updateUser(
                    userId = targetUser.id,
                    name = name,
                    username = username,
                    age = age,
                    active = active,
                    onSuccess = { userToEdit = null },
                )
            },
        )
    }

    if (showAddMemberDialog) {
        AddMemberDialog(
            isCreating = isCreatingMember,
            errorMessage = errorMessage,
            onDismiss = {
                viewModel.clearMessages()
                showAddMemberDialog = false
            },
            onConfirm = { name, username, age, email, password ->
                viewModel.addTeamMember(
                    name = name,
                    username = username,
                    age = age,
                    email = email,
                    password = password,
                    onSuccess = { showAddMemberDialog = false },
                )
            },
        )
    }
}