package com.rstech.inventory.presentation.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rstech.inventory.domain.model.Product
import com.rstech.inventory.presentation.users.components.UsersBackground
import com.rstech.inventory.presentation.users.components.UsersDark
import com.rstech.inventory.presentation.users.components.UsersGreen
import com.rstech.inventory.presentation.users.components.UsersMuted
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    userId: String,
    userName: String,
    username: String,
    age: String,
    isActive: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToUserProducts: () -> Unit = {},
    userProductsViewModel: UserProductsViewModel = hiltViewModel(),
) {
    val productsUiState by userProductsViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = UsersBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = userName.ifBlank { "Detalle de usuario" },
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "GESTIÓN DE USUARIO",
                        color = Color(0xFF4A755C),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = userName.ifBlank { "Sin nombre" },
                        color = UsersDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "@$username • Edad: $age • ID: $userId",
                        color = UsersMuted,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Estado de cuenta",
                            color = UsersMuted,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = if (isActive) "Activo" else "Inactivo",
                            color = if (isActive) UsersGreen else Color(0xFFB3261E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            UserRecentProductsCard(
                isLoading = productsUiState.isLoading,
                errorMessage = productsUiState.errorMessage,
                recentProducts = productsUiState.recentProducts,
                onSeeAllClick = onNavigateToUserProducts,
            )

            SectionPlaceholderCard(
                title = "VENTAS",
                description = "Aquí mostraremos el historial y totales de ventas de este usuario.",
            )
        }
    }
}

@Composable
private fun UserRecentProductsCard(
    isLoading: Boolean,
    errorMessage: String?,
    recentProducts: List<Product>,
    onSeeAllClick: () -> Unit,
) {
    val lastFive = recentProducts.take(5)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ÚLTIMOS 5 PRODUCTOS",
                    color = Color(0xFF4A755C),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                TextButton(onClick = onSeeAllClick) {
                    Text(
                        text = "Ver todos",
                        color = UsersGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }

            when {
                isLoading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = UsersGreen,
                            strokeWidth = 2.dp,
                        )
                        Text(
                            text = "Cargando productos recientes...",
                            color = UsersMuted,
                            fontSize = 13.sp,
                        )
                    }
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFB3261E),
                        fontSize = 13.sp,
                    )
                }

                lastFive.isEmpty() -> {
                    Text(
                        text = "Aún no hay productos recientes. Toca \"Ver todos\" para abrir el catálogo.",
                        color = UsersMuted,
                        fontSize = 13.sp,
                    )
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lastFive.forEachIndexed { index, product ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onSeeAllClick)
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        color = UsersDark,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Stock: ${product.stock} ${product.unit} • $${String.format(Locale.US, "%,.2f", product.price)}",
                                        color = UsersMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                            if (index < lastFive.lastIndex) {
                                HorizontalDivider(color = Color(0xFFEDF1EF))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionPlaceholderCard(
    title: String,
    description: String,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = Color(0xFF4A755C),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                color = UsersMuted,
                fontSize = 13.sp,
            )
        }
    }
}