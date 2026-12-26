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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.data.Confidence
import com.drrestore.app.restore.Restorer
import com.drrestore.app.restore.RestoreOutcome
import com.drrestore.app.ui.components.RestoreProgressDialog
import com.drrestore.app.ui.components.RestoreResultDialog
import com.drrestore.app.scan.ScanStore
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.drrestore.app.data.DemoState
import com.drrestore.app.data.RecoveredFile
import com.drrestore.app.data.ResultTab
import com.drrestore.app.ui.components.DemoDataChip
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.components.RecoveryItemCard
import com.drrestore.app.ui.components.RecoveryLoadingState
import com.drrestore.app.ui.components.RecoveryMessageState
import com.drrestore.app.ui.components.SelectionActionBar
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer

private const val DESTINATION = "Download / DR-RESTORE"
private const val PAGE_SIZE = 8

/**
 * 06 Scan results — grouped list with Trash/Hidden/Thumbnail/Cache tabs.
 * 08 Multi-select + restore confirmation live here too: selection mode keeps
 * confidence+source badges visible on every row.
 */
@Composable
fun ResultsScreen(
    onBack: () -> Unit,
    onPreview: (String) -> Unit,
    onDemoNote: (String) -> Unit
) {
    var tab by remember { mutableStateOf(ResultTab.Trash) }
    var loading by remember { mutableStateOf(false) }
    var shownCount by remember { mutableIntStateOf(PAGE_SIZE) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var restoreOutcomes by remember { mutableStateOf<List<RestoreOutcome>?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val emptyLists = DemoState.emptyLists
    val showError = DemoState.resultsError

    // Simulated load when switching tabs: skeleton, never a fake empty state.
    LaunchedEffect(tab) {
        loading = true
        shownCount = PAGE_SIZE
        kotlinx.coroutines.delay(350)
        loading = false
    }

    val allForTab: List<RecoveredFile> = if (emptyLists) emptyList() else ScanStore.visibleFiles(tab)
    val visibleItems = allForTab.take(shownCount)
    val selectedItems = allForTab.filter { it.id in selectedIds }
    val selectedBytes = selectedItems.sumOf { it.sizeLabel.toBytesApprox() }
    val partialCount = selectedItems.count { it.confidence == Confidence.Partial }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header — swaps to selection mode title when active.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (selectionMode) {
                        selectionMode = false
                        selectedIds = emptySet()
                    } else onBack()
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    if (selectionMode) Icons.Outlined.Close
                    else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (selectionMode) "Exit selection" else "Back"
                )
            }
            Text(
                if (selectionMode) "${selectedIds.size} selected" else "Recovered photos",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (!selectionMode) {
                IconButton(
                    onClick = { onDemoNote("Demo: sort options arrive with Phase 3 data") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Outlined.Sort, contentDescription = "Sort")
                }
                IconButton(
                    onClick = {
                        selectionMode = true
                        selectedIds = emptySet()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = "Select items",
                        tint = PrimaryMint
                    )
                }
            } else {
                IconButton(
                    onClick = {
                        selectedIds =
                            if (selectedIds.size == allForTab.size) emptySet()
                            else allForTab.map { it.id }.toSet()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = "Select all",
                        tint = PrimaryMint
                    )
                }
            }
        }

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title block
            item {
                Text(
                    if (emptyLists) "0 recoverable items"
                    else "${ScanStore.totalCount()} recoverable items",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Last scan · ${ScanStore.lastScanLabel() ?: "Demo data · Today, 10:24"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                    if (!ScanStore.hasRealScan) DemoDataChip()
                }
                if (selectionMode) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "%.1f MB selected".format(selectedBytes / 1_000_000.0),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Confidence & source stay visible in selection mode.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // Source tabs
            item {
                Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        ResultTab.entries.forEach { t ->
                            val active = t == tab
                            Column(
                                Modifier
                                    .weight(1f)
                                    .clip(
                                        if (active) RoundedCornerShape(12.dp)
                                        else RoundedCornerShape(0.dp)
                                    )
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primaryContainer
                                        else SurfaceContainerDark
                                    )
                                    .clickable {
                                        if (t != tab) tab = t
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    t.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (active) PrimaryMint else OnSurfaceMuted,
                                    fontWeight = if (active) FontWeight.SemiBold
                                    else FontWeight.Normal
                                )
                                Text(
                                    if (emptyLists) "0 items"
                                    else "${ScanStore.visibleFiles(t).size} items",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceMuted
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    Modifier
                                        .width(28.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (active) PrimaryMint else androidx.compose.ui.graphics.Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }

            if (loading) {
                item { RecoveryLoadingState() }
            } else if (showError) {
                // S02 — read failure, distinct from empty.
                item {
                    RecoveryMessageState(
                        icon = Icons.Outlined.Info,
                        title = "Couldn't load this source",
                        body = "The selected folder could not be read. Android may " +
                            "block access to this location.",
                        primaryLabel = "Try again",
                        onPrimary = { DemoState.resultsError = false },
                        secondaryLabel = "Choose another source",
                        onSecondary = {
                            DemoState.resultsError = false
                            onDemoNote("Demo: source picker arrives in Phase 3")
                        },
                        isError = true
                    )
                }
            } else if (allForTab.isEmpty()) {
                // 13A–13D — successful query with zero items. Distinct copy per tab.
                val (emptyTitle, emptyBody) = when (tab) {
                    ResultTab.Trash -> "No deleted files found" to
                        "Try another folder or import a backup. Android may block deleted data in private or secure storage."
                    ResultTab.Hidden -> "No hidden files found" to
                        "Hidden folders and dot-files were checked. Android may block private or secure storage."
                    ResultTab.Thumbnail -> "No preview-only items found" to
                        "Thumbnails are only previews. Nothing matched in readable storage."
                    ResultTab.Cache -> "No cache items found" to
                        "No readable app cache matched. Cache data is not always available on Android."
                }
                item {
                    RecoveryMessageState(
                        icon = Icons.Outlined.Download,
                        title = emptyTitle,
                        body = emptyBody,
                        primaryLabel = "Scan again",
                        onPrimary = { onDemoNote("Demo: scanning starts from Home → Photo Recovery") },
                        secondaryLabel = "Choose folder",
                        onSecondary = { onDemoNote("Demo: folder picker arrives in Phase 3") }
                    )
                }
            } else {
                // Date group headings + items
                val groups = visibleItems.groupBy { it.groupLabel }
                groups.forEach { (group, groupItems) ->
                  groupItems.groupBy { categoryOf(it) }.forEach { (category, items) ->
                    item(key = "header_$group") {
                        Text(
                            "$group · ${items.size} ITEM${if (items.size > 1) "S" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    item(key = "cat_${group}_$category") {
                        Text(
                            "$category · ${items.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryMint,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(items, key = { it.id }) { item ->
                        RecoveryItemCard(
                            item = item,
                            selectionMode = selectionMode,
                            selected = item.id in selectedIds,
                            onSelectedChange = { checked ->
                                selectedIds =
                                    if (checked) selectedIds + item.id else selectedIds - item.id
                            },
                            onClick = {
                                if (selectionMode) {
                                    selectedIds =
                                        if (item.id in selectedIds) selectedIds - item.id
                                        else selectedIds + item.id
                                } else {
                                    onPreview(item.id)
                                }
                            }
                        )
                    }
                  }
                }

                // Explanatory note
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
                                "Source = origin · Confidence = usability\n" +
                                    "Labels are shown together on every recovered item.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                        }
                    }
                }

                // Pagination
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Showing ${visibleItems.size} of ${allForTab.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceMuted
                        )
                        Spacer(Modifier.weight(1f))
                        if (visibleItems.size < allForTab.size) {
                            Text(
                                "Load more",
                                color = PrimaryMint,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { shownCount += PAGE_SIZE }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Selection action bar
        if (selectionMode) {
            SelectionActionBar(
                count = selectedIds.size,
                sizeLabel = "%.1f MB".format(selectedBytes / 1_000_000.0),
                destination = DESTINATION,
                onSelectAll = {
                    selectedIds =
                        if (selectedIds.size == allForTab.size) emptySet()
                        else allForTab.map { it.id }.toSet()
                },
                onRestore = { showRestoreDialog = true }
            )
        }
    }

    // 08B — restore confirmation dialog
    restoreProgress?.let { (done, total) -> RestoreProgressDialog(done, total) }
    restoreOutcomes?.let { outcomes ->
        RestoreResultDialog(outcomes) { restoreOutcomes = null }
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Download,
                        contentDescription = null,
                        tint = PrimaryMint
                    )
                }
            },
            title = {
                Text(
                    "Restore ${selectedIds.size} items?",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "${selectedIds.size} items · " +
                            "%.1f MB".format(selectedBytes / 1_000_000.0),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "SAVE TO",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                        letterSpacing = 1.sp
                    )
                    Surface(
                        color = SurfaceContainerDark,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Download,
                                contentDescription = null,
                                tint = PrimaryMint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                DESTINATION,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = OnSurfaceMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        "Existing files stay untouched.\nA new name is added when needed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                    if (partialCount > 0) {
                        Surface(color = WarningContainer, shape = RoundedCornerShape(14.dp)) {
                            Row(
                                Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        "$partialCount partial file${if (partialCount > 1) "s are" else " is"} included",
                                        color = WarningAmber,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "It may be incomplete. Originals are never overwritten.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceMuted
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ids = selectedIds.toList()
                        showRestoreDialog = false
                        selectionMode = false
                        selectedIds = emptySet()
                        scope.launch {
                            restoreProgress = 0 to ids.size
                            val outcomes = Restorer.restoreIds(context, ids) { done, total ->
                                restoreProgress = done to total
                            }
                            restoreProgress = null
                            restoreOutcomes = outcomes
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryMint,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Restore", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel", color = OnSurfaceMuted)
                }
            }
        )
    }
}

/** Demo size strings are like "2.4 MB" / "940 KB" — approximate bytes for totals. */
private fun String.toBytesApprox(): Long {
    val parts = trim().split(" ")
    val value = parts.getOrNull(0)?.toDoubleOrNull() ?: return 0L
    return when (parts.getOrNull(1)?.uppercase()) {
        "GB" -> (value * 1_000_000_000).toLong()
        "MB" -> (value * 1_000_000).toLong()
        "KB" -> (value * 1_000).toLong()
        else -> value.toLong()
    }
}

/** Category inside a date group: videos, photos, or other files. */
private fun categoryOf(item: RecoveredFile): String = when {
    item.isVideo -> "VIDEOS"
    item.name.substringAfterLast('.', "").lowercase() in
        setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "bmp") -> "PHOTOS"
    else -> "OTHER FILES"
}
