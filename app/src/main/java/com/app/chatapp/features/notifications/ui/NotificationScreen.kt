package com.app.chatapp.features.notifications.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import com.app.chatapp.domain.model.Notification
import com.app.chatapp.domain.model.NotificationType
import java.text.SimpleDateFormat
import java.util.*

import com.app.chatapp.core.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    onBackClick: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val refreshState by viewModel.refreshState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(refreshState) {
        if (refreshState is Resource.Error) {
            snackbarHostState.showSnackbar(refreshState.message ?: "Failed to refresh notifications")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (refreshState is Resource.Loading && notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No notifications yet")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(notifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onFollowBackClick = {
                                viewModel.followBack(
                                    notification.fromUserId,
                                    notification.fromUserName,
                                    notification.fromUserImageUrl,
                                    notification.id
                                )
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onFollowBackClick: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    
    ListItem(
        headlineContent = {
            Text(
                text = when (notification.type) {
                    NotificationType.FOLLOW -> "${notification.fromUserName} started following you"
                    NotificationType.LIKE -> "${notification.fromUserName} liked your post"
                    NotificationType.COMMENT -> "${notification.fromUserName} commented on your post"
                }
            )
        },
        supportingContent = {
            Text(text = sdf.format(Date(notification.timestamp)))
        },
        leadingContent = {
            AsyncImage(
                model = notification.fromUserImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        },
        trailingContent = {
            if (notification.type == NotificationType.FOLLOW) {
                Button(
                    onClick = onFollowBackClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Follow Back", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    )
}
