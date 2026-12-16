package com.rstech.inventory.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val WelcomeGreen = Color(0xFF173D30)
private val WelcomeDark = Color(0xFF10271F)
private val WelcomeLime = Color(0xFFB7F25C)
private val WelcomeBackground = Color(0xFFF4F7F5)
private val WelcomeText = Color(0xFF17201C)
private val WelcomeMuted = Color(0xFF65736C)
private val WelcomeBorder = Color(0xFFDCE5E0)

private data class WelcomePage(
    val eyebrow: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val accentBackground: Color,
    val features: List<String>,
)

@Composable
fun WelcomeScreen(
    onNavigateToRegister: () -> Unit,
    onShowLoginDialog: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val pages = remember {
        listOf(
            WelcomePage(
                eyebrow = "INVENTARIO INTELIGENTE",
                title = "Todo tu inventario,\nbajo control",
                description = "Organiza tu catálogo, controla existencias y recibe alertas antes de quedarte sin stock.",
                icon = Icons.Rounded.Inventory2,
                accent = Color(0xFF237552),
                accentBackground = Color(0xFFDFF6E9),
                features = listOf("Stock en tiempo real", "Alertas automáticas"),
            ),
            WelcomePage(
                eyebrow = "PUNTO DE VENTA",
                title = "Vende más rápido,\nsin errores",
                description = "Crea ventas en segundos, calcula totales al instante y registra cada método de pago.",
                icon = Icons.Rounded.PointOfSale,
                accent = Color(0xFF386BAA),
                accentBackground = Color(0xFFE3EFFC),
                features = listOf("Carrito inteligente", "Efectivo y tarjeta"),
            ),
            WelcomePage(
                eyebrow = "GESTIÓN COMPLETA",
                title = "Decisiones claras\npara tu negocio",
                description = "Conecta compras, notas y reportes para entender el rendimiento de tu operación.",
                icon = Icons.Rounded.Assessment,
                accent = Color(0xFF8055A3),
                accentBackground = Color(0xFFF1E6F9),
                features = listOf("Reportes actualizados", "Todo en un lugar"),
            ),
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Scaffold(containerColor = WelcomeGreen) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(top = 12.dp),
        ) {
            WelcomeBrandHeader(
                currentPage = pagerState.currentPage,
                pageCount = pages.size,
                showSkip = !isLastPage,
                onSkip = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pages.lastIndex)
                    }
                },
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                color = Color.White,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) { pageIndex ->
                        WelcomePageContent(page = pages[pageIndex])
                    }

                    WelcomePageIndicators(
                        count = pages.size,
                        selected = pagerState.currentPage,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedContent(
                        targetState = isLastPage,
                        label = "welcomeActions",
                    ) { showAccessOptions ->
                        if (showAccessOptions) {
                            WelcomeAccessActions(
                                onRegister = onNavigateToRegister,
                                onLogin = onShowLoginDialog,
                                onGuest = onNavigateToHome,
                            )
                        } else {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(
                                            pagerState.currentPage + 1,
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WelcomeGreen,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = "Descubrir más",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Spacer(modifier = Modifier.width(9.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeBrandHeader(
    currentPage: Int,
    pageCount: Int,
    showSkip: Boolean,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(WelcomeLime, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "N",
                color = WelcomeDark,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column {
            Text(
                text = "NEXO",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp,
            )
            Text(
                text = "Tu negocio, conectado",
                color = Color(0xFF9BC3B1),
                fontSize = 10.sp,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "0${currentPage + 1} / 0$pageCount",
            color = Color(0xFF9BC3B1),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(9.dp))
        if (showSkip) {
            TextButton(onClick = onSkip) {
                Text(
                    text = "Saltar",
                    color = WelcomeLime,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Spacer(modifier = Modifier.width(62.dp))
        }
    }
}

@Composable
private fun WelcomePageContent(page: WelcomePage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(184.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .background(page.accentBackground, CircleShape),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(38.dp)
                    .background(WelcomeLime, RoundedCornerShape(12.dp)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(28.dp)
                    .background(page.accent.copy(alpha = 0.18f), CircleShape),
            )
            Surface(
                modifier = Modifier.size(112.dp),
                shape = RoundedCornerShape(34.dp),
                color = WelcomeGreen,
                shadowElevation = 10.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = page.icon,
                        contentDescription = null,
                        tint = WelcomeLime,
                        modifier = Modifier.size(53.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = page.accentBackground,
        ) {
            Text(
                text = page.eyebrow,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                color = page.accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
        }
        Spacer(modifier = Modifier.height(13.dp))
        Text(
            text = page.title,
            color = WelcomeText,
            fontSize = 28.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.7).sp,
        )
        Spacer(modifier = Modifier.height(11.dp))
        Text(
            text = page.description,
            color = WelcomeMuted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            page.features.forEach { feature ->
                Row(
                    modifier = Modifier
                        .background(
                            color = WelcomeBackground,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(page.accent, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = feature,
                        color = WelcomeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomePageIndicators(
    count: Int,
    selected: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == selected
            val width by animateDpAsState(
                targetValue = if (active) 28.dp else 8.dp,
                label = "welcomeIndicatorWidth",
            )
            val color by animateColorAsState(
                targetValue = if (active) WelcomeGreen else Color(0xFFD7E1DC),
                label = "welcomeIndicatorColor",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun WelcomeAccessActions(
    onRegister: () -> Unit,
    onLogin: () -> Unit,
    onGuest: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(
            onClick = onRegister,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WelcomeGreen,
                contentColor = Color.White,
            ),
        ) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Crear mi cuenta",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(9.dp))
        OutlinedButton(
            onClick = onLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = WelcomeBorder,
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = WelcomeGreen,
            ),
        ) {
            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ya tengo una cuenta",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        TextButton(onClick = onGuest) {
            Text(
                text = "Explorar sin iniciar sesión",
                color = WelcomeMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
