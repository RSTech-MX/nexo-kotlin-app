package com.rstech.inventory.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SettingsGreen = Color(0xFF173D30)
private val SettingsLime = Color(0xFFB7F25C)
private val SettingsBg = Color(0xFFF4F7F5)
private val SettingsText = Color(0xFF17201C)
private val SettingsMuted = Color(0xFF748079)
private val SettingsBorder = Color(0xFFDCE5E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userName: String = "Usuario",
    userRole: String = "Administrador",
    currentPlan: String = "free",
    onNavigateBack: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToPlanManagement: () -> Unit = {},
    onNavigateToTeam: () -> Unit = {}
) {
    var lowStockAlert by remember { mutableStateOf(true) }
    var showRecentNotes by remember { mutableStateOf(true) }
    var defaultPayment by remember { mutableStateOf("Todos") }

    val planLabel = if (currentPlan.equals("unlimited", ignoreCase = true)) {
        "Plan actual: Unlimited"
    } else {
        "Plan actual: Free · Mejora a Unlimited"
    }

    Scaffold(
        containerColor = SettingsBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configuración",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SettingsGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tarjeta superior de cuenta / acceso a Perfil
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SettingsGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToProfile)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(SettingsLime, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName.take(1).uppercase(),
                                color = SettingsGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userName,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "$userRole · Ver perfil y cuenta",
                                color = Color(0xFFB7D1C4),
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = SettingsLime
                        )
                    }
                }
            }

            // Bloque: Plan y equipo
            item {
                SettingsSectionLabel("PLAN Y EQUIPO")
                SettingsGroupCard {
                    SettingsActionRow(
                        title = "Gestión de plan",
                        subtitle = planLabel,
                        icon = Icons.Outlined.WorkspacePremium,
                        iconTint = Color(0xFF173D30),
                        iconBg = Color(0xFFE7F7C8),
                        onClick = onNavigateToPlanManagement
                    )
                    HorizontalDivider(color = Color(0xFFF0F3F1))
                    SettingsActionRow(
                        title = "Equipo y usuarios",
                        subtitle = "Administra colaboradores del negocio",
                        icon = Icons.Outlined.Group,
                        iconTint = Color(0xFF237552),
                        iconBg = Color(0xFFDFF6E9),
                        onClick = onNavigateToTeam
                    )
                }
            }

            // Bloque: Negocio e inventario
            item {
                SettingsSectionLabel("NEGOCIO E INVENTARIO")
                SettingsGroupCard {
                    SettingsSwitchRow(
                        title = "Alerta de stock bajo",
                        subtitle = "Resalta productos con pocas unidades",
                        icon = Icons.Outlined.Inventory2,
                        iconTint = Color(0xFF237552),
                        iconBg = Color(0xFFDFF6E9),
                        checked = lowStockAlert,
                        onCheckedChange = { lowStockAlert = it }
                    )
                    HorizontalDivider(color = Color(0xFFF0F3F1))
                    SettingsActionRow(
                        title = "Método de pago predeterminado",
                        subtitle = "Actual: $defaultPayment",
                        icon = Icons.Outlined.Payments,
                        iconTint = Color(0xFF386BAA),
                        iconBg = Color(0xFFE3EFFC),
                        onClick = {
                            defaultPayment = when (defaultPayment) {
                                "Todos" -> "Efectivo"
                                "Efectivo" -> "Tarjeta"
                                else -> "Todos"
                            }
                        }
                    )
                }
            }

            // Bloque: Pantalla de inicio
            item {
                SettingsSectionLabel("PANTALLA PRINCIPAL")
                SettingsGroupCard {
                    SettingsSwitchRow(
                        title = "Notas recientes en inicio",
                        subtitle = "Muestra los últimos pendientes en el Home",
                        icon = Icons.Outlined.NoteAlt,
                        iconTint = Color(0xFF99701D),
                        iconBg = Color(0xFFFFF1C9),
                        checked = showRecentNotes,
                        onCheckedChange = { showRecentNotes = it }
                    )
                }
            }

            // Bloque: Aplicación
            item {
                SettingsSectionLabel("APLICACIÓN")
                SettingsGroupCard {
                    SettingsActionRow(
                        title = "Acerca de Nexo",
                        subtitle = "Versión 1.0 · Gestión e inventario",
                        icon = Icons.Outlined.Info,
                        iconTint = Color(0xFF8055A3),
                        iconBg = Color(0xFFF1E6F9),
                        onClick = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        color = Color(0xFF4A755C),
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SettingsBorder),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconBg, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = SettingsText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SettingsMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SettingsGreen,
                checkedTrackColor = SettingsLime
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconBg, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = SettingsText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SettingsMuted, fontSize = 11.sp)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SettingsMuted
        )
    }
}