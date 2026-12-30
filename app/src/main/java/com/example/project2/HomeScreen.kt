package com.example.project2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    vm: LostFoundViewModel,
    onReport: (Boolean) -> Unit,
    onViewItem: (String) -> Unit,
    onNavigateToListings: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var showPostDialog by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var submittedQuery by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedLocation by remember { mutableStateOf("All") }
    var touchingMap by remember { mutableStateOf(false) }
    val locations = listOf("All") + vm.listings.map { it.location }.distinct()

    val filteredListings = vm.listings
        .search(submittedQuery)
        .filter { selectedLocation == "All" || it.location == selectedLocation }

    val handleSearch = {
        if (query.isBlank()) errorMessage = "Please enter the item to search"
        else {
            errorMessage = null
            submittedQuery = query.trim()
        }
    }

    if (showPostDialog) {
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            title = { Text("Post Ad") },
            text = { Text("What would you like to post?") },
            confirmButton = {
                Button(onClick = { showPostDialog = false; onReport(false) }) { Text("📦 Found Item") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPostDialog = false; onReport(true) }) { Text("🔎 Lost Item") }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selected = "Home",
                onHome = {},
                onListings = onNavigateToListings,
                onCommunity = onNavigateToCommunity,
                onMessages = onNavigateToMessages,
                onSettings = onNavigateToSettings
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .statusBarsPadding()          // padding dalam background → warna penuh ke atas
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "FindIt : Lost & Found",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hi, ${vm.userName}!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            "Find what you lost or help others find theirs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                    OutlinedButton(
                        onClick = { showPostDialog = true },
                        shape = MaterialTheme.shapes.extraLarge,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("+  Post Ad", fontWeight = FontWeight.Bold)
                    }
                }
            }


            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState(), enabled = !touchingMap)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            errorMessage = null
                            if (it.isEmpty()) submittedQuery = ""
                        },
                        placeholder = { Text("Search items...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        isError = errorMessage != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { handleSearch() }),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { handleSearch() },
                        modifier = Modifier.height(48.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Search")
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))   // ← dari 8.dp → 6.dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    locations.forEach { loc ->
                        val selected = loc == selectedLocation
                        Surface(
                            onClick = { selectedLocation = loc },
                            shape = MaterialTheme.shapes.extraLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                loc,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                NearbyMapCard(
                    listings = filteredListings,
                    reports = vm.myReports,
                    onViewItem = onViewItem,
                    onPostAd = { showPostDialog = true },
                    onMapTouch = { touchingMap = it }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("All Listings", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))

                if (filteredListings.isEmpty()) {
                    Text(
                        "No items found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                filteredListings.forEach { item ->
                    ListingItem(
                        item,
                        vm.claimedMap[item.id] ?: false,
                        { checked -> vm.setClaimed(item.id, checked) },
                        { onViewItem(item.id) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}