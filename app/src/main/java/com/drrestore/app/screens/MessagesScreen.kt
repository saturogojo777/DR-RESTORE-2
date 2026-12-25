package com.drrestore.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.data.DemoData
import com.drrestore.app.data.ObservedStore
import com.drrestore.app.permissions.AccessStatus
import androidx.compose.ui.platform.LocalContext
import com.drrestore.app.data.DemoState
import com.drrestore.app.data.ObservedMessage
import com.drrestore.app.ui.components.DemoDataChip
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.components.RecoveryMessageState
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryContainerDark
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer

/**
 * 10 Recovered messages — chat-like list of observed WhatsApp notifications
 * with truthful notification provenance and Deleted (removal heuristic) chip.
 */
@Composable
fun MessagesScreen(
    onBack: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    val context = LocalContext.current
    val listenerOn = AccessStatus.hasNotificationListener(context)
    val threads = if (DemoState.emptyLists) emptyList() else ObservedStore.threadsFor(listenerOn)
    val realData = ObservedStore.isReal(listenerOn)
    val totalMessages = threads.sumOf { it.messages.size }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Recovered messages",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onDemoNote("Demo: filter by confidence/label arrives in Phase 4") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Outlined.Sort, contentDescription = "Filter")
            }
        }

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (threads.isEmpty()) {
                // 13B — WhatsApp list-specific empty state
                item {
                    RecoveryMessageState(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "No observed messages yet",
                        body = "Only WhatsApp alerts received after you enable access " +
                            "are kept here. Older chats are never read.",
                        primaryLabel = "Check access",
                        onPrimary = onOpenSetup,
                        secondaryLabel = "How it works",
                        onSecondary = onOpenSetup
                    )
                }
                return@LazyColumn
            }

            item {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                    Row(
                        Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = OnSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Observed after setup · $totalMessages messages",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Deleted = a notification was removed*.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                            if (!realData) DemoDataChip()
                        }
                    }
                }
            }

            // Search field (visual in Phase 1)
            item {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(28.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = OnSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "Search recovered messages",
                            color = OnSurfaceMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            items(threads.size) { index ->
                val thread = threads[index]
                val last = thread.messages.last()
                ThreadCard(thread = thread, lastMessage = last) {
                    onOpenThread(thread.id)
                }
            }

            item {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                    Row(
                        Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = OnSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "*Removed from notifications can mean deleted or dismissed. " +
                                "This is not a complete chat history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadCard(
    thread: com.drrestore.app.data.MessageThread,
    lastMessage: ObservedMessage,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceContainerDark,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainerDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        thread.initials,
                        color = SecondaryLavender,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(thread.sender, style = MaterialTheme.typography.titleMedium)
                    Text(
                        lastMessage.timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted
                    )
                }
                if (lastMessage.removedFromNotifications) {
                    DeletedChip()
                }
            }
            Text(
                lastMessage.body,
                style = MaterialTheme.typography.bodyLarge
            )
            RecoverBadges(lastMessage.confidence, lastMessage.source)
        }
    }
}

@Composable
fun DeletedChip() {
    Surface(
        color = WarningContainer,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            "Deleted",
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = WarningAmber,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * 10B — message thread: local notification history, day divider, per-message
 * badges and timestamps, honest "not a full conversation" notice.
 */
@Composable
fun ThreadScreen(
    threadId: String,
    onBack: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    val thread = remember(threadId) {
        ObservedStore.threadById(threadId) ?: DemoData.threadById(threadId) ?: DemoData.threads.first()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(thread.sender, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Local notification history",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
            }
        }

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    thread.messages.firstOrNull()?.dayLabel ?: "TODAY",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    letterSpacing = 1.sp
                )
            }

            items(thread.messages.size) { index ->
                val msg = thread.messages[index]
                Surface(
                    color = if (msg.removedFromNotifications) MaterialTheme.colorScheme.primaryContainer
                    else SurfaceContainerDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (msg.removedFromNotifications) {
                            DeletedChip()
                        }
                        Text(msg.body, style = MaterialTheme.typography.bodyLarge)
                        RecoverBadges(msg.confidence, msg.source)
                        Text(
                            "${msg.timeLabel} · ${msg.note ?: "Observed notification"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted
                        )
                    }
                }
            }

            item {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                    Row(
                        Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = OnSurfaceMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Not a full WhatsApp conversation",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Only alerts observed by DR-RESTORE appear. " +
                                    "Hidden previews are never guessed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                        }
                    }
                }
            }
        }

        // Export footer
        Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "${thread.messages.size} observed messages",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Safe to export as text",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.material3.Button(
                onClick = { onDemoNote("Demo: text export arrives in Phase 4") },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Export text", fontWeight = FontWeight.SemiBold)
            }
            androidx.compose.material3.OutlinedButton(
                onClick = { onDemoNote("Demo: share sheet arrives in Phase 4") },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Text("Share", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
