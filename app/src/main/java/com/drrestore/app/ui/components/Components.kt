package com.drrestore.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.data.Confidence
import com.drrestore.app.data.RecoveredFile
import com.drrestore.app.data.Source
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer

// ---------------------------------------------------------------------------
// Confidence + source badges — text + icon + color, always shown together.
// ---------------------------------------------------------------------------

fun sourceIcon(source: Source): ImageVector = when (source) {
    Source.Trash -> Icons.Outlined.DeleteOutline
    Source.Hidden -> Icons.Outlined.VisibilityOff
    Source.Cache -> Icons.Outlined.Layers
    Source.Carved -> Icons.Outlined.ViewInAr
    Source.Notification -> Icons.Outlined.NotificationsNone
    Source.Backup -> Icons.Outlined.Description
    Source.Imported -> Icons.Outlined.FileUpload
    Source.Gallery -> Icons.Outlined.Image
}

private fun sourceAccent(source: Source): Color = when (source) {
    Source.Hidden, Source.Carved, Source.Notification -> SecondaryLavender
    else -> OnSurfaceMuted
}

@Composable
fun RecoveryBadge(
    text: String,
    icon: ImageVector,
    container: Color,
    foreground: Color,
    outlined: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = container,
        border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = text }
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(15.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelSmall,
                color = foreground,
                softWrap = true
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecoverBadges(
    confidence: Confidence,
    source: Source,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val cContainer: Color
    val cForeground: Color
    val cIcon: ImageVector
    when (confidence) {
        Confidence.Intact -> {
            cContainer = cs.primaryContainer
            cForeground = PrimaryMint
            cIcon = Icons.Outlined.CheckCircle
        }
        Confidence.Partial -> {
            cContainer = WarningContainer
            cForeground = WarningAmber
            cIcon = Icons.Outlined.PieChartOutline
        }
        Confidence.ThumbnailOnly -> {
            cContainer = cs.secondaryContainer
            cForeground = cs.onSecondaryContainer
            cIcon = Icons.Outlined.Image
        }
    }
    // FlowRow wraps at large font scales; neither badge is ever hidden.
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RecoveryBadge(
            text = confidence.label,
            icon = cIcon,
            container = cContainer,
            foreground = cForeground
        )
        RecoveryBadge(
            text = source.label,
            icon = sourceIcon(source),
            container = SurfaceContainerDark,
            foreground = sourceAccent(source),
            outlined = true
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = OnSurfaceMuted,
        letterSpacing = 1.sp,
        modifier = modifier.padding(vertical = 4.dp)
    )
}

// ---------------------------------------------------------------------------
// Recovered file card (thumbnail + name + metadata + both badges).
// ---------------------------------------------------------------------------

@Composable
fun ThumbnailBox(item: RecoveredFile, size: Int = 72) {
    // Real thumbnail for photos found on the device; a plain icon for videos or when
    // the file cannot be decoded (for example, a partial file).
    val bitmap: ImageBitmap? by produceState<ImageBitmap?>(initialValue = null, key1 = item.id) {
        val file = if (item.isVideo) null else com.drrestore.app.scan.ScanStore.byId(item.id)?.file
        value = if (file == null) {
            null
        } else {
            withContext(Dispatchers.IO) { ThumbnailCache.get(item.id, file) }
        }
    }
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(SurfaceHighestDark),
        contentAlignment = Alignment.Center
    ) {
        val shown = bitmap
        if (shown != null) {
            Image(
                bitmap = shown,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size.dp)
            )
        } else {
            Icon(
                if (item.isVideo) Icons.Outlined.PlayArrow else Icons.Outlined.Image,
                contentDescription = null,
                tint = OnSurfaceMuted,
                modifier = Modifier.size((size / 3).dp)
            )
        }
    }
}

@Composable
fun RecoveryItemCard(
    item: RecoveredFile,
    onClick: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onSelectedChange: ((Boolean) -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else SurfaceContainerDark
        ),
        border = if (selected) BorderStroke(1.dp, PrimaryMint) else null
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ThumbnailBox(item)
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    item.metadata,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
                RecoverBadges(item.confidence, item.source)
            }
            if (selectionMode) {
                Box(
                    Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = onSelectedChange,
                        modifier = Modifier.semantics {
                            contentDescription = "Select ${item.name}"
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Empty / loading / error states (distinct from each other).
// ---------------------------------------------------------------------------

@Composable
fun RecoveryMessageState(
    icon: ImageVector,
    title: String,
    body: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    isError: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isError) cs.errorContainer else SurfaceContainerDark
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(28.dp).size(52.dp),
                tint = if (isError) cs.error else OnSurfaceMuted
            )
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onPrimary,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isError) cs.error else PrimaryMint,
                contentColor = if (isError) cs.onError else cs.onPrimary
            )
        ) {
            Text(primaryLabel, fontWeight = FontWeight.Medium)
        }
        if (secondaryLabel != null && onSecondary != null) {
            TextButton(onClick = onSecondary, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(secondaryLabel, color = PrimaryMint)
            }
        }
    }
}

@Composable
fun RecoveryLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .semantics { contentDescription = "Loading recovery items" },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(17.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(SurfaceHighestDark)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Box(
                            Modifier
                                .width(190.dp)
                                .height(13.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(SurfaceHighestDark)
                        )
                        Box(
                            Modifier
                                .width(140.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceHighestDark)
                        )
                        Box(
                            Modifier
                                .width(170.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(SurfaceHighestDark)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SelectionActionBar(
    count: Int,
    sizeLabel: String,
    destination: String,
    onSelectAll: () -> Unit,
    onRestore: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("$count items · $sizeLabel", style = MaterialTheme.typography.titleMedium)
            Text(
                "Save to $destination as new files. Originals stay untouched.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(onClick = onSelectAll, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Select all", color = PrimaryMint)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onRestore,
                    enabled = count > 0,
                    modifier = Modifier.heightIn(min = 52.dp),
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
                    Text("Restore", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
