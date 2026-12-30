package com.example.project2

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlin.math.abs
import com.google.android.gms.maps.GoogleMapOptions


private val DEFAULT_CENTER = LatLng(2.9300, 101.7801) // UKM Bangi

private fun nearUkm(lat: Double, lng: Double) =
    abs(lat - DEFAULT_CENTER.latitude) < 0.045 && abs(lng - DEFAULT_CENTER.longitude) < 0.045


// Koordinat tempat sebenar dalam UKM Bangi
private val ukmSpots = mapOf(
    "PTSL" to LatLng(2.92579, 101.78181),
    "Pusanika" to LatLng(2.92646, 101.78128),
    "DECTAR" to LatLng(2.93064, 101.77865),
    "Masjid UKM" to LatLng(2.92923, 101.77711),
    "Kolej Keris Mas" to LatLng(2.92671, 101.78922),
    "Pusat Sukan UKM" to LatLng(2.93224, 101.78465)
)

// Lokasi yang ditaip sendiri dan tiada GPS: letak secara anggaran sekitar pusat UKM
private fun approxPosition(location: String, center: LatLng): LatLng {
    ukmSpots.entries.firstOrNull { it.key.equals(location, ignoreCase = true) }?.let { return it.value }
    val h = abs(location.hashCode())
    val span = 0.006
    return LatLng(
        center.latitude + (0.4 - ((h / 100) % 70) / 100.0) * span,
        center.longitude + ((h % 80) / 100.0 - 0.4) * span
    )
}

private val Teal = Color(0xFF0F8F8C)


private const val DARK_MAP_STYLE = """[
 {"elementType":"geometry","stylers":[{"color":"#1f3440"}]},
 {"elementType":"labels.text.fill","stylers":[{"color":"#b8c7d1"}]},
 {"elementType":"labels.text.stroke","stylers":[{"color":"#1a2a33"}]},
 {"featureType":"road","elementType":"geometry","stylers":[{"color":"#4a6272"}]},
 {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0e2233"}]},
 {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#1d4040"}]}
]"""


private fun dotIcon(color: Int, size: Int): BitmapDescriptor {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val r = size / 2f
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(r, r, r, paint)
    paint.color = color
    canvas.drawCircle(r, r, r * 0.72f, paint)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}

private data class Pin(val listing: Listing, val position: LatLng, val exact: Boolean)

@Composable
fun NearbyMapCard(
    listings: List<Listing>,
    reports: List<ReportEntity>,
    onViewItem: (String) -> Unit,
    onPostAd: () -> Unit,
    onMapTouch: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val hasPermission =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    val reportById = remember(reports) { reports.associateBy { it.id } }


    val center = DEFAULT_CENTER

    val pins = remember(listings, reportById) {
        listings.map { l ->
            val r = reportById[l.id]
            val lat = r?.latitude
            val lng = r?.longitude
            if (lat != null && lng != null && nearUkm(lat, lng)) Pin(l, LatLng(lat, lng), exact = true)
            else Pin(l, approxPosition(l.location, center), exact = false)
        }
    }
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(2.9290, 101.7832), 14.5f)
    }

    // Dicipta sekali sahaja, bukan setiap recompose
    val mapProperties = remember {
        MapProperties(mapStyleOptions = MapStyleOptions(DARK_MAP_STYLE))
    }
    val mapUiSettings = remember {
        MapUiSettings(zoomControlsEnabled = true, mapToolbarEnabled = false)
    }


    var me by remember { mutableStateOf<LatLng?>(null) }
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            me = currentLocation(context)
                ?.takeIf { nearUkm(it.first, it.second) }
                ?.let { LatLng(it.first, it.second) }
        }
    }

    val density = context.resources.displayMetrics.density

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().background(Teal).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📡 Nearby Activity", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(color = Color.White, shape = MaterialTheme.shapes.extraLarge) {
                    Text(
                        "${pins.size} items",
                        color = Teal, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(Modifier.padding(12.dp)) {
                Text("Items spotted in your area", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        // beritahu Home bila jari ada atas map, supaya page tak scroll
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    onMapTouch(event.changes.any { it.pressed })
                                }
                            }
                        }
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraState,
                        properties = mapProperties,
                        uiSettings = mapUiSettings,
                        googleMapOptionsFactory = { GoogleMapOptions().liteMode(true) }

                    ) {
                        val itemDot = remember { dotIcon(0xFFD32F2F.toInt(), (14 * density).toInt()) }
                        val myDot = remember { dotIcon(0xFF0F8F8C.toInt(), (30 * density).toInt()) }

                        pins.forEach { pin ->
                            key(pin.listing.id) {
                                Marker(
                                    state = rememberMarkerState(
                                        key = "${pin.listing.id}:${pin.position.latitude}:${pin.position.longitude}",
                                        position = pin.position
                                    ),
                                    title = pin.listing.name,
                                    snippet = pin.listing.detail + if (pin.exact) "" else " (approximate)",
                                    icon = itemDot,
                                    anchor = Offset(0.5f, 0.5f),
                                    onInfoWindowClick = { onViewItem(pin.listing.id) }
                                )
                            }
                        }

                        me?.let { position ->
                            key(position) {
                                Marker(
                                    state = rememberMarkerState(key = "me:$position", position = position),
                                    title = "You are here",
                                    icon = myDot,
                                    anchor = Offset(0.5f, 0.5f)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onPostAd,
                    color = Teal.copy(alpha = 0.12f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "📢 Post an ad to reach people near you  ›",
                        color = Teal, style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}