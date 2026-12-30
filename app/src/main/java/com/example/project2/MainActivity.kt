package com.example.project2

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project2.ui.theme.Project1Theme
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkMode by remember { mutableStateOf(systemDark) }
            Project1Theme(darkTheme = darkMode, dynamicColor = false) {
                AppNavigation(
                    darkMode = darkMode,
                    onDarkModeChange = { darkMode = it }
                )
            }
        }
    }
}

// ---------- Shapes dan ikon ----------

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

class Part(val path: String, val color: Long, val evenOdd: Boolean = false)

fun makeIcon(name: String, parts: List<Part>): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 96.dp,
        defaultHeight = 96.dp,
        viewportWidth = 48f,
        viewportHeight = 48f
    )
    parts.forEach {
        builder.addPath(
            pathData = addPathNodes(it.path),
            pathFillType = if (it.evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color(it.color))
        )
    }
    return builder.build()
}

const val ROUND_BG = "M10,0 H38 A10,10 0 0 1 48,10 V38 A10,10 0 0 1 38,48 H10 A10,10 0 0 1 0,38 V10 A10,10 0 0 1 10,0 Z"
val WalletIcon = makeIcon("wallet", listOf(Part(ROUND_BG, 0xFFFFE9C7), Part("M9,16 H39 V37 H9 Z", 0xFF6B4226), Part("M9,16 H39 V23 H9 Z", 0xFF4A2C17), Part("M33,30 m-3,0 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0", 0xFFFFD27A)))
val BottleIcon = makeIcon("bottle", listOf(Part(ROUND_BG, 0xFFD6EEF8), Part("M20,6 H28 V10 H20 Z", 0xFF00B4D8), Part("M18,10 H30 V40 Q30,43 27,43 H21 Q18,43 18,40 Z", 0xFF48CAE4), Part("M18,22 H30 V32 H18 Z", 0xFFFFFFFF)))
val CardIcon = makeIcon("card", listOf(Part(ROUND_BG, 0xFFE3F5EA), Part("M7,13 H41 V35 H7 Z", 0xFF2E9E5B), Part("M11,18 H21 V30 H11 Z", 0xFFFFFFFF), Part("M25,19 H37 V22 H25 Z", 0xFFFFFFFF), Part("M25,26 H34 V29 H25 Z", 0xFFFFFFFF)))
val KeysIcon = makeIcon("keys", listOf(Part(ROUND_BG, 0xFFFDE8E8), Part("M15,24 m-8,0 a8,8 0 1,0 16,0 a8,8 0 1,0 -16,0 M15,24 m-4,0 a4,4 0 1,0 8,0 a4,4 0 1,0 -8,0", 0xFFE0A030, true), Part("M22,22 H41 V26 H22 Z", 0xFFE0A030), Part("M34,26 H37 V32 H34 Z", 0xFFE0A030), Part("M38,26 H41 V30 H38 Z", 0xFFE0A030)))
val UmbrellaIcon = makeIcon("umbrella", listOf(Part(ROUND_BG, 0xFFE3F0FF), Part("M8,24 Q8,10 24,10 Q40,10 40,24 Q36,20 32,24 Q28,20 24,24 Q20,20 16,24 Q12,20 8,24 Z", 0xFF1E88E5), Part("M23,24 H25 V38 H23 Z", 0xFF455A64), Part("M23,36 H25 V38 Q25,42 29,42 Q33,42 33,38 H31 Q31,40 29,40 Q27,40 27,38 V36 Z", 0xFF455A64)))
val EarphonesIcon = makeIcon("earphones", listOf(Part(ROUND_BG, 0xFFF3E8FF), Part("M12,28 A12,12 0 0 1 36,28 L33,28 A9,9 0 0 0 15,28 Z", 0xFF7B1FA2), Part("M12,28 m-5,0 a5,5 0 1,0 10,0 a5,5 0 1,0 -10,0", 0xFF7B1FA2), Part("M36,28 m-5,0 a5,5 0 1,0 10,0 a5,5 0 1,0 -10,0", 0xFF7B1FA2), Part("M12,28 m-2,0 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0", 0xFFCE93D8), Part("M36,28 m-2,0 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0", 0xFFCE93D8)))
val AvatarIcon = makeIcon("avatar", listOf(Part("M0,0 H48 V48 H0 Z", 0xFFE0F2F1), Part("M24,19 m-7,0 a7,7 0 1,0 14,0 a7,7 0 1,0 -14,0", 0xFF00796B), Part("M10,48 Q10,29 24,29 Q38,29 38,48 Z", 0xFF00796B)))

val DefaultIcon = makeIcon("default", listOf(Part(ROUND_BG, 0xFFECEFF1), Part("M12,18 H36 V38 H12 Z", 0xFF90A4AE), Part("M12,18 H36 V24 H12 Z", 0xFF607D8B)))

fun iconFor(name: String): ImageVector {
    val n = name.lowercase()
    return when {
        "wallet" in n -> WalletIcon
        "bottle" in n -> BottleIcon
        "card" in n -> CardIcon
        "key" in n -> KeysIcon
        "umbrella" in n -> UmbrellaIcon
        "earphone" in n || "airpod" in n || "headphone" in n -> EarphonesIcon
        else -> DefaultIcon
    }
}

// ---------- Data ----------

const val CURRENT_USER = "Huda"
const val CURRENT_PHONE = "+60 12-345 6789"

data class Listing(
    val name: String,
    val detail: String,
    val time: String,
    val image: ImageVector,
    val contactName: String,
    val contactPhone: String,
    val description: String = "",
    val id: String = UUID.randomUUID().toString(),
    val imageUri: Uri? = null,
    val lat: Double? = null,
    val lng: Double? = null
)

val recentListings = listOf(
    Listing("Black Wallet", "Found – PTSL", "2 hours ago", WalletIcon, "Amin", "+60 12-345 6789"),
    Listing("Water Bottle", "Lost – Pusanika", "5 hours ago", BottleIcon, "Siti", "+60 19-876 5432"),
    Listing("Student Card", "Found – DECTAR", "1 day ago", CardIcon, "Huda", "+60 11-223 3445"),
    Listing("Keys", "Lost – Masjid UKM", "2 days ago", KeysIcon, "Ali", "+60 17-555 1122"),
    Listing("Blue Umbrella", "Found – Kolej Keris Mas", "3 days ago", UmbrellaIcon, "Sarah", "+60 13-999 8888"),
    Listing("Earphones", "Lost – Pusat Sukan UKM", "3 days ago", EarphonesIcon, "Daniel", "+60 16-444 7777")
)

val Listing.location: String
    get() = detail.substringAfter("– ").trim()

fun List<Listing>.search(q: String): List<Listing> =
    if (q.isBlank()) this
    else filter { it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }

// ---------- Components ----------

@Composable
fun UriImage(uri: Uri, contentDescription: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap() }
            } catch (e: Exception) {
                null
            }
        }
    }
    bitmap?.let { Image(bitmap = it, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale) }
}

@Composable
fun RowScope.TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent).clickable { onClick() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(text, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun ActionCard(modifier: Modifier, emoji: String, label: String, container: Color, content: Color, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.height(72.dp), shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = container, contentColor = content), elevation = CardDefaults.cardElevation(0.dp)) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ListingItem(item: Listing, claimed: Boolean, onClaimedChange: (Boolean) -> Unit, onView: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), MaterialTheme.shapes.large).clickable { expanded = !expanded }, shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp).animateContentSize(tween(300))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.imageUri != null) {
                    UriImage(uri = item.imageUri, contentDescription = item.name, modifier = Modifier.size(54.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
                } else {
                    Image(rememberVectorPainter(item.image), item.name, modifier = Modifier.size(54.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, textDecoration = if (claimed) TextDecoration.LineThrough else null)
                    Text(item.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("🕒 ${item.time}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(onClick = onView, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)) {
                    Text("View", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                    Checkbox(checked = claimed, onCheckedChange = onClaimedChange, modifier = Modifier.size(24.dp), colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (claimed) "Claimed ✅" else "Mark as claimed", style = MaterialTheme.typography.labelMedium, color = if (claimed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Tap 'View' to contact the finder. Verify ownership at the Lost & Found counter before claiming.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun BottomNavBar(selected: String, onHome: () -> Unit = {}, onListings: () -> Unit = {}, onCommunity: () -> Unit = {}, onMessages: () -> Unit = {}, onSettings: () -> Unit = {}) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            NavItem("🏠", "Home", selected == "Home") { onHome() }
            NavItem("📋", "My Listings", selected == "My Listings") { onListings() }
            NavItem("🌐", "Community", selected == "Community") { onCommunity() }
            NavItem("💬", "Messages", selected == "Messages") { onMessages() }
            NavItem("⚙️", "Settings", selected == "Settings") { onSettings() }
        }
    }
}

@Composable
fun NavItem(emoji: String, label: String, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Text(emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}