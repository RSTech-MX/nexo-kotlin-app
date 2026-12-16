package com.rstech.inventory.presentation.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PlanGreen = Color(0xFF173D30)
private val PlanDark = Color(0xFF10271F)
private val PlanLime = Color(0xFFB7F25C)
private val PlanBackground = Color(0xFFF4F7F5)
private val PlanText = Color(0xFF17201C)
private val PlanMuted = Color(0xFF748079)
private val PlanBorder = Color(0xFFDCE5E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanManagementScreen(
    viewModel: PlanManagementViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTeam: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message, state.errorMessage) {
        val text = state.message ?: state.errorMessage
        if (!text.isNullOrBlank()) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = PlanBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestión de plan",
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
                    containerColor = PlanGreen,
                    scrolledContainerColor = PlanGreen,
                ),
            )
        },
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = PlanGreen)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Tarjeta resumen del plan activo
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = PlanGreen),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = PlanLime,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = PlanDark,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PLAN ACTUAL",
                                color = Color(0xFF9BC3B1),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                            )
                            Text(
                                text = if (state.isUnlimited) "Nexo Unlimited" else "Nexo Free",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (state.isMember) {
                                    "Vinculado al negocio de tu administrador"
                                } else if (state.isUnlimited) {
                                    "Equipo y ventas colaborativas activas"
                                } else {
                                    "Uso individual de inventario y ventas"
                                },
                                color = Color(0xFFB7CCC4),
                                fontSize = 12.sp,
                            )
                        }
                    }
                }

                // Tarjeta Plan Free
                PlanOptionCard(
                    title = "Plan Free",
                    subtitle = "Ideal para operar tu negocio de forma individual",
                    badge = if (!state.isUnlimited) "ACTIVO" else null,
                    isHighlighted = false,
                    features = listOf(
                        "Gestión completa de productos, compras y notas",
                        "Registro de ventas y control de stock en tiempo real",
                        "1 usuario propietario (Master)",
                    ),
                    actionContent = {
                        if (state.isMaster && state.isUnlimited) {
                            OutlinedButton(
                                onClick = { viewModel.updatePlan("free") },
                                enabled = !state.isUpdating,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = PlanGreen,
                                ),
                            ) {
                                Text("Cambiar a Free", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )

                // Tarjeta Plan Unlimited
                PlanOptionCard(
                    title = "Plan Unlimited",
                    subtitle = "Conecta a tu equipo de trabajo en el mismo inventario",
                    badge = if (state.isUnlimited) "ACTIVO" else "RECOMENDADO",
                    isHighlighted = true,
                    features = listOf(
                        "Todo lo incluido en el Plan Free",
                        "Agrega y administra colaboradores (Equipo)",
                        "Inventario y catálogo sincronizado para todo el equipo",
                        "Historial de ventas identificando qué vendedor registró cada operación",
                    ),
                    actionContent = {
                        when {
                            state.isMember -> {
                                Text(
                                    text = "Tu cuenta opera bajo el plan Unlimited de tu administrador.",
                                    color = PlanMuted,
                                    fontSize = 12.sp,
                                )
                            }

                            state.isUnlimited -> {
                                Button(
                                    onClick = onNavigateToTeam,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PlanGreen,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Gestionar mi equipo", fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            else -> {
                                Button(
                                    onClick = { viewModel.updatePlan("unlimited") },
                                    enabled = !state.isUpdating,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PlanLime,
                                        contentColor = PlanDark,
                                    ),
                                ) {
                                    Text(
                                        text = if (state.isUpdating) "Activando..." else "Activar Plan Unlimited",
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    subtitle: String,
    badge: String?,
    isHighlighted: Boolean,
    features: List<String>,
    actionContent: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) PlanGreen else PlanBorder,
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = PlanText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = subtitle,
                        color = PlanMuted,
                        fontSize = 12.sp,
                    )
                }
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isHighlighted) PlanLime else Color(0xFFE7F2EB),
                    ) {
                        Text(
                            text = badge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = PlanDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = PlanGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feature,
                        color = PlanText,
                        fontSize = 13.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            actionContent()
        }
    }
}