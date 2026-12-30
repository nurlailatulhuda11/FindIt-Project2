package com.example.project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BrowseScreen(
    vm: LostFoundViewModel,
    onViewItem: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateToListings: () -> Unit = {},
    onNavigateToCommunity: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val shown = vm.listings.search(query)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selected = "Browse",
                onHome = onNavigateHome,
                onListings = onNavigateToListings,
                onCommunity = onNavigateToCommunity,
                onMessages = onNavigateToMessages,
                onSettings = onNavigateToSettings
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Browse Items", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search items...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (shown.isEmpty()) {
                Text("No items found.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shown.forEach { item ->
                    ListingItem(item, vm.claimedMap[item.id] ?: false, { checked -> vm.setClaimed(item.id, checked) }, { onViewItem(item.id) })
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}