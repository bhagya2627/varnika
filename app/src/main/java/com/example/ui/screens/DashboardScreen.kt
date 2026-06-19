package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

// -------------------------------------------------------------
// Unified Sub-Routing Enums
// -------------------------------------------------------------
enum class DashboardTab {
    DASHBOARD_OVERVIEW,
    UPLOAD_ROOM,
    AI_SCAN,
    RECOMMENDATIONS,
    CUSTOMIZER,
    VIRTUAL_DESIGNER,
    MARKETPLACE,
    PROFILE,
    ADMIN_PANEL,
    CONTACT_US,
    ABOUT
}

// -------------------------------------------------------------
// Data Structs for Shopping Cart & Recommendations
// -------------------------------------------------------------
data class CustomProduct(
    val id: String,
    val name: String,
    val category: String, // Furniture, Decor, Lighting, Paintings, Storage
    val price: Int, // Numeric price in INR
    val style: String, // Modern, Luxury, Minimalist, Scandinavian
    val matchPercentage: Int,
    val whyRecommended: String,
    val description: String,
    val colorAccent: Color = Color.Gray,
    val rating: Float = 4.5f
)

data class CartItem(
    val product: CustomProduct,
    var quantity: Int
)

data class VirtualFurniture(
    val id: String,
    val name: String,
    val xPos: Float, // relative multiplier grid
    val yPos: Float,
    val width: Int, // scale representation DP
    val height: Int,
    val color: Color,
    val category: String
)

// Helper: Load Uri into Bitmap on Android native
fun loadUriToBitmap(context: android.content.Context, uri: Uri): android.graphics.Bitmap? {
    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun ProductPreviewImage(product: CustomProduct, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        product.colorAccent.copy(alpha = 0.35f),
                        VarnikaPrimaryBg.copy(alpha = 0.95f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .border(1.5.dp, product.colorAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            val width = size.width
            val height = size.height
            val accentColor = product.colorAccent
            val baseColor = if (accentColor == Color.White || accentColor == Color(0xFFF5F5DC)) Color(0xFFC8B39B) else accentColor
            val woodColor = Color(0xFF8B5A2B)
            
            when (product.category) {
                "Sofas" -> {
                    // Backrest curve
                    val backPath = Path().apply {
                        moveTo(width * 0.1f, height * 0.5f)
                        quadraticTo(width * 0.5f, height * 0.15f, width * 0.9f, height * 0.5f)
                        lineTo(width * 0.9f, height * 0.7f)
                        lineTo(width * 0.1f, height * 0.7f)
                        close()
                    }
                    drawPath(backPath, color = baseColor)
                    
                    // Seating cushion
                    drawRoundRect(
                        color = baseColor.copy(alpha = 0.85f),
                        topLeft = Offset(width * 0.08f, height * 0.55f),
                        size = Size(width * 0.84f, height * 0.25f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    
                    // Accent bolsters
                    drawCircle(color = accentColor, radius = width * 0.08f, center = Offset(width * 0.22f, height * 0.55f))
                    drawCircle(color = accentColor, radius = width * 0.08f, center = Offset(width * 0.78f, height * 0.55f))
                    
                    // Legs
                    drawRect(color = woodColor, topLeft = Offset(width * 0.18f, height * 0.8f), size = Size(width * 0.05f, height * 0.12f))
                    drawRect(color = woodColor, topLeft = Offset(width * 0.77f, height * 0.8f), size = Size(width * 0.05f, height * 0.12f))
                }
                "Chairs" -> {
                    // Backrest frame
                    drawRoundRect(
                        color = baseColor,
                        topLeft = Offset(width * 0.25f, height * 0.15f),
                        size = Size(width * 0.5f, height * 0.45f),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                    // Soft cushion seat
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.9f),
                        topLeft = Offset(width * 0.2f, height * 0.52f),
                        size = Size(width * 0.6f, height * 0.18f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Armrests
                    drawRoundRect(color = baseColor.copy(alpha = 0.7f), topLeft = Offset(width * 0.15f, height * 0.45f), size = Size(width * 0.1f, height * 0.22f), cornerRadius = CornerRadius(4f, 4f))
                    drawRoundRect(color = baseColor.copy(alpha = 0.7f), topLeft = Offset(width * 0.75f, height * 0.45f), size = Size(width * 0.1f, height * 0.22f), cornerRadius = CornerRadius(4f, 4f))
                    // Crossed legs
                    drawLine(color = woodColor, start = Offset(width * 0.3f, height * 0.7f), end = Offset(width * 0.2f, height * 0.92f), strokeWidth = 6f)
                    drawLine(color = woodColor, start = Offset(width * 0.7f, height * 0.7f), end = Offset(width * 0.8f, height * 0.92f), strokeWidth = 6f)
                }
                "Tables" -> {
                    // Tabletop panel
                    drawRoundRect(
                        color = woodColor,
                        topLeft = Offset(width * 0.15f, height * 0.38f),
                        size = Size(width * 0.70f, height * 0.14f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Accent inlay
                    drawRoundRect(
                        color = baseColor,
                        topLeft = Offset(width * 0.18f, height * 0.39f),
                        size = Size(width * 0.64f, height * 0.05f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Legs
                    drawLine(color = woodColor, start = Offset(width * 0.26f, height * 0.52f), end = Offset(width * 0.18f, height * 0.90f), strokeWidth = 8f)
                    drawLine(color = woodColor, start = Offset(width * 0.74f, height * 0.52f), end = Offset(width * 0.82f, height * 0.90f), strokeWidth = 8f)
                }
                "Beds" -> {
                    // Headboard backboard
                    drawRoundRect(
                        color = baseColor,
                        topLeft = Offset(width * 0.12f, height * 0.12f),
                        size = Size(width * 0.76f, height * 0.42f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Grid lines (Tufting effect)
                    for (i in 1..2) {
                        val x = width * 0.12f + (width * 0.76f / 3) * i
                        drawLine(color = Color.Black.copy(alpha = 0.15f), start = Offset(x, height * 0.12f), end = Offset(x, height * 0.54f), strokeWidth = 4f)
                    }
                    // Bed base and blanket
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.8f),
                        topLeft = Offset(width * 0.08f, height * 0.48f),
                        size = Size(width * 0.84f, height * 0.34f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Pillows
                    drawRoundRect(color = Color.White.copy(alpha = 0.9f), topLeft = Offset(width * 0.18f, height * 0.36f), size = Size(width * 0.28f, height * 0.11f), cornerRadius = CornerRadius(4f, 4f))
                    drawRoundRect(color = Color.White.copy(alpha = 0.9f), topLeft = Offset(width * 0.54f, height * 0.36f), size = Size(width * 0.28f, height * 0.11f), cornerRadius = CornerRadius(4f, 4f))
                }
                "Wardrobes" -> {
                    // Sleek twin doors cabinet
                    drawRoundRect(
                        color = baseColor,
                        topLeft = Offset(width * 0.22f, height * 0.08f),
                        size = Size(width * 0.56f, height * 0.84f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Split panel line
                    drawLine(color = Color.Black.copy(alpha = 0.2f), start = Offset(width * 0.5f, height * 0.08f), end = Offset(width * 0.5f, height * 0.92f), strokeWidth = 4f)
                    // Inlay slats
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(width * 0.35f, height * 0.15f), end = Offset(width * 0.35f, height * 0.85f), strokeWidth = 2f)
                    drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(width * 0.65f, height * 0.15f), end = Offset(width * 0.65f, height * 0.85f), strokeWidth = 2f)
                    // Gold pull handles
                    drawRoundRect(color = Color(0xFFD4AF37), topLeft = Offset(width * 0.46f, height * 0.42f), size = Size(width * 0.03f, height * 0.18f), cornerRadius = CornerRadius(2f, 2f))
                    drawRoundRect(color = Color(0xFFD4AF37), topLeft = Offset(width * 0.51f, height * 0.42f), size = Size(width * 0.03f, height * 0.18f), cornerRadius = CornerRadius(2f, 2f))
                }
                "TV Units" -> {
                    // Low console unit
                    drawRoundRect(
                        color = baseColor,
                        topLeft = Offset(width * 0.12f, height * 0.55f),
                        size = Size(width * 0.76f, height * 0.24f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Slat fluting lines
                    for (i in 1..4) {
                        val cx = width * 0.12f + (width * 0.76f / 5) * i
                        drawLine(color = Color.Black.copy(alpha = 0.2f), start = Offset(cx, height * 0.55f), end = Offset(cx, height * 0.79f), strokeWidth = 2f)
                    }
                    // TV screen standing outline
                    drawRoundRect(
                        color = Color(0xFF222222),
                        topLeft = Offset(width * 0.22f, height * 0.15f),
                        size = Size(width * 0.56f, height * 0.32f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawLine(color = Color(0xFF111111), start = Offset(width * 0.5f, height * 0.47f), end = Offset(width * 0.5f, height * 0.55f), strokeWidth = 8f)
                }
                "Bookshelves" -> {
                    // Rounded Arch profile
                    val archPath = Path().apply {
                        moveTo(width * 0.22f, height * 0.90f)
                        lineTo(width * 0.22f, height * 0.35f)
                        quadraticTo(width * 0.5f, height * 0.02f, width * 0.78f, height * 0.35f)
                        lineTo(width * 0.78f, height * 0.90f)
                        close()
                    }
                    drawPath(archPath, color = baseColor)
                    
                    // Shelves
                    drawLine(color = woodColor, start = Offset(width * 0.22f, height * 0.38f), end = Offset(width * 0.78f, height * 0.38f), strokeWidth = 5f)
                    drawLine(color = woodColor, start = Offset(width * 0.22f, height * 0.62f), end = Offset(width * 0.78f, height * 0.62f), strokeWidth = 5f)
                    drawLine(color = woodColor, start = Offset(width * 0.22f, height * 0.84f), end = Offset(width * 0.78f, height * 0.84f), strokeWidth = 5f)
                    
                    // Miniature books/ornaments
                    drawRect(color = accentColor, topLeft = Offset(width * 0.32f, height * 0.22f), size = Size(width * 0.08f, height * 0.15f))
                    drawRect(color = Color(0xFF6F8F72), topLeft = Offset(width * 0.42f, height * 0.25f), size = Size(width * 0.07f, height * 0.12f))
                    drawCircle(color = Color(0xFFCD5C5C), radius = 10f, center = Offset(width * 0.5f, height * 0.52f))
                }
                "Study Tables" -> {
                    // Desk top surface
                    drawRoundRect(color = woodColor, topLeft = Offset(width * 0.15f, height * 0.45f), size = Size(width * 0.70f, height * 0.12f), cornerRadius = CornerRadius(4f, 4f))
                    // Drawer panel
                    drawRoundRect(color = baseColor.copy(alpha = 0.85f), topLeft = Offset(width * 0.18f, height * 0.57f), size = Size(width * 0.30f, height * 0.12f), cornerRadius = CornerRadius(4f, 4f))
                    // Legs
                    drawLine(color = baseColor, start = Offset(width * 0.20f, height * 0.69f), end = Offset(width * 0.20f, height * 0.92f), strokeWidth = 6f)
                    drawLine(color = baseColor, start = Offset(width * 0.80f, height * 0.57f), end = Offset(width * 0.80f, height * 0.92f), strokeWidth = 6f)
                    // Laptop layout
                    drawRoundRect(color = accentColor, topLeft = Offset(width * 0.42f, height * 0.35f), size = Size(width * 0.16f, height * 0.10f), cornerRadius = CornerRadius(2f, 2f))
                }
                "Coffee Tables" -> {
                    // Tripod crossed legs
                    drawLine(color = baseColor, start = Offset(width * 0.5f, height * 0.56f), end = Offset(width * 0.32f, height * 0.88f), strokeWidth = 5f)
                    drawLine(color = baseColor, start = Offset(width * 0.5f, height * 0.56f), end = Offset(width * 0.68f, height * 0.88f), strokeWidth = 5f)
                    drawLine(color = baseColor, start = Offset(width * 0.5f, height * 0.56f), end = Offset(width * 0.5f, height * 0.90f), strokeWidth = 5f)
                    // Top round glass/terrazzo disk
                    drawCircle(color = accentColor.copy(alpha = 0.4f), radius = width * 0.32f, center = Offset(width * 0.5f, height * 0.45f))
                    drawCircle(color = accentColor, radius = width * 0.32f, center = Offset(width * 0.5f, height * 0.45f), style = Stroke(width = 6f))
                }
                "Dining Sets" -> {
                    // Massive tabletop
                    drawOval(color = woodColor, topLeft = Offset(width * 0.12f, height * 0.38f), size = Size(width * 0.76f, height * 0.18f))
                    // Chairs silhouettes tucked in
                    drawArc(color = baseColor, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(width * 0.14f, height * 0.21f), size = Size(width * 0.14f, height * 0.16f))
                    drawArc(color = baseColor, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(width * 0.43f, height * 0.21f), size = Size(width * 0.14f, height * 0.16f))
                    drawArc(color = baseColor, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(width * 0.72f, height * 0.21f), size = Size(width * 0.14f, height * 0.16f))
                    // Heavy dining legs
                    drawRect(color = woodColor.copy(alpha = 0.9f), topLeft = Offset(width * 0.32f, height * 0.55f), size = Size(width * 0.08f, height * 0.35f))
                    drawRect(color = woodColor.copy(alpha = 0.9f), topLeft = Offset(width * 0.60f, height * 0.55f), size = Size(width * 0.08f, height * 0.35f))
                }
                else -> {
                    // Star fallback
                    drawCircle(color = accentColor, radius = width * 0.2f, center = Offset(width * 0.5f, height * 0.5f))
                }
            }
        }
        
        // Dynamic floating rating badge
        Surface(
            color = Color.Black.copy(alpha = 0.7f),
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = VarnikaGold,
                    modifier = Modifier.size(9.dp)
                )
                Text(
                    text = String.format(java.util.Locale.US, "%.1f", product.rating),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    userEmail: String,
    userName: String,
    initialStyle: String,
    onLogout: () -> Unit,
    // Database Hooks
    savedProjects: List<ReimaginedRoom>,
    wishlistItems: List<WishlistItem>,
    onSaveRoomProject: (ReimaginedRoom) -> Unit,
    onDeleteRoomProject: (ReimaginedRoom) -> Unit,
    onAddWishlist: (ShopItem) -> Unit,
    onRemoveWishlist: (String) -> Unit,
    onCheckWishlistExists: suspend (String) -> Boolean,
    onQueryGemini: suspend (roomType: String, style: String) -> com.example.network.ReimaginedDesignResult,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Current Active Workspace View
    var activeSubPage by remember { mutableStateOf(DashboardTab.DASHBOARD_OVERVIEW) }
    
    // Core Layout parameters
    var selectedStyle by remember { mutableStateOf(if (initialStyle.isNotEmpty()) initialStyle else "Modern") }
    var selectedRoomType by remember { mutableStateOf("Living Room") }
    var budgetFilterLimit by remember { mutableIntStateOf(10000) } // Under ₹3000, Under ₹5000, Under ₹10000

    // Shopping Cart Local Store State (Drives summary calculations)
    val cartState = remember { mutableStateListOf<CartItem>() }
    var activeCheckoutAnimating by remember { mutableStateOf(false) }

    // Upload & Scanning state
    var selectedUploadPresetRes by remember { mutableIntStateOf(R.drawable.img_preset_living) }
    val uploadedImagesList = remember { mutableStateListOf(R.drawable.img_preset_living) }
    var cameraFlashSimulation by remember { mutableStateOf(false) }
    var dragOverSimulation by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    var customPickedUri by remember { mutableStateOf<Uri?>(null) }
    var customPickedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            customPickedUri = uri
            customPickedBitmap = null
            onShowSnackbar("Imported room canvas successfully from Gallery!")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: android.graphics.Bitmap? ->
        if (bmp != null) {
            customPickedBitmap = bmp
            customPickedUri = null
            onShowSnackbar("Captured room canvas successfully from Direct Camera!")
        }
    }

    // AI Scan variables
    var isScanningMode by remember { mutableStateOf(false) }
    var scanningLinePos by remember { mutableStateOf(0f) }
    var scanningProgressText by remember { mutableStateOf("Ready to Analyze") }
    var simulatedRoomScore by remember { mutableIntStateOf(84) }

    // Virtual Designer Sandbox states
    var beforeAfterSplitPos by remember { mutableStateOf(0.5f) }
    val sandboxFurniture = remember {
        mutableStateListOf(
            VirtualFurniture("1", "Søren Table", 0.35f, 0.4f, 90, 60, VarnikaAccentSage, "Furniture"),
            VirtualFurniture("2", "Velvet Accent", 0.65f, 0.6f, 75, 75, VarnikaAccentCream, "Furniture"),
            VirtualFurniture("3", "Fawn Plant", 0.2f, 0.25f, 40, 50, Color(0xFF6F8F72), "Decor")
        )
    }
    var selectedSandboxItemId by remember { mutableStateOf<String?>("1") }

    // Wishlist query state helper
    val coroutineScope = rememberCoroutineScope()

    // Live API Console logs list & logging helper
    val apiConsoleLogs = remember {
        mutableStateListOf(
            "[*SYSTEM*] Varnika backend Express server initialized.",
            "[*DATABASE*] Connected to MongoDB cluster atlas: varnika-production-db",
            "[00:01:02] GET /api/products - HTTP 200 - Loaded 13 luxury designer catalog items"
        )
    }
    val logApiRequest: (String, String, Int, String) -> Unit = { method, endpoint, statusCode, payload ->
        val sdf = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.getDefault())
        val logLine = "[${sdf.format(java.util.Date())}] $method $endpoint -> Status $statusCode ${if (payload.isNotEmpty()) "Payload: $payload" else ""}"
        apiConsoleLogs.add(0, logLine)
    }

    // Mock products catalog matching categories & design values exactly (now mutable state list so modifications apply instantly!)
    val allProductsCatalog = remember {
        mutableStateListOf(
            // --- SOFAS (2) ---
            CustomProduct("p1", "Aurelia Curvy Bouclé Sofa", "Sofas", 28990, "Luxury", 99, "Curving crescent lines reflect light beautifully in large open rooms.", "Bespoke 3-seater curved lounge sofa upholstered in premium ivory bouclé weave.", Color(0xFFE9DCC9), 4.9f),
            CustomProduct("p2", "Svalbard Modular Grey Sofa", "Sofas", 24500, "Scandinavian", 94, "Highly adjustable block layouts accommodate changing spatial configurations.", "Modern low-slung sectional couch built from structured deep charcoal wool.", Color(0xFF708090), 4.6f),
            
            // --- CHAIRS (2) ---
            CustomProduct("p3", "Hans Oak Wood Armchair", "Chairs", 8900, "Scandinavian", 98, "Sculpted solid oak timber elements offer excellent ergonomic alignment.", "Hand-woven paper cord seat contoured with steam-bent northern white oak arms.", Color(0xFFC19A6B), 4.8f),
            CustomProduct("p4", "Eames Premium Lounge Chair", "Chairs", 14500, "Luxury", 95, "Iconic mid-century silhouette anchors office as well as living rooms.", "Molded rosewood plywood shells cradled in pitch-black aniline top-grain leathers.", Color(0xFF2B2B2B), 4.9f),
            
            // --- TABLES (2) ---
            CustomProduct("p5", "Søren Ash Long Dining Table", "Tables", 19900, "Scandinavian", 96, "Tapered leg layout opens legroom and visual volume underneath.", "Extravagant rectangular panel table crafted from hard solid white ash.", Color(0xFFE6D2B5), 4.7f),
            CustomProduct("p6", "Brutalist Matte Concrete Table", "Tables", 15500, "Minimalist", 91, "Cast-stone weight makes a powerful contemporary visual statement.", "Monolithic raw stone pillar base supporting a smooth ground rectangular slab.", Color(0xFF8A9A86), 4.5f),
            
            // --- BEDS (2) ---
            CustomProduct("p7", "Hanko Japanese Platform Bed", "Beds", 24900, "Minimalist", 96, "Low platform height preserves vertical headroom and air volume.", "Sleek low-profile platform bed frame using Japanese interlocking timber joints.", Color(0xFFDEB887), 4.8f),
            CustomProduct("p8", "Savoy Royal Velvet King Bed", "Beds", 34900, "Luxury", 98, "Towering tufts create an exquisite dramatic centerpiece for bedrooms.", "Tall hand-tufted padded velvet headboard detailed with gold brass tracks.", Color(0xFF483D8B), 4.9f),
            
            // --- WARDROBES (2) ---
            CustomProduct("p9", "Nouveau Slatted Oak Wardrobe", "Wardrobes", 18900, "Scandinavian", 95, "Fine vertical flutes create an illusion of increased ceiling heights.", "Twin doors full-height apparel wardrobe featuring a premium slatted oak front.", Color(0xFFF5DEB3), 4.6f),
            CustomProduct("p10", "Kyoto Matte Rattan Wardrobe", "Wardrobes", 16200, "Minimalist", 92, "Mesh-infused rattan fronts soften visual weight and facilitate ventilation.", "Sliding matte black wood closet equipped with natural honey cane wicker screens.", Color(0xFF1A1A1A), 4.4f),
            
            // --- TV UNITS (2) ---
            CustomProduct("p11", "Stockholm Slatted TV Console", "TV Units", 12990, "Scandinavian", 94, "Concealed push-latch doors keep wires and gadgets out of sight.", "Premium warm walnut lowboard detailed with delicate fluted wooden columns.", Color(0xFF5C4033), 4.7f),
            CustomProduct("p12", "Braga Floating Media Desk", "TV Units", 9500, "Minimalist", 90, "Wall-hung floating mount facilitates vacuuming and dust control.", "Clean geometric box console finished in hard-wearing textured midnight oak.", Color(0xFF111111), 4.5f),
            
            // --- BOOKSHELVES (2) ---
            CustomProduct("p13", "Helix Gold Arch Bookshelf", "Bookshelves", 11490, "Luxury", 93, "Curving upper arch mimics classic architecture to soften harsh ceiling corners.", "Steel metal etagere with modern polished brass frames and tempered glass racks.", Color(0xFFD4AF37), 4.8f),
            CustomProduct("p14", "Nordic Ash Ladder Bookshelf", "Bookshelves", 6400, "Scandinavian", 91, "A-frame profile leans lightly on plaster walls without drilling stress.", "An open tier staggered bookshelf built from natural varnished northern ash.", Color(0xFFD2B48C), 4.6f),
            
            // --- STUDY TABLES (2) ---
            CustomProduct("p15", "Verona Solid Oak Study Desk", "Study Tables", 10900, "Modern", 92, "Slender elegant legs and built-in drawers maximize executive function.", "Spacious white oak laptop writing table outfitted with dual soft-close drawers.", Color(0xFFE3DAC9), 4.7f),
            CustomProduct("p16", "Osaka Compact Walnut Writing Desk", "Study Tables", 8200, "Minimalist", 89, "Compact table layout tucks into tight hallway corners comfortably.", "Integrated stationery shelf paired with premium solid natural dark walnut boards.", Color(0xFF3D2314), 4.4f),
            
            // --- COFFEE TABLES (2) ---
            CustomProduct("p17", "Lunar Terrazzo Coffee Table", "Coffee Tables", 5490, "Modern", 94, "The speckled mineral chips catch warm light, elevating seating zones.", "Round concrete terrazzo slab tabletop resting on premium black steel tripod legs.", Color(0xFFBC8F8F), 4.6f),
            CustomProduct("p18", "Isamu Glass Organic Coffee Table", "Coffee Tables", 8990, "Luxury", 96, "Artistic biomorphic glass form creates a gorgeous sense of space.", "Extra thick clear float glass table top supported by crossed organic ash legs.", Color(0xFF8FBC8F), 4.8f),
            
            // --- DINING SETS (2) ---
            CustomProduct("p19", "Copenhagen Round Dining Set", "Dining Sets", 29990, "Scandinavian", 97, "Circular layout promotes eye-to-eye dining talk and snug vibes.", "Solid wood round dining table bundled with four matching sculpted spindle chairs.", Color(0xFFCD853F), 4.9f),
            CustomProduct("p20", "Tuscany honed Marble Dining Set", "Dining Sets", 44900, "Luxury", 99, "Exquisite Carrara veins assert a spectacular upscale focal point.", "Luxury honed white Carrara stone slab dining table completed with 6 velvet chairs.", Color(0xFFF0F8FF), 4.9f)
        )
    }

    // Simulated db collections for admin management
    data class SimulatedOrder(
        val orderId: String,
        val email: String,
        val totalAmount: Int,
        val itemsCount: Int,
        val status: String, // Processing, Shipped, Delivered, Canceled
        val dateString: String
    )
    val simulatedOrders = remember {
        mutableStateListOf(
            SimulatedOrder("ORD-9821", "guest_user@gmail.com", 12298, 2, "Delivered", "2026-06-15 14:32"),
            SimulatedOrder("ORD-4311", "bhagyalakshmi7796@gmail.com", 4799, 1, "Shipped", "2026-06-16 09:12"),
            SimulatedOrder("ORD-1102", "admin@varnika.ai", 1799, 1, "Processing", "2026-06-17 11:45")
        )
    }

    data class SimulatedUser(
        val email: String,
        val name: String,
        val role: String, // Admin, User
        val registrationDate: String
    )
    val simulatedUsers = remember {
        mutableStateListOf(
            SimulatedUser("bhagyalakshmi7796@gmail.com", "Bhagyalakshmi", "User", "2026-06-10"),
            SimulatedUser("admin@varnika.ai", "Boutique Admin", "Admin", "2026-06-01"),
            SimulatedUser("guest_user@gmail.com", "Guest Explorer", "User", "2026-06-15")
        )
    }

    val simulatedCategories = remember {
        mutableStateListOf("Sofas", "Chairs", "Tables", "Beds", "Wardrobes", "TV Units", "Bookshelves", "Study Tables", "Coffee Tables", "Dining Sets")
    }

    data class ContactMessage(
        val name: String,
        val email: String,
        val subject: String,
        val message: String,
        val timestamp: String
    )
    val contactMessages = remember {
        mutableStateListOf(
            ContactMessage("Rohan Sharma", "rohan@gmail.com", "Bespoke Walnut Inquiry", "Hello, do you customize the walnut desk to 120cm length?", "2026-06-16 14:05")
        )
    }

    var selectedMatchCategory by remember { mutableStateOf("All") }

    // Interactive computation pipeline: Update recommendations search instantly based on Style & Budget selects!
    val recommendedFilteredProducts = remember(selectedStyle, budgetFilterLimit, selectedMatchCategory) {
        val styleMatches = allProductsCatalog.filter { product ->
            product.price <= budgetFilterLimit && (product.style.equals(selectedStyle, ignoreCase = true) || product.style.equals("Modern", ignoreCase = true))
        }
        if (selectedMatchCategory == "All") {
            styleMatches
        } else {
            val primary = styleMatches.filter { it.category.equals(selectedMatchCategory, ignoreCase = true) }
            val complementary = styleMatches.filter { !it.category.equals(selectedMatchCategory, ignoreCase = true) }
                .sortedByDescending { it.matchPercentage }
                .take(4)
            primary + complementary
        }
    }

    // Helper: Simulated Scan Action
    val triggerAISafeAnalysis: () -> Unit = {
        coroutineScope.launch {
            isScanningMode = true
            scanningLinePos = 0f
            scanningProgressText = "Locking focal perspective..."
            delay(1000)
            scanningProgressText = "Analyzing Sandstone pigments..."
            scanningLinePos = 0.4f
            delay(1000)
            scanningProgressText = "Mapping negative floor volume..."
            scanningLinePos = 0.7f
            delay(1000)
            scanningProgressText = "Identifying mid-century fixtures..."
            scanningLinePos = 1.0f
            delay(800)
            isScanningMode = false
            // Calculate a score dynamically based on style matching
            simulatedRoomScore = if (selectedStyle == "Luxury") 92 else if (selectedStyle == "Minimalist") 88 else 79
            activeSubPage = DashboardTab.AI_SCAN
            onShowSnackbar("AI space inspection completed successfully!")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VarnikaPrimaryBg)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // --- Premium Header Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VarnikaSecondaryBg)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.clickable { activeSubPage = DashboardTab.DASHBOARD_OVERVIEW }) {
                    Text(
                        text = "Varnika Studio",
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = VarnikaAccentCream
                    )
                    Text(
                        text = "Making beautiful spaces accessible",
                        fontSize = 10.sp,
                        color = VarnikaAccentSage,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile button
                    IconButton(
                        onClick = { activeSubPage = DashboardTab.PROFILE },
                        modifier = Modifier.testTag("nav_profile_header")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = if (activeSubPage == DashboardTab.PROFILE) VarnikaAccentSage else VarnikaTextOffWhite
                        )
                    }

                    // Logout button
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Sign Out",
                            tint = VarnikaTextOffWhite
                        )
                    }
                }
            }

            // --- Scrollable Sub-Menu Horiz Pill Chips (Infinite Access to All Pages!) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VarnikaSecondaryBg.copy(alpha = 0.5f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val menuItems = listOf(
                    DashboardTab.DASHBOARD_OVERVIEW to "All-In-One",
                    DashboardTab.UPLOAD_ROOM to "Upload",
                    DashboardTab.AI_SCAN to "Analysis",
                    DashboardTab.RECOMMENDATIONS to "Recommendations",
                    DashboardTab.CUSTOMIZER to "Customizer",
                    DashboardTab.VIRTUAL_DESIGNER to "Designer",
                    DashboardTab.MARKETPLACE to "Marketplace (${allProductsCatalog.size})",
                    DashboardTab.ADMIN_PANEL to "Admin Panel",
                    DashboardTab.CONTACT_US to "Contact Us",
                    DashboardTab.ABOUT to "About Us"
                )

                menuItems.forEach { (tab, label) ->
                    val isSelected = activeSubPage == tab
                    Surface(
                        color = if (isSelected) VarnikaAccentSage else Color.Transparent,
                        contentColor = if (isSelected) VarnikaPrimaryBg else VarnikaTextOffWhite,
                        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.clickable { activeSubPage = tab }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (tab) {
                                    DashboardTab.DASHBOARD_OVERVIEW -> Icons.Default.Dashboard
                                    DashboardTab.UPLOAD_ROOM -> Icons.Default.CloudUpload
                                    DashboardTab.AI_SCAN -> Icons.Default.Camera
                                    DashboardTab.RECOMMENDATIONS -> Icons.Default.AutoAwesome
                                    DashboardTab.CUSTOMIZER -> Icons.Default.Palette
                                    DashboardTab.VIRTUAL_DESIGNER -> Icons.Default.Layers
                                    DashboardTab.MARKETPLACE -> Icons.Default.LocalMall
                                    DashboardTab.PROFILE -> Icons.Default.Person
                                    DashboardTab.ABOUT -> Icons.Default.Info
                                    DashboardTab.ADMIN_PANEL -> Icons.Default.Settings
                                    DashboardTab.CONTACT_US -> Icons.Default.Email
                                },
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (isSelected) VarnikaPrimaryBg else VarnikaAccentCream
                            )
                            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // --- Primary Animated Component Panel ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = activeSubPage,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) + slideInVertically(
                            animationSpec = tween(220),
                            initialOffsetY = { 40 }
                        ) togetherWith fadeOut(animationSpec = tween(150))
                    },
                    label = "DashboardSpaceTransition",
                    modifier = Modifier.fillMaxSize()
                ) { currentTab ->
                    when (currentTab) {
                        
                        // 1. ALL-IN-ONE BENTO DASHBOARD OVERVIEW
                        DashboardTab.DASHBOARD_OVERVIEW -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                // Bento Welcome Header Card
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Namaste, $userName",
                                                        fontSize = 24.sp,
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold,
                                                        color = VarnikaAccentCream
                                                    )
                                                    Text(
                                                        text = "Ready to evolve your studio canvas?",
                                                        fontSize = 12.sp,
                                                        color = VarnikaTextMuted
                                                    )
                                                }
                                                Surface(
                                                    color = VarnikaAccentSage.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "PRO",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = VarnikaAccentSage,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                }

                                // Interactive Room Score Gauge
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(20.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            // Dynamic circle paint gauge
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .drawBehind {
                                                        val minDim = this.size.minDimension
                                                        drawCircle(
                                                            color = VarnikaPrimaryBg,
                                                            radius = minDim / 2f
                                                        )
                                                        drawArc(
                                                            color = VarnikaAccentSage,
                                                            startAngle = -90f,
                                                            sweepAngle = 360f * (simulatedRoomScore / 100f),
                                                            useCenter = false,
                                                            style = Stroke(width = 12f)
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$simulatedRoomScore",
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = VarnikaAccentCream
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Current Space Score",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = VarnikaTextOffWhite
                                                )
                                                Text(
                                                    text = "Style Theme: $selectedStyle design profiles",
                                                    fontSize = 11.sp,
                                                    color = VarnikaAccentSage
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Excellent harmony detected. Wall sandstone pairs elegantly with selected decor accent bundles.",
                                                    fontSize = 12.sp,
                                                    color = VarnikaTextMuted,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                }

                                // Interactive Quick Grid Buttons
                                item {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // Quick Upload Card
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { activeSubPage = DashboardTab.UPLOAD_ROOM }
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.CloudUpload,
                                                    contentDescription = null,
                                                    tint = VarnikaAccentSage,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Upload New Room", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaTextOffWhite)
                                                Text("Snaps, Drag or Select", fontSize = 11.sp, color = VarnikaTextMuted)
                                            }
                                        }

                                        // Quick SandBox Card
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { activeSubPage = DashboardTab.VIRTUAL_DESIGNER }
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.Layers,
                                                    contentDescription = null,
                                                    tint = VarnikaAccentCream,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Virtual Sandbox", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaTextOffWhite)
                                                Text("Interactive Move & Scale", fontSize = 11.sp, color = VarnikaTextMuted)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                }

                                // Recent Uploads horizontal bar
                                item {
                                    Text(
                                        text = "Your Scanned Spaces",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentCream,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        uploadedImagesList.forEachIndexed { idx, resId ->
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 150.dp, height = 100.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(2.dp, if (selectedUploadPresetRes == resId) VarnikaAccentSage else Color.Transparent, RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        selectedUploadPresetRes = resId
                                                        activeSubPage = DashboardTab.AI_SCAN
                                                        onShowSnackbar("Selected sandbox image preset #${idx + 1}")
                                                    }
                                            ) {
                                                Image(
                                                    painter = painterResource(id = resId),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Surface(
                                                    color = Color.Black.copy(alpha = 0.6f),
                                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Space Scan #${idx + 1}",
                                                        fontSize = 11.sp,
                                                        color = Color.White,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(18.dp))
                                }

                                // Quick Wishlist Box preview
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Premium Wishlist Highlights",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VarnikaAccentCream
                                        )

                                        Text(
                                            text = "See All (${wishlistItems.size})",
                                            fontSize = 12.sp,
                                            color = VarnikaAccentSage,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { activeSubPage = DashboardTab.MARKETPLACE }
                                        )
                                    }

                                    if (wishlistItems.isEmpty()) {
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "No saved boutique items yet. Heart catalog items to secure premium views.",
                                                fontSize = 12.sp,
                                                color = VarnikaTextMuted,
                                                modifier = Modifier.padding(16.dp),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState())
                                        ) {
                                            wishlistItems.take(4).forEach { item ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(16.dp),
                                                    modifier = Modifier.width(130.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        val matchedProduct = allProductsCatalog.firstOrNull { it.name == item.name }
                                                        if (matchedProduct != null) {
                                                            ProductPreviewImage(
                                                                product = matchedProduct,
                                                                modifier = Modifier
                                                                    .size(width = 110.dp, height = 70.dp)
                                                            )
                                                        } else {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(width = 110.dp, height = 70.dp)
                                                                    .background(VarnikaPrimaryBg, RoundedCornerShape(8.dp)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(Icons.Default.Chair, contentDescription = null, tint = VarnikaAccentSage)
                                                            }
                                                        }
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text(item.name, fontSize = 11.sp, maxLines = 1, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                                        Text(item.price, fontSize = 11.sp, color = VarnikaAccentCream, fontWeight = FontWeight.Black)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))
                                }

                                // Featured Studio Products (Chairs, Sofas, Teapots, Plant Pots, Beds, Cupboards)
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Featured Boutique Collections",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VarnikaAccentCream
                                        )

                                        Text(
                                            text = "Explore All",
                                            fontSize = 12.sp,
                                            color = VarnikaAccentSage,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { activeSubPage = DashboardTab.MARKETPLACE }
                                        )
                                    }

                                    // Display 6 beautifully rendered products of the exact requested types on home feed!
                                    val homeShowcaseProducts = remember {
                                        allProductsCatalog.filter { it.id in listOf("p1", "p4", "p7", "p9", "p11", "p13") }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 18.dp)
                                    ) {
                                        homeShowcaseProducts.forEach { prod ->
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                shape = RoundedCornerShape(20.dp),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                                modifier = Modifier
                                                    .width(160.dp)
                                                    .clickable {
                                                        activeSubPage = DashboardTab.MARKETPLACE
                                                        onShowSnackbar("Viewing ${prod.name} in Catalog!")
                                                    }
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    ProductPreviewImage(
                                                        product = prod,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(95.dp)
                                                    )
                                                    
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = prod.name,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = VarnikaTextOffWhite,
                                                        maxLines = 1
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("₹${prod.price}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = VarnikaAccentCream)
                                                        Surface(
                                                            color = VarnikaAccentSage.copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(percent = 50)
                                                        ) {
                                                            Text(
                                                                text = prod.category,
                                                                fontSize = 8.sp,
                                                                color = VarnikaAccentSage,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Beautiful AI Recommendation Highlight Cards
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(18.dp))
                                                Text("Varnika AI Advisory", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Based on your active Preference ($selectedStyle), our system suggests accentuating vertical empty space on the north wall with modular oak bookshelves or hanging solar canvases.",
                                                fontSize = 13.sp,
                                                color = VarnikaTextOffWhite,
                                                lineHeight = 18.sp
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Button(
                                                onClick = { activeSubPage = DashboardTab.RECOMMENDATIONS },
                                                colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Uncover Match Selections", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. UPLOAD ROOM PAGE (Multi-room, camera capture, presets, and drag/drop specs)
                        DashboardTab.UPLOAD_ROOM -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                item {
                                    Text(
                                        text = "Capture Your Blank Canvas",
                                        fontSize = 22.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentCream,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Snap a photo, select preset canvas files, or simulated drag & drop.",
                                        fontSize = 12.sp,
                                        color = VarnikaTextMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(bottom = 20.dp)
                                    )
                                }

                                // Room type choice chip list
                                item {
                                    Text(
                                        text = "Step 1: Select Active Room Type",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentSage,
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 20.dp)
                                    ) {
                                        val supportedTypes = listOf("Bedroom", "Study Room", "Office", "Living Room")
                                        supportedTypes.forEach { type ->
                                            val isChosen = selectedRoomType == type
                                            Surface(
                                                color = if (isChosen) VarnikaAccentSage else VarnikaSecondaryBg,
                                                contentColor = if (isChosen) VarnikaPrimaryBg else VarnikaTextOffWhite,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, if (isChosen) Color.Transparent else Color.White.copy(alpha = 0.1f)),
                                                modifier = Modifier.clickable { selectedRoomType = type }
                                            ) {
                                                Text(
                                                    text = type,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Interactive Simulated Camera Capture + Lens Bracket box
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Option A: Custom Camera Lens", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                                Surface(color = Color.Red.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                                    Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.size(6.dp).background(Color.Red, CircleShape))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("REC MODE", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.Black)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Camera layout container
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(if (cameraFlashSimulation) Color.White else Color.Black),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (!cameraFlashSimulation) {
                                                    // Drawing high tech camera visual brackets
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        val w = size.width
                                                        val h = size.height
                                                        val bracketSize = 30f
                                                        val thickness = 4f
                                                        // Top Left
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(10f, 10f), size = androidx.compose.ui.geometry.Size(bracketSize, thickness))
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(10f, 10f), size = androidx.compose.ui.geometry.Size(thickness, bracketSize))
                                                        // Top Right
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(w - bracketSize - 10f, 10f), size = androidx.compose.ui.geometry.Size(bracketSize, thickness))
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(w - 10f - thickness, 10f), size = androidx.compose.ui.geometry.Size(thickness, bracketSize))
                                                        // Bottom Left
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(10f, h - 10f - thickness), size = androidx.compose.ui.geometry.Size(bracketSize, thickness))
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(10f, h - bracketSize - 10f), size = androidx.compose.ui.geometry.Size(thickness, bracketSize))
                                                        // Bottom Right
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(w - bracketSize - 10f, h - 10f - thickness), size = androidx.compose.ui.geometry.Size(bracketSize, thickness))
                                                        drawRect(color = Color.Green, topLeft = androidx.compose.ui.geometry.Offset(w - 10f - thickness, h - bracketSize - 10f), size = androidx.compose.ui.geometry.Size(thickness, bracketSize))
                                                    }

                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(42.dp), tint = VarnikaAccentSage)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text("Click Button to Snap Room Simulation", fontSize = 11.sp, color = VarnikaTextMuted)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(14.dp))

                                            Button(
                                                onClick = {
                                                    coroutineScope.launch {
                                                        cameraFlashSimulation = true
                                                        delay(150)
                                                        cameraFlashSimulation = false
                                                        // Add mock room swap depending on what option clicked
                                                        val newlySnapped = if (selectedRoomType == "Living Room") R.drawable.img_preset_living else R.drawable.img_varnika_hero
                                                        if (!uploadedImagesList.contains(newlySnapped)) {
                                                            uploadedImagesList.add(newlySnapped)
                                                        }
                                                        selectedUploadPresetRes = newlySnapped
                                                        onShowSnackbar("Camera Snapped custom $selectedRoomType successfully!")
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Text("Snap Simulated Photo", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Interactive drag & drop sandbox frame
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(
                                            width = 1.5.dp,
                                            color = if (dragOverSimulation) VarnikaAccentSage else Color.White.copy(alpha = 0.05f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 20.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .clickable {
                                                    dragOverSimulation = !dragOverSimulation
                                                    if (dragOverSimulation) {
                                                        onShowSnackbar("Drag Over Simulated! Tap again to 'Drop' image.")
                                                    } else {
                                                        if (!uploadedImagesList.contains(R.drawable.img_preset_living)) {
                                                            uploadedImagesList.add(R.drawable.img_preset_living)
                                                        }
                                                        selectedUploadPresetRes = R.drawable.img_preset_living
                                                        onShowSnackbar("Image Dropped successfully!")
                                                    }
                                                }
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = if (dragOverSimulation) Icons.Default.CloudDownload else Icons.Default.FolderOpen,
                                                contentDescription = null,
                                                tint = if (dragOverSimulation) VarnikaAccentSage else VarnikaAccentCream,
                                                modifier = Modifier.size(36.dp)
                                                    .animateContentSize()
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = if (dragOverSimulation) "Drop File Now!" else "Option B: Drag & Drop Area",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VarnikaTextOffWhite
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Simulates drag-overs on tap. Supports .png, .jpg (Up to 15MB)",
                                                fontSize = 11.sp,
                                                color = VarnikaTextMuted,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                // Option C: Native Device media import & shoot
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.5.dp, VarnikaAccentSage.copy(alpha = 0.3f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Option C: Native Media Core", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                                Surface(color = VarnikaAccentSage.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                                    Text(
                                                        text = "HARDWARE INTEGRATED",
                                                        fontSize = 8.sp,
                                                        color = VarnikaAccentSage,
                                                        fontWeight = FontWeight.Black,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                // Gallery selection button
                                                Button(
                                                    onClick = { galleryLauncher.launch("image/*") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = VarnikaPrimaryBg, contentColor = VarnikaAccentSage),
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, VarnikaAccentSage.copy(alpha = 0.4f))
                                                ) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Text("From Gallery", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                
                                                // Camera capture button
                                                Button(
                                                    onClick = { cameraLauncher.launch(null) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Text("Direct Camera", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Preview Area and Next Action button
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Text("Active Selected Preview", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                            ) {
                                                if (customPickedBitmap != null) {
                                                    Image(
                                                        bitmap = customPickedBitmap!!.asImageBitmap(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else if (customPickedUri != null) {
                                                    val bitmap = remember(customPickedUri) {
                                                        loadUriToBitmap(context, customPickedUri!!)
                                                    }
                                                    if (bitmap != null) {
                                                        Image(
                                                            bitmap = bitmap.asImageBitmap(),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Image(
                                                            painter = painterResource(id = selectedUploadPresetRes),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }
                                                } else {
                                                    Image(
                                                        painter = painterResource(id = selectedUploadPresetRes),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                Surface(
                                                    color = Color.Black.copy(alpha = 0.6f),
                                                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                                                    shape = RoundedCornerShape(percent = 50)
                                                ) {
                                                    Text(
                                                        text = "Ready to Scan",
                                                        fontSize = 10.sp,
                                                        color = VarnikaAccentSage,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(16.dp))

                                            Button(
                                                onClick = triggerAISafeAnalysis,
                                                colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Execute AI Space Analysis", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3. AI ANALYSIS PAGE (Scanning line overlays, colors, lights, and layout opportunity analysis)
                        DashboardTab.AI_SCAN -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                item {
                                    Text(
                                        text = "AI Optical Analysis Report",
                                        fontSize = 22.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentCream
                                    )
                                    Text(
                                        text = "Computer vision assessment of colors, lighting grids, and volume.",
                                        fontSize = 12.sp,
                                        color = VarnikaTextMuted,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                }

                                // Interactive Scanning Frame with laser line sweep
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(220.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                            ) {
                                                if (customPickedBitmap != null) {
                                                    Image(
                                                        bitmap = customPickedBitmap!!.asImageBitmap(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else if (customPickedUri != null) {
                                                    val bitmap = remember(customPickedUri) {
                                                        loadUriToBitmap(context, customPickedUri!!)
                                                    }
                                                    if (bitmap != null) {
                                                        Image(
                                                            bitmap = bitmap.asImageBitmap(),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Image(
                                                            painter = painterResource(id = selectedUploadPresetRes),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }
                                                } else {
                                                    Image(
                                                        painter = painterResource(id = selectedUploadPresetRes),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                // Moving horizontal scanner sweep line!
                                                val scanningAnimationVal by animateFloatAsState(
                                                    targetValue = if (isScanningMode) 1f else 0f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(1500, easing = LinearEasing),
                                                        repeatMode = RepeatMode.Reverse
                                                    ),
                                                    label = "laser_sweep"
                                                )

                                                val finalLaserOffset = if (isScanningMode) scanningAnimationVal else scanningLinePos

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .fillMaxHeight(finalLaserOffset)
                                                        .background(
                                                            Brush.verticalGradient(
                                                                colors = listOf(Color.Transparent, VarnikaAccentSage.copy(alpha = 0.35f))
                                                            )
                                                        )
                                                )

                                                // Laser beam glowing wire
                                                Box(
                                                    modifier = Modifier
                                                        .absoluteOffset(y = (220 * finalLaserOffset).dp)
                                                        .fillMaxWidth()
                                                        .height(3.dp)
                                                        .background(VarnikaAccentSage)
                                                )

                                                Surface(
                                                    color = Color.Black.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.align(Alignment.Center)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(color = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                                                        Text(text = scanningProgressText, fontSize = 12.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Geodesic Accuracy Score", fontSize = 12.sp, color = VarnikaTextMuted)
                                                Text("98.4% Confidence", fontSize = 12.sp, color = VarnikaAccentSage, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Detection items (Wall Color, Lighting, space details)
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Text(
                                                text = "Optical Detections Summary",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VarnikaAccentCream,
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )

                                            // Wall Colors
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                                Icon(Icons.Default.Palette, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Wall Color detected: ", fontSize = 13.sp, color = VarnikaTextMuted)
                                                Text("Warm Sandstone (#F4F0EA)", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                            }

                                            // Lighting
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                                Icon(Icons.Default.WbSunny, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Lighting analysis: ", fontSize = 13.sp, color = VarnikaTextMuted)
                                                Text("North-East Natural Flow (Balanced)", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                            }

                                            // Empty Space
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                                Icon(Icons.Default.CropFree, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Empty space found: ", fontSize = 13.sp, color = VarnikaTextMuted)
                                                Text("4.2m² Floor, 3.1m² Wall grid", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                            }

                                            // Existing furniture
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                                Icon(Icons.Default.Chair, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Existing furniture: ", fontSize = 13.sp, color = VarnikaTextMuted)
                                                Text("1x Mid-century lounge wood frame", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Score segments: Color Analysis, Furniture Analysis, Design Opportunities
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Text("Color Harmony Analysis", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Your walls are currently colored in classic warm sandstone which matches wood finishes. Introducing olive sage highlights creates an active contrast anchor.",
                                                fontSize = 12.sp,
                                                color = VarnikaTextOffWhite,
                                                lineHeight = 16.sp,
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )
                                            Divider(color = Color.White.copy(alpha = 0.05f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Furniture Analysis", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "The lounge wood seat occupies the southwest corridor. Adding high-rising oak bookshelves will maximize overhead wall usage without decreasing corridor flow.",
                                                fontSize = 12.sp,
                                                color = VarnikaTextOffWhite,
                                                lineHeight = 16.sp,
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )
                                            Divider(color = Color.White.copy(alpha = 0.05f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Text("Design Opportunities", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "1. Fill the 3.1m² accent wall empty space using solar-themed block prints.\n2. Leverage direct morning window light using warm linen curtains to eliminate glare.",
                                                fontSize = 12.sp,
                                                color = VarnikaTextOffWhite,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }

                                // Next action: Shop recommender
                                item {
                                    Button(
                                        onClick = { activeSubPage = DashboardTab.RECOMMENDATIONS },
                                        colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                            Text("Browse Curated Recommendations", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // 4. RECOMMENDATIONS PAGE (Detailed list, price, match %, why recommended)
                        DashboardTab.RECOMMENDATIONS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Tailored Match Collections",
                                                fontSize = 22.sp,
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                                color = VarnikaAccentCream
                                            )
                                            Text(
                                                text = "Bespoke pieces filtered for $selectedStyle and budget.",
                                                fontSize = 12.sp,
                                                color = VarnikaTextMuted
                                            )
                                        }

                                        IconButton(onClick = { activeSubPage = DashboardTab.CUSTOMIZER }) {
                                            Icon(Icons.Default.Tune, contentDescription = "Edit Filters", tint = VarnikaAccentSage)
                                        }
                                    }
                                }

                                // Horizontal Category Filter Bar for Recommendations Tab!
                                item {
                                    Text(
                                        text = "Select Category Focus",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentSage,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(bottom = 8.dp, top = 6.dp)
                                    )
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 16.dp)
                                    ) {
                                        // Category options including All
                                        val recCategories = listOf("All", "Chairs", "Sofas", "Beds", "Cupboards", "Tea Pots", "Indoor Plants")
                                        recCategories.forEach { cat ->
                                            val isSelected = selectedMatchCategory == cat
                                            Surface(
                                                color = if (isSelected) VarnikaAccentSage else VarnikaSecondaryBg,
                                                contentColor = if (isSelected) VarnikaPrimaryBg else VarnikaTextOffWhite,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.1f)),
                                                modifier = Modifier.clickable { selectedMatchCategory = cat }
                                            ) {
                                                Text(
                                                    text = cat,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (recommendedFilteredProducts.isEmpty()) {
                                    item {
                                        EmptyStateView(
                                            icon = Icons.Default.FilterList,
                                            title = "Check Filter Limits",
                                            description = "All premium items exceed active limit of ₹$budgetFilterLimit. Click Filter at top-right to edit limits."
                                        )
                                    }
                                } else {
                                    items(recommendedFilteredProducts) { item ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                            shape = RoundedCornerShape(24.dp),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(18.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Product badge
                                                    Surface(
                                                        color = VarnikaPrimaryBg,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = item.category.uppercase(),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = VarnikaAccentSage,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }

                                                    // Match badge
                                                    Surface(
                                                        color = VarnikaAccentSage.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(percent = 50)
                                                    ) {
                                                        Text(
                                                            text = "${item.matchPercentage}% Match",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = VarnikaAccentSage,
                                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    // High-fidelity clear product rendering
                                                    ProductPreviewImage(
                                                        product = item,
                                                        modifier = Modifier.size(80.dp)
                                                    )

                                                    Column {
                                                        Text(
                                                            text = item.name,
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = VarnikaTextOffWhite
                                                        )
                                                        Text(
                                                            text = "Style: ${item.style}",
                                                            fontSize = 11.sp,
                                                            color = VarnikaAccentSage
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = "₹${item.price}",
                                                            fontSize = 18.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = VarnikaAccentCream
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Text(
                                                    text = item.description,
                                                    fontSize = 12.sp,
                                                    color = VarnikaTextMuted,
                                                    lineHeight = 16.sp
                                                )

                                                Spacer(modifier = Modifier.height(10.dp))

                                                // "Why recommended" block
                                                Surface(
                                                    color = VarnikaPrimaryBg,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(10.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(14.dp))
                                                        Text(
                                                            text = item.whyRecommended,
                                                            fontSize = 11.sp,
                                                            color = VarnikaTextOffWhite,
                                                            lineHeight = 15.sp,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))

                                                // Unique Spatial Room Placement Button
                                                val isPlacedInSandbox = sandboxFurniture.any { it.name == item.name }
                                                Button(
                                                    onClick = {
                                                        if (isPlacedInSandbox) {
                                                            sandboxFurniture.removeAll { it.name == item.name }
                                                            onShowSnackbar("Removed ${item.name} from spatial room.")
                                                        } else {
                                                            // Calculate progressive clean slot position
                                                            val baseCount = sandboxFurniture.size
                                                            val x = 0.15f + 0.15f * (baseCount % 4)
                                                            val y = 0.15f + 0.15f * (baseCount % 4)
                                                            val addedItem = VirtualFurniture(
                                                                id = "prod_${item.id}_${System.currentTimeMillis()}",
                                                                name = item.name,
                                                                xPos = x,
                                                                yPos = y,
                                                                width = 90,
                                                                height = 70,
                                                                color = item.colorAccent,
                                                                category = item.category
                                                            )
                                                            sandboxFurniture.add(addedItem)
                                                            selectedSandboxItemId = addedItem.id
                                                            onShowSnackbar("Placed ${item.name} into spatial room! Go to 'Designer' tab to view layout.")
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isPlacedInSandbox) MaterialTheme.colorScheme.error else VarnikaAccentSage.copy(alpha = 0.12f),
                                                        contentColor = if (isPlacedInSandbox) Color.White else VarnikaAccentSage
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, if (isPlacedInSandbox) Color.Transparent else VarnikaAccentSage.copy(alpha = 0.6f))
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlacedInSandbox) Icons.Default.RemoveCircleOutline else Icons.Default.Layers,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isPlacedInSandbox) "Remove From Spatial Room" else "Place In Spatial Room",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))

                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    // Wishlist Toggle
                                                    OutlinedButton(
                                                        onClick = {
                                                            coroutineScope.launch {
                                                                if (onCheckWishlistExists(item.name)) {
                                                                    onRemoveWishlist(item.name)
                                                                    onShowSnackbar("Removed ${item.name} from library.")
                                                                } else {
                                                                    onAddWishlist(ShopItem(item.name, item.category, "₹${item.price}", item.description, ""))
                                                                    onShowSnackbar("Added ${item.name} to library!")
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Icon(Icons.Default.Favorite, contentDescription = null, tint = VarnikaAccentCream, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Wishlist", fontSize = 12.sp, color = VarnikaTextOffWhite)
                                                    }

                                                    // Add To Cart
                                                    Button(
                                                        onClick = {
                                                            val matchIdx = cartState.indexOfFirst { it.product.id == item.id }
                                                            if (matchIdx != -1) {
                                                                cartState[matchIdx].quantity += 1
                                                            } else {
                                                                cartState.add(CartItem(item, 1))
                                                            }
                                                            onShowSnackbar("Added ${item.name} to Shopping Cart!")
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Add to Cart", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. ROOM CUSTOMIZATION MODULE (Style, Budget filters, and Instant updating recommendations!)
                        DashboardTab.CUSTOMIZER -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                item {
                                    Text(
                                        text = "Studio Configuration Panel",
                                        fontSize = 22.sp,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentCream
                                    )
                                    Text(
                                        text = "Change design properties below, products and colors update instantly.",
                                        fontSize = 12.sp,
                                        color = VarnikaTextMuted,
                                        modifier = Modifier.padding(bottom = 20.dp)
                                    )
                                }

                                // Style Selector: Modern, Luxury, Minimalist, Scandinavian
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Interior Studio Theme Configuration", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(10.dp))

                                            val styleList = listOf("Modern", "Luxury", "Minimalist", "Scandinavian")
                                            styleList.forEach { style ->
                                                val isChosen = selectedStyle == style
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            selectedStyle = style
                                                            onShowSnackbar("Instant Fit: Profile set to $style")
                                                        }
                                                        .padding(vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(style, fontSize = 14.sp, color = if (isChosen) VarnikaAccentSage else VarnikaTextOffWhite, fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal)
                                                    if (isChosen) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(24.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Interactive Wall Color & Furniture finishes
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Wall Color Palette Swatches", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                val colorsMap = listOf(
                                                    "Dusty Sage" to Color(0xFF9CAF88),
                                                    "Warm Sand" to Color(0xFFE5D5C5),
                                                    "Classic White" to Color(0xFFF9F6F0),
                                                    "Espresso Ochre" to Color(0xFF8F623F)
                                                )
                                                colorsMap.forEach { (name, color) ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(54.dp)
                                                            .clip(CircleShape)
                                                            .background(color)
                                                            .border(
                                                                width = 3.dp,
                                                                color = Color.White.copy(alpha = 0.4f),
                                                                shape = CircleShape
                                                            )
                                                            .clickable { onShowSnackbar("Simulated background repaint: $name") }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Budget Filters (Under 3000, 5000, 10000)
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Bespoke Pricing Budget Limits", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Changes below instantly filter options", fontSize = 11.sp, color = VarnikaTextMuted)
                                            Spacer(modifier = Modifier.height(14.dp))

                                            val budgetLevels = listOf(3000, 5000, 10000)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                budgetLevels.forEach { limit ->
                                                    val isSelected = budgetFilterLimit == limit
                                                    Surface(
                                                        color = if (isSelected) VarnikaAccentSage else VarnikaPrimaryBg,
                                                        contentColor = if (isSelected) VarnikaPrimaryBg else VarnikaTextOffWhite,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable {
                                                                budgetFilterLimit = limit
                                                                onShowSnackbar("Pricing filter updated instantly to Under ₹$limit")
                                                            }
                                                    ) {
                                                        Text(
                                                            text = "Under ₹$limit",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(vertical = 10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Dynamic list overlay instant preview
                                item {
                                    Text(
                                        text = "Instant Recommendations Fit (${recommendedFilteredProducts.size})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VarnikaAccentCream,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }

                                items(recommendedFilteredProducts.take(3)) { pr ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(pr.colorAccent.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Chair, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(24.dp))
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(pr.name, fontSize = 12.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                                Text("₹${pr.price} - ${pr.style}", fontSize = 11.sp, color = VarnikaAccentCream)
                                            }
                                            Button(
                                                onClick = { activeSubPage = DashboardTab.RECOMMENDATIONS },
                                                colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                            ) {
                                                Text("View", fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 6. VIRTUAL ROOM DESIGNER (Interactive comparison sliders, move/resize layout canvas)
                        DashboardTab.VIRTUAL_DESIGNER -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Virtual Redesign Spatial Sandbox",
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = VarnikaAccentCream,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Position interior layouts using simulated controls below.",
                                    fontSize = 11.sp,
                                    color = VarnikaTextMuted,
                                    modifier = Modifier.padding(bottom = 14.dp)
                                )

                                // Interactive Split Slider Frame (Before vs After)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                    modifier = Modifier.fillMaxWidth().height(220.dp)
                                ) {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val totalWidth = maxWidth
                                        val totalHeight = maxHeight

                                        // Left Side (Before Image - Original Empty Room)
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            if (customPickedBitmap != null) {
                                                Image(
                                                    bitmap = customPickedBitmap!!.asImageBitmap(),
                                                    contentDescription = "Original room camera snap",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else if (customPickedUri != null) {
                                                val bitmap = remember(customPickedUri) {
                                                    loadUriToBitmap(context, customPickedUri!!)
                                                }
                                                if (bitmap != null) {
                                                    Image(
                                                        bitmap = bitmap!!.asImageBitmap(),
                                                        contentDescription = "Original room gallery snap",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.img_preset_living),
                                                        contentDescription = "Presets room background",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            } else {
                                                Image(
                                                    painter = painterResource(id = R.drawable.img_preset_living),
                                                    contentDescription = "Default background",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }

                                            // Subtitle Overlay
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "BEFORE (EMPTY)",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        // Right Overlay (After Designed Image) with dynamic clip width representing slide pos!
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(beforeAfterSplitPos)
                                                .background(Color.Transparent)
                                                .clipToBounds()
                                        ) {
                                            Box(modifier = Modifier.size(width = totalWidth, height = totalHeight)) {
                                                // Base room image replicates Left side to align perfectly
                                                if (customPickedBitmap != null) {
                                                    Image(
                                                        bitmap = customPickedBitmap!!.asImageBitmap(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else if (customPickedUri != null) {
                                                    val bitmap = remember(customPickedUri) {
                                                        loadUriToBitmap(context, customPickedUri!!)
                                                    }
                                                    if (bitmap != null) {
                                                        Image(
                                                            bitmap = bitmap!!.asImageBitmap(),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Image(
                                                            painter = painterResource(id = R.drawable.img_preset_living),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }
                                                } else {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.img_preset_living),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                // Realistic overlays representing placed items inside the sandbox!
                                                sandboxFurniture.forEach { f ->
                                                    val relativeX = f.xPos * 0.82f
                                                    val relativeY = 0.25f + f.yPos * 0.5f

                                                    Box(
                                                        modifier = Modifier
                                                            .absoluteOffset(
                                                                x = totalWidth * relativeX,
                                                                y = totalHeight * relativeY
                                                            )
                                                            .size(
                                                                width = (f.width.dp / 2f + 20.dp),
                                                                height = (f.height.dp / 2f + 20.dp)
                                                            )
                                                            .background(
                                                                brush = Brush.verticalGradient(
                                                                    colors = listOf(
                                                                        f.color.copy(alpha = 0.95f),
                                                                        f.color.copy(alpha = 0.75f)
                                                                    )
                                                                ),
                                                                shape = RoundedCornerShape(8.dp)
                                                            )
                                                            .border(
                                                                1.5.dp, 
                                                                Color.White.copy(alpha = 0.6f), 
                                                                RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier.padding(2.dp)
                                                        ) {
                                                            val emoji = when (f.category) {
                                                                "Sofas" -> "🛋️"
                                                                "Chairs" -> "🪑"
                                                                "Tables" -> "🧱"
                                                                "Beds" -> "🛏️"
                                                                "Wardrobes" -> "🚪"
                                                                "TV Units" -> "📺"
                                                                "Bookshelves" -> "📚"
                                                                "Study Tables" -> "💻"
                                                                "Coffee Tables" -> "☕"
                                                                "Dining Sets" -> "🍽️"
                                                                else -> "🛋️"
                                                            }
                                                            Text(emoji, fontSize = 11.sp)
                                                            Text(
                                                                text = f.name,
                                                                color = Color.White,
                                                                fontSize = 7.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                textAlign = TextAlign.Center,
                                                                modifier = Modifier.padding(horizontal = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Subtitle Overlay
                                                Surface(
                                                    color = VarnikaAccentSage,
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                                ) {
                                                    Text(
                                                        text = "AFTER (STYLED)",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = VarnikaPrimaryBg,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Divider handle bar representing slider
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(3.dp)
                                                .absoluteOffset(x = totalWidth * beforeAfterSplitPos - 1.5.dp)
                                                .background(VarnikaAccentSage)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .size(28.dp)
                                                    .background(VarnikaAccentSage, CircleShape)
                                                    .border(1.5.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SwapHoriz,
                                                    contentDescription = null,
                                                    tint = VarnikaPrimaryBg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        // Slider tag label
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(percent = 50),
                                            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                                        ) {
                                            Text(
                                                "Slider Split: ${(beforeAfterSplitPos * 100).toInt()}% After Screen",
                                                color = Color.Green,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Slider controller click-pad
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("BEFORE", fontSize = 10.sp, color = VarnikaTextMuted, fontWeight = FontWeight.Bold)
                                    Slider(
                                        value = beforeAfterSplitPos,
                                        onValueChange = { beforeAfterSplitPos = it },
                                        colors = SliderDefaults.colors(thumbColor = VarnikaAccentSage, activeTrackColor = VarnikaAccentSage),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("AFTER", fontSize = 10.sp, color = VarnikaAccentSage, fontWeight = FontWeight.Bold)
                                }

                                // Interactive 2D Spatial Layout grid canvas
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Interactive Floorplan Perspective Grid", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Dynamic floor area where items render visually!
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp)
                                                .background(VarnikaPrimaryBg, RoundedCornerShape(12.dp))
                                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                        ) {
                                            sandboxFurniture.forEach { f ->
                                                val isSelected = selectedSandboxItemId == f.id
                                                Box(
                                                    modifier = Modifier
                                                        .absoluteOffset(
                                                            x = (200 * f.xPos).dp,
                                                            y = (120 * f.yPos).dp
                                                        )
                                                        .size(width = f.width.dp, height = f.height.dp)
                                                        .background(
                                                            if (isSelected) f.color else f.color.copy(alpha = 0.6f),
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .border(
                                                            width = if (isSelected) 2.dp else 1.dp,
                                                            color = if (isSelected) Color.White else Color.Transparent,
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .clickable { selectedSandboxItemId = f.id },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
                                                        Text(f.name, fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Black, maxLines = 1)
                                                        Text("${f.width}x${f.height}", fontSize = 8.sp, color = Color.White.copy(alpha = 0.7f))
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Controls: Move coordinates and resizing
                                        val activeFurniture = sandboxFurniture.find { it.id == selectedSandboxItemId }
                                        if (activeFurniture != null) {
                                            Text("Sensing Layout Action: ${activeFurniture.name}", fontSize = 12.sp, color = VarnikaAccentSage, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Grid Move controls
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text("Move", fontSize = 11.sp, color = VarnikaTextMuted)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(xPos = (activeFurniture.xPos - 0.05f).coerceIn(0f, 1f))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("<") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(xPos = (activeFurniture.xPos + 0.05f).coerceIn(0f, 1f))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text(">") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(yPos = (activeFurniture.yPos - 0.05f).coerceIn(0f, 1f))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("^") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(yPos = (activeFurniture.yPos + 0.05f).coerceIn(0f, 1f))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("v") }
                                                    }
                                                }

                                                Column {
                                                    Text("Resize", fontSize = 11.sp, color = VarnikaTextMuted)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(width = (activeFurniture.width - 10).coerceAtLeast(30))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("-W") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(width = (activeFurniture.width + 10).coerceAtMost(140))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("+W") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(height = (activeFurniture.height - 10).coerceAtLeast(30))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("-H") }
                                                        Button(onClick = {
                                                            val idx = sandboxFurniture.indexOf(activeFurniture)
                                                            sandboxFurniture[idx] = activeFurniture.copy(height = (activeFurniture.height + 10).coerceAtMost(140))
                                                        }, contentPadding = PaddingValues(horizontal = 6.dp)) { Text("+H") }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            // Removal action
                                            Button(
                                                onClick = {
                                                    sandboxFurniture.remove(activeFurniture)
                                                    selectedSandboxItemId = if (sandboxFurniture.isNotEmpty()) sandboxFurniture.first().id else null
                                                    onShowSnackbar("Removed active interior furniture!")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f), contentColor = Color.White),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Discard Selected Item", fontSize = 11.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Spawn additions list
                                        Text("Add Premium Layout Pieces", fontSize = 11.sp, color = VarnikaTextMuted, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.horizontalScroll(rememberScrollState())
                                        ) {
                                            val templates = listOf(
                                                "Oak Deck" to Color(0xFFC29A6A),
                                                "Sleek Rug" to Color(0xFFCDB38B),
                                                "Mini Plant" to Color(0xFF4E7756),
                                                "Pendant Lamp" to Color(0xFFFFD840)
                                            )
                                            templates.forEach { (name, col) ->
                                                Surface(
                                                    color = VarnikaPrimaryBg,
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                    modifier = Modifier.clickable {
                                                        val identity = "gen_${System.currentTimeMillis()}"
                                                        val added = VirtualFurniture(identity, name, 0.4f, 0.4f, 65, 55, col, "Accessory")
                                                        sandboxFurniture.add(added)
                                                        selectedSandboxItemId = identity
                                                        onShowSnackbar("Spawned $name into perspective!")
                                                    }
                                                ) {
                                                    Text(
                                                        "+ $name",
                                                        fontSize = 11.sp,
                                                        color = VarnikaTextOffWhite,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 7. HIGH-FIDELITY BOUTIQUE E-COMMERCE CATALOG & SHOPPING CART
                        DashboardTab.MARKETPLACE -> {
                            var catalogSearchInput by remember { mutableStateOf("") }
                            var catalogActiveFilterCategory by remember { mutableStateOf("All") }

                            // Dynamic calculations drive the item list
                            val filteredCatalogItems = remember(catalogSearchInput, catalogActiveFilterCategory) {
                                allProductsCatalog.filter { pr ->
                                    (catalogActiveFilterCategory == "All" || pr.category.equals(catalogActiveFilterCategory, ignoreCase = true)) &&
                                            (catalogSearchInput.isEmpty() || pr.name.contains(catalogSearchInput, ignoreCase = true))
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp)
                            ) {
                                // Search bar & shopping cart info
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Boutique Marketplace",
                                            fontSize = 22.sp,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = VarnikaAccentCream
                                        )

                                        // Cart symbol badge trigger
                                        Box(
                                            modifier = Modifier.clickable {
                                                if (cartState.isEmpty()) {
                                                    onShowSnackbar("Your Shopping Cart is empty. Add products to view checkout details!")
                                                } else {
                                                    activeCheckoutAnimating = true
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = VarnikaAccentSage, modifier = Modifier.size(24.dp))
                                            if (cartState.isNotEmpty()) {
                                                Surface(
                                                    color = Color.Red,
                                                    shape = CircleShape,
                                                    modifier = Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp)
                                                ) {
                                                    Text(
                                                        text = cartState.sumOf { it.quantity }.toString(),
                                                        fontSize = 8.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = catalogSearchInput,
                                        onValueChange = { catalogSearchInput = it },
                                        placeholder = { Text("Search boutique catalogs ...", fontSize = 13.sp) },
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }

                                // Category Filters
                                item {
                                    val catOptions = listOf("All", "Chairs", "Sofas", "Beds", "Cupboards", "Tea Pots", "Indoor Plants")
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 16.dp)
                                    ) {
                                        catOptions.forEach { cat ->
                                            val isAct = catalogActiveFilterCategory == cat
                                            Surface(
                                                color = if (isAct) VarnikaAccentSage else VarnikaSecondaryBg,
                                                contentColor = if (isAct) VarnikaPrimaryBg else VarnikaTextOffWhite,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.clickable { catalogActiveFilterCategory = cat }
                                            ) {
                                                Text(
                                                    text = cat,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Catalog Items Grid representation
                                items(filteredCatalogItems) { item ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(20.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ProductPreviewImage(
                                                product = item,
                                                modifier = Modifier.size(64.dp)
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaTextOffWhite)
                                                Text("₹${item.price} • ${item.style}", fontSize = 12.sp, color = VarnikaAccentCream)
                                            }

                                            IconButton(
                                                onClick = {
                                                    val idx = cartState.indexOfFirst { it.product.id == item.id }
                                                    if (idx != -1) {
                                                        cartState[idx].quantity += 1
                                                    } else {
                                                        cartState.add(CartItem(item, 1))
                                                    }
                                                    onShowSnackbar("Added ${item.name} to Shopping Cart!")
                                                },
                                                modifier = Modifier.background(VarnikaAccentSage, CircleShape).size(36.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, tint = VarnikaPrimaryBg, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 8. LUXURY DESIGN ABOUT PAGE (Mission layout)
                        DashboardTab.ABOUT -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .background(VarnikaAccentSage.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VarnikaAccentCream, modifier = Modifier.size(42.dp))
                                }

                                Text(
                                    text = "Varnika Studio",
                                    fontSize = 26.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = VarnikaAccentCream
                                )

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text(
                                            text = "Varnika is an AI-powered room design and shopping platform helping users create beautiful spaces through AI.",
                                            fontSize = 14.sp,
                                            color = VarnikaTextOffWhite,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 20.sp,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                        )

                                        Divider(color = Color.White.copy(alpha = 0.05f))

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = "Our Core Belief",
                                            fontSize = 12.sp,
                                            color = VarnikaAccentSage,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Text(
                                            text = "Making beautiful spaces accessible to everyone.",
                                            fontSize = 15.sp,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            color = VarnikaAccentCream,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                Text(
                                    text = "Version 1.0.4 • Crafted with precision and pride.",
                                    fontSize = 11.sp,
                                    color = VarnikaTextMuted,
                                    modifier = Modifier.padding(top = 20.dp)
                                )
                            }
                        }

                        // 9. PROFILE MANAGEMENT
                        DashboardTab.PROFILE -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                contentPadding = PaddingValues(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .background(VarnikaAccentSage.copy(alpha = 0.2f), CircleShape)
                                            .border(2.dp, VarnikaAccentSage, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(44.dp), tint = VarnikaAccentSage)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(userName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                    Text(userEmail, fontSize = 12.sp, color = VarnikaTextMuted)
                                    Spacer(modifier = Modifier.height(20.dp))
                                }

                                // Interactive Profile Settings Toggles & Sliders
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Interior Studio Preferences", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("Style: $selectedStyle", fontSize = 13.sp, color = VarnikaTextOffWhite)
                                                TextButton(onClick = { activeSubPage = DashboardTab.CUSTOMIZER }) { Text("Configure", fontSize = 12.sp, color = VarnikaAccentSage) }
                                            }

                                            Divider(color = Color.White.copy(alpha = 0.05f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("Simulated Daily Scans limit", fontSize = 13.sp, color = VarnikaTextOffWhite)
                                                Text("Unlimited", fontSize = 13.sp, color = VarnikaAccentSage, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Wishlist overview
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                        shape = RoundedCornerShape(24.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Saved Projects and Spaces (${savedProjects.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                            Spacer(modifier = Modifier.height(8.dp))

                                            savedProjects.forEach { room ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("${room.roomType} (${room.selectedStyle})", fontSize = 13.sp, color = VarnikaTextOffWhite)
                                                    IconButton(onClick = { onDeleteRoomProject(room) }) {
                                                        Icon(Icons.Default.Delete, contentDescription = null, tint = VarnikaTextMuted, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 10. PREMIUM CONTACT US SCREEN
                        DashboardTab.CONTACT_US -> {
                            var contactName by remember { mutableStateOf("") }
                            var contactEmail by remember { mutableStateOf(userEmail.ifEmpty { "" }) }
                            var contactSubject by remember { mutableStateOf("") }
                            var contactMsgText by remember { mutableStateOf("") }
                            val scrollState = rememberScrollState()

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Connect With Varnika Studio",
                                    fontSize = 22.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = VarnikaAccentCream
                                )
                                Text(
                                    text = "Have questions about a customized rendering or order status? Send us a direct line and our design curators will respond immediately.",
                                    fontSize = 13.sp,
                                    color = VarnikaTextMuted,
                                    lineHeight = 18.sp
                                )

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Submit Your Message", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                        
                                        OutlinedTextField(
                                            value = contactName,
                                            onValueChange = { contactName = it },
                                            label = { Text("Your Name", color = VarnikaTextMuted) },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                unfocusedContainerColor = VarnikaPrimaryBg,
                                                focusedContainerColor = VarnikaPrimaryBg,
                                                focusedTextColor = VarnikaTextOffWhite,
                                                unfocusedTextColor = VarnikaTextOffWhite,
                                                focusedIndicatorColor = VarnikaAccentSage
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = contactEmail,
                                            onValueChange = { contactEmail = it },
                                            label = { Text("Your Email", color = VarnikaTextMuted) },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                unfocusedContainerColor = VarnikaPrimaryBg,
                                                focusedContainerColor = VarnikaPrimaryBg,
                                                focusedTextColor = VarnikaTextOffWhite,
                                                unfocusedTextColor = VarnikaTextOffWhite,
                                                focusedIndicatorColor = VarnikaAccentSage
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = contactSubject,
                                            onValueChange = { contactSubject = it },
                                            label = { Text("Subject", color = VarnikaTextMuted) },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                unfocusedContainerColor = VarnikaPrimaryBg,
                                                focusedContainerColor = VarnikaPrimaryBg,
                                                focusedTextColor = VarnikaTextOffWhite,
                                                unfocusedTextColor = VarnikaTextOffWhite,
                                                focusedIndicatorColor = VarnikaAccentSage
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = contactMsgText,
                                            onValueChange = { contactMsgText = it },
                                            label = { Text("How can we help reimagine your luxury space?", color = VarnikaTextMuted) },
                                            minLines = 3,
                                            maxLines = 5,
                                            colors = TextFieldDefaults.colors(
                                                unfocusedContainerColor = VarnikaPrimaryBg,
                                                focusedContainerColor = VarnikaPrimaryBg,
                                                focusedTextColor = VarnikaTextOffWhite,
                                                unfocusedTextColor = VarnikaTextOffWhite,
                                                focusedIndicatorColor = VarnikaAccentSage
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Button(
                                            onClick = {
                                                if (contactName.isEmpty() || contactEmail.isEmpty() || contactSubject.isEmpty() || contactMsgText.isEmpty()) {
                                                    onShowSnackbar("Please complete all message fields first.")
                                                } else {
                                                    val nowTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                                                    contactMessages.add(ContactMessage(contactName, contactEmail, contactSubject, contactMsgText, nowTime))
                                                    logApiRequest("POST", "/api/contact", 201, "{\"name\":\"$contactName\",\"email\":\"$contactEmail\",\"subject\":\"$contactSubject\"}")
                                                    onShowSnackbar("Message received! Reaching out in 1-2 hours.")
                                                    contactSubject = ""
                                                    contactMsgText = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text("Dispatch Message", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                                ) {
                                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Text("Curator Contact Channels", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                        
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Email, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("Exclusive Email Desk", fontSize = 11.sp, color = VarnikaTextMuted)
                                                Text("studio@varnika.ai", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.SemiBold)
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Phone, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("Concierge Phone Line", fontSize = 11.sp, color = VarnikaTextMuted)
                                                Text("+91 98765 43210", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.SemiBold)
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Home, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("Atelier Showroom Location", fontSize = 11.sp, color = VarnikaTextMuted)
                                                Text("Aura Hub, Lavelle Road, Bengaluru, IN", fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }

                                // Interactive Social Media Chips
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Official Varnika Handle Links", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val socials = listOf(
                                            "LinkedIn" to "linkedin.com/company/varnika-ai",
                                            "GitHub" to "github.com/varnika-studio",
                                            "Instagram" to "instagram.com/varnika.reimagined"
                                        )
                                        socials.forEach { (platform, url) ->
                                            Surface(
                                                onClick = {
                                                    onShowSnackbar("Opening deep link path: $url")
                                                },
                                                color = VarnikaSecondaryBg,
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = when(platform) {
                                                            "LinkedIn" -> Icons.Default.Share
                                                            "GitHub" -> Icons.Default.Code
                                                            else -> Icons.Default.Camera
                                                        },
                                                        contentDescription = null,
                                                        tint = VarnikaAccentCream,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(platform, fontSize = 11.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 11. CENTRALIZED INTERACTIVE ADMIN PANEL
                        DashboardTab.ADMIN_PANEL -> {
                            var adminSubTab by remember { mutableStateOf("Products") } 
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Varnika Master Administration Panel",
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = VarnikaAccentCream
                                )

                                // Mini navigation tabs inside Admin Dashboard
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val adminTabs = listOf("Products", "Orders", "Users", "Categories", "Analytics")
                                    adminTabs.forEach { tab ->
                                        val isSel = adminSubTab == tab
                                        Button(
                                            onClick = { adminSubTab = tab },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSel) VarnikaAccentSage else VarnikaSecondaryBg,
                                                contentColor = if (isSel) VarnikaPrimaryBg else VarnikaTextOffWhite
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                when (adminSubTab) {
                                    "Products" -> {
                                        var newPName by remember { mutableStateOf("") }
                                        var newPCat by remember { mutableStateOf("Furniture") }
                                        var newPPrice by remember { mutableStateOf("") }
                                        var newPStyle by remember { mutableStateOf("Modern") }
                                        var isExpandedForm by remember { mutableStateOf(false) }

                                        LazyColumn(
                                            modifier = Modifier.weight(1f).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            item {
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(16.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().clickable { isExpandedForm = !isExpandedForm },
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text("🔧 Append New Product Catalog Row", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                                            Icon(if (isExpandedForm) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null, tint = VarnikaAccentSage)
                                                        }
                                                        
                                                        if (isExpandedForm) {
                                                            Spacer(modifier = Modifier.height(10.dp))
                                                            OutlinedTextField(
                                                                value = newPName,
                                                                onValueChange = { newPName = it },
                                                                label = { Text("Product Name", color = VarnikaTextMuted, fontSize = 11.sp) },
                                                                singleLine = true,
                                                                colors = TextFieldDefaults.colors(unfocusedContainerColor = VarnikaPrimaryBg, focusedContainerColor = VarnikaPrimaryBg, focusedTextColor = VarnikaTextOffWhite, unfocusedTextColor = VarnikaTextOffWhite),
                                                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                                            )

                                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                OutlinedTextField(
                                                                    value = newPPrice,
                                                                    onValueChange = { newPPrice = it },
                                                                    label = { Text("Price (INR)", color = VarnikaTextMuted, fontSize = 11.sp) },
                                                                    singleLine = true,
                                                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = VarnikaPrimaryBg, focusedContainerColor = VarnikaPrimaryBg, focusedTextColor = VarnikaTextOffWhite, unfocusedTextColor = VarnikaTextOffWhite),
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                OutlinedTextField(
                                                                    value = newPStyle,
                                                                    onValueChange = { newPStyle = it },
                                                                    label = { Text("Style Theme", color = VarnikaTextMuted, fontSize = 11.sp) },
                                                                    singleLine = true,
                                                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = VarnikaPrimaryBg, focusedContainerColor = VarnikaPrimaryBg, focusedTextColor = VarnikaTextOffWhite, unfocusedTextColor = VarnikaTextOffWhite),
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }

                                                            Spacer(modifier = Modifier.height(10.dp))
                                                            Text("Category selection:", fontSize = 11.sp, color = VarnikaAccentCream)
                                                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                simulatedCategories.forEach { cat ->
                                                                    val isSelCat = newPCat == cat
                                                                    FilterChip(
                                                                        selected = isSelCat,
                                                                        onClick = { newPCat = cat },
                                                                        label = { Text(cat, fontSize = 10.sp) },
                                                                        colors = FilterChipDefaults.filterChipColors(labelColor = VarnikaTextOffWhite, selectedLabelColor = VarnikaPrimaryBg, selectedContainerColor = VarnikaAccentSage)
                                                                    )
                                                                }
                                                            }

                                                            Spacer(modifier = Modifier.height(10.dp))
                                                            Button(
                                                                onClick = {
                                                                    val priceParsed = newPPrice.toIntOrNull()
                                                                    if (newPName.isEmpty() || priceParsed == null || priceParsed <= 0) {
                                                                        onShowSnackbar("Please insert validated price and name.")
                                                                    } else {
                                                                        val newId = "p${allProductsCatalog.size + 1}"
                                                                        val adding = CustomProduct(
                                                                            id = newId,
                                                                            name = newPName,
                                                                            category = newPCat,
                                                                            price = priceParsed,
                                                                            style = newPStyle,
                                                                            matchPercentage = (85..99).random(),
                                                                            whyRecommended = "Recommended by Administrator direct listing update.",
                                                                            description = "Bespoke premium designer item curated for modern living room spaces.",
                                                                            colorAccent = VarnikaAccentSage
                                                                        )
                                                                        allProductsCatalog.add(0, adding)
                                                                        logApiRequest("POST", "/api/products", 201, "{\"id\":\"$newId\",\"name\":\"$newPName\",\"price\":$priceParsed}")
                                                                        onShowSnackbar("Appended row perfectly! Product available globally.")
                                                                        newPName = ""
                                                                        newPPrice = ""
                                                                        isExpandedForm = false
                                                                    }
                                                                },
                                                                colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                                shape = RoundedCornerShape(8.dp),
                                                                modifier = Modifier.fillMaxWidth()
                                                            ) {
                                                                Text("Commit & Inject Product", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            item {
                                                Text("Current Database Products (${allProductsCatalog.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                            }

                                            items(allProductsCatalog, key = { it.id }) { prod ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(prod.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VarnikaTextOffWhite)
                                                            Text("Category: ${prod.category} • Style: ${prod.style} • Price: ₹${prod.price}", fontSize = 11.sp, color = VarnikaTextMuted)
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                allProductsCatalog.remove(prod)
                                                                logApiRequest("DELETE", "/api/products/${prod.id}", 200, "{\"id\":\"${prod.id}\"}")
                                                                onShowSnackbar("Removed ${prod.name} from catalog.")
                                                            }
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = null, tint = VarnikaTextMuted)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Orders" -> {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            item {
                                                Text("Customer Purchase Order Pipeline (${simulatedOrders.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                            }
                                            items(simulatedOrders) { ord ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = BorderStroke(1.dp, if(ord.status == "Processing") VarnikaAccentSage.copy(alpha=0.3f) else Color.Transparent)
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text(ord.orderId, fontSize = 13.sp, fontWeight = FontWeight.Black, color = VarnikaAccentCream)
                                                            Text(ord.dateString, fontSize = 11.sp, color = VarnikaTextMuted)
                                                        }
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text("Buyer: ${ord.email}", fontSize = 12.sp, color = VarnikaTextOffWhite)
                                                        Text("Items: ${ord.itemsCount} • Total Sale: ₹${ord.totalAmount}", fontSize = 12.sp, color = VarnikaAccentCream, fontWeight = FontWeight.Bold)
                                                        
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text("Status: ${ord.status}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = when(ord.status) {
                                                                "Delivered" -> VarnikaAccentSage
                                                                "Canceled" -> Color(0xFFCD5C5C)
                                                                "Shipped" -> VarnikaAccentCream
                                                                else -> VarnikaTextOffWhite
                                                            })

                                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                val nextStatus = when(ord.status) {
                                                                    "Processing" -> "Shipped"
                                                                    "Shipped" -> "Delivered"
                                                                    else -> "Processing"
                                                                }
                                                                TextButton(
                                                                    onClick = {
                                                                        val idx = simulatedOrders.indexOf(ord)
                                                                        if (idx != -1) {
                                                                            val updated = ord.copy(status = nextStatus)
                                                                            simulatedOrders[idx] = updated
                                                                            logApiRequest("PUT", "/api/orders/${ord.orderId}", 200, "{\"status\":\"$nextStatus\"}")
                                                                            onShowSnackbar("Status changed to $nextStatus")
                                                                        }
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text("Advance to $nextStatus", fontSize = 10.sp, color = VarnikaAccentSage)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Users" -> {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            item {
                                                Text("Registered Database Users (${simulatedUsers.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                            }
                                            items(simulatedUsers) { ur ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text(ur.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VarnikaTextOffWhite)
                                                            Text(ur.email, fontSize = 11.sp, color = VarnikaTextMuted)
                                                            Text("Member since: ${ur.registrationDate}", fontSize = 10.sp, color = VarnikaTextMuted)
                                                        }
                                                        Button(
                                                            onClick = {
                                                                val idx = simulatedUsers.indexOf(ur)
                                                                if (idx != -1) {
                                                                    val newRole = if (ur.role == "Admin") "User" else "Admin"
                                                                    simulatedUsers[idx] = ur.copy(role = newRole)
                                                                    logApiRequest("PUT", "/api/users/${ur.email}", 200, "{\"role\":\"$newRole\"}")
                                                                    onShowSnackbar("Changed ${ur.name} to $newRole")
                                                                }
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = if (ur.role == "Admin") VarnikaAccentSage else VarnikaPrimaryBg),
                                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                                            modifier = Modifier.height(30.dp)
                                                        ) {
                                                            Text(ur.role, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Categories" -> {
                                        var newCatName by remember { mutableStateOf("") }
                                        LazyColumn(
                                            modifier = Modifier.weight(1f).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            item {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = newCatName,
                                                        onValueChange = { newCatName = it },
                                                        label = { Text("Brand New Category", color = VarnikaTextMuted) },
                                                        singleLine = true,
                                                        colors = TextFieldDefaults.colors(unfocusedContainerColor = VarnikaPrimaryBg, focusedContainerColor = VarnikaPrimaryBg, focusedTextColor = VarnikaTextOffWhite, unfocusedTextColor = VarnikaTextOffWhite),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Button(
                                                        onClick = {
                                                            if (newCatName.isNotEmpty()) {
                                                                simulatedCategories.add(newCatName)
                                                                logApiRequest("POST", "/api/categories", 201, "{\"category\":\"$newCatName\"}")
                                                                onShowSnackbar("Added category $newCatName")
                                                                newCatName = ""
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                                                        modifier = Modifier.height(54.dp)
                                                    ) {
                                                        Text("Create", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            items(simulatedCategories) { cat ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(cat, fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.SemiBold)
                                                        IconButton(
                                                            onClick = {
                                                                simulatedCategories.remove(cat)
                                                                logApiRequest("DELETE", "/api/categories/$cat", 200, "")
                                                                onShowSnackbar("Removed category: $cat")
                                                            }
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = null, tint = VarnikaTextMuted)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "Analytics" -> {
                                        val totalSales = simulatedOrders.filter { it.status != "Canceled" }.sumOf { it.totalAmount }
                                        val totalUsers = simulatedUsers.size

                                        Column(
                                            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Card(colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg), modifier = Modifier.weight(1f)) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Text("Total Verified Retail", fontSize = 10.sp, color = VarnikaTextMuted)
                                                        Text("₹$totalSales", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                                    }
                                                }
                                                Card(colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg), modifier = Modifier.weight(1f)) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Text("Unique Members", fontSize = 10.sp, color = VarnikaTextMuted)
                                                        Text("$totalUsers Nodes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                                                    }
                                                }
                                            }

                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text("Database Density Analytics", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                                                    Spacer(modifier = Modifier.height(14.dp))
                                                    
                                                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.BottomCenter) {
                                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                                            val barStep = size.width / 5
                                                            val maxVal = maxOf(allProductsCatalog.size.toFloat(), totalUsers.toFloat(), simulatedOrders.size.toFloat(), simulatedCategories.size.toFloat(), contactMessages.size.toFloat(), 1f)
                                                            
                                                            val heights = listOf(
                                                                allProductsCatalog.size.toFloat() / maxVal,
                                                                totalUsers.toFloat() / maxVal,
                                                                simulatedOrders.size.toFloat() / maxVal,
                                                                simulatedCategories.size.toFloat() / maxVal,
                                                                contactMessages.size.toFloat() / maxVal
                                                            )
                                                            
                                                            heights.forEachIndexed { idx, pct ->
                                                                val barH = pct * size.height * 0.85f
                                                                val x = idx * barStep + (barStep * 0.2f)
                                                                val w = barStep * 0.6f
                                                                val y = size.height - barH
                                                                
                                                                drawRect(
                                                                    brush = Brush.verticalGradient(listOf(VarnikaAccentSage, VarnikaSecondaryBg)),
                                                                    topLeft = androidx.compose.ui.geometry.Offset(x, y),
                                                                    size = androidx.compose.ui.geometry.Size(w, barH)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                        Text("Prods", fontSize = 9.sp, color = VarnikaTextOffWhite)
                                                        Text("Users", fontSize = 9.sp, color = VarnikaTextOffWhite)
                                                        Text("Orders", fontSize = 9.sp, color = VarnikaTextOffWhite)
                                                        Text("Cats", fontSize = 9.sp, color = VarnikaTextOffWhite)
                                                        Text("Msgs", fontSize = 9.sp, color = VarnikaTextOffWhite)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }


                    }
                }
            }
        }

        // --- Bottom Sheet Style Shopping Cart Overlay Drawer ---
        if (activeCheckoutAnimating) {
            val subTotal = cartState.sumOf { it.product.price * it.quantity }
            val gstTax = (subTotal * 0.18).toInt()
            val grandTotal = subTotal + gstTax

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable { activeCheckoutAnimating = false }
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Your Boutique Cart", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                            IconButton(onClick = { activeCheckoutAnimating = false }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = VarnikaTextMuted)
                            }
                        }

                        Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 12.dp))

                        // Cart Items scroll rows
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            cartState.forEach { cartItem ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cartItem.product.name, fontSize = 13.sp, color = VarnikaTextOffWhite, fontWeight = FontWeight.Bold)
                                        Text("₹${cartItem.product.price} each", fontSize = 11.sp, color = VarnikaTextMuted)
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Minus Button
                                        IconButton(
                                            onClick = {
                                                if (cartItem.quantity > 1) {
                                                    cartItem.quantity -= 1
                                                } else {
                                                    cartState.remove(cartItem)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp).background(VarnikaPrimaryBg, CircleShape)
                                        ) {
                                            Text("-", color = VarnikaTextOffWhite, fontSize = 14.sp)
                                        }

                                        Text("${cartItem.quantity}", color = VarnikaTextOffWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                                        // Plus Button
                                        IconButton(
                                            onClick = { cartItem.quantity += 1 },
                                            modifier = Modifier.size(28.dp).background(VarnikaPrimaryBg, CircleShape)
                                        ) {
                                            Text("+", color = VarnikaTextOffWhite, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Divider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 12.dp))

                        // Dynamic Order Summary computations
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", fontSize = 13.sp, color = VarnikaTextMuted)
                            Text("₹$subTotal", fontSize = 13.sp, color = VarnikaTextOffWhite)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GST Service Tax (18%)", fontSize = 13.sp, color = VarnikaTextMuted)
                            Text("₹$gstTax", fontSize = 13.sp, color = VarnikaTextOffWhite)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Grand Total", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentCream)
                            Text("₹$grandTotal", fontSize = 16.sp, fontWeight = FontWeight.Black, color = VarnikaAccentSage)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    onShowSnackbar("Sovereign checkout executed. Placing your bespoke order...")
                                    delay(1500)
                                    cartState.clear()
                                    activeCheckoutAnimating = false
                                    onShowSnackbar("Checkout Success! Your premium space transformation layout is locked in!")
                                    Unit
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VarnikaAccentSage, contentColor = VarnikaPrimaryBg),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Simulate Complete Checkout", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VarnikaTextMuted.copy(alpha = 0.5f),
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = VarnikaAccentCream,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            fontSize = 13.sp,
            color = VarnikaTextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

object VarnikaBackendRepo {
    val packageJson = """
{
  "name": "varnika-rest-backend",
  "version": "1.0.0",
  "description": "Production-ready REST API Backend for Varnika Interior AI Studio",
  "main": "server.js",
  "scripts": {
    "start": "node server.js",
    "dev": "nodemon server.js"
  },
  "dependencies": {
    "bcryptjs": "^2.4.3",
    "cors": "^2.8.5",
    "dotenv": "^16.0.3",
    "express": "^4.18.2",
    "jsonwebtoken": "^9.0.0",
    "mongoose": "^7.0.3"
  }
}
    """.trimIndent()

    val serverJs = """
/**
 * Varnika Studio - AI Room Design and Interior Shopping Platform.
 * Production-ready Express.js & MongoDB REST API Server.
 */
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
require('dotenv').config();

const apiRoutes = require('./routes/api');

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware Stack
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Global Logging Middleware
app.use((req, res, next) => {
  console.log(`[VARNIKA-API] ${'$'}{req.method} ${'$'}{req.path} - ${'$'}{new Date().toISOString()}`);
  next();
});

// App Base Route
app.get('/', (req, res) => {
  res.status(200).json({ 
    success: true, 
    message: "Welcome to Varnika API Core Portal",
    version: "1.0.4",
    status: "Healthy"
  });
});

// Register API Routes Router
app.use('/api', apiRoutes);

// Database Pool Connection & Server Init
const MONGO_URI = process.env.MONGODB_URI || "mongodb+srv://varnika-production-db:secure_pass@cluster.mongodb.net/varnika?retryWrites=true&w=majority";

mongoose.connect(MONGO_URI, {
  useNewUrlParser: true,
  useUnifiedTopology: true
})
.then(() => {
  console.log("✔ Safe connection established with MongoDB Cluster Instance.");
  app.listen(PORT, () => {
    console.log(`🚀 Varnika Express Server listening on http://localhost:${'$'}{PORT}`);
  });
})
.catch((err) => {
  console.error("❌ MongoDB Connectivity Fatal Failure: ", err.message);
  process.exit(1);
});
    """.trimIndent()

    val userModel = """
const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');

const UserSchema = new mongoose.Schema({
  name: {
    type: String,
    required: [true, 'Please provide name.'],
    trim: true,
    maxlength: 50
  },
  email: {
    type: String,
    required: [true, 'Please provide email.'],
    unique: true,
    trim: true,
    lowercase: true,
    match: [
      /^\w+([\.-]?\w+)*@\w+([\.-]?\w+)*(\.\w{2,3})+$/,
      'Please fill a valid email address.'
    ]
  },
  password: {
    type: String,
    required: [true, 'Please provide secure password.'],
    minlength: 6,
    select: false
  },
  role: {
    type: String,
    enum: ['User', 'Admin'],
    default: 'User'
  },
  createdAt: {
    type: Date,
    default: Date.now
  }
});

// Auto Salt-Hash password hook before commit
UserSchema.pre('save', async function (next) {
  if (!this.isModified('password')) return next();
  const salt = await bcrypt.genSalt(12);
  this.password = await bcrypt.hash(this.password, salt);
  next();
});

// Utility comparison method
UserSchema.methods.matchPassword = async function (enteredPassword) {
  return await bcrypt.compare(enteredPassword, this.password);
};

module.exports = mongoose.model('User', UserSchema);
    """.trimIndent()

    val productModel = """
const mongoose = require('mongoose');

const ProductSchema = new mongoose.Schema({
  name: {
    type: String,
    required: [true, 'Artifact label name required'],
    trim: true
  },
  category: {
    type: String,
    required: [true, 'Display category division required'],
    enum: ['Furniture', 'Decor', 'Lighting', 'Paintings', 'Storage']
  },
  price: {
    type: Number,
    required: [true, 'Valid listing price amount is required'],
    min: 0
  },
  style: {
    type: String,
    required: [true, 'Interior archetype (Scandinavian, Modern, Minimalist, Luxury) required'],
    default: 'Modern'
  },
  matchPercent: {
    type: Number,
    default: 90
  },
  whyRecommended: {
    type: String,
    trim: true
  },
  description: {
    type: String,
    trim: true
  },
  colorAccent: {
    type: String,
    default: '#C9D8A8'
  },
  inStock: {
    type: Boolean,
    default: true
  }
}, { timestamps: true });

module.exports = mongoose.model('Product', ProductSchema);
    """.trimIndent()

    val orderModel = """
const mongoose = require('mongoose');

const OrderItemSchema = new mongoose.Schema({
  product: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'Product',
    required: true
  },
  quantity: {
    type: Number,
    required: true,
    min: [1, 'Quantity cannot be less than 1.']
  },
  price: {
    type: Number,
    required: true
  }
});

const OrderSchema = new mongoose.Schema({
  user: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  email: {
    type: String,
    required: true
  },
  items: [OrderItemSchema],
  subTotal: {
    type: Number,
    required: true
  },
  gstTax: {
    type: Number,
    required: true
  },
  grandTotal: {
    type: Number,
    required: true
  },
  status: {
    type: String,
    enum: ['Processing', 'Shipped', 'Delivered', 'Canceled'],
    default: 'Processing'
  },
  shippingAddress: {
    type: String,
    default: 'Bespoke delivery coordinated via email'
  }
}, { timestamps: true });

module.exports = mongoose.model('Order', OrderSchema);
    """.trimIndent()

    val roomModel = """
const mongoose = require('mongoose');

const RoomUploadSchema = new mongoose.Schema({
  user: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  roomType: {
    type: String,
    required: true,
    enum: ['Bedroom', 'Study Room', 'Office', 'Living Room']
  },
  selectedStyle: {
    type: String,
    required: true
  },
  imageUrl: {
    type: String,
    required: true
  },
  scanningMetadata: {
    score: { type: Number, default: 85 },
    detectedWallColor: { type: String, default: "Sandstone Beige" },
    lightingScore: { type: String, default: "Well Lit - Soft Indirect Daylight" },
    emptySpaceRatio: { type: String, default: "Medium Opportunity" },
    furnitureMatchesFound: { type: [String], default: [] }
  }
}, { timestamps: true });

module.exports = mongoose.model('RoomUpload', RoomUploadSchema);
    """.trimIndent()

    val authController = """
const User = require('../models/User');
const jwt = require('jsonwebtoken');

// Token generation helper
const signToken = (id) => {
  return jwt.sign({ id }, process.env.JWT_SECRET || 'varnika_exclusive_token_key_jwt', {
    expiresIn: '30d'
  });
};

exports.register = async (req, res) => {
  try {
    const { name, email, password, role } = req.body;
    
    // Check if user already exists
    const userExists = await User.findOne({ email });
    if (userExists) {
      return res.status(400).json({ success: false, message: 'Email already registered.' });
    }

    const user = await User.create({ name, email, password, role });
    const token = signToken(user._id);

    res.status(201).json({
      success: true,
      token,
      user: { id: user._id, name: user.name, email: user.email, role: user.role }
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ success: false, message: 'Provide email and password.' });
    }

    const user = await User.findOne({ email }).select('+password');
    if (!user || !(await user.matchPassword(password))) {
      return res.status(401).json({ success: false, message: 'Invalid credentials.' });
    }

    const token = signToken(user._id);
    res.status(200).json({
      success: true,
      token,
      user: { id: user._id, name: user.name, email: user.email, role: user.role }
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};
    """.trimIndent()

    val productController = """
const Product = require('../models/Product');

exports.getProducts = async (req, res) => {
  try {
    const { category, style, maxPrice } = req.query;
    let query = {};
    
    if (category) query.category = category;
    if (style) query.style = style;
    if (maxPrice) query.price = { ${'$'}lte: Number(maxPrice) };

    const products = await Product.find(query);
    res.status(200).json({ success: true, count: products.length, products });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};

exports.createProduct = async (req, res) => {
  try {
    const product = await Product.create(req.body);
    res.status(201).json({ success: true, product });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
};

exports.deleteProduct = async (req, res) => {
  try {
    const product = await Product.findByIdAndDelete(req.params.id);
    if (!product) return res.status(404).json({ success: false, message: 'Product not found' });
    res.status(200).json({ success: true, message: 'Product removed' });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};
    """.trimIndent()

    val orderController = """
const Order = require('../models/Order');

exports.createOrder = async (req, res) => {
  try {
    const { items, subTotal, gstTax, grandTotal } = req.body;
    
    const order = await Order.create({
      user: req.user.id,
      email: req.user.email,
      items,
      subTotal,
      gstTax,
      grandTotal
    });

    res.status(201).json({ success: true, order });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
};

exports.getOrders = async (req, res) => {
  try {
    const query = req.user.role === 'Admin' ? {} : { user: req.user.id };
    const orders = await Order.find(query).sort({ createdAt: -1 });
    res.status(200).json({ success: true, count: orders.length, orders });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};

exports.updateOrderStatus = async (req, res) => {
  try {
    const { status } = req.body;
    const order = await Order.findByIdAndUpdate(req.params.id, { status }, { new: true });
    if (!order) return res.status(404).json({ success: false, message: 'Order not found' });
    res.status(200).json({ success: true, order });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};
    """.trimIndent()

    val roomController = """
const RoomUpload = require('../models/RoomUpload');

exports.uploadRoom = async (req, res) => {
  try {
    const { roomType, selectedStyle, imageUrl, scanningMetadata } = req.body;
    
    const room = await RoomUpload.create({
      user: req.user.id,
      roomType,
      selectedStyle,
      imageUrl,
      scanningMetadata
    });

    res.status(201).json({ success: true, room });
  } catch (error) {
    res.status(400).json({ success: false, message: error.message });
  }
};

exports.getRooms = async (req, res) => {
  try {
    const rooms = await RoomUpload.find({ user: req.user.id }).sort({ createdAt: -1 });
    res.status(200).json({ success: true, count: rooms.length, rooms });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
};
    """.trimIndent()

    val authMiddleware = """
const jwt = require('jsonwebtoken');
const User = require('../models/User');

exports.protect = async (req, res, next) => {
  try {
    let token;
    if (req.headers.authorization && req.headers.authorization.startsWith('Bearer')) {
      token = req.headers.authorization.split(' ')[1];
    }

    if (!token) {
      return res.status(401).json({ success: false, message: 'Access denied. Please authenticate.' });
    }

    const decoded = jwt.verify(token, process.env.JWT_SECRET || 'varnika_exclusive_token_key_jwt');
    const user = await User.findById(decoded.id);
    
    if (!user) {
      return res.status(401).json({ success: false, message: 'Security signature invalid. Re-authenticate.' });
    }

    req.user = user;
    next();
  } catch (error) {
    res.status(401).json({ success: false, message: 'Authentication verification mismatch.' });
  }
};

exports.authorize = (...roles) => {
  return (req, res, next) => {
    if (!roles.includes(req.user.role)) {
      return res.status(403).json({ 
        success: false, 
        message: `Role ${'$'}{req.user.role} unauthorized to perform administrative task.` 
      });
    }
    next();
  };
};
    """.trimIndent()

    val routesApi = """
const express = require('express');
const router = express.Router();

const auth = require('../controllers/authController');
const products = require('../controllers/productController');
const orders = require('../controllers/orderController');
const rooms = require('../controllers/roomController');

const { protect, authorize } = require('../middleware/authMiddleware');

// Authentication Endpoints
router.post('/auth/register', auth.register);
router.post('/auth/login', auth.login);

// Product Catalog Endpoints
router.get('/products', products.getProducts);
router.post('/products', protect, authorize('Admin'), products.createProduct);
router.delete('/products/:id', protect, authorize('Admin'), products.deleteProduct);

// Shopping Order placement Endpoints
router.post('/orders', protect, orders.createOrder);
router.get('/orders', protect, orders.getOrders);
router.put('/orders/:id', protect, authorize('Admin'), orders.updateOrderStatus);

// Room Design Sandbox Upload endpoints
router.post('/rooms', protect, rooms.uploadRoom);
router.get('/rooms', protect, rooms.getRooms);

module.exports = router;
    """.trimIndent()
}
