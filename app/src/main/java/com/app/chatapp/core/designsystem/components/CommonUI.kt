package com.app.chatapp.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.app.chatapp.domain.model.MessageStatus

@Composable
fun MessageStatusIcon(
    status: MessageStatus,
    modifier: Modifier = Modifier
) {
    val icon = when (status) {
        MessageStatus.SENT -> Icons.Default.Done
        MessageStatus.RECEIVED, MessageStatus.SEEN -> Icons.Default.DoneAll
    }
    val tint = if (status == MessageStatus.SEEN) {
        Color(0xFF007AFF) // Blue for seen
    } else {
        LocalContentColor.current.copy(alpha = 0.6f)
    }

    Icon(
        imageVector = icon,
        contentDescription = status.name,
        modifier = modifier.size(16.dp),
        tint = tint
    )
}

@Composable
fun UserIcon(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    isGroup: Boolean = false,
    size: Int = 48
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = if (isGroup) Icons.Default.Group else Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size((size * 0.6).dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GoogleSignInButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text = "Sign in with Google")
    }
}

@Preview(showBackground = true)
@Composable
fun MessageStatusIconPreview() {
    Column {
        MessageStatusIcon(status = MessageStatus.SENT)
        MessageStatusIcon(status = MessageStatus.RECEIVED)
        MessageStatusIcon(status = MessageStatus.SEEN)
    }
}
