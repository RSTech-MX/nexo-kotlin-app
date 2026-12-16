package com.rstech.inventory.presentation.sales

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rstech.inventory.presentation.reports.sales.SaleDetailItem
import com.rstech.inventory.presentation.reports.sales.SaleReportItem
import com.rstech.inventory.presentation.reports.sales.SalesFilterType
import com.rstech.inventory.presentation.reports.sales.SalesReportViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SalesGreen = Color(0xFF173D30)
private val SalesLime = Color(0xFFB7F25C)
private val SalesBackground = Color(0xFFF4F7F5)
private val SalesText = Color(0xFF17201C)
private val SalesMuted = Color(0xFF748079)
private val SalesBorder = Color(0xFFDCE5E0)

private fun lineSubtotal(product: SaleDetailItem): Double =
    if (product.subtotal > 0.0) product.subtotal else product.price * product.quantity

private fun saleEffectiveTotal(sale: SaleReportItem): Double {
    val itemsSum = sale.products.sumOf(::lineSubtotal)
    return if (sale.total > 0.0) sale.total else itemsSum
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesHistoryScreen(
    viewModel: SalesReportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var paymentMenuExpanded by remember { mutableStateOf(false) }
    val dayFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dateTimeFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val totalItems = remember(uiState.sales) {
        uiState.sales.sumOf { sale -> sale.products.sumOf { it.quantity } }
    }
    val cashTotal = remember(uiState.sales) {
        uiState.sales.filter { it.paymentMethod.equals("efectivo", true) }
            .sumOf(::saleEffectiveTotal)
    }
    val cardTotal = remember(uiState.sales) {
        uiState.sales.filter { it.paymentMethod.equals("tarjeta", true) }
            .sumOf(::saleEffectiveTotal)
    }
    val grandTotal = remember(uiState.sales, uiState.grandTotal) {
        val calculated = uiState.sales.sumOf(::saleEffectiveTotal)
        if (uiState.sales.isEmpty()) 0.0
        else calculated.takeIf { it > 0.0 } ?: uiState.grandTotal
    }

    Scaffold(
        containerColor = SalesBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("Ventas", fontWeight = FontWeight.ExtraBold)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SalesGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (uiState.sales.isNotEmpty()) {
                SalesHero(
                    salesCount = uiState.sales.size,
                    totalItems = totalItems,
                    cashTotal = cashTotal,
                    cardTotal = cardTotal,
                    grandTotal = grandTotal,
                )
            }

            SalesHistoryControls(
                filterType = uiState.filterType,
                selectedDate = dayFormat.format(uiState.selectedDate),
                paymentMethod = uiState.paymentMethod,
                paymentMenuExpanded = paymentMenuExpanded,
                onFilter = viewModel::setFilterType,
                onDate = {
                    showSalesDatePicker(context, uiState.selectedDate, viewModel::setSelectedDate)
                },
                onPaymentMenu = { paymentMenuExpanded = it },
                onPayment = viewModel::setPaymentMethod,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(color = SalesGreen)
                    uiState.errorMessage != null -> SalesHistoryEmptyState(
                        title = "No pudimos cargar las ventas",
                        message = uiState.errorMessage ?: "Error desconocido",
                    )
                    uiState.sales.isEmpty() -> SalesHistoryEmptyState(
                        title = "No hay ventas registradas",
                        message = "Cambia el periodo, la fecha o el método de pago para consultar otras operaciones.",
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            top = 4.dp,
                            end = 18.dp,
                            bottom = 28.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "HISTORIAL DE VENTAS",
                                    color = Color(0xFF4A755C),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "${uiState.sales.size} operaciones",
                                    color = SalesMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        items(uiState.sales, key = { it.id }) { sale ->
                            SaleHistoryCard(sale = sale, dateTimeFormat = dateTimeFormat)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesHero(
    salesCount: Int,
    totalItems: Int,
    cashTotal: Double,
    cardTotal: Double,
    grandTotal: Double,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = SalesGreen),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "TOTAL VENDIDO",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
            Text(
                text = salesMoney(grandTotal),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "$salesCount ${if (salesCount == 1) "operación" else "operaciones"} · $totalItems artículos",
                color = SalesLime,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(15.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroMetric("VENTAS", salesCount.toString(), Modifier.weight(1f))
                HeroMetric("ARTÍCULOS", totalItems.toString(), Modifier.weight(1f))
                HeroMetric("EFECTIVO", compactMoney(cashTotal), Modifier.weight(1f))
                HeroMetric("TARJETA", compactMoney(cardTotal), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = Color(0xFF9BC3B1),
            fontSize = 7.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SalesHistoryControls(
    filterType: SalesFilterType,
    selectedDate: String,
    paymentMethod: String,
    paymentMenuExpanded: Boolean,
    onFilter: (SalesFilterType) -> Unit,
    onDate: () -> Unit,
    onPaymentMenu: (Boolean) -> Unit,
    onPayment: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SalesFilterType.entries.forEach { filter ->
                    FilterChip(
                        selected = filterType == filter,
                        onClick = { onFilter(filter) },
                        label = { Text(filter.name, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SalesGreen,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                        ),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDate) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = SalesGreen,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = selectedDate,
                    color = SalesGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                )
            }
        }

        Box {
            OutlinedButton(
                onClick = { onPaymentMenu(true) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SalesBorder),
            ) {
                Text(
                    text = "Método de pago: ${paymentMethod.replaceFirstChar { it.uppercase() }}",
                    color = SalesText,
                )
            }
            DropdownMenu(
                expanded = paymentMenuExpanded,
                onDismissRequest = { onPaymentMenu(false) },
            ) {
                listOf("Todos", "efectivo", "tarjeta").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.replaceFirstChar { it.uppercase() }) },
                        onClick = {
                            onPayment(option)
                            onPaymentMenu(false)
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
fun SaleHistoryCard(sale: SaleReportItem, dateTimeFormat: SimpleDateFormat) {
    val isCash = sale.paymentMethod.equals("efectivo", true)
    val accent = if (isCash) SalesGreen else Color(0xFF386BAA)
    val tint = if (isCash) Color(0xFFE7F2EB) else Color(0xFFE3EFFC)
    val folio = sale.id.takeIf { it.isNotBlank() }?.take(8)?.uppercase(Locale.ROOT) ?: "VENTA"
    val totalUnits = sale.products.sumOf { it.quantity }

    Card(
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(tint, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(folio.take(2), color = accent, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Folio #$folio",
                        color = SalesText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = dateTimeFormat.format(sale.date),
                        color = SalesMuted,
                        fontSize = 11.sp,
                    )
                }
                Surface(color = tint, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = sale.paymentMethod.ifBlank { "No especificado" }.uppercase(Locale.getDefault()),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            sale.products.forEach { product ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = product.name.ifBlank { "Producto" },
                        modifier = Modifier.weight(1f),
                        color = SalesText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${product.quantity} × ${salesMoney(product.price)}",
                        color = SalesMuted,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = salesMoney(lineSubtotal(product)),
                        color = SalesText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                HorizontalDivider(color = Color(0xFFF0F3F1))
            }
            if (sale.products.isEmpty()) {
                Text("Sin artículos detallados", color = SalesMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$totalUnits artículos", color = SalesMuted, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL DE LA VENTA",
                        color = SalesMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = salesMoney(saleEffectiveTotal(sale)),
                        color = SalesGreen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SalesHistoryEmptyState(title: String, message: String) {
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
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = SalesGreen,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = SalesText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = message,
            color = SalesMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

private fun salesMoney(value: Double) = String.format(Locale.US, "$%,.2f", value)

private fun compactMoney(value: Double) = when {
    value >= 1_000_000 -> String.format(Locale.US, "$%.1fM", value / 1_000_000)
    value >= 1_000 -> String.format(Locale.US, "$%.1fK", value / 1_000)
    else -> salesMoney(value)
}

private fun showSalesDatePicker(
    context: Context,
    currentDate: Date,
    onDateSelected: (Date) -> Unit,
) {
    val calendar = Calendar.getInstance().apply { time = currentDate }
    DatePickerDialog(
        context,
        { _, year, month, day ->
            onDateSelected(Calendar.getInstance().apply { set(year, month, day) }.time)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH),
    ).show()
}