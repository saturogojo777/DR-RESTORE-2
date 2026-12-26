package com.drrestore.app.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    onNotice: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val item = remember(itemId) { ScanStore.recoveredById(itemId) }
    if (item == null) {
        MissingFile(onBack)
        return
    }

    val scanned = remember(itemId) { ScanStore.byId(itemId) }
    val file = scanned?.file

    var showInfo by remember { mutableStateOf(false) }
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
                onClick = { showInfo = !showInfo },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Outlined.Info, contentDescription = "File info")
            }
        }

        if (showInfo) {
            Surface(
                color = SurfaceContainerDark,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(
                    Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Location: ${item.pathLabel}", style = MaterialTheme.typography.bodyMedium)
                    Text("Modified: ${item.dateLabel}", style = MaterialTheme.typography.bodyMedium)
                    Text("Size: ${item.sizeLabel}", style = MaterialTheme.typography.bodyMedium)
                    RecoverBadges(item.confidence, item.source)
                }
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
            if (file != null) {
                LocalMediaContent(file, item.isVideo, item.name, scale, offset)
            } else {
                UnavailableNote("This file is no longer on the device.")
            }

            // Pinch hint chip (images only; videos use their own controls)
            if (scale == 1f && file != null && !item.isVideo) {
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
                    onClick = {
                        if (file != null) shareFile(context, file, item.isVideo)
                        else onNotice("This file is no longer on the device.")
                    },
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

@Composable
private fun LocalMediaContent(
    file: File,
    isVideo: Boolean,
    name: String,
    scale: Float,
    offset: Offset
) {
    if (isVideo) {
        var failed by remember(file.path) { mutableStateOf(false) }
        if (failed) {
            UnavailableNote("This video can't be played. The file may be partial or damaged.")
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val controller = MediaController(ctx)
                        controller.setAnchorView(this)
                        setMediaController(controller)
                        setOnErrorListener { _, _, _ ->
                            failed = true
                            true
                        }
                        setVideoPath(file.absolutePath)
                    }
                },
                onRelease = { it.stopPlayback() }
            )
        }
    } else {
        var decoded by remember(file.path) { mutableStateOf<ImageBitmap?>(null) }
        var done by remember(file.path) { mutableStateOf(false) }
        LaunchedEffect(file.path) {
            decoded = withContext(Dispatchers.IO) { decodeSampled(file) }
            done = true
        }
        when {
            !done -> CircularProgressIndicator(color = PrimaryMint)
            decoded == null -> UnavailableNote(
                "Preview isn't available for this file. It may be partial or only a thumbnail."
            )
            else -> Image(
                bitmap = decoded!!,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )
        }
    }
}

@Composable
private fun UnavailableNote(text: String) {
    Text(
        text,
        color = OnSurfaceMuted,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(24.dp)
    )
}

/** Decodes at most ~2048 px on the long side so large photos do not run out of memory. */
private fun decodeSampled(file: File, maxDim: Int = 2048): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
}

/** Opens the system share sheet with a content:// URI from FileProvider. */
private fun shareFile(context: Context, file: File, isVideo: Boolean) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = if (isVideo) "video/*" else "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share file"))
    } catch (e: Exception) {
        Toast.makeText(context, "This file can't be shared", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun MissingFile(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("This item is no longer available.", style = MaterialTheme.typography.titleMedium)
        Text(
            "Run a new scan to refresh the results.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted
        )
        OutlinedButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
            Text("Back", color = PrimaryMint)
        }
    }
}
