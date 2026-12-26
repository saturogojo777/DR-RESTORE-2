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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.data.ObservedStore
import com.drrestore.app.restore.RestoreHistory
import com.drrestore.app.restore.toEntry
import com.drrestore.app.sms.SmsStore
import com.drrestore.app.scan.ScanStore
import com.drrestore.app.permissions.AccessLevel
import com.drrestore.app.permissions.rememberAccessSnapshot
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.components.ThumbnailBox
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SecondaryContainerDark
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import com.drrestore.app.ui.theme.WarningAmber

/**
 * 04 Home / Dashboard — four recovery tools with real status, the latest
 * restored file with both badges, bottom navigation.
 */
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onScan: () -> Unit,
    onOpenResults: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenAnalysis: (tab: String) -> Unit,
    onOpenWhatsSetup: () -> Unit,
    onOpenStorage: () -> Unit,
    onPreview: (String) -> Unit,
    onNotice: (String) -> Unit
) {
    // Real system status, re-read on every resume.
    val access = rememberAccessSnapshot().value
    val level = access.level
    val granted = level == AccessLevel.FULL

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // App identity
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text("DR-RESTORE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings")
            }
        }

        Column(Modifier.padding(horizontal = 16.dp)) {
            // Hero
            Text(
                "Find what matters.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Recover readable data on this device.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceMuted
                )
            }

            Spacer(Modifier.height(16.dp))

            // Access banner
            Surface(
                color = if (granted) PrimaryContainerDark else SurfaceContainerDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenStorage() }
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = if (granted) PrimaryMint else WarningAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            when (level) {
                                AccessLevel.FULL -> "Full access granted · Review anytime"
                                AccessLevel.MEDIA -> "Photos & videos only · Review access"
                                AccessLevel.NONE -> "Limited access · Review permissions"
                            },
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            when (level) {
                                AccessLevel.FULL -> "Readable shared storage can be scanned."
                                AccessLevel.MEDIA -> "Photos and videos can be scanned. Full scan needs All files access."
                                AccessLevel.NONE -> "Pick photos or folders, or allow access."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = OnSurfaceMuted
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // RECOVER — 2×2 cards
            Text(
                "RECOVER",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Image,
                    iconTint = PrimaryMint,
                    title = "Photo Recovery",
                    status = ScanStore.lastScanLabel()?.let { "Last scan · $it" }
                        ?: "Not scanned yet",
                    accent = if (ScanStore.hasRealScan) "${ScanStore.totalCount()} items found"
                    else "Start a readable scan",
                    onClick = onScan
                )
                ToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Sms,
                    iconTint = PrimaryMint,
                    title = "SMS Recovery",
                    status = if (SmsStore.hasImport) "Backup imported · ${SmsStore.fileName.orEmpty()}"
                    else "No backup imported",
                    accent = "Choose a backup file",
                    onClick = { onOpenAnalysis("sms") }
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Forum,
                    iconTint = SecondaryLavender,
                    title = "WhatsApp Recovery",
                    status = if (access.notificationListener) "Access enabled" else "Access not enabled",
                    accent = if (ObservedStore.totalCount() == 0) "No observed messages yet"
                    else "${ObservedStore.totalCount()} messages observed",
                    lavender = true,
                    onClick = onOpenMessages
                )
                ToolCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.FolderOpen,
                    iconTint = PrimaryMint,
                    title = "File Analysis",
                    status = "Check one file",
                    accent = "Type and completeness",
                    onClick = { onOpenAnalysis("files") }
                )
            }

            Spacer(Modifier.height(24.dp))

            // Recently recovered
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Recently recovered",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "View all",
                    color = PrimaryMint,
                    modifier = Modifier
                        .clickable { onOpenResults() }
                        .padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(10.dp))

            val lastRestore = RestoreHistory.load().firstOrNull()?.toEntry()
            if (lastRestore == null) {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        "Nothing restored yet — run a scan to see recovered files here.",
                        Modifier.padding(16.dp),
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Surface(
                    color = SurfaceContainerDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenResults() }
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.FileDownload,
                            contentDescription = null,
                            tint = PrimaryMint,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(lastRestore.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${lastRestore.sizeLabel} · ${lastRestore.whenLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                            RecoverBadges(lastRestore.confidence, lastRestore.source)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Honest-scope            Spacer(Modifier.height(24.dp))

            // Honest-scope footer note
            Surface(color = SecondaryContainerDark, shape = RoundedCornerShape(16.dp)) {
                Text(
                    "Honest scope: readable shared storage and selected backups only. " +
                        "No private-app data, no secure-folder bypass, no guaranteed " +
                        "raw recovery on non-rooted devices.",
                    Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToolCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    status: String,
    accent: String,
    lavender: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceContainerDark,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (lavender) SecondaryContainerDark else PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                status,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    accent,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (lavender) SecondaryLavender else PrimaryMint,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = OnSurfaceMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
