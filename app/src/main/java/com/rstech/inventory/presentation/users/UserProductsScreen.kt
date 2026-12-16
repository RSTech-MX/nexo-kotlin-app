package com.rstech.inventory.presentation.users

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

private val UserProductsGreen = Color(0xFF173D30)
private val UserProductsLime = Color(0xFFB7F25C)
private val UserProductsBackground = Color(0xFFF4F7F5)
private val UserProductsText = Color(0xFF17201C)
private val UserProductsMuted = Color(0xFF748079)
private val UserProductsBorder = Color(0xFFDCE5E0)
private val UserProductsDanger = Color(0xFFB54736)

private enum class UserProductFilter(val label: String) {
    All("Todos"),
    Available("Disponibles"),
    LowStock("Stock bajo"),
    OutOfStock("Agotados"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProductsScreen(
    userId: String,
    userName: String,
    viewModel: UserProductsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(UserProductFilter.All) }

    val displayUserName = userName.ifBlank { "Usuario" }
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
        products.count { product -> product.hasUserProductLowStock() }
    }
    val filteredProducts = remember(products, searchQuery, selectedFilter) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        products.filter { product ->
            val matchesQuery = query.isEmpty() ||
                    product.name.lowercase(Locale.ROOT).contains(query) ||
                    product.sku.lowercase(Locale.ROOT).contains(query) ||
                    product.category.lowercase(Locale.ROOT).contains(query)
            val matchesFilter = when (selectedFilter) {
                UserProductFilter.All -> true
                UserProductFilter.Available -> product.stock > product.userProductMinimumStock()
                UserProductFilter.LowStock -> product.hasUserProductLowStock()
                UserProductFilter.OutOfStock -> product.stock <= 0
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = UserProductsBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Productos",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$displayUserName • ID: $userId",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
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
                    containerColor = UserProductsGreen,
                    scrolledContainerColor = UserProductsGreen,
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
                UserProductsSummary(
                    userName = displayUserName,
                    productCount = products.size,
                    totalUnits = totalUnits,
                    totalCostValue = totalCostValue,
                    totalPotentialSales = totalPotentialSales,
                    projectedProfit = projectedProfit,
                    lowStockCount = lowStockCount,
                )
                UserProductsExportActions(
                    enabled = products.isNotEmpty(),
                    onPdf = {
                        exportUserProductsToPdf(
                            context = context,
                            userId = userId,
                            userName = displayUserName,
                            products = products,
                            totalCostValue = totalCostValue,
                            totalPotentialSales = totalPotentialSales,
                        )
                    },
                    onCsv = {
                        exportUserProductsToExcel(
                            context = context,
                            userId = userId,
                            userName = displayUserName,
                            products = products,
                            totalCostValue = totalCostValue,
                            totalPotentialSales = totalPotentialSales,
                        )
                    },
                )
                UserProductsSearch(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = "" },
                )
                UserProductsFilters(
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
                            CircularProgressIndicator(color = UserProductsGreen)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cargando productos de $displayUserName…",
                                color = UserProductsMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }

                    uiState.errorMessage != null -> {
                        UserProductsMessageState(
                            title = "No pudimos cargar los productos",
                            message = uiState.errorMessage ?: "Error desconocido",
                        )
                    }

                    products.isEmpty() -> {
                        UserProductsMessageState(
                            title = "Sin productos asignados",
                            message = "$displayUserName no tiene productos registrados o asociados.",
                        )
                    }

                    filteredProducts.isEmpty() -> {
                        UserProductsMessageState(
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
                                        text = "PRODUCTOS DE ${displayUserName.uppercase(Locale.ROOT)}",
                                        color = Color(0xFF4A755C),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${filteredProducts.size} productos",
                                        color = UserProductsMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            items(filteredProducts, key = Product::id) { product ->
                                UserProductItemCard(product = product)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProductsSummary(
    userName: String,
    productCount: Int,
    totalUnits: Int,
    totalCostValue: Double,
    totalPotentialSales: Double,
    projectedProfit: Double,
    lowStockCount: Int,
) {
    Card(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = UserProductsGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "VENTA POTENCIAL • ${userName.uppercase(Locale.ROOT)}",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatCurrency(totalPotentialSales),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.8).sp,
            )
            Text(
                text = "Utilidad proyectada ${formatCurrency(projectedProfit)}",
                color = if (projectedProfit >= 0) UserProductsLime else Color(0xFFFFB4A8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryMetricBox(
                    label = "PRODUCTOS",
                    value = productCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                SummaryMetricBox(
                    label = "UNIDADES",
                    value = totalUnits.toString(),
                    modifier = Modifier.weight(1f),
                )
                SummaryMetricBox(
                    label = "VALOR COSTO",
                    value = compactCurrency(totalCostValue),
                    modifier = Modifier.weight(1f),
                )
                SummaryMetricBox(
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
private fun SummaryMetricBox(
    label: String,
    value: String,
    modifier: Modifier,
    alert: Boolean = false,
) {
    Column(
        modifier = modifier
            .background(
                color = if (alert) Color(0xFF613A2F) else Color.White.copy(alpha = 0.1f),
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
private fun UserProductsExportActions(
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
                contentColor = UserProductsGreen,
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
private fun UserProductsSearch(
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
            focusedBorderColor = UserProductsGreen,
            unfocusedBorderColor = UserProductsBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = UserProductsGreen,
        ),
    )
}

@Composable
private fun UserProductsFilters(
    selected: UserProductFilter,
    onSelected: (UserProductFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        UserProductFilter.entries.forEach { filter ->
            val active = selected == filter
            Surface(
                modifier = Modifier.weight(1f),
                onClick = { onSelected(filter) },
                color = if (active) UserProductsGreen else Color.White,
                shape = RoundedCornerShape(12.dp),
                border = if (active) null else {
                    androidx.compose.foundation.BorderStroke(1.dp, UserProductsBorder)
                },
            ) {
                Text(
                    text = filter.label,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                    color = if (active) Color.White else UserProductsMuted,
                    fontSize = 9.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun UserProductItemCard(product: Product) {
    val costValue = product.cost * product.stock
    val salesValue = product.price * product.stock
    val profit = salesValue - costValue
    val status = when {
        product.stock <= 0 -> Triple("Agotado", Color(0xFFFFECE8), UserProductsDanger)
        product.hasUserProductLowStock() ->
            Triple("Stock bajo", Color(0xFFFFF1D7), Color(0xFF9B651A))
        else -> Triple("Disponible", Color(0xFFE7F2EB), UserProductsGreen)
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
                        text = productInitials(product.name),
                        color = status.third,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        color = UserProductsText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildProductMeta(product),
                        color = UserProductsMuted,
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
                ProductMetricChip(
                    label = "COSTO",
                    value = formatCurrency(product.cost),
                    modifier = Modifier.weight(1f),
                )
                ProductMetricChip(
                    label = "PRECIO",
                    value = formatCurrency(product.price),
                    modifier = Modifier.weight(1f),
                )
                ProductMetricChip(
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
                        color = UserProductsMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = formatCurrency(salesValue),
                        color = UserProductsGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "UTILIDAD PROYECTADA",
                        color = UserProductsMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = formatCurrency(profit),
                        color = if (profit >= 0) UserProductsGreen else UserProductsDanger,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductMetricChip(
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
            color = UserProductsMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = value,
            color = UserProductsText,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UserProductsMessageState(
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
                    tint = UserProductsGreen,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = UserProductsText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = message,
            color = UserProductsMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

private fun Product.userProductMinimumStock(): Int = minStock.takeIf { it > 0 } ?: 5

private fun Product.hasUserProductLowStock(): Boolean = stock in 1..userProductMinimumStock()

private fun buildProductMeta(product: Product): String {
    return buildList {
        if (product.sku.isNotBlank()) add("SKU ${product.sku}")
        if (product.category.isNotBlank()) add(product.category)
    }.joinToString(" · ").ifBlank { "Sin categoría" }
}

private fun productInitials(name: String): String {
    return name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")
        .ifBlank { "PR" }
}

private fun formatCurrency(amount: Double): String =
    String.format(Locale.US, "${'$'}%,.2f", amount)

private fun compactCurrency(amount: Double): String = when {
    amount >= 1_000_000 -> String.format(Locale.US, "${'$'}%.1fM", amount / 1_000_000)
    amount >= 1_000 -> String.format(Locale.US, "${'$'}%.1fK", amount / 1_000)
    else -> formatCurrency(amount)
}

private fun currentTimestamp(): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

private fun exportUserProductsToPdf(
    context: Context,
    userId: String,
    userName: String,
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
    val headers = arrayOf("Producto", "Costo", "Precio", "Stock", "V. Costo", "V. Venta")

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
        textSize = 15f
        isFakeBoldText = true
    }
    val subtitlePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#E8F5E9")
        textSize = 9.5f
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
        textSize = 10f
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
            canvas!!.drawRect(margin, y, pageWidth - margin, y + 60f, headerBannerPaint)
            canvas!!.drawText(
                "RS TECH INVENTORY — PRODUCTOS DE ${userName.uppercase(Locale.ROOT)}",
                margin + 14f,
                y + 22f,
                titlePaint,
            )
            canvas!!.drawText(
                "Usuario: $userName ($userId)  |  ${currentTimestamp()}  |  Artículos: ${products.size}",
                margin + 14f,
                y + 43f,
                subtitlePaint,
            )
            y += 74f
        } else {
            canvas!!.drawText(
                "Productos de $userName (continuación) — Pág. ${pageNumber - 1}",
                margin,
                y + 12f,
                cellTextPaint,
            )
            y += 24f
        }

        canvas!!.drawRect(margin, y, margin + tableWidth, y + headerHeight, tableHeaderBgPaint)
        var x = margin
        for (index in headers.indices) {
            val cellRect = RectF(x, y, x + colWidths[index], y + headerHeight)
            canvas!!.drawRect(cellRect, borderPaint)
            val textX = if (index == 0) x + 6f else x + colWidths[index] - 6f
            headerTextPaint.textAlign = if (index == 0) Paint.Align.LEFT else Paint.Align.RIGHT
            canvas!!.drawText(headers[index], textX, y + 16f, headerTextPaint)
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

        canvas!!.drawRect(margin, y, margin + tableWidth, y + rowHeight, rowPaint)
        val rowValues = arrayOf(
            product.name.take(26),
            formatCurrency(product.cost),
            formatCurrency(product.price),
            product.stock.toString(),
            formatCurrency(costValue),
            formatCurrency(salesValue),
        )
        var x = margin
        for (colIndex in rowValues.indices) {
            val cellRect = RectF(x, y, x + colWidths[colIndex], y + rowHeight)
            canvas!!.drawRect(cellRect, borderPaint)
            val textX = if (colIndex == 0) x + 6f else x + colWidths[colIndex] - 6f
            cellTextPaint.textAlign = if (colIndex == 0) Paint.Align.LEFT else Paint.Align.RIGHT
            canvas!!.drawText(rowValues[colIndex], textX, y + 15f, cellTextPaint)
            x += colWidths[colIndex]
        }
        y += rowHeight
    }

    if (y + 52f > pageHeight - margin) {
        startNewPage(isFirstPage = false)
    }

    y += 12f
    canvas!!.drawRect(margin, y, margin + tableWidth, y + 34f, summaryBoxPaint)
    summaryTextPaint.textAlign = Paint.Align.LEFT
    canvas!!.drawText(
        "Total Costo: ${formatCurrency(totalCostValue)}   |   Venta Potencial: ${formatCurrency(totalPotentialSales)}",
        margin + 12f,
        y + 21f,
        summaryTextPaint,
    )

    currentPage?.let { pdfDocument.finishPage(it) }

    runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeUser = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "productos_${safeUser}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out -> pdfDocument.writeTo(out) }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Abrir PDF de productos"))
    }.onFailure {
        pdfDocument.close()
        Toast.makeText(context, "No se pudo exportar el PDF", Toast.LENGTH_SHORT).show()
    }
}

private fun exportUserProductsToExcel(
    context: Context,
    userId: String,
    userName: String,
    products: List<Product>,
    totalCostValue: Double,
    totalPotentialSales: Double,
) {
    runCatching {
        val sb = StringBuilder()
        sb.appendLine("Usuario;ID Usuario;Producto;SKU;Categoria;Costo;Precio;Stock;Valor Costo;Venta Potencial")
        products.forEach { p ->
            val costVal = p.cost * p.stock
            val saleVal = p.price * p.stock
            sb.appendLine(
                "\"$userName\";\"$userId\";\"${p.name}\";\"${p.sku}\";\"${p.category}\";${p.cost};${p.price};${p.stock};$costVal;$saleVal"
            )
        }
        sb.appendLine("Total Costo;;$totalCostValue")
        sb.appendLine("Venta Potencial;;$totalPotentialSales")

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeUser = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "productos_${safeUser}_${System.currentTimeMillis()}.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/csv")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Abrir archivo de productos"))
    }.onFailure {
        Toast.makeText(context, "No se pudo exportar el archivo", Toast.LENGTH_SHORT).show()
    }
}