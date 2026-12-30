package com.example.project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommunityScreen(
    vm: LostFoundViewModel,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateToListings: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onViewPost: (CommunityPost) -> Unit = {}
) {
    LaunchedEffect(Unit) { vm.observeCommunity() }

    BackScaffold(
        title = "Community Board",
        onBack = onBack,
        bottomBar = {
            BottomNavBar(
                selected = "Community",
                onHome = onNavigateHome,
                onListings = onNavigateToListings,
                onMessages = onNavigateToMessages,
                onSettings = onNavigateToSettings
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Items shared by other users. Data is stored in Firebase Firestore and updates live.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            vm.communityError?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(err, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                        TextButton(onClick = { vm.observeCommunity() }) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (vm.communityPosts.isEmpty() && vm.communityError == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No community posts yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tap \"Community\" on one of your listings to post it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                return@Column
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(vm.communityPosts, key = { it.id }) { post ->
                    CommunityPostCard(post, onClick = { onViewPost(post) })
                }
            }
        }
    }
}

@Composable
private fun CommunityPostCard(post: CommunityPost, onClick: () -> Unit) {
    val dateLabel = remember(post.createdAt) {
        if (post.createdAt <= 0L) "unknown"
        else SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(post.createdAt))
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(post.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(post.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            if (post.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(post.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            Text("👤 ${post.contactName}  ·  📞 ${post.contactPhone}", style = MaterialTheme.typography.labelMedium)
            Text("🕒 $dateLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}