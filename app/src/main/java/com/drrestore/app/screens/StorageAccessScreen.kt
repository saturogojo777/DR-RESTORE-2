package com.drrestore.app.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.permissions.AccessLevel
import com.drrestore.app.permissions.AccessStatus
import com.drrestore.app.permissions.ScopeStore
import com.drrestore.app.permissions.rememberAccessSnapshot
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.WarningAmber as WarningTint
import com.drrestore.app.ui.theme.WarningContainer

/**
 * 03 All files access — grant / skip.
 *
 * Real behaviour (Phase 2):
 *  - Status is read from the system on every resume (see rememberAccessSnapshot).
 *  - "Open All files access" launches the real Android 11+ special-access page.
 *  - Photos & videos use the runtime media permission (READ_MEDIA_* on 13+).
 *  - Folders and photos can be picked with system pickers (limited path).
 *  - Skip is always available; nothing is granted automatically.
 */
@Composable
fun StorageAccessScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    val context = LocalContext.current
    val accessState = rememberAccessSnapshot()
    val access = accessState.value
    val level = access.level

    var mediaAttempted by rememberSaveable { mutableStateOf(false) }
    var folders by remember { mutableStateOf(ScopeStore.folders(context)) }

    val mediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        mediaAttempted = true
        accessState.value = AccessStatus.read(context)
    }

    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { uris ->
        if (uris.isNotEmpty()) ScopeStore.recordMediaPicks(uris.size)
    }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            if (ScopeStore.addFolder(context, uri)) {
                folders = ScopeStore.folders(context)
            } else {
                onDemoNote("This folder can't be kept with persistent access. Try another folder.")
            }
        }
    }

    val specialLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        "Open All files access"
    } else {
        "Open app permissions"
    }

    val heroIcon = if (level == AccessLevel.FULL) Icons.Outlined.CheckCircle
    else Icons.Outlined.FileDownload
    val heroTitle = when (level) {
        AccessLevel.FULL -> "All files access on"
        AccessLevel.MEDIA -> "Photos & videos only"
        AccessLevel.NONE -> "All files access"
    }
    val heroBody = when (level) {
        AccessLevel.FULL -> "Readable shared-storage scanning is available. " +
            "Android provider restrictions still apply."
        AccessLevel.MEDIA -> "Scanning can read photos and videos. " +
            "Full shared-storage scanning needs All files access."
        AccessLevel.NONE -> "Find readable hidden files and caches in shared storage. " +
            "Nothing is granted until you choose it."
    }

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
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Storage access",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            Box(
                Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    heroIcon,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                heroTitle,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                heroBody,
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center
            )

            // Live status from the system, not demo state.
            Surface(
                color = SurfaceContainerDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "CURRENT STATUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryMint,
                        letterSpacing = 1.sp
                    )
                    StatusLine(
                        label = "All files access",
                        ok = access.allFiles,
                        value = when {
                            access.allFiles -> "Granted"
                            !AccessStatus.allFilesSupported -> "Not used in this edition"
                            else -> "Not granted"
                        }
                    )
                    StatusLine(
                        label = "Photos & videos",
                        ok = access.mediaRead,
                        value = if (access.mediaRead) "Granted" else "Not granted"
                    )
                    StatusLine(
                        label = "Folders you picked",
                        ok = folders.isNotEmpty(),
                        value = if (folders.isEmpty()) "None" else "${folders.size} kept"
                    )
                    folders.forEach { uri ->
                        Row(
                            Modifier.padding(start = 36.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Folder,
                                contentDescription = null,
                                tint = OnSurfaceMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                ScopeStore.folderLabel(uri),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceMuted
                            )
                        }
                    }
                    StatusLine(
                        label = "Photos picked this session",
                        ok = ScopeStore.sessionPickedMedia > 0,
                        value = ScopeStore.sessionPickedMedia.toString()
                    )
                }
            }

            if (mediaAttempted && level == AccessLevel.NONE) {
                InfoCard(
                    icon = Icons.Outlined.WarningAmber,
                    iconTint = WarningTint,
                    container = WarningContainer,
                    title = "Access wasn't allowed",
                    body = "Denied is not an app failure. You can try again, " +
                        "pick photos or folders, or continue."
                )
            }

            if (level == AccessLevel.NONE) {
                InfoCard(
                    icon = Icons.Outlined.CheckCircle,
                    iconTint = PrimaryMint,
                    container = PrimaryContainerDark,
                    title = "Private data stays private",
                    body = "App-private folders and secure storage remain blocked."
                )
                InfoCard(
                    icon = Icons.Outlined.Info,
                    iconTint = OnSurfaceMuted,
                    container = SurfaceContainerDark,
                    title = "Full access is optional",
                    body = "Without it, use Android's photo picker or folder picker."
                )
            }

            Spacer(Modifier.height(8.dp))

            if (!access.allFiles && AccessStatus.allFilesSupported) {
                Button(
                    onClick = {
                        val opened = AccessStatus.open(context, AccessStatus.allFilesIntent(context))
                        if (!opened) onDemoNote("Couldn't open Settings on this device.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryMint,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(specialLabel, fontWeight = FontWeight.SemiBold)
                }
            }

            if (!access.mediaRead) {
                OutlinedButton(
                    onClick = { mediaLauncher.launch(AccessStatus.mediaPermissions()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Allow photos & videos")
                }
            }

            OutlinedButton(
                onClick = {
                    photoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pick photos & videos")
            }

            OutlinedButton(
                onClick = { folderLauncher.launch(null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pick a folder")
            }

            if (level != AccessLevel.NONE || folders.isNotEmpty() || ScopeStore.sessionPickedMedia > 0) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryMint,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            } else {
                TextButton(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        "→  Skip for now",
                        color = PrimaryMint,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = OnSurfaceMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "No root · No uploads · Change anytime in Settings",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatusLine(label: String, ok: Boolean, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (ok) PrimaryMint else OnSurfaceMuted,
            modifier = Modifier.size(20.dp)
        )
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (ok) PrimaryMint else OnSurfaceMuted,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    iconTint: Color,
    container: Color,
    title: String,
    body: String
) {
    Surface(color = container, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(body, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
            }
        }
    }
}
