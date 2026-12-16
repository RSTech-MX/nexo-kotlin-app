package com.rstech.inventory.presentation.reports.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ReportGreen = Color(0xFF173D30)
private val ReportLime = Color(0xFFB7F25C)
private val ReportText = Color(0xFF17201C)
private val ReportMuted = Color(0xFF748079)

@Composable
fun ReportDialog(
    onDismiss: () -> Unit,
    onNavigateToSalesReport: () -> Unit,
    onNavigateToPurchaseReport: () -> Unit,
    onNavigateToProductReport: () -> Unit,
) {
    fun openReport(action: () -> Unit) {
        onDismiss()
        action()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        icon = {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = ReportGreen,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = ReportLime,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Centro de reportes",
                    color = ReportText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Selecciona la información que quieres consultar",
                    color = ReportMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                ReportOption(
                    title = "Reporte de ventas",
                    subtitle = "Ingresos, operaciones y rendimiento",
                    accent = Color(0xFF237552),
                    iconBackground = Color(0xFFDFF6E9),
                    badge = "VENTAS",
                    onClick = {
                        openReport(onNavigateToSalesReport)
                    },
                )
                ReportOption(
                    title = "Reporte de compras",
                    subtitle = "Gastos, proveedores y comprobantes",
                    accent = Color(0xFF386BAA),
                    iconBackground = Color(0xFFE3EFFC),
                    badge = "COMPRAS",
                    onClick = {
                        openReport(onNavigateToPurchaseReport)
                    },
                )
                ReportOption(
                    title = "Reporte de productos",
                    subtitle = "Inventario, existencias y rentabilidad",
                    accent = Color(0xFF8055A3),
                    iconBackground = Color(0xFFF1E6F9),
                    badge = "PRODUCTOS",
                    onClick = {
                        openReport(onNavigateToProductReport)
                    },
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFF4F7F5),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(ReportLime, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = "Los datos se generan con la información más reciente.",
                        color = ReportMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cerrar",
                    color = ReportGreen,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
    )
}

@Composable
private fun ReportOption(
    title: String,
    subtitle: String,
    accent: Color,
    iconBackground: Color,
    badge: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = Color(0xFFE1E8E4),
        ),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(iconBackground, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badge,
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = title,
                    color = ReportText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = subtitle,
                    color = ReportMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
            }
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = iconBackground,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "›",
                        color = accent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}