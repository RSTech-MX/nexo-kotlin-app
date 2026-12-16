package com.rstech.inventory.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rstech.inventory.core.ui.components.Logo
import com.rstech.inventory.presentation.components.CalculatorDialog
import com.rstech.inventory.presentation.home.components.ActionCard
import com.rstech.inventory.presentation.home.components.BalanceCard
import com.rstech.inventory.presentation.home.components.MainDrawer
import com.rstech.inventory.presentation.notes.NotesViewModel
import com.rstech.inventory.presentation.notes.components.NotesList
import kotlinx.coroutines.launch

private val GreenColor = Color(0xFF173D30)
private val LimeColor = Color(0xFFB7F25C)
private val BackgroundColor = Color(0xFFF4F7F5)
private val TextColor = Color(0xFF17201C)
private val MutedColor = Color(0xFF748079)

private val DarkColor = Color(0xFFF4F7F5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    balanceViewModel: BalanceViewModel = hiltViewModel(),
    notesViewModel: NotesViewModel = hiltViewModel(),
    onNavigateToProfile: () -> Unit = {},
    onNavigateToProductRegister: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onNavigateToSalesHistory: () -> Unit = {},
    onNavigateToUsers: () -> Unit = {},
    onNavigateToSales: () -> Unit = {},
    onNavigateToNotes: () -> Unit = {},
    onOpenReport: () -> Unit = {},
    onOpenPurchaseDialog: () -> Unit = {},
    onOpenCalculatorBottomSheet: () -> Unit = {},
    onSettings: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onNavigateToPurchaseRegister: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val notasList by notesViewModel.notas.collectAsState()
    val isLoadingNotes by notesViewModel.isLoading.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showCalculatorDialog by remember { mutableStateOf(false) }
    var isFabExpanded by remember { mutableStateOf(false) }

    val rotationAngle by animateFloatAsState(
        targetValue = if (isFabExpanded) 45f else 0f,
        label = "fab_rotation"
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MainDrawer(
                uiState = uiState,
                onProfile = { scope.launch { drawerState.close() }; onNavigateToProfile() },
                onProductRegister = { scope.launch { drawerState.close() }; onNavigateToProductRegister() },
                onPurchaseRegister = { scope.launch { drawerState.close() }; onNavigateToPurchaseRegister() },
                onInventory = { scope.launch { drawerState.close() }; onNavigateToInventory() },
                onSalesHistory = { scope.launch { drawerState.close() }; onNavigateToSalesHistory() },
                openReport = { scope.launch { drawerState.close() }; onOpenReport() },
                onUsers = { scope.launch { drawerState.close() }; onNavigateToUsers() },
                onSettings = { scope.launch { drawerState.close() }; onSettings() },
                onSignOut = { scope.launch { drawerState.close() }; onSignOut() }
            )
        }
    ) {
        Scaffold(
            containerColor = BackgroundColor,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Logo()
                            Text(
                                text = "Nexo",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(imageVector = Icons.Rounded.Menu, contentDescription = "Abrir menú", tint = Color.Black)
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(imageVector = Icons.Rounded.Notifications, contentDescription = "Notificaciones", tint = TextColor)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE7C9FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.iniciales,
                                style = TextStyle(
                                    color = Color(0xFF57346E),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkColor,
                        scrolledContainerColor = Color.White
                    )
                )
            },
            floatingActionButton = {
                QuickCreateFabMenu(
                    expanded = isFabExpanded,
                    onToggle = { isFabExpanded = !isFabExpanded },
                    onAddNote = {
                        isFabExpanded = false
                        onNavigateToNotes()
                    },
                    onAddPurchase = {
                        isFabExpanded = false
                        onNavigateToPurchaseRegister()
                    },
                    onAddProduct = {
                        isFabExpanded = false
                        onNavigateToProductRegister()
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 28.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        item {
                            Text(
                                text = "PANEL PRINCIPAL",
                                style = TextStyle(
                                    color = Color(0xFF4A755C),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.4.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(7.dp))
                        }

                        item {
                            Text(
                                text = "${uiState.saludo}, ${uiState.primerNombre}",
                                style = TextStyle(
                                    color = TextColor,
                                    fontSize = 28.sp,
                                    lineHeight = 31.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1).sp
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        item {
                            Text(
                                text = "Todo está en orden. Aquí tienes el resumen de tu negocio.",
                                style = TextStyle(
                                    color = MutedColor,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(26.dp))
                        }
                        item {
                            BalanceCard(viewModel = balanceViewModel)
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Acciones rápidas",
                                        style = TextStyle(
                                            color = TextColor,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Todo lo que necesitas, a un toque",
                                        style = TextStyle(
                                            color = MutedColor,
                                            fontSize = 13.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))
                                }
                            }
                        }

                        // --- Fila 1: Nueva venta y Nueva compra ---
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ActionCard(
                                        title = "Nueva venta",
                                        subtitle = "Registra un ingreso",
                                        icon = Icons.Rounded.AttachMoney,
                                        color = Color(0xFF237552),
                                        background = Color(0xFFDFF6E9),
                                        onTap = { onNavigateToSales() }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    ActionCard(
                                        title = "Nueva compra",
                                        subtitle = "Agrega una compra",
                                        icon = Icons.Outlined.ShoppingCart,
                                        color = Color(0xFF386BAA),
                                        background = Color(0xFFE3EFFC),
                                        onTap = { onNavigateToPurchaseRegister() }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // --- Fila 2: Ver notas y Calculadora ---
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ActionCard(
                                        title = "Ver notas",
                                        subtitle = "Revisa tus pendientes",
                                        icon = Icons.Outlined.NoteAlt,
                                        color = Color(0xFF99701D),
                                        background = Color(0xFFFFF1C9),
                                        onTap = { onNavigateToNotes() }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    ActionCard(
                                        title = "Calculadora",
                                        subtitle = "Haz una operación",
                                        icon = Icons.Outlined.Calculate,
                                        color = Color(0xFF8055A3),
                                        background = Color(0xFFF1E6F9),
                                        onTap = { showCalculatorDialog = true }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // --- Sección de Notas Recientes ---
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notas recientes",
                                        style = TextStyle(
                                            color = TextColor,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Pendientes y recordatorios",
                                        style = TextStyle(
                                            color = MutedColor,
                                            fontSize = 13.sp
                                        )
                                    )
                                }

                                IconButton(
                                    onClick = { onNavigateToNotes() },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = Color(0xFFE7F2EB),
                                        contentColor = GreenColor
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Ver todas"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // --- Componente de la lista de notas recientes conectada al ViewModel ---
                        item {
                            NotesList(
                                notes = notasList.take(3),
                                isLoading = isLoadingNotes,
                                errorMessage = null,
                                onCreate = { onNavigateToNotes() },
                                onDeleteNote = { noteId -> notesViewModel.eliminarNota(noteId) }
                            )
                        }
                    }
                }

                // Velo semitransparente para cerrar el menú al tocar fuera
                if (isFabExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                isFabExpanded = false
                            }
                    )
                }

                if (showCalculatorDialog) {
                    CalculatorDialog(
                        onDismiss = { showCalculatorDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCreateFabMenu(
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddNote: () -> Unit,
    onAddPurchase: () -> Unit,
    onAddProduct: () -> Unit
) {
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        label = "quick_fab_rotation"
    )

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FabOptionItem(
                    label = "Agregar nota",
                    icon = Icons.Outlined.NoteAdd,
                    iconTint = Color(0xFF99701D),
                    badgeBg = Color(0xFFFFF1C9),
                    onClick = onAddNote
                )
                FabOptionItem(
                    label = "Nueva compra",
                    icon = Icons.Outlined.ShoppingCart,
                    iconTint = Color(0xFF386BAA),
                    badgeBg = Color(0xFFE3EFFC),
                    onClick = onAddPurchase
                )
                FabOptionItem(
                    label = "Agregar producto",
                    icon = Icons.Outlined.Inventory2,
                    iconTint = Color(0xFF237552),
                    badgeBg = Color(0xFFDFF6E9),
                    onClick = onAddProduct
                )
            }
        }

        FloatingActionButton(
            onClick = onToggle,
            shape = CircleShape,
            containerColor = GreenColor,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                contentDescription = if (expanded) "Cerrar opciones" else "Más opciones",
                modifier = Modifier
                    .size(26.dp)
                    .rotate(if (expanded) 0f else iconRotation)
            )
        }
    }
}

@Composable
private fun FabOptionItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    badgeBg: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.clickable(onClick = onClick)
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = TextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        SmallFloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = badgeBg,
            contentColor = iconTint,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}