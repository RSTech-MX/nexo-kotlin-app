package com.rstech.inventory.presentation.reports.sales

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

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
fun SalesReportScreen(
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
                    Text("Reporte de ventas", fontWeight = FontWeight.ExtraBold)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Regresar")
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
            modifier = Modifier.fillMaxSize().padding(padding),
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
            SalesControls(
                filterType = uiState.filterType,
                selectedDate = dayFormat.format(uiState.selectedDate),
                paymentMethod = uiState.paymentMethod,
                paymentMenuExpanded = paymentMenuExpanded,
                exportEnabled = uiState.sales.isNotEmpty(),
                onFilter = viewModel::setFilterType,
                onDate = {
                    showSalesDatePicker(context, uiState.selectedDate, viewModel::setSelectedDate)
                },
                onPaymentMenu = { paymentMenuExpanded = it },
                onPayment = viewModel::setPaymentMethod,
                onPdf = {
                    exportSalesToPdf(
                        context, uiState, grandTotal, cashTotal, cardTotal, totalItems,
                    )
                },
                onExcel = {
                    exportSalesToExcel(
                        context, uiState, grandTotal, cashTotal, cardTotal, totalItems,
                    )
                },
            )
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(color = SalesGreen)
                    uiState.errorMessage != null -> SalesEmptyState(
                        "No pudimos cargar las ventas",
                        uiState.errorMessage ?: "Error desconocido",
                    )
                    uiState.sales.isEmpty() -> SalesEmptyState(
                        "No hay ventas registradas",
                        "Cambia el periodo o el método de pago para consultar otros resultados.",
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp, 4.dp, 18.dp, 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "DETALLE DE OPERACIONES",
                                    color = Color(0xFF4A755C),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "${uiState.sales.size} ventas",
                                    color = SalesMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                        items(uiState.sales, key = { it.id }) {
                            SaleReportCard(it, dateTimeFormat)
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
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = SalesGreen),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "INGRESOS DEL PERIODO",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
            Text(
                salesMoney(grandTotal),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                "$salesCount ${if (salesCount == 1) "operación" else "operaciones"} · $totalItems artículos",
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
        modifier.background(Color.White.copy(alpha = .1f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
    ) {
        Text(label, color = Color(0xFF9BC3B1), fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SalesControls(
    filterType: SalesFilterType,
    selectedDate: String,
    paymentMethod: String,
    paymentMenuExpanded: Boolean,
    exportEnabled: Boolean,
    onFilter: (SalesFilterType) -> Unit,
    onDate: () -> Unit,
    onPaymentMenu: (Boolean) -> Unit,
    onPayment: (String) -> Unit,
    onPdf: () -> Unit,
    onExcel: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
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
                Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp), tint = SalesGreen)
                Spacer(Modifier.width(4.dp))
                Text(selectedDate, color = SalesGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
        Box {
            OutlinedButton(
                onClick = { onPaymentMenu(true) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SalesBorder),
            ) {
                Text(
                    "Método de pago: ${paymentMethod.replaceFirstChar { it.uppercase() }}",
                    color = SalesText,
                )
            }
            DropdownMenu(paymentMenuExpanded, { onPaymentMenu(false) }) {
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExportButton(
                "Exportar PDF",
                Icons.Rounded.PictureAsPdf,
                Color(0xFFFFECE8),
                Color(0xFF9D3626),
                exportEnabled,
                onPdf,
                Modifier.weight(1f),
            )
            ExportButton(
                "Exportar Excel",
                Icons.Rounded.TableChart,
                Color(0xFFE7F2EB),
                SalesGreen,
                exportEnabled,
                onExcel,
                Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun ExportButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color,
    foreground: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(background, foreground),
    ) {
        Icon(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
fun SaleReportCard(sale: SaleReportItem, dateTimeFormat: SimpleDateFormat) {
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
                    Modifier.size(46.dp).background(tint, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(folio.take(2), color = accent, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Folio #$folio",
                        color = SalesText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(dateTimeFormat.format(sale.date), color = SalesMuted, fontSize = 11.sp)
                }
                Surface(color = tint, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        sale.paymentMethod.ifBlank { "No especificado" }.uppercase(Locale.getDefault()),
                        Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            sale.products.forEach { product ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        product.name.ifBlank { "Producto" },
                        Modifier.weight(1f),
                        color = SalesText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${product.quantity} × ${salesMoney(product.price)}",
                        color = SalesMuted,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        salesMoney(lineSubtotal(product)),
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
                    Text("TOTAL DE LA VENTA", color = SalesMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        salesMoney(saleEffectiveTotal(sale)),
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
private fun SalesEmptyState(title: String, message: String) {
    Column(Modifier.padding(34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(Modifier.size(68.dp), shape = CircleShape, color = Color(0xFFE7F2EB)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.TableChart, null, tint = SalesGreen, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(title, color = SalesText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(message, color = SalesMuted, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

private fun salesMoney(value: Double) = String.format(Locale.US, "${'$'}%,.2f", value)
private fun compactMoney(value: Double) = when {
    value >= 1_000_000 -> String.format(Locale.US, "${'$'}%.1fM", value / 1_000_000)
    value >= 1_000 -> String.format(Locale.US, "${'$'}%.1fK", value / 1_000)
    else -> salesMoney(value)
}

private fun showSalesDatePicker(context: Context, currentDate: Date, onDateSelected: (Date) -> Unit) {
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

private data class SaleTableRow(
    val folioStr: String,
    val dateStr: String,
    val paymentMethod: String,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int,
    val subtotal: Double,
)

// Export logic intentionally preserves the supplied PDF structure and ACTION_VIEW flow.
private fun exportSalesToPdf(
    context: Context,
    state: SalesReportUiState,
    grandTotal: Double,
    cashTotal: Double,
    cardTotal: Double,
    totalItemsSold: Int,
) {
    if (state.sales.isEmpty()) return
    val document = PdfDocument()
    val pageWidth = 595f
    val pageHeight = 842f
    val margin = 28f
    val tableWidth = pageWidth - margin * 2
    val widths = floatArrayOf(64f, 82f, 56f, 159f, 58f, 42f, 78f)
    val headers = arrayOf("Folio", "Fecha/Hora", "Pago", "Artículo", "P. Unit.", "Cant.", "Subtotal")
    val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    val selectedFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val generated = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    val rows = buildList {
        state.sales.forEach { sale ->
            val folio = sale.id.takeIf { it.isNotBlank() }?.take(6)?.uppercase(Locale.ROOT)?.let { "#$it" } ?: "-"
            val payment = sale.paymentMethod.replaceFirstChar { it.uppercase() }
            if (sale.products.isEmpty()) add(
                SaleTableRow(folio, dateFormat.format(sale.date), payment, "Venta sin detalle", saleEffectiveTotal(sale), 0, saleEffectiveTotal(sale)),
            ) else sale.products.forEach {
                add(SaleTableRow(folio, dateFormat.format(sale.date), payment, it.name.ifBlank { "Producto" }, it.price, it.quantity, lineSubtotal(it)))
            }
        }
    }
    val banner = Paint().apply { color = android.graphics.Color.parseColor("#237552") }
    val tableHeader = Paint().apply { color = android.graphics.Color.parseColor("#173D30") }
    val even = Paint().apply { color = android.graphics.Color.WHITE }
    val odd = Paint().apply { color = android.graphics.Color.parseColor("#F4F7F5") }
    val border = Paint().apply {
        color = android.graphics.Color.parseColor("#CFD8DC")
        style = Paint.Style.STROKE
        strokeWidth = .8f
    }
    val title = Paint().apply { color = android.graphics.Color.WHITE; textSize = 15f; isFakeBoldText = true }
    val subtitle = Paint().apply { color = android.graphics.Color.parseColor("#E8F5E9"); textSize = 9.5f }
    val headerText = Paint().apply { color = android.graphics.Color.WHITE; textSize = 8.8f; isFakeBoldText = true }
    val cellText = Paint().apply { color = android.graphics.Color.parseColor("#17201C"); textSize = 8.3f }
    val summaryBg = Paint().apply { color = android.graphics.Color.parseColor("#E8F5E9") }
    val summaryText = Paint().apply { color = android.graphics.Color.parseColor("#173D30"); textSize = 10f; isFakeBoldText = true }
    var number = 1
    var page: PdfDocument.Page? = null
    var canvas: Canvas? = null
    var y = 0f
    fun startPage(first: Boolean) {
        page?.let(document::finishPage)
        page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, number++).create())
        canvas = page!!.canvas
        y = margin
        if (first) {
            canvas!!.drawRect(margin, y, pageWidth - margin, y + 64f, banner)
            canvas!!.drawText("RS TECH INVENTORY — REPORTE DETALLADO DE VENTAS", margin + 12f, y + 22f, title)
            canvas!!.drawText("Filtro: ${state.filterType.name} (${selectedFormat.format(state.selectedDate)})  |  Método: ${state.paymentMethod}", margin + 12f, y + 40f, subtitle)
            canvas!!.drawText("Generado: $generated  |  Ventas: ${state.sales.size}  |  Artículos totales: $totalItemsSold", margin + 12f, y + 55f, subtitle)
            y += 76f
        } else {
            canvas!!.drawText("Reporte de Ventas (continuación) — Pág. ${number - 1}", margin, y + 12f, cellText)
            y += 22f
        }
        canvas!!.drawRect(margin, y, margin + tableWidth, y + 25f, tableHeader)
        var x = margin
        headers.indices.forEach { i ->
            canvas!!.drawRect(RectF(x, y, x + widths[i], y + 25f), border)
            val right = i >= 4
            headerText.textAlign = if (right) Paint.Align.RIGHT else Paint.Align.LEFT
            canvas!!.drawText(headers[i], if (right) x + widths[i] - 4f else x + 4f, y + 15.5f, headerText)
            x += widths[i]
        }
        y += 25f
    }
    startPage(true)
    rows.forEachIndexed { index, row ->
        if (y + 22f > pageHeight - 105f) startPage(false)
        canvas!!.drawRect(margin, y, margin + tableWidth, y + 22f, if (index % 2 == 0) even else odd)
        val cells = arrayOf(row.folioStr, row.dateStr, row.paymentMethod, row.productName, salesMoney(row.unitPrice), row.quantity.toString(), salesMoney(row.subtotal))
        var x = margin
        cells.indices.forEach { i ->
            canvas!!.drawRect(RectF(x, y, x + widths[i], y + 22f), border)
            val right = i >= 4
            cellText.textAlign = if (right) Paint.Align.RIGHT else Paint.Align.LEFT
            val text = if (right) cells[i] else truncateSalesText(cells[i], cellText, widths[i] - 8f)
            canvas!!.drawText(text, if (right) x + widths[i] - 4f else x + 4f, y + 14.5f, cellText)
            x += widths[i]
        }
        y += 22f
    }
    if (y + 64f > pageHeight - margin) startPage(false)
    y += 10f
    canvas!!.drawRect(margin, y, margin + tableWidth, y + 50f, summaryBg)
    canvas!!.drawRect(margin, y, margin + tableWidth, y + 50f, border)
    summaryText.textAlign = Paint.Align.LEFT
    canvas!!.drawText("EFECTIVO: ${salesMoney(cashTotal)}   |   TARJETA: ${salesMoney(cardTotal)}", margin + 10f, y + 19f, summaryText)
    canvas!!.drawText("VENTAS: ${state.sales.size}   |   ARTÍCULOS TOTALES: $totalItemsSold", margin + 10f, y + 38f, summaryText)
    summaryText.textAlign = Paint.Align.RIGHT
    canvas!!.drawText("TOTAL GENERAL: ${salesMoney(grandTotal)}", margin + tableWidth - 10f, y + 29f, summaryText)
    page?.let(document::finishPage)
    val file = File(context.cacheDir, "reporte_ventas_${System.currentTimeMillis()}.pdf")
    try {
        FileOutputStream(file).use { output ->
            document.writeTo(output)
        }
        document.close()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        })
    } catch (error: Exception) {
        error.printStackTrace()
        Toast.makeText(context, "No se pudo abrir el PDF", Toast.LENGTH_SHORT).show()
    }
}

private fun truncateSalesText(text: String, paint: Paint, maxWidth: Float): String {
    if (paint.measureText(text) <= maxWidth) return text
    var value = text
    while (value.isNotEmpty() && paint.measureText("$value…") > maxWidth) value = value.dropLast(1)
    return if (value.isEmpty()) "" else "$value…"
}

// Export logic intentionally preserves the supplied UTF-8 BOM CSV and ACTION_VIEW flow.
private fun exportSalesToExcel(
    context: Context,
    state: SalesReportUiState,
    grandTotal: Double,
    cashTotal: Double,
    cardTotal: Double,
    totalItemsSold: Int,
) {
    if (state.sales.isEmpty()) return
    fun escape(value: String) = "\"${value.replace("\"", "\"\"")}\""
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val csv = StringBuilder().apply {
        append('\uFEFF')
        append("Reporte Detallado de Ventas - RS Tech Inventory\n")
        append("Filtro,${escape(state.filterType.name)},Método,${escape(state.paymentMethod)}\n\n")
        append("Folio Venta,Fecha,Metodo Pago,Articulo,Precio Unitario,Cantidad,Subtotal Articulo,Total Venta\n")
        state.sales.forEach { sale ->
            val saleTotal = saleEffectiveTotal(sale)
            if (sale.products.isEmpty()) {
                append("${escape(sale.id)},${escape(dateFormat.format(sale.date))},${escape(sale.paymentMethod)},${escape("Sin artículos")},0.00,0,0.00,${String.format(Locale.US, "%.2f", saleTotal)}\n")
            } else sale.products.forEach {
                append("${escape(sale.id)},${escape(dateFormat.format(sale.date))},${escape(sale.paymentMethod)},${escape(it.name)},${String.format(Locale.US, "%.2f", it.price)},${it.quantity},${String.format(Locale.US, "%.2f", lineSubtotal(it))},${String.format(Locale.US, "%.2f", saleTotal)}\n")
            }
        }
        append("\nARTICULOS TOTALES,,,,,$totalItemsSold,,\n")
        append("TOTAL EFECTIVO,,,,,,,${String.format(Locale.US, "%.2f", cashTotal)}\n")
        append("TOTAL TARJETA,,,,,,,${String.format(Locale.US, "%.2f", cardTotal)}\n")
        append("TOTAL GENERAL,,,,,,,${String.format(Locale.US, "%.2f", grandTotal)}\n")
    }
    val file = File(context.cacheDir, "reporte_ventas_${System.currentTimeMillis()}.csv")
    try {
        file.writeText(csv.toString(), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/csv")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        })
    } catch (error: Exception) {
        error.printStackTrace()
        Toast.makeText(context, "No se pudo abrir el archivo de ventas", Toast.LENGTH_SHORT).show()
    }
}
