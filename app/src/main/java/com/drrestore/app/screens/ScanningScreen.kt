package com.drrestore.app.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import kotlinx.coroutines.delay

private const val TOTAL_FILES = 1245

/**
 * 05 Scanning progress — live count, determinate progress, current path,
 * safe cancel. Demo scan completes into grouped results (Phase 3 replaces
 * the simulated ticker with a real readable-storage scanner).
 */
@Composable
fun ScanningScreen(
    onBack: () -> Unit,
    onComplete: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var found by remember { mutableIntStateOf(0) }
    var showCancel by remember { mutableStateOf(false) }
    var photos by remember { mutableIntStateOf(0) }
    var others by remember { mutableIntStateOf(0) }
    var pathIndex by remember { mutableIntStateOf(0) }

    val paths = listOf(
        "/storage/emulated/0/DCIM/Camera",
        "/storage/emulated/0/Pictures/Screenshots",
        "/storage/emulated/0/Download",
        "/storage/emulated/0/Android/media/com.whatsapp"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        label = "scanProgress"
    )

    LaunchedEffect(Unit) {
        val steps = 60
        for (i in 1..steps) {
            delay(90)
            progress = i / steps.toFloat()
            found = (TOTAL_FILES * progress).toInt()
            photos = (428 * progress).toInt()
            others = found - photos
            pathIndex = (i / 15) % paths.size
        }
        onComplete()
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
            IconButton(onClick = { showCancel = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Photo recovery", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // On-device privacy chip
            Surface(color = PrimaryContainerDark, shape = RoundedCornerShape(20.dp)) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = PrimaryMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        "On-device scan",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryMint
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Scan graphic
            Box(
                Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(SurfaceContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainerDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.FileDownload,
                        contentDescription = null,
                        tint = PrimaryMint,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Text(
                "%,d files found".format(found),
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryMint,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Found does not mean recoverable.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            // Progress label + bar
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Scanning readable shared storage",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "%d%%".format((animatedProgress * 100).toInt()),
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryMint
                )
            }
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryMint,
                trackColor = SurfaceHighestDark
            )

            Spacer(Modifier.height(8.dp))

            // Counters
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CounterCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Image,
                    value = "%,d".format(photos),
                    label = "Photos"
                )
                CounterCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Description,
                    value = "%,d".format(others),
                    label = "Other readable files"
                )
            }

            // Current path
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "NOW CHECKING",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                        letterSpacing = 1.sp
                    )
                    Text(paths[pathIndex], style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text(
                "Keep the app open. No new data is written.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showCancel = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(27.dp)
            ) {
                Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Cancel scan", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Stop this scan?") },
            text = {
                Text(
                    "Partial results verified so far will be kept. " +
                        "Incomplete progress is never shown as success."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancel = false
                        onDemoNote("Scan cancelled · verified partial results kept")
                        onBack()
                    }
                ) {
                    Text("Stop scan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancel = false }) {
                    Text("Keep scanning", color = PrimaryMint)
                }
            }
        )
    }
}

@Composable
private fun CounterCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = OnSurfaceMuted, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
        }
    }
}
