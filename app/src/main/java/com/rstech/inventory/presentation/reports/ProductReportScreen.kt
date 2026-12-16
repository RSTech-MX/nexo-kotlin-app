package com.rstech.inventory.presentation.reports

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.widget.Toast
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
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.rstech.inventory.domain.model.Product
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ReportGreen = Color(0xFF173D30)
private val ReportLime = Color(0xFFB7F25C)
private val ReportBackground = Color(0xFFF4F7F5)
private val ReportText = Color(0xFF17201C)
private val ReportMuted = Color(0xFF748079)
private val ReportBorder = Color(0xFFDCE5E0)
private val ReportDanger = Color(0xFFB54736)

private enum class ProductReportFilter(val label: String) {
    All("Todos"),
    Available("Disponibles"),
    LowStock("Stock bajo"),
    OutOfStock("Agotados"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductReportScreen(
    viewModel: ReportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(ProductReportFilter.All) }

    val products = uiState.products
    val totalUnits = remember(products) {
        products.sumOf { product -> product.stock }
    }
    val totalCostValue = remember(products, uiState.totalInventoryValue) {
        uiState.totalInventoryValue.takeIf { it > 0.0 }
            ?: products.sumOf { product -> product.cost * product.stock }
    }
    val totalPotentialSales = remember(products) {
        products.sumOf { product -> product.price * product.stock }
    }
    val projectedProfit = totalPotentialSales - totalCostValue
    val lowStockCount = remember(products) {
        products.count { product -> product.hasReportLowStock() }
    }
    val filteredProducts = remember(products, searchQuery, selectedFilter) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        products.filter { product ->
            val matchesQuery = query.isEmpty() ||
                    product.name.lowercase(Locale.ROOT).contains(query) ||
                    product.sku.lowercase(Locale.ROOT).contains(query) ||
                    product.category.lowercase(Locale.ROOT).contains(query)
            val matchesFilter = when (selectedFilter) {
                ProductReportFilter.All -> true
                ProductReportFilter.Available ->
                    product.stock > product.reportMinimumStock()
                ProductReportFilter.LowStock -> product.hasReportLowStock()
                ProductReportFilter.OutOfStock -> product.stock <= 0
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = ReportBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reporte de productos",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ReportGreen,
                    scrolledContainerColor = ReportGreen,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (products.isNotEmpty()) {
                ProductReportSummary(
                    productCount = products.size,
                    totalUnits = totalUnits,
                    totalCostValue = totalCostValue,
                    totalPotentialSales = totalPotentialSales,
                    projectedProfit = projectedProfit,
                    lowStockCount = lowStockCount,
                )
                ExportActions(
                    enabled = products.isNotEmpty(),
                    onPdf = {
                        exportToPdf(
                            context = context,
                            products = products,
                            totalCostValue = totalCostValue,
                            totalPotentialSales = totalPotentialSales,
                        )
                    },
                    onCsv = {
                        exportToExcel(
                            context = context,
                            products = products,
                            totalCostValue = totalCostValue,
                            totalPotentialSales = totalPotentialSales,
                        )
                    },
                )
                ReportSearch(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = "" },
                )
                ReportFilters(
                    selected = selectedFilter,
                    onSelected = { selectedFilter = it },
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    uiState.isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = ReportGreen)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Calculando el reporte…",
                                color = ReportMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }

                    uiState.errorMessage != null -> {
                        ReportMessageState(
                            title = "No pudimos generar el reporte",
                            message = uiState.errorMessage ?: "Error desconocido",
                        )
                    }

                    products.isEmpty() -> {
                        ReportMessageState(
                            title = "No hay productos registrados",
                            message = "Agrega productos para consultar métricas y exportaciones.",
                        )
                    }

                    filteredProducts.isEmpty() -> {
                        ReportMessageState(
                            title = "Sin coincidencias",
                            message = "Prueba otra búsqueda o cambia el filtro.",
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                top = 12.dp,
                                end = 18.dp,
                                bottom = 28.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "DETALLE DEL INVENTARIO",
                                        color = Color(0xFF4A755C),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "${filteredProducts.size} productos",
                                        color = ReportMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            items(filteredProducts, key = Product::id) { product ->
                                ProductReportCard(product = product)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductReportSummary(
    productCount: Int,
    totalUnits: Int,
    totalCostValue: Double,
    totalPotentialSales: Double,
    projectedProfit: Double,
    lowStockCount: Int,
) {
    Card(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = ReportGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "VENTA POTENCIAL DEL INVENTARIO",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.15.sp,
            )
            Text(
                text = formatReportCurrency(totalPotentialSales),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.8).sp,
            )
            Text(
                text = "Utilidad proyectada ${formatReportCurrency(projectedProfit)}",
                color = if (projectedProfit >= 0) ReportLime else Color(0xFFFFB4A8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportMetric(
                    label = "PRODUCTOS",
                    value = productCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                ReportMetric(
                    label = "UNIDADES",
                    value = totalUnits.toString(),
                    modifier = Modifier.weight(1f),
                )
                ReportMetric(
                    label = "VALOR COSTO",
                    value = compactReportCurrency(totalCostValue),
                    modifier = Modifier.weight(1f),
                )
                ReportMetric(
                    label = "STOCK BAJO",
                    value = lowStockCount.toString(),
                    modifier = Modifier.weight(1f),
                    alert = lowStockCount > 0,
                )
            }
        }
    }
}

@Composable
private fun ReportMetric(
    label: String,
    value: String,
    modifier: Modifier,
    alert: Boolean = false,
) {
    Column(
        modifier = modifier
            .background(
                color = if (alert) {
                    Color(0xFF613A2F)
                } else {
                    Color.White.copy(alpha = 0.1f)
                },
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = if (alert) Color(0xFFFFC3B8) else Color(0xFF9BC3B1),
            fontSize = 7.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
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
private fun ExportActions(
    enabled: Boolean,
    onPdf: () -> Unit,
    onCsv: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = onPdf,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFECE8),
                contentColor = Color(0xFF9D3626),
            ),
        ) {
            Icon(
                imageVector = Icons.Outlined.PictureAsPdf,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text("Exportar PDF", fontWeight = FontWeight.ExtraBold)
        }
        Button(
            onClick = onCsv,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE7F2EB),
                contentColor = ReportGreen,
            ),
        ) {
            Icon(
                imageVector = Icons.Outlined.TableChart,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text("Exportar Excel", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ReportSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, top = 14.dp, end = 18.dp),
        placeholder = { Text("Nombre, SKU o categoría") },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Limpiar búsqueda",
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ReportGreen,
            unfocusedBorderColor = ReportBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = ReportGreen,
        ),
    )
}

@Composable
private fun ReportFilters(
    selected: ProductReportFilter,
    onSelected: (ProductReportFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        ProductReportFilter.values().forEach { filter ->
            val active = selected == filter
            Surface(
                modifier = Modifier.weight(1f),
                onClick = { onSelected(filter) },
                color = if (active) ReportGreen else Color.White,
                shape = RoundedCornerShape(12.dp),
                border = if (active) null else {
                    androidx.compose.foundation.BorderStroke(1.dp, ReportBorder)
                },
            ) {
                Text(
                    text = filter.label,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                    color = if (active) Color.White else ReportMuted,
                    fontSize = 9.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ProductReportCard(product: Product) {
    val costValue = product.cost * product.stock
    val salesValue = product.price * product.stock
    val profit = salesValue - costValue
    val status = when {
        product.stock <= 0 -> Triple("Agotado", Color(0xFFFFECE8), ReportDanger)
        product.hasReportLowStock() ->
            Triple("Stock bajo", Color(0xFFFFF1D7), Color(0xFF9B651A))
        else -> Triple("Disponible", Color(0xFFE7F2EB), ReportGreen)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(status.second, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = reportInitials(product.name),
                        color = status.third,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        color = ReportText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildReportMetadata(product),
                        color = ReportMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = status.second,
                ) {
                    Text(
                        text = status.first,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        color = status.third,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportProductValue(
                    label = "COSTO",
                    value = formatReportCurrency(product.cost),
                    modifier = Modifier.weight(1f),
                )
                ReportProductValue(
                    label = "PRECIO",
                    value = formatReportCurrency(product.price),
                    modifier = Modifier.weight(1f),
                )
                ReportProductValue(
                    label = "STOCK",
                    value = product.stock.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEDF1EF))
            Spacer(modifier = Modifier.height(11.dp))
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "VENTA POTENCIAL",
                        color = ReportMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = formatReportCurrency(salesValue),
                        color = ReportGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "UTILIDAD PROYECTADA",
                        color = ReportMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = formatReportCurrency(profit),
                        color = if (profit >= 0) ReportGreen else ReportDanger,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportProductValue(
    label: String,
    value: String,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .background(Color(0xFFF6F8F7), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = ReportMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = value,
            color = ReportText,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ReportMessageState(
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
                    imageVector = Icons.Outlined.TableChart,
                    contentDescription = null,
                    tint = ReportGreen,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = ReportText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = message,
            color = ReportMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

private fun Product.reportMinimumStock(): Int {
    return minStock.takeIf { it > 0 } ?: 5
}

private fun Product.hasReportLowStock(): Boolean {
    return stock in 1..reportMinimumStock()
}

private fun buildReportMetadata(product: Product): String {
    return buildList {
        if (product.sku.isNotBlank()) add("SKU ${product.sku}")
        if (product.category.isNotBlank()) add(product.category)
    }.joinToString(" · ").ifBlank { "Sin categoría" }
}

private fun reportInitials(name: String): String {
    return name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")
        .ifBlank { "PR" }
}

private fun formatReportCurrency(amount: Double): String {
    return String.format(Locale.US, "${'$'}%,.2f", amount)
}

private fun compactReportCurrency(amount: Double): String {
    return when {
        amount >= 1_000_000 -> String.format(
            Locale.US,
            "${'$'}%.1fM",
            amount / 1_000_000,
        )
        amount >= 1_000 -> String.format(
            Locale.US,
            "${'$'}%.1fK",
            amount / 1_000,
        )
        else -> formatReportCurrency(amount)
    }
}

private fun reportTimestamp(): String {
    return SimpleDateFormat(
        "dd/MM/yyyy HH:mm",
        Locale.getDefault(),
    ).format(Date())
}

// The export implementation intentionally preserves the app's established
// PDF layout, pagination, file format, and ACTION_VIEW behavior.
private fun exportToPdf(
    context: Context,
    products: List<Product>,
    totalCostValue: Double,
    totalPotentialSales: Double,
) {
    val pdfDocument = PdfDocument()
    val pageWidth = 595f
    val pageHeight = 842f
    val margin = 32f
    val tableWidth = pageWidth - (margin * 2)

    val colWidths = floatArrayOf(171f, 68f, 68f, 54f, 85f, 85f)
    val headers = arrayOf(
        "Producto",
        "Costo",
        "Precio",
        "Stock",
        "V. Costo",
        "V. Venta",
    )

    val headerBannerPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#237552")
        style = Paint.Style.FILL
    }
    val tableHeaderBgPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#173D30")
        style = Paint.Style.FILL
    }
    val evenRowPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val oddRowPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#F4F7F5")
        style = Paint.Style.FILL
    }
    val borderPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#CFD8DC")
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
    }
    val titlePaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 16f
        isFakeBoldText = true
    }
    val subtitlePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#E8F5E9")
        textSize = 10f
    }
    val headerTextPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 9.5f
        isFakeBoldText = true
    }
    val cellTextPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#17201C")
        textSize = 9f
    }
    val summaryBoxPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#E8F5E9")
        style = Paint.Style.FILL
    }
    val summaryTextPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#173D30")
        textSize = 10.5f
        isFakeBoldText = true
    }

    var pageNumber = 1
    var currentPage: PdfDocument.Page? = null
    var canvas: Canvas? = null
    var y = 0f
    val rowHeight = 24f
    val headerHeight = 26f

    fun startNewPage(isFirstPage: Boolean) {
        currentPage?.let { pdfDocument.finishPage(it) }
        val pageInfo = PdfDocument.PageInfo.Builder(
            pageWidth.toInt(),
            pageHeight.toInt(),
            pageNumber++,
        ).create()
        currentPage = pdfDocument.startPage(pageInfo)
        canvas = currentPage!!.canvas
        y = margin

        if (isFirstPage) {
            canvas!!.drawRect(
                margin,
                y,
                pageWidth - margin,
                y + 56f,
                headerBannerPaint,
            )
            canvas!!.drawText(
                "RS TECH INVENTORY — REPORTE DE PRODUCTOS",
                margin + 14f,
                y + 23f,
                titlePaint,
            )
            canvas!!.drawText(
                "Generado: ${reportTimestamp()}  |  Total artículos: ${products.size}",
                margin + 14f,
                y + 42f,
                subtitlePaint,
            )
            y += 70f
        } else {
            canvas!!.drawText(
                "Reporte de Productos (continuación) — Pág. ${pageNumber - 1}",
                margin,
                y + 12f,
                cellTextPaint,
            )
            y += 24f
        }

        canvas!!.drawRect(
            margin,
            y,
            margin + tableWidth,
            y + headerHeight,
            tableHeaderBgPaint,
        )
        var x = margin
        for (index in headers.indices) {
            val cellRect = RectF(x, y, x + colWidths[index], y + headerHeight)
            canvas!!.drawRect(cellRect, borderPaint)
            val textX = if (index == 0) x + 6f else x + colWidths[index] - 6f
            headerTextPaint.textAlign = if (index == 0) {
                Paint.Align.LEFT
            } else {
                Paint.Align.RIGHT
            }
            canvas!!.drawText(
                headers[index],
                textX,
                y + 16f,
                headerTextPaint,
            )
            x += colWidths[index]
        }
        y += headerHeight
    }

    startNewPage(isFirstPage = true)

    products.forEachIndexed { index, product ->
        if (y + rowHeight > pageHeight - 110f) {
            startNewPage(isFirstPage = false)
        }

        val costValue = product.cost * product.stock
        val salesValue = product.price * product.stock
        val rowPaint = if (index % 2 == 0) evenRowPaint else oddRowPaint

        canvas!!.drawRect(
            margin,
            y,
            margin + tableWidth,
            y + rowHeight,
            rowPaint,
        )

        val values = arrayOf(
            product.name,
            formatReportCurrency(product.cost),
            formatReportCurrency(product.price),
            product.stock.toString(),
            formatReportCurrency(costValue),
            formatReportCurrency(salesValue),
        )

        var x = margin
        for (valueIndex in values.indices) {
            val cellRect = RectF(
                x,
                y,
                x + colWidths[valueIndex],
                y + rowHeight,
            )
            canvas!!.drawRect(cellRect, borderPaint)

            val displayText = if (valueIndex == 0) {
                truncateReportText(
                    values[valueIndex],
                    cellTextPaint,
                    colWidths[valueIndex] - 12f,
                )
            } else {
                values[valueIndex]
            }

            cellTextPaint.textAlign = if (valueIndex == 0) {
                Paint.Align.LEFT
            } else {
                Paint.Align.RIGHT
            }
            val textX = if (valueIndex == 0) {
                x + 6f
            } else {
                x + colWidths[valueIndex] - 6f
            }
            canvas!!.drawText(displayText, textX, y + 15.5f, cellTextPaint)
            x += colWidths[valueIndex]
        }
        y += rowHeight
    }

    if (y + 66f > pageHeight - margin) {
        startNewPage(isFirstPage = false)
    }
    y += 12f
    canvas!!.drawRect(
        margin,
        y,
        margin + tableWidth,
        y + 46f,
        summaryBoxPaint,
    )
    canvas!!.drawRect(
        margin,
        y,
        margin + tableWidth,
        y + 46f,
        borderPaint,
    )
    summaryTextPaint.textAlign = Paint.Align.LEFT
    canvas!!.drawText(
        "UNIDADES TOTALES: ${products.sumOf { it.stock }}",
        margin + 12f,
        y + 18f,
        summaryTextPaint,
    )
    canvas!!.drawText(
        "VALOR TOTAL EN COSTO: ${formatReportCurrency(totalCostValue)}",
        margin + 12f,
        y + 36f,
        summaryTextPaint,
    )
    summaryTextPaint.textAlign = Paint.Align.RIGHT
    canvas!!.drawText(
        "VENTA ESTIMADA TOTAL: ${formatReportCurrency(totalPotentialSales)}",
        margin + tableWidth - 12f,
        y + 27f,
        summaryTextPaint,
    )

    currentPage?.let { pdfDocument.finishPage(it) }

    val file = File(
        context.cacheDir,
        "reporte_productos_${System.currentTimeMillis()}.pdf",
    )
    try {
        FileOutputStream(file).use { output ->
            pdfDocument.writeTo(output)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (error: Exception) {
        error.printStackTrace()
        Toast.makeText(
            context,
            "No se pudo abrir el PDF",
            Toast.LENGTH_SHORT,
        ).show()
    }
}

// CSV with UTF-8 BOM is kept so Excel opens accents and special characters
// exactly as in the original report.
private fun exportToExcel(
    context: Context,
    products: List<Product>,
    totalCostValue: Double,
    totalPotentialSales: Double,
) {
    fun csvEscape(value: String): String {
        return "\"${value.replace("\"", "\"\"")}\""
    }

    val csvData = StringBuilder()
    csvData.append('\uFEFF')
    csvData.append("Reporte de Productos - RS Tech Inventory\n")
    csvData.append(
        "Fecha de generación,${csvEscape(reportTimestamp())}\n\n",
    )
    csvData.append(
        "ID,Producto,Estado Stock,Costo Unitario,Precio Unitario," +
                "Stock,Valor Costo,Venta Estimada\n",
    )

    for (product in products) {
        val costValue = product.cost * product.stock
        val salesValue = product.price * product.stock
        val status = when {
            product.stock <= 0 -> "Sin stock"
            product.stock <= 5 -> "Stock bajo"
            else -> "Disponible"
        }
        csvData.append(
            "${csvEscape(product.id)},${csvEscape(product.name)}," +
                    "${csvEscape(status)}," +
                    "${String.format(Locale.US, "%.2f", product.cost)}," +
                    "${String.format(Locale.US, "%.2f", product.price)}," +
                    "${product.stock}," +
                    "${String.format(Locale.US, "%.2f", costValue)}," +
                    "${String.format(Locale.US, "%.2f", salesValue)}\n",
        )
    }

    csvData.append("\n")
    csvData.append(
        "TOTAL UNIDADES,,,,,${products.sumOf { it.stock }},,\n",
    )
    csvData.append(
        "VALOR TOTAL EN COSTO,,,,,," +
                "${String.format(Locale.US, "%.2f", totalCostValue)},\n",
    )
    csvData.append(
        "VENTA ESTIMADA TOTAL,,,,,,," +
                "${String.format(Locale.US, "%.2f", totalPotentialSales)}\n",
    )

    val file = File(
        context.cacheDir,
        "reporte_productos_${System.currentTimeMillis()}.csv",
    )
    try {
        file.writeText(csvData.toString(), charset = Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/csv")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (error: Exception) {
        error.printStackTrace()
        Toast.makeText(
            context,
            "No se pudo abrir el archivo de Excel",
            Toast.LENGTH_SHORT,
        ).show()
    }
}

private fun truncateReportText(
    text: String,
    paint: Paint,
    maxWidth: Float,
): String {
    if (paint.measureText(text) <= maxWidth) return text
    var result = text
    while (result.isNotEmpty() && paint.measureText("$result…") > maxWidth) {
        result = result.dropLast(1)
    }
    return if (result.isEmpty()) "" else "$result…"
}
