package com.app.chatapp.features.chatlist.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.chatapp.core.designsystem.ChatAppTheme
import com.app.chatapp.core.utils.SampleData
import com.app.chatapp.domain.model.Chat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedScreen(
    onBackClick: () -> Unit = {},
    onChatClick: (Chat) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Archived") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        val archivedChats = SampleData.chats.filter { it.isArchived }
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(archivedChats) { chat ->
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

@Preview(showBackground = true)
@Composable
fun ArchivedScreenPreview() {
    ChatAppTheme {
        ArchivedScreen()
    }
}
