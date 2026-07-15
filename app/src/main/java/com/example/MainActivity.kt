package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

// Navigation Brand Sections
data class FaqItem(val question: String, val answer: String)

enum class RayaPage(val title: String, val icon: ImageVector, val brandColor: Color, val tag: String) {
    HOME("Mbejaji Group", Icons.Default.Business, Color(0xFFD4AF37), "Holding"),
    KAFTAN("Raya Kaftan", Icons.Default.ShoppingCart, Color(0xFF2563EB), "Grosir"),
    HEALTHY("Ryf Healthy", Icons.Default.Favorite, Color(0xFF10B981), "Kesehatan"),
    PROPERTY("Mbejaji Property", Icons.Default.Home, Color(0xFFFF9800), "Konstruksi"),
    GAMIS("Raya Gamis & Daster", Icons.Default.Settings, Color(0xFFE5A93C), "Pre-Order"),
    UMROH("Shafa Marwah Umroh Hajj", Icons.Default.Star, Color(0xFFC5A02B), "Umroh Hajj"),
    TRADE("Susu Kambing Etawa 99", Icons.Default.LocalDrink, Color(0xFF8B5CF6), "Susu Premium")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                RayaGroupApp()
            }
        }
    }
}

@Composable
fun RayaGroupApp() {
    var currentPage by remember { mutableStateOf(RayaPage.HOME) }
    val context = LocalContext.current

    // Set up responsive dynamic colors based on active tab
    val isKaftanActive = currentPage == RayaPage.KAFTAN
    val activeBrandColor = currentPage.brandColor

    // App themes mapping
    val isDarkBackground = !isKaftanActive
    val scaffoldBgColor = if (isKaftanActive) Color(0xFFF8FAFC) else Color(0xFF111111)
    val textPrimaryColor = if (isKaftanActive) Color(0xFF1E293B) else Color.White
    val textSecondaryColor = if (isKaftanActive) Color(0xFF64748B) else Color(0xFFCCCCCC)
    val cardBgColor = if (isKaftanActive) Color.White else Color(0xFF1A1A1A)
    val cardBorderColor = if (isKaftanActive) Color(0xFFE2E8F0) else Color(0xFF2E2E2E)

    // Scroll States per page to remember position
    val homeScrollState = rememberScrollState()
    val kaftanScrollState = rememberScrollState()
    val gamisScrollState = rememberScrollState()
    val propertyScrollState = rememberScrollState()
    val healthyScrollState = rememberScrollState()
    val umrohScrollState = rememberScrollState()
    val tradeScrollState = rememberScrollState()

    // Whenever page changes, scroll to top automatically to keep UI clean
    LaunchedEffect(currentPage) {
        when (currentPage) {
            RayaPage.HOME -> homeScrollState.scrollTo(0)
            RayaPage.KAFTAN -> kaftanScrollState.scrollTo(0)
            RayaPage.GAMIS -> gamisScrollState.scrollTo(0)
            RayaPage.PROPERTY -> propertyScrollState.scrollTo(0)
            RayaPage.HEALTHY -> healthyScrollState.scrollTo(0)
            RayaPage.UMROH -> umrohScrollState.scrollTo(0)
            RayaPage.TRADE -> tradeScrollState.scrollTo(0)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = scaffoldBgColor,
        topBar = {
            Column(
                modifier = Modifier
                    .background(if (isKaftanActive) Color.White else Color(0xFF121212))
                    .statusBarsPadding()
            ) {
                // Header Bar (Neat brand logo and WhatsApp direct link)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo Area
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { currentPage = RayaPage.HOME }
                            .testTag("app_logo_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(activeBrandColor)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "R",
                                color = if (isKaftanActive) Color.White else Color.Black,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "MBEJAJI GROUP",
                                color = textPrimaryColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "HOLDING COMPANY",
                                color = activeBrandColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // Direct WhatsApp CTA Icon
                    IconButton(
                        onClick = {
                            openWhatsAppChat(
                                context = context,
                                message = "Halo Mbejaji Group, saya tertarik berdiskusi mengenai peluang kemitraan bisnis."
                            )
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isKaftanActive) Color(0xFFEFF6FF) else Color(0xFF222222))
                            .testTag("contact_wa_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "WhatsApp Direksi",
                            tint = activeBrandColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Horizontal scrollable "Menu Bar" (Pill style buttons)
                LazyRow(
                    state = rememberLazyListState(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("horizontal_menu_bar")
                ) {
                    items(RayaPage.values()) { page ->
                        val isSelected = currentPage == page
                        val animScale by animateFloatAsState(if (isSelected) 1.05f else 1.0f)
                        val backgroundBrush = if (isSelected) {
                            Brush.horizontalGradient(
                                listOf(page.brandColor, page.brandColor.copy(alpha = 0.85f))
                            )
                        } else {
                            null
                        }

                        Box(
                            modifier = Modifier
                                .graphicsLayer { scaleX = animScale; scaleY = animScale }
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else if (isKaftanActive) Color(0xFFE2E8F0) else Color(0xFF2E2E2E),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .then(
                                    if (isSelected && backgroundBrush != null) {
                                        Modifier.background(brush = backgroundBrush)
                                    } else {
                                        Modifier.background(color = if (isKaftanActive) Color(0xFFF1F5F9) else Color(0xFF1E1E1E))
                                    }
                                )
                                .clickable { currentPage = page }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("menu_tab_${page.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = page.title,
                                    tint = if (isSelected) (if (page == RayaPage.KAFTAN) Color.White else Color.Black) else if (isKaftanActive) Color(0xFF475569) else Color.Gray,
                                    modifier = Modifier.size(15.dp)
                                )
                                Column(verticalArrangement = Arrangement.Center) {
                                    Text(
                                        text = page.title,
                                        color = if (isSelected) (if (page == RayaPage.KAFTAN) Color.White else Color.Black) else textPrimaryColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = page.tag,
                                        color = if (isSelected) (if (page == RayaPage.KAFTAN) Color(0xFFBFDBFE) else Color(0xFF424242)) else Color.Gray,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
                Divider(color = if (isKaftanActive) Color(0xFFE2E8F0) else Color(0xFF222222))
            }
        },
        floatingActionButton = {
            // Floating WhatsApp action button
            ExtendedFloatingActionButton(
                onClick = {
                    val customMessage = when (currentPage) {
                        RayaPage.HOME -> "Halo Mbejaji Group, saya tertarik berdiskusi tentang kemitraan holding."
                        RayaPage.KAFTAN -> "Halo Raya Kaftan, saya ingin mendapatkan katalog Kaftan Rayon Premium dan info grosir."
                        RayaPage.GAMIS -> "Halo Raya Gamis & Daster, saya tertarik dengan pengerjaan sistem pre-order gamis dan daster premium."
                        RayaPage.PROPERTY -> "Halo Mbejaji Property, saya ingin berdiskusi mengenai jasa bangun atau renovasi."
                        RayaPage.HEALTHY -> "Halo Ryf Healthy, saya ingin memesan produk herbal raw honey / suplemen kesehatan."
                        RayaPage.UMROH -> "Halo Shafa Marwah Umroh Hajj, saya ingin menanyakan jadwal keberangkatan umroh & haji plus."
                        RayaPage.TRADE -> "Halo Susu Kambing Etawa 99, saya ingin memesan susu kambing etawa murni premium berkhasiat."
                    }
                    openWhatsAppChat(context, customMessage)
                },
                containerColor = Color(0xFF25D366),
                contentColor = Color.White,
                shape = RoundedCornerShape(50.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("floating_wa_cta")
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "WhatsApp",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WhatsApp Admin",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Switch Views smoothly using AnimatedContent
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "PageTransition"
            ) { targetPage ->
                when (targetPage) {
                    RayaPage.HOME -> HomeScreen(
                        scrollState = homeScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor,
                        onNavigateToPage = { currentPage = it }
                    )
                    RayaPage.KAFTAN -> KaftanScreen(
                        scrollState = kaftanScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    RayaPage.GAMIS -> GamisScreen(
                        scrollState = gamisScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    RayaPage.PROPERTY -> PropertyScreen(
                        scrollState = propertyScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    RayaPage.HEALTHY -> HealthyScreen(
                        scrollState = healthyScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    RayaPage.UMROH -> UmrohScreen(
                        scrollState = umrohScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    RayaPage.TRADE -> TradeScreen(
                        scrollState = tradeScrollState,
                        cardBgColor = cardBgColor,
                        cardBorderColor = cardBorderColor,
                        textPrimaryColor = textPrimaryColor,
                        textSecondaryColor = textSecondaryColor
                    )
                }
            }
        }
    }
}

// 🏢 VIEW 1: HOME PORTAL
@Composable
fun HomeScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color,
    onNavigateToPage: (RayaPage) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF222222), Color(0xFF141414))
                    )
                )
                .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Glow Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFFD4AF37).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Mbejaji",
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "MBEJAJI GROUP INDONESIA",
                        color = Color(0xFFFFD700),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Solusi Bisnis Terintegrasi",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp
                )
                Text(
                    text = "Fashion, Properti, Herbal & Susu Kambing, Serta Layanan Profesional.",
                    color = Color(0xFFD4AF37),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Mbejaji Group adalah holding company multisektor terkemuka di Indonesia yang menaungi berbagai lini bisnis berkualitas tinggi, berfokus pada inovasi, integritas, dan kepuasan pelanggan.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            openWhatsAppChat(context, "Halo Direksi Mbejaji Group, saya tertarik berdiskusi mengenai kerjasama B2B / Investasi.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Hubungi Direksi", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            // Scroll down or point attention to Business Units List
                            Toast.makeText(context, "Silakan pilih unit bisnis di bawah ini", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Unit Bisnis", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tentang Kami (About) Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            border = BorderStroke(1.dp, cardBorderColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "TENTANG KAMI",
                    color = Color(0xFFD4AF37),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Membangun Ekosistem Bisnis yang Tangguh & Berkelanjutan",
                    color = textPrimaryColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Mbejaji Group didirikan dengan visi untuk menjadi pilar penggerak ekonomi multisektor di Indonesia. Sebagai perusahaan induk, kami menumbuhkan sinergi yang kuat antar unit usaha kami.\n\nDari produksi busana muslim premium (gamis & daster serta kaftan premium), penyedia hunian berkualitas, peningkatan gaya hidup sehat herbal dan susu kambing etawa berkhasiat tinggi, penyedia perjalanan ibadah haji & umroh terpercaya, hingga distribusi perdagangan komoditas internasional.",
                    color = textSecondaryColor,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("06+", color = Color(0xFFD4AF37), fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Lini Bisnis", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("100%", color = Color(0xFFD4AF37), fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Amanah & Legal", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Sinergi", color = Color(0xFFD4AF37), fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Multisektor", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Section Title: Lini Bisnis
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(Color(0xFFD4AF37))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "UNIT BISNIS TERINTEGRASI",
                color = textPrimaryColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Cards Grid of Lini Bisnis
        val units = listOf(
            RayaPage.KAFTAN to "Grosir Kaftan Rayon Premium dengan bahan adem berkualitas tinggi.",
            RayaPage.GAMIS to "Pre-order jahit konveksi gamis & daster premium langsung dari tangan pertama.",
            RayaPage.PROPERTY to "Jasa kontraktor bangun & renovasi ruko, rumah, interior bergaransi dari Mbejaji Property.",
            RayaPage.HEALTHY to "Suplier produk kesehatan alami herbal berkhasiat, madu murni, suplemen kesehatan Ryf Healthy.",
            RayaPage.UMROH to "Travel umroh & haji khusus dengan fasilitas bintang 5 sesuai sunnah bersama Shafa Marwah.",
            RayaPage.TRADE to "Distributor produk susu kambing etawa murni premium berkhasiat tinggi dari Susu Kambing Etawa 99."
        )

        units.forEach { (page, desc) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToPage(page) }
                    .testTag("home_unit_card_${page.name.lowercase()}"),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(page.brandColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = page.title,
                                    tint = page.brandColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = page.title,
                                    color = textPrimaryColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = page.tag,
                                    color = page.brandColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Detail",
                            tint = page.brandColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = desc,
                        color = textSecondaryColor,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Kunjungi Lini Bisnis →",
                        color = page.brandColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = "© 2026 MBEJAJI GROUP INDONESIA. Hak Cipta Dilindungi.",
            color = Color.Gray,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

// 👘 VIEW 2: RAYA KAFTAN (BLUE & WHITE)
@Composable
fun KaftanScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    // Live Ticking Scarcity Countdown timer
    var hours by remember { mutableStateOf(2) }
    var minutes by remember { mutableStateOf(14) }
    var seconds by remember { mutableStateOf(45) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            if (seconds > 0) {
                seconds--
            } else {
                seconds = 59
                if (minutes > 0) {
                    minutes--
                } else {
                    minutes = 59
                    if (hours > 0) {
                        hours--
                    } else {
                        // Decoy reset: 2 hours
                        hours = 2
                        minutes = 14
                        seconds = 45
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEFF6FF))
                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFF2563EB).copy(alpha = 0.3f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Grosir",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "READY STOCK GROSIR FASHION",
                        color = Color(0xFF2563EB),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Kaftan Rayon Premium Siap Kirim",
                    color = Color(0xFF1E293B),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Suplier Grosir Tangan Pertama Terpercaya",
                    color = Color(0xFF2563EB),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Mulai usaha fashion Anda atau isi persediaan butik Anda dengan Kaftan Rayon super adem, motif modern, dengan harga pabrik bersaing.",
                    color = Color(0xFF475569),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        openWhatsAppChat(context, "Halo Raya Kaftan, saya ingin mendapatkan Katalog Digital Kaftan Rayon Premium gratis.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Dapatkan Katalog Gratis (PDF)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Dynamic Scarcity Timer Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🚨 PENAWARAN HARGA SPESIAL HARI INI",
                    color = Color(0xFFDC2626),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Timer Layout
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimerPill(label = "Jam", value = String.format("%02d", hours))
                    Text(":", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    TimerPill(label = "Menit", value = String.format("%02d", minutes))
                    Text(":", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    TimerPill(label = "Detik", value = String.format("%02d", seconds))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "*Harga promo khusus berlaku untuk pengajuan 20 pendaftar pertama saja.",
                    color = Color(0xFF7F1D1D),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Benefit Highlights
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BenefitItem("Bahan Rayon Super", "Kain tebal, dingin, sangat halus tidak menerawang.")
                Spacer(modifier = Modifier.height(10.dp))
                BenefitItem("Jahitan Butik Rapi", "Obras presisi ketiak longgar nyaman bergerak.")
            }
            Column(modifier = Modifier.weight(1f)) {
                BenefitItem("Motif Up-To-Date", "Diproduksi kontinu mengikuti trend busana muslim terbaru.")
                Spacer(modifier = Modifier.height(10.dp))
                BenefitItem("Grosir Bebas Pilih", "Bebas campur warna & motif favorit dalam paket.")
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Price Section Header
        Text(
            text = "DAFTAR PAKET GROSIR RAYA KAFTAN",
            color = Color(0xFF2563EB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Price Cards
        val packages = listOf(
            Triple("Starter Grosir", "Mulai usaha coba pasar", Pair("Rp120k", "Rp85.000")),
            Triple("Reseller Hebat", "Rekomendasi Terlaris", Pair("Rp120k", "Rp69.000")),
            Triple("Agen Kota", "Grosir Partai Besar", Pair("Rp120k", "Rp55.000"))
        )

        packages.forEachIndexed { index, pkg ->
            val isPopular = index == 1
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(
                        width = if (isPopular) 2.dp else 1.dp,
                        color = if (isPopular) Color(0xFF2563EB) else cardBorderColor,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .testTag("kaftan_price_card_${pkg.first.lowercase().replace(" ", "_")}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isPopular) Color(0xFFF0F7FF) else cardBgColor
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (isPopular) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2563EB), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .align(Alignment.Start)
                        ) {
                            Text("REKOMENDASI UTAMA", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(pkg.first, color = textPrimaryColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(pkg.second, color = textSecondaryColor, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = pkg.third.first,
                                color = Color.Gray,
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 11.sp
                            )
                            Text(
                                text = pkg.third.second,
                                color = if (isPopular) Color(0xFF2563EB) else Color(0xFF1E293B),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = if (isPopular) Color(0xFFBFDBFE) else cardBorderColor)
                    Spacer(modifier = Modifier.height(14.dp))

                    val itemsText = when (index) {
                        0 -> listOf("• Minimal pembelian 10 pcs", "• Bebas pilih motif & kombinasi warna", "• Rayon Premium Tebal (Adem)")
                        1 -> listOf("• Minimal pembelian 20 pcs saja", "• Bebas pilih motif / motif campur", "• Potongan harga dahsyat", "• Prioritas pengiriman instan kargo")
                        else -> listOf("• Minimal pembelian 50 pcs", "• Harga pabrik langsung tangan pertama", "• Bebas ganti motif jika tidak laku")
                    }

                    itemsText.forEach { item ->
                        Text(item, color = textSecondaryColor, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            openWhatsAppChat(
                                context,
                                "Halo Raya Kaftan, saya tertarik memesan Paket ${pkg.first} seharga ${pkg.third.second}/pcs. Mohon info ketersediaan motif."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPopular) Color(0xFF2563EB) else Color(0xFF475569)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ambil Promo ${pkg.first}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Expandable FAQ Accordion
        Text(
            text = "F.A.Q RAYA KAFTAN",
            color = Color(0xFF2563EB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val faqs = listOf(
            FaqItem("Apakah saya bisa memilih motif sendiri?", "Ya! Anda bebas memilih motif dan kombinasi warna yang tersedia di katalog digital kami setelah terhubung dengan WhatsApp Admin kami."),
            FaqItem("Berapa minimal order di Raya Kaftan?", "Minimal pemesanan grosir adalah 10 pcs saja untuk Starter. Pembelian skala lebih besar mendapatkan potongan harga dramatis sesuai tabel paket kami."),
            FaqItem("Apakah produknya garansi jika ada cacat?", "Tentu saja! Kami memberikan garansi 100% ganti baru jika terdapat cacat produksi atau robek bahan dalam waktu 7 hari setelah barang diterima."),
            FaqItem("Bagaimana dengan biaya pengirimannya?", "Kami bekerjasama dengan ekspedisi kargo terpercaya (Indah Cargo, J&T Cargo, dll.) untuk menjamin ongkos kirim termurah ke seluruh pelosok Indonesia.")
        )

        val expandedFaqStates = remember { mutableStateMapOf<Int, Boolean>() }

        faqs.forEachIndexed { i, faq ->
            val isExpanded = expandedFaqStates[i] == true
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { expandedFaqStates[i] = !isExpanded },
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = faq.question,
                            color = textPrimaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = cardBorderColor)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = faq.answer,
                                color = textSecondaryColor,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun TimerPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BenefitItem(title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Ben",
            tint = Color(0xFF2563EB),
            modifier = Modifier.size(16.dp)
        )
        Column {
            Text(title, color = Color(0xFF1E293B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = Color(0xFF64748B), fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

// 👗 VIEW 3: RAYA GAMIS (DARK CHARCOAL & GOLD)
@Composable
fun GamisScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF201D1A), Color(0xFF141211))
                    )
                )
                .border(1.dp, Color(0xFFE5A93C).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFFE5A93C).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFE5A93C).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Pabrik",
                        tint = Color(0xFFE5A93C),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "PABRIK KONVEKSI GAMIS & DASTER PREMIUM",
                        color = Color(0xFFE5A93C),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pre-Order Gamis & Daster Premium",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Konveksi Skala Besar Terpercaya & Termurah",
                    color = Color(0xFFE5A93C),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Wujudkan brand hijab/gamis dan daster premium Anda atau pasok toko busana Anda dengan sistem pre-order langsung konveksi jaminan jahitan presisi butik.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        openWhatsAppChat(context, "Halo Raya Gamis & Daster, saya tertarik berkonsultasi mengenai pembuatan sampel gamis atau daster premium.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A93C)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hubungi Penjahit Ahli Kami (Konsultasi Free)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Problem Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1E1E)),
            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "⚠️ MASALAH PRODUKSI BRAND HIJAB & GAMIS",
                    color = Color(0xFFFCA5A5),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warn",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text("Tukang Jahit Molor & Susah Kontrol?", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Menggaji tim penjahit internal sangat menguras modal & pusing mengurus standardisasi pola jahit.", color = Color(0xFFFCA5A5).copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warn",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text("Bahan Gampang Kisut / Mengkerut?", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Konveksi abal-abal menggunakan material polyester sisa pabrik sehingga gampang rusak & tidak bergaransi.", color = Color(0xFFFCA5A5).copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pricing Decoy Table
        Text(
            text = "DAFTAR BIAYA PRODUKSI GAMIS & DASTER",
            color = Color(0xFFE5A93C),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val ranges = listOf(
            Triple("Paket Sampel", "Uji kualitas pola & jahit", "Rp55.000"),
            Triple("Grosir Standard", "Rekomendasi Terhemat", "Rp34.000"),
            Triple("Distributor Premium", "Skala Pabrik Khusus", "Rp29.500")
        )

        ranges.forEachIndexed { i, r ->
            val isDecoy = i == 1
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .border(
                        width = if (isDecoy) 2.dp else 1.dp,
                        color = if (isDecoy) Color(0xFFE5A93C) else cardBorderColor,
                        shape = RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (isDecoy) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE5A93C), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("DECOY DEAL - PALING DISUKAI", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(r.first, color = textPrimaryColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(r.second, color = textSecondaryColor, fontSize = 11.sp)
                        val minOrder = when (i) {
                            0 -> "Min. order 10 pcs"
                            1 -> "Min. order 20 pcs"
                            else -> "Min. order 100 pcs"
                        }
                        Text(minOrder, color = Color(0xFFE5A93C), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(r.third, color = if (isDecoy) Color(0xFFE5A93C) else textPrimaryColor, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("/pcs", color = Color.Gray, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                openWhatsAppChat(
                                    context,
                                    "Halo Raya Gamis, saya tertarik dengan Paket PO ${r.first} seharga ${r.third}/pcs. Mohon info cara pemesanan."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isDecoy) Color(0xFFE5A93C) else Color(0xFF333333)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Pilih",
                                color = if (isDecoy) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// 🏡 VIEW 4: PROSPERA PROPERTY (DARK SLATE)
@Composable
fun PropertyScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    // Form states
    var leadName by remember { mutableStateOf("") }
    var leadWA by remember { mutableStateOf("") }
    var leadLocation by remember { mutableStateOf("") }
    var buildingType by remember { mutableStateOf("Rumah Tinggal") }
    var buildingArea by remember { mutableStateOf("") }
    var selectedService by remember { mutableStateOf("Bangun Rumah Baru") }
    var showSuccessState by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF22252A), Color(0xFF141619))
                    )
                )
                .border(1.dp, Color(0xFFFF9800).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFFFF9800).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFFF9800).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Builder",
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "KONTRAKTOR PROFESIONAL BERGARANSI",
                        color = Color(0xFFFF9800),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Bangun Rumah Impian Tanpa Ribet",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Sistem Kontrak Transparan & Survey Lokasi Gratis",
                    color = Color(0xFFFF9800),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Wujudkan rumah tinggal, ruko, kantor, pagar, interior idaman Anda bersama arsitek, sipil lapangan, dan tukang ahli terpercaya Mbejaji Property.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Services
        Text(
            text = "LAYANAN UTAMA KAMI",
            color = Color(0xFFFF9800),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val services = listOf(
            Pair("Bangun Baru", "Konstruksi rumah tinggal & ruko komersial dari pondasi dasar sampai atap finishing prima."),
            Pair("Renovasi Total / Parsial", "Perluasan lantai tingkat, bongkar tata letak ruang, perbaikan retak tembok / atap bocor."),
            Pair("Interior Design", "Pemasangan backdrop mewah, kitchen set modern minimalis, dan tata lampu estetis."),
            Pair("Kanopi & Pagar Besi", "Pemasangan kanopi Alderon besi hollow super kokoh & pagar motif laser-cutting.")
        )

        services.forEach { s ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFF9800).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Ok",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(s.first, color = textPrimaryColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(s.second, color = textSecondaryColor, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Fully Functional Interactive Form
        Text(
            text = "PENGAJUAN SURVEY LOKASI GRATIS",
            color = Color(0xFFFF9800),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("survey_lead_form_card"),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            border = BorderStroke(1.dp, Color(0xFFFF9800).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                if (!showSuccessState) {
                    Text(
                        text = "Lengkapi data lahan Anda untuk dijadwalkan survei gratis oleh estimator sipil lapangan kami:",
                        color = textSecondaryColor,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Name
                    OutlinedTextField(
                        value = leadName,
                        onValueChange = { leadName = it },
                        label = { Text("Nama Lengkap Anda") },
                        placeholder = { Text("Contoh: Budi Santoso") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_name"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9800),
                            unfocusedBorderColor = cardBorderColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // WhatsApp
                    OutlinedTextField(
                        value = leadWA,
                        onValueChange = { leadWA = it },
                        label = { Text("Nomor WhatsApp Aktif") },
                        placeholder = { Text("Contoh: 081234567xxx") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_wa"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9800),
                            unfocusedBorderColor = cardBorderColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location
                    OutlinedTextField(
                        value = leadLocation,
                        onValueChange = { leadLocation = it },
                        label = { Text("Lokasi Kota / Kecamatan") },
                        placeholder = { Text("Contoh: Kebayoran Baru, Jakarta Selatan") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_location"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9800),
                            unfocusedBorderColor = cardBorderColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Building Area size
                    OutlinedTextField(
                        value = buildingArea,
                        onValueChange = { buildingArea = it },
                        label = { Text("Estimasi Luas Bangunan (m²)") },
                        placeholder = { Text("Contoh: 120") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_input_area"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9800),
                            unfocusedBorderColor = cardBorderColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Building Type Selection Simple Chips
                    Text("Pilih Jenis Bangunan:", color = textPrimaryColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Rumah Tinggal", "Ruko / Kantor", "Interior / Kanopi").forEach { type ->
                            val isSel = buildingType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color(0xFFFF9800) else Color.DarkGray.copy(alpha = 0.3f))
                                    .clickable { buildingType = type }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    color = if (isSel) Color.Black else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (leadName.isBlank() || leadWA.isBlank() || leadLocation.isBlank() || buildingArea.isBlank()) {
                                Toast.makeText(context, "Mohon lengkapi seluruh formulir!", Toast.LENGTH_SHORT).show()
                            } else {
                                showSuccessState = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_submit_btn")
                    ) {
                        Text("Kirim Pengajuan Survey Gratis", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                } else {
                    // Success View with WhatsApp Redirect
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .testTag("survey_success_panel")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Pengajuan Berhasil Tercatat!",
                            color = textPrimaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Terimakasih $leadName. Agar tim estimator sipil kami segera meluncur menjadwalkan kunjungan, silakan kirim salinan data ini langsung ke WhatsApp Mandor Lapangan:",
                            color = textSecondaryColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Box summary
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .border(1.dp, cardBorderColor, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "📝 DATA PENGAJUAN:\n" +
                                        "• Nama: $leadName\n" +
                                        "• WhatsApp: $leadWA\n" +
                                        "• Lokasi: $leadLocation\n" +
                                        "• Jenis: $buildingType\n" +
                                        "• Luas Lahan: $buildingArea m²",
                                color = textPrimaryColor,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val textWA = "Halo Mbejaji Property, saya sudah mengajukan survei gratis via app:\n" +
                                        "- Nama: $leadName\n" +
                                        "- WA: $leadWA\n" +
                                        "- Lokasi: $leadLocation\n" +
                                        "- Bangunan: $buildingType (${buildingArea} m2)"
                                openWhatsAppChat(context, textWA)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Kirim ke WhatsApp Mandor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = {
                                // Reset Form
                                leadName = ""
                                leadWA = ""
                                leadLocation = ""
                                buildingArea = ""
                                showSuccessState = false
                            }
                        ) {
                            Text("Ajukan Survey Baru", color = Color(0xFFFF9800), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// 🍃 VIEW 5: RYF HEALTHY (EMERALD GREEN)
@Composable
fun HealthyScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1B322C), Color(0xFF111D1A))
                    )
                )
                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Herbal",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "100% HERBAL MURNI TANPA KIMIA",
                        color = Color(0xFF10B981),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Kembalikan Stamina & Kebugaran",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Rangkaian Suplemen & Madu Multiflora Ryf",
                    color = Color(0xFF10B981),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Jaga ketahanan imun tubuh keluarga Anda di tengah polusi & aktivitas padat dengan asupan raw honey mentah alami super multikhasiat.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Products Section
        Text(
            text = "PRODUK HERBAL UNGGULAN",
            color = Color(0xFF10B981),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val products = listOf(
            Triple("Madu Multiflora Ryf", "Raw honey mentah asli murni dari nektar lebah hutan tanpa gula.", Pair("Rp125.000", "Rp85.000")),
            Triple("Ryf Joint Comfort", "Ekstrak herbal jahe merah, temulawak pereda nyeri sendi & asam urat.", Pair("Rp150.000", "Rp110.000")),
            Triple("Ryf Maxima Stamina", "Suplemen ginseng korea premium penambah stamina & cegah letih lesu.", Pair("Rp180.000", "Rp135.000"))
        )

        products.forEach { p ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("healthy_product_${p.first.lowercase().replace(" ", "_")}"),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "P",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.first, color = textPrimaryColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(p.second, color = textSecondaryColor, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = cardBorderColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(p.third.first, color = Color.Gray, textDecoration = TextDecoration.LineThrough, fontSize = 10.sp)
                            Text(p.third.second, color = Color(0xFF10B981), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Button(
                            onClick = {
                                openWhatsAppChat(
                                    context,
                                    "Halo Ryf Healthy, saya ingin membeli produk ${p.first} dengan harga promo ${p.third.second}."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Beli Sekarang", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// 🕌 VIEW 6: SHAFA MARWA (UMROH & HAJI)
@Composable
fun UmrohScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF262115), Color(0xFF16140F))
                    )
                )
                .border(1.dp, Color(0xFFC5A02B).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFFC5A02B).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFFC5A02B).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Kaabah",
                        tint = Color(0xFFC5A02B),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "PENYELENGGARA UMROH & HAJI RESMI",
                        color = Color(0xFFC5A02B),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Wujudkan Ibadah Amanah Sesuai Sunnah",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Bimbingan Eksklusif & Hotel Bintang Lima Dekat Masjid",
                    color = Color(0xFFC5A02B),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Dampingi langkah suci Anda ke Baitullah dengan kenyamanan maksimal, penerbangan direct tanpa transit, serta muthawif berpengalaman lulusan Universitas Madinah.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Programs List
        Text(
            text = "PROGRAM KEBERANGKATAN TERBARU",
            color = Color(0xFFC5A02B),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val pkgs = listOf(
            Triple("Umroh Reguler Hemat", "Sembilan hari perjalanan ibadah khusyuk", "Rp28.900.000"),
            Triple("Umroh Premium VIP", "Dua belas hari dengan hotel terdekat & kereta cepat", "Rp35.500.000"),
            Triple("Haji Plus Kuota Khusus", "Dua puluh lima hari ibadah agung haji plus resmi", "Rp179.000.000")
        )

        pkgs.forEachIndexed { idx, p ->
            val isVIP = idx == 1
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(
                        width = if (isVIP) 2.dp else 1.dp,
                        color = if (isVIP) Color(0xFFC5A02B) else cardBorderColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .testTag("umroh_pkg_${p.first.lowercase().replace(" ", "_")}"),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (isVIP) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFC5A02B), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .align(Alignment.Start)
                        ) {
                            Text("REKOMENDASI UTAMA JEMAAH", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(p.first, color = textPrimaryColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(p.second, color = textSecondaryColor, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = if (isVIP) Color(0xFFC5A02B).copy(alpha = 0.4f) else cardBorderColor)
                    Spacer(modifier = Modifier.height(14.dp))

                    val bullets = when (idx) {
                        0 -> listOf("• Hotel bintang 4 (Jarak 300m)", "• Maskapai Garuda / Saudi", "• Free Manasik 2 Kali")
                        1 -> listOf("• Hotel bintang 5 pas depan pelataran masjid", "• Kereta Cepat Haramain (Makkah - Madinah)", "• Muthawif lulusan Univ Madinah asli", "• Direct flight no transit")
                        else -> listOf("• Tenda VIP AC di Arafah & Mina", "• Antrean kuota resmi kementerian", "• Dokter pendamping medis 24 jam")
                    }

                    bullets.forEach { b ->
                        Text(b, color = textSecondaryColor, fontSize = 11.sp, modifier = Modifier.padding(vertical = 1.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Biaya Pendaftaran:", color = Color.Gray, fontSize = 10.sp)
                            Text(p.third, color = Color(0xFFC5A02B), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Button(
                            onClick = {
                                openWhatsAppChat(
                                    context,
                                    "Halo Shafa Marwah Umroh Hajj, saya tertarik berkonsultasi mengenai paket pendaftaran ${p.first} dengan harga ${p.third}."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC5A02B)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Daftar Seat", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// 🥛 VIEW 7: SUSU KAMBING ETAWA 99 (ORGANIK & SEHAT)
@Composable
fun TradeScreen(
    scrollState: ScrollState,
    cardBgColor: Color,
    cardBorderColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF221C2B), Color(0xFF14101A))
                    )
                )
                .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .background(Color(0xFF8B5CF6).copy(alpha = 0.15f), RoundedCornerShape(50.dp))
                        .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Health",
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "100% ORGANIK & ALAMI UNTUK KELUARGA",
                        color = Color(0xFF8B5CF6),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Susu Kambing Etawa 99 Premium",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Proses Higienis & Padat Nutrisi Alami",
                    color = Color(0xFF8B5CF6),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Menyediakan susu kambing etawa murni premium berkhasiat tinggi yang diproses secara higienis untuk menjaga keutuhan vitamin, mineral, kalsium, dan protein alami demi ketahanan tubuh optimal.",
                    color = Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Product list
        Text(
            text = "DAFTAR PRODUK UNGGULAN KAMI",
            color = Color(0xFF8B5CF6),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        val items = listOf(
            Triple("Susu Kambing Etawa 99 Murni Original", "Susu kambing murni segar tanpa pemanis buatan, sangat baik untuk terapi pernapasan, asma, lambung, dan persendian.", "Original"),
            Triple("Susu Kambing Etawa 99 Bubuk Organik", "Susu bubuk praktis dikonsumsi kapan saja, mengandung kalsium tinggi untuk kesehatan tulang & gigi anak hingga lansia.", "Bubuk Organik"),
            Triple("Susu Kambing Etawa 99 Rasa Cokelat Kurma", "Varian rasa nikmat kaya antioksidan alami kurma premium, disukai oleh anak-anak dan cocok untuk penambah stamina harian.", "Cokelat Kurma")
        )

        items.forEach { tradeItem ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tradeItem.third.uppercase(),
                            color = Color(0xFF8B5CF6),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Heal",
                            tint = Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(tradeItem.first, color = textPrimaryColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(tradeItem.second, color = textSecondaryColor, fontSize = 12.sp, lineHeight = 16.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            openWhatsAppChat(
                                context,
                                "Halo Susu Kambing Etawa 99, saya tertarik memesan produk ${tradeItem.first}."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Pesan Sekarang", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// Global Helper function to launch WhatsApp securely with URLEncoded queries
fun openWhatsAppChat(context: android.content.Context, message: String) {
    val phoneNumber = "6285784252545" // Raya Group WA contact number
    try {
        val encodedMsg = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        val url = "https://wa.me/$phoneNumber?text=$encodedMsg"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Tidak dapat membuka WhatsApp. Silakan install aplikasi WhatsApp.", Toast.LENGTH_LONG).show()
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    MyApplicationTheme {
        RayaGroupApp()
    }
}
