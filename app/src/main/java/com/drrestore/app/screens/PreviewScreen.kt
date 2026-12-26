package com.drrestore.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drrestore.app.data.DemoData
import com.drrestore.app.restore.Restorer
import com.drrestore.app.restore.RestoreOutcome
import com.drrestore.app.ui.components.RestoreProgressDialog
import com.drrestore.app.ui.components.RestoreResultDialog
import com.drrestore.app.scan.ScanStore
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import kotlin.math.roundToInt

/**
 * 07 Full-screen preview — pinch/drag zoom & pan, zoom stepper, Restore,
 * Share. Badges (confidence + source) stay visible below the image.
 */
@Composable
fun PreviewScreen(
    itemId: String,
    onBack: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val item = remember(itemId) {
        ScanStore.recoveredById(itemId) ?: DemoData.fileById(itemId) ?: DemoData.allFiles.first()
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var restoreProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var restoreOutcomes by remember { mutableStateOf<List<RestoreOutcome>?>(null) }
    restoreProgress?.let { (done, total) -> RestoreProgressDialog(done, total) }
    restoreOutcomes?.let { outcomes ->
        RestoreResultDialog(outcomes) { restoreOutcomes = null }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${item.sizeLabel} · ${if (item.isVideo) "MP4" else item.name.substringAfterLast('.').uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
            }
            IconButton(
                onClick = { onDemoNote("Demo: file details panel arrives in Phase 3") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Outlined.Info, contentDescription = "File info")
            }
        }

        // Image area with zoom / pan
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(SurfaceHighestDark)
                .pointerInput(item.id) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 5f)
                        scale = newScale
                        offset = if (newScale <= 1f) Offset.Zero
                        else (offset + pan).coerceWithinBounds(newScale)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Demo placeholder "photo": layered gradient scene.
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFBFD8E8),
                                Color(0xFF8FB8A8),
                                Color(0xFF3F6B5A)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (item.isVideo) {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.PlayArrow,
                            contentDescription = "Play preview",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            // Pinch hint chip
            if (scale == 1f) {
                Surface(
                    color = Color(0xB3101511),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ZoomIn,
                            contentDescription = null,
                            tint = PrimaryMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Pinch to zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Controls panel
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Badges — always visible in preview
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecoverBadges(item.confidence, item.source)
            }

            Text(
                "Pinch to zoom · Drag to pan",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted
            )

            // Zoom stepper
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(24.dp)) {
                Row(
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            scale = (scale - 0.25f).coerceAtLeast(1f)
                            if (scale == 1f) offset = Offset.Zero
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Zoom out")
                    }
                    Text(
                        "${(scale * 100).roundToInt()}%",
                        modifier = Modifier.width(64.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = { scale = (scale + 0.25f).coerceAtMost(5f) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Zoom in")
                    }
                }
            }

            // Restore / Share
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            restoreProgress = 0 to 1
                            val outcomes = Restorer.restoreIds(context, listOf(itemId)) { done, total ->
                                restoreProgress = done to total
                            }
                            restoreProgress = null
                            restoreOutcomes = outcomes
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryMint,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        Icons.Outlined.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Restore", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onDemoNote("Demo: system share sheet arrives in Phase 3") },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = null,
                        tint = PrimaryMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Share", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private const val DESTINATION_PIC = "Pictures / DR-RESTORE"

private fun Offset.coerceWithinBounds(scale: Float): Offset {
    // Loose bounds: allow panning while zoomed, recentre when back at 100%.
    val bound = 400f * (scale - 1f)
    return Offset(
        x.coerceIn(-bound, bound),
        y.coerceIn(-bound, bound)
    )
}
