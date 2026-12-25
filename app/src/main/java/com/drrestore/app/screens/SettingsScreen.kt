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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drrestore.app.data.DemoData
import com.drrestore.app.data.DemoState
import com.drrestore.app.permissions.AccessLevel
import com.drrestore.app.permissions.rememberAccessSnapshot
import com.drrestore.app.restore.RestoreHistory
import com.drrestore.app.restore.toEntry
import com.drrestore.app.ui.components.DemoDataChip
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

/**
 * 12 Settings — permission status, storage usage, about, privacy,
 * restore history (with its own empty state), plus demo-state previews.
 */
@Composable
fun SettingsScreen(
    onOpenStorage: () -> Unit,
    onOpenWhatsSetup: () -> Unit,
    onGoRecovery: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    // Real system status, re-read on every resume.
    val access = rememberAccessSnapshot().value
    val level = access.level
    val granted = level == AccessLevel.FULL
    val empty = DemoState.emptyLists

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onDemoNote("Demo: Settings is a bottom-nav root") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Settings", style = MaterialTheme.typography.titleLarge)
        }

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

            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(18.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "DR-RESTORE uses 126 MB",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        DemoDataChip()
                    }
                    LinearProgressIndicator(
                        progress = { 0.78f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PrimaryMint,
                        trackColor = SurfaceHighestDark
                    )
                    Text(
                        "Recovered 98 MB · Temporary 28 MB",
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
                                onDemoNote(
                                    "Demo: clears cache only — recovered files are never deleted"
                                )
                            }
                            .padding(vertical = 6.dp)
                    )
                }
            }

            SectionLabel("RESTORE HISTORY")

            // Real restores first. Demo rows only when no real restore exists, and they are labeled.
            val realRestores: List<com.drrestore.app.data.RestoredEntry> =
                if (empty) emptyList() else RestoreHistory.load().map { it.toEntry() }
            val restoreRows: List<com.drrestore.app.data.RestoredEntry> =
                if (empty) emptyList() else realRestores.ifEmpty { DemoData.restored }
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
                            onDemoNote("Demo: restore copies files, originals stay untouched")
                        }
                    )
                }
            } else {
                if (realRestores.isEmpty()) DemoDataChip()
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

            SectionLabel("DEMO DATA")

            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(18.dp)) {
                Column {
                    ToggleRow(
                        title = "Preview empty lists",
                        subtitle = "Shows section-13 empty states in every list",
                        checked = DemoState.emptyLists,
                        onCheckedChange = { DemoState.emptyLists = it }
                    )
                    ToggleRow(
                        title = "Preview error state",
                        subtitle = "Shows the results read-error (S02) state",
                        checked = DemoState.resultsError,
                        onCheckedChange = { DemoState.resultsError = it }
                    )
                }
            }

            SectionLabel("ABOUT & PRIVACY")

            PermissionRow(
                icon = Icons.Outlined.HelpOutline,
                title = "About DR-RESTORE",
                status = "Version 0.1.0 · UI demo build",
                statusColor = OnSurfaceMuted,
                onClick = {
                    onDemoNote(
                        "DR-RESTORE 0.1.0 — UI-first demo. Recovery engine ships in Phases 2–4."
                    )
                }
            )
            PermissionRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "Privacy policy",
                status = "On-device · no uploads",
                statusColor = PrimaryMint,
                onClick = {
                    onDemoNote("Demo: app-owned HTTPS privacy URL configures in Phase 5")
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

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                DemoDataChip()
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = PrimaryMint,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }
}
