package com.app.chatapp.features.chatlist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.chatapp.core.designsystem.components.UserIcon
import com.app.chatapp.core.utils.SampleData
import com.app.chatapp.domain.model.Chat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    viewModel: ChatListViewModel,
    onChatClick: (Chat) -> Unit = {},
    onArchivedClick: () -> Unit = {},
    onSearchClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var profileMenuExpanded by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chats", "Queries", "Resolved")

    Scaffold(
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Re-adding the Search and Profile action buttons in a custom row since TopAppBar is gone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Messages", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    Box {
                        IconButton(onClick = { profileMenuExpanded = true }) {
                            UserIcon(
                                imageUrl = SampleData.currentUser.profileImageUrl,
                                size = 32
                            )
                        }
                        ProfileDropdownMenu(
                            expanded = profileMenuExpanded,
                            onDismiss = { profileMenuExpanded = false }
                        )
                    }
                }
            }

            SecondaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                divider = { HorizontalDivider(thickness = 0.5.dp) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            when (val state = uiState) {
                is ChatListUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is ChatListUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { /* retry logic could go here */ }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                is ChatListUiState.Success -> {
                    val allChats = state.chats
                    val normalChats = allChats.filter { !it.isQuery && !it.isArchived }
                    val activeQueries = allChats.filter { it.isQuery && it.isOutgoing }
                    val resolvedQueries = allChats.filter { it.isQuery && !it.isOutgoing && it.messageCount > 1 }
                    
                    val displayChats = when (selectedTabIndex) {
                        0 -> normalChats
                        1 -> activeQueries
                        2 -> resolvedQueries
                        else -> normalChats
                    }

                    if (displayChats.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No messages found", style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                val headerTitle = when (selectedTabIndex) {
                                    0 -> "Chats"
                                    1 -> "Active Queries"
                                    2 -> "Resolved Queries"
                                    else -> ""
                                }
                                Text(
                                    text = headerTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            if (selectedTabIndex == 0) {
                                item {
                                    ArchivedEntry(onClick = onArchivedClick, chats = allChats)
                                }
                            }
                            
                            items(displayChats) { chat ->
                                ChatItem(
                                    chat = chat,
                                    onClick = { onChatClick(chat) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 84.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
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
fun ArchivedEntry(onClick: () -> Unit, chats: List<Chat>) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Archive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Archived",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            val archivedCount = chats.count { it.isArchived }
            if (archivedCount > 0) {
                Text(
                    text = archivedCount.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ProfileDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.width(280.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UserIcon(
                imageUrl = SampleData.currentUser.profileImageUrl,
                size = 72
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = SampleData.currentUser.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = SampleData.userPhrase,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Profile") },
            onClick = { onDismiss() }
        )
        DropdownMenuItem(
            text = { Text("Settings") },
            onClick = { onDismiss() }
        )
        DropdownMenuItem(
            text = { Text("Logout") },
            onClick = { onDismiss() }
        )
    }
}
