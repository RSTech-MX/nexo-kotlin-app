package com.rstech.inventory.presentation.sales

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Locale

private val SalesGreen = Color(0xFF173D30)
private val SalesDark = Color(0xFF10271F)
private val SalesLime = Color(0xFFB7F25C)
private val SalesBackground = Color(0xFFF4F7F5)
private val SalesText = Color(0xFF17201C)
private val SalesMuted = Color(0xFF748079)
private val SalesBorder = Color(0xFFDCE5E0)
private val SalesDanger = Color(0xFFB54736)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    viewModel: SalesViewModel,
    onNavigateBack: () -> Unit,
) {
    val productos by viewModel.productos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val carrito = viewModel.carrito
    val total = viewModel.total
    var searchQuery by remember { mutableStateOf("") }
    var showCartSheet by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var isProcessingPayment by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val filteredProducts = remember(productos, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) {
            productos
        } else {
            productos.filter { product ->
                product.nombre.lowercase(Locale.ROOT).contains(query)
            }
        }
    }
    val cartUnits = carrito.values.sumOf { item -> item.cantidad }

    fun charge(paymentMethod: String) {
        if (isProcessingPayment) return
        viewModel.actualizarMetodoPago(paymentMethod)
        showPaymentSheet = false
        isProcessingPayment = true
        scope.launch {
            viewModel.cobrar().fold(
                onSuccess = {
                    showCartSheet = false
                    snackbarHostState.showSnackbar("Venta realizada correctamente")
                },
                onFailure = { error ->
                    snackbarHostState.showSnackbar(
                        "Error al cobrar: ${error.localizedMessage ?: "Inténtalo nuevamente"}",
                    )
                },
            )
            isProcessingPayment = false
        }
    }

    Scaffold(
        containerColor = SalesBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Punto de venta",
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
                    containerColor = SalesGreen,
                    scrolledContainerColor = SalesGreen,
                ),
            )
        },
        bottomBar = {
            SalesCartBar(
                total = total,
                units = cartUnits,
                enabled = carrito.isNotEmpty() && !isProcessingPayment,
                onOpenCart = { showCartSheet = true },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            SalesHeader(
                total = total,
                units = cartUnits,
                availableProducts = productos.count { it.stock > 0 },
            )

            if (productos.isNotEmpty()) {
                SalesSearch(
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
                            CircularProgressIndicator(color = SalesGreen)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Preparando el catálogo…",
                                color = SalesMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }

                    productos.isEmpty() -> {
                        SalesEmptyState(
                            title = "No hay productos disponibles",
                            message = "Agrega productos con existencias para comenzar una venta.",
                        )
                    }

                    filteredProducts.isEmpty() -> {
                        SalesEmptyState(
                            title = "Sin coincidencias",
                            message = "Prueba buscando con otro nombre.",
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 18.dp,
                                top = 14.dp,
                                end = 18.dp,
                                bottom = 18.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "CATÁLOGO",
                                        color = Color(0xFF4A755C),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "${filteredProducts.size} productos",
                                        color = SalesMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            items(filteredProducts, key = { it.id }) { product ->
                                val quantity = carrito[product.id]?.cantidad ?: 0
                                SalesProductCard(
                                    name = product.nombre,
                                    price = product.precio,
                                    stock = product.stock,
                                    quantity = quantity,
                                    onRemove = {
                                        viewModel.eliminarDelCarrito(product.id)
                                    },
                                    onAdd = {
                                        viewModel.agregarAlCarrito(
                                            product.id,
                                            product.nombre,
                                            product.precio,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            SalesCartSheet(
                total = total,
                isEmpty = carrito.isEmpty(),
                isProcessing = isProcessingPayment,
                cartContent = {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        items(carrito.entries.toList(), key = { it.key }) { entry ->
                            val item = entry.value
                            SalesCartItemRow(
                                name = item.nombre,
                                quantity = item.cantidad,
                                price = item.precio,
                                subtotal = item.subtotal,
                                onRemove = {
                                    viewModel.eliminarDelCarrito(entry.key)
                                },
                            )
                        }
                    }
                },
                onContinue = {
                    showCartSheet = false
                    showPaymentSheet = true
                },
                onDismiss = { showCartSheet = false },
            )
        }
    }

    if (showPaymentSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                if (!isProcessingPayment) showPaymentSheet = false
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            PaymentMethodSheet(
                total = total,
                processing = isProcessingPayment,
                onCash = { charge("efectivo") },
                onCard = { charge("tarjeta") },
            )
        }
    }
}

@Composable
private fun SalesHeader(
    total: Double,
    units: Int,
    availableProducts: Int,
) {
    Card(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
        shape = RoundedCornerShape(27.dp),
        colors = CardDefaults.cardColors(containerColor = SalesGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "VENTA ACTUAL",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
            Text(
                text = formatSalesMoney(total),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                SalesMetric(
                    label = "EN CARRITO",
                    value = "$units unidades",
                    modifier = Modifier.weight(1f),
                )
                SalesMetric(
                    label = "DISPONIBLES",
                    value = "$availableProducts productos",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SalesMetric(
    label: String,
    value: String,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(13.dp),
            )
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = Color(0xFF9BC3B1),
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SalesSearch(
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
        placeholder = { Text("Buscar producto") },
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
            focusedBorderColor = SalesGreen,
            unfocusedBorderColor = SalesBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = SalesGreen,
        ),
    )
}

@Composable
private fun SalesProductCard(
    name: String,
    price: Double,
    stock: Int,
    quantity: Int,
    onRemove: () -> Unit,
    onAdd: () -> Unit,
) {
    val soldOut = stock == 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (soldOut) Color(0xFFF1F3F2) else Color.White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        color = if (soldOut) {
                            Color(0xFFE4E7E5)
                        } else {
                            Color(0xFFE7F2EB)
                        },
                        shape = RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = salesInitials(name),
                    color = if (soldOut) SalesMuted else SalesGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = if (soldOut) SalesMuted else SalesText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatSalesMoney(price),
                    color = SalesGreen,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (soldOut) "Sin existencias" else "$stock disponibles",
                    color = if (soldOut) SalesDanger else SalesMuted,
                    fontSize = 10.sp,
                    fontWeight = if (soldOut) FontWeight.Bold else FontWeight.Normal,
                )
            }
            QuantityControl(
                quantity = quantity,
                canRemove = quantity > 0,
                canAdd = stock > quantity,
                onRemove = onRemove,
                onAdd = onAdd,
            )
        }
    }
}

@Composable
private fun QuantityControl(
    quantity: Int,
    canRemove: Boolean,
    canAdd: Boolean,
    onRemove: () -> Unit,
    onAdd: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFFF4F7F5),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onRemove,
                enabled = canRemove,
                modifier = Modifier.size(34.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Quitar",
                    tint = if (canRemove) SalesDanger else SalesBorder,
                )
            }
            Text(
                text = quantity.toString(),
                modifier = Modifier.width(28.dp),
                color = SalesText,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            IconButton(
                onClick = onAdd,
                enabled = canAdd,
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = if (canAdd) SalesLime else Color.Transparent,
                        shape = RoundedCornerShape(11.dp),
                    ),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar",
                    tint = if (canAdd) SalesDark else SalesBorder,
                )
            }
        }
    }
}

@Composable
private fun SalesCartBar(
    total: Double,
    units: Int,
    enabled: Boolean,
    onOpenCart: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 14.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$units productos",
                    color = SalesMuted,
                    fontSize = 11.sp,
                )
                Text(
                    text = formatSalesMoney(total),
                    color = SalesText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Button(
                onClick = onOpenCart,
                enabled = enabled,
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SalesLime,
                    contentColor = SalesDark,
                    disabledContainerColor = Color(0xFFDDE9D9),
                    disabledContentColor = SalesMuted,
                ),
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver carrito", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun SalesCartSheet(
    total: Double,
    isEmpty: Boolean,
    isProcessing: Boolean,
    cartContent: @Composable () -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
    ) {
        Text(
            text = "Resumen de la venta",
            color = SalesText,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "Revisa los productos antes de cobrar",
            color = SalesMuted,
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isEmpty) {
            SalesEmptyState(
                title = "Tu carrito está vacío",
                message = "Agrega productos para continuar.",
            )
        } else {
            cartContent()
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 15.dp),
            color = SalesBorder,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Total a cobrar",
                color = SalesMuted,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = formatSalesMoney(total),
                color = SalesGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Button(
            onClick = onContinue,
            enabled = !isEmpty && !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SalesLime,
                contentColor = SalesDark,
            ),
        ) {
            Icon(Icons.Default.AttachMoney, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Continuar al pago", fontWeight = FontWeight.ExtraBold)
        }
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Seguir comprando", color = SalesGreen)
        }
    }
}

@Composable
private fun SalesCartItemRow(
    name: String,
    quantity: Int,
    price: Double,
    subtotal: Double,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF6F8F7),
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = SalesText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$quantity × ${formatSalesMoney(price)}",
                    color = SalesMuted,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = formatSalesMoney(subtotal),
                color = SalesGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Quitar uno",
                    tint = SalesDanger,
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodSheet(
    total: Double,
    processing: Boolean,
    onCash: () -> Unit,
    onCard: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
    ) {
        Text(
            text = "Método de pago",
            color = SalesText,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "Total ${formatSalesMoney(total)}",
            color = SalesMuted,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(18.dp))
        PaymentOption(
            title = "Efectivo",
            subtitle = "Pago recibido en caja",
            icon = Icons.Default.Money,
            accent = Color(0xFF237552),
            background = Color(0xFFDFF6E9),
            enabled = !processing,
            onClick = onCash,
        )
        Spacer(modifier = Modifier.height(10.dp))
        PaymentOption(
            title = "Tarjeta",
            subtitle = "Crédito o débito",
            icon = Icons.Default.CreditCard,
            accent = Color(0xFF386BAA),
            background = Color(0xFFE3EFFC),
            enabled = !processing,
            onClick = onCard,
        )
        if (processing) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = SalesGreen,
                    strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = "Procesando venta…",
                    color = SalesMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun PaymentOption(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    background: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, SalesBorder),
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(background, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = SalesText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = subtitle,
                    color = SalesMuted,
                    fontSize = 11.sp,
                )
            }
            Text(
                text = "›",
                color = accent,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SalesEmptyState(
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(66.dp),
            shape = CircleShape,
            color = Color(0xFFE7F2EB),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = SalesGreen,
                    modifier = Modifier.size(29.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(15.dp))
        Text(
            text = title,
            color = SalesText,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = message,
            color = SalesMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
    }
}

private fun salesInitials(name: String): String {
    return name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")
        .ifBlank { "PR" }
}

private fun formatSalesMoney(value: Double): String {
    return String.format(Locale.US, "${'$'}%,.2f", value)
}