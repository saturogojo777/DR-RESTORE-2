package com.drrestore.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drrestore.app.permissions.AccessLevel
import com.drrestore.app.permissions.rememberAccessSnapshot
import com.drrestore.app.restore.RestoreHistory
import com.drrestore.app.restore.toEntry
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.components.RecoveryMessageState
import com.drrestore.app.ui.components.SectionLabel
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.BuildConfig
import com.drrestore.app.data.StorageUsage
import com.drrestore.app.data.formatSize
import androidx.compose.ui.platform.LocalContext

/**
 * 12 Settings — permission status, storage usage, about, privacy,
 * restore history (with its own empty state).
 */
@Composable
fun SettingsScreen(
    onOpenStorage: () -> Unit,
    onOpenWhatsSetup: () -> Unit,
    onGoRecovery: () -> Unit,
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
        Text(
            "Settings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Privacy hero card
            Surface(color = PrimaryContainerDark, shape = RoundedCornerShape(18.dp)) {
                Row(
                    Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = PrimaryMint,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Your data stays here",
                            color = PrimaryMint,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "No accounts · No analytics · No uploads",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted
                        )
                    }
                }
            }

            SectionLabel("PERMISSIONS")

            PermissionRow(
                icon = Icons.Outlined.Lock,
                title = "Storage access",
                status = when (level) {
                    AccessLevel.FULL -> "Granted · Review anytime"
                    AccessLevel.MEDIA -> "Photos & videos only"
                    AccessLevel.NONE -> "Limited · Review access"
                },
                statusColor = if (granted) PrimaryMint else WarningAmber,
                onClick = onOpenStorage
            )
            PermissionRow(
                icon = Icons.Outlined.Image,
                title = "Photos & videos",
                status = if (access.mediaRead) "Allowed · Review anytime"
                else "Not allowed · Pick items instead",
                statusColor = if (access.mediaRead) PrimaryMint else WarningAmber,
                onClick = onOpenStorage
            )
            PermissionRow(
                icon = Icons.Outlined.NotificationsNone,
                title = "Notification access",
                status = if (access.notificationListener) "Enabled · WhatsApp only"
                else "Not enabled · Set up in WhatsApp",
                statusColor = if (access.notificationListener) PrimaryMint else WarningAmber,
                onClick = onOpenWhatsSetup
            )

            SectionLabel("STORAGE")

            val context = LocalContext.current
            var usage by remember { mutableStateOf(StorageUsage.measure(context)) }
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(18.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "DR-RESTORE uses ${formatSize(usage.total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Restored copies · ${formatSize(usage.restored)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                    Text(
                        "Temporary files · ${formatSize(usage.temporary)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                    Text(
                        "Clear temporary files",
                        color = PrimaryMint,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .clickable {
                                usage = StorageUsage.clearTemporary(context)
                                onNotice("Temporary files cleared. Restored copies were kept.")
                            }
                            .padding(vertical = 14.dp)
                    )
                }
            }

            SectionLabel("RESTORE HISTORY")

            val restoreRows: List<com.drrestore.app.data.RestoredEntry> =
                RestoreHistory.load().map { it.toEntry() }
            if (restoreRows.isEmpty()) {
                // 13E — restore-history empty state
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(18.dp)) {
                    RecoveryMessageState(
                        icon = Icons.Outlined.Description,
                        title = "Nothing restored yet",
                        body = "Restored files are copied to a new destination. " +
                            "Existing files are never overwritten.",
                        primaryLabel = "Go to recovery",
                        onPrimary = onGoRecovery,
                        secondaryLabel = "How restoring works",
                        onSecondary = {
                            onNotice("Restores copy files. Originals stay untouched.")
                        }
                    )
                }
            } else {
                restoreRows.forEach { entry ->
                    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(entry.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${entry.sizeLabel} · ${entry.destination} · ${entry.whenLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                            RecoverBadges(entry.confidence, entry.source)
                            entry.hashLabel?.let {
                                Text(
                                    "Verified copy · $it",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceMuted
                                )
                            }
                        }
                    }
                }
            }

            SectionLabel("ABOUT & PRIVACY")

            PermissionRow(
                icon = Icons.Outlined.HelpOutline,
                title = "About DR-RESTORE",
                status = "Version ${BuildConfig.VERSION_NAME}",
                statusColor = OnSurfaceMuted,
                onClick = {
                    onNotice("DR-RESTORE ${BuildConfig.VERSION_NAME} · recovery runs on this device only.")
                }
            )
            PermissionRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "Privacy policy",
                status = "On-device · no uploads",
                statusColor = PrimaryMint,
                onClick = {
                    onNotice("No privacy page is linked in this build. Nothing leaves this device.")
                }
            )

            // Honest limitations footer
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(18.dp)) {
                Row(
                    Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = SecondaryLavender,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Honest scope: accessible shared-storage scanning and safe " +
                            "restore only. No private-app database access, no " +
                            "secure-folder bypass, no guaranteed raw recovery without " +
                            "root, no overwritten-file guarantees, no general " +
                            "deleted-SMS scan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceMuted
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    status: String,
    statusColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceContainerDark,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = OnSurfaceMuted,
                modifier = Modifier.size(24.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(status, style = MaterialTheme.typography.bodyMedium, color = statusColor)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = OnSurfaceMuted
            )
        }
    }
}
