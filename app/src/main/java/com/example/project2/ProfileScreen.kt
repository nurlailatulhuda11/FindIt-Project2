package com.example.project2

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File

private val ShareTeal = Color(0xFF00897B)
private val DeleteRed = Color(0xFFD32F2F)

private fun shareReport(context: Context, r: ReportEntity) {
    val type = r.detail.substringBefore(" –").trim()
    val place = r.detail.substringAfter("– ").trim()
    val emoji = if (type == "Lost") "🔎" else "📦"

    val text = buildString {
        appendLine("$emoji ${type.uppercase()} ITEM: ${r.name}")
        appendLine("📍 Location: $place")
        if (r.description.isNotBlank()) appendLine("📝 ${r.description}")
        appendLine("👤 Contact: ${r.contactName} (${r.contactPhone})")
        appendLine()
        append("Shared from FindIt : Lost & Found")
    }

    val photoUri = r.imagePath
        ?.let { File(it) }
        ?.takeIf { it.exists() }
        ?.let { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it) }

    val send = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_SUBJECT, "$type item: ${r.name}")
        putExtra(Intent.EXTRA_TEXT, text)
        if (photoUri != null) {
            this.type = "image/*"
            putExtra(Intent.EXTRA_STREAM, photoUri)
            clipData = ClipData.newRawUri(null, photoUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            this.type = "text/plain"
        }
    }
    context.startActivity(Intent.createChooser(send, "Share via"))
}


@Composable
private fun EditProfileDialog(vm: LostFoundViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(vm.userName) }
    var email by remember { mutableStateOf(vm.userEmail) }
    val emailOk = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Nama") }, singleLine = true,
                    isError = name.isBlank()
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Emel") }, singleLine = true,
                    isError = !emailOk
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && emailOk,
                onClick = { vm.updateProfile(name, email); onDismiss() }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun MyListingsScreen(
    vm: LostFoundViewModel,
    onBack: () -> Unit,
    onViewItem: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    var toDelete by remember { mutableStateOf<ReportEntity?>(null) }

    toDelete?.let { r ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete \"${r.name}\"?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(r); toDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel") } }
        )
    }

    BackScaffold(
        title = "My Listings",
        onBack = onBack,
        bottomBar = {
            BottomNavBar(
                selected = "My Listings",
                onHome = onNavigateHome,
                onCommunity = onNavigateToCommunity,
                onMessages = onNavigateToMessages,
                onSettings = onNavigateToSettings
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            vm.statusMessage?.let { msg ->
                val bg = when {
                    msg.startsWith("✅") -> ShareTeal
                    msg.startsWith("❌") -> DeleteRed
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val fg = if (bg == MaterialTheme.colorScheme.surfaceVariant)
                    MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                Surface(
                    color = bg, shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable { vm.clearStatus() }
                ) {
                    Text(msg, color = fg, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                }
            }

            if (vm.myReports.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("You haven't posted anything yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                return@Column
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(vm.myReports, key = { it.id }) { report ->
                    val listing = vm.findListing(report.id) ?: return@items
                    Column {
                        ListingItem(
                            listing,
                            vm.claimedMap[listing.id] ?: false,
                            { checked -> vm.setClaimed(listing.id, checked) },
                            { onViewItem(listing.id) }
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { shareReport(context, report) },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ShareTeal)
                            ) {
                                Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                            Button(
                                onClick = { vm.share(report) },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ShareTeal,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Default.Public, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Community")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { toDelete = report },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeleteRed,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

// ---------- Settings ----------

@Composable
fun SettingsScreen(
    vm: LostFoundViewModel,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateToListings: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToMessages: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }

    if (showEdit) {
        EditProfileDialog(vm, onDismiss = { showEdit = false })
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all my listings?") },
            text = { Text("All ${vm.myReports.size} of your reports and their photos will be removed. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.myReports.toList().forEach { vm.delete(it) }
                    confirmClear = false
                }) { Text("Delete all", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }

    BackScaffold(
        title = "Settings",
        onBack = onBack,
        bottomBar = {
            BottomNavBar(
                selected = "Settings",
                onHome = onNavigateHome,
                onListings = onNavigateToListings,
                onCommunity = onNavigateToCommunity,
                onMessages = onNavigateToMessages
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Profile", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(rememberVectorPainter(AvatarIcon), null, modifier = Modifier.size(56.dp).clip(CircleShape))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.userName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(vm.userEmail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                IconButton(onClick = { showEdit = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                }
            }

            HorizontalDivider()
            Text("App preferences", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onDarkModeChange(!darkMode) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Dark mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Use a dark theme across the app", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }

            HorizontalDivider()
            Text("Data", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Button(
                onClick = { confirmClear = true },
                enabled = vm.myReports.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = DeleteRed, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete all my listings")
            }

            HorizontalDivider()
            Text("About", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text("FindIt : Lost & Found", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                "Version 1.0 · Location data © OpenStreetMap contributors",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp
            )
        }
    }
}