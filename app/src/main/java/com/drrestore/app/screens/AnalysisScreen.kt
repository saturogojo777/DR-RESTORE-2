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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.drrestore.app.sms.SmsBackup
import com.drrestore.app.sms.SmsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.drrestore.app.data.Confidence
import com.drrestore.app.data.Source
import com.drrestore.app.data.formatSize
import com.drrestore.app.scan.FileSignature
import com.drrestore.app.scan.Integrity
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.material3.CircularProgressIndicator
import java.io.File
import com.drrestore.app.data.SmsRecord
import com.drrestore.app.ui.components.RecoverBadges
import com.drrestore.app.ui.components.RecoveryMessageState
import com.drrestore.app.ui.components.SectionLabel
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer

/**
 * 11 SMS / File analysis — segmented picker + labeled results.
 * SMS: user-selected backup import (no general deleted-SMS scan).
 * File analysis: inspect a chosen export; labels come from the file.
 */
@Composable
fun AnalysisScreen(
    initialTab: String,
    onBack: () -> Unit,
    onNotice: (String) -> Unit
) {
    var tab by remember {
        mutableStateOf(if (initialTab == "files") Tab.Files else Tab.Sms)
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
            Text("SMS / File analysis", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Segmented tabs
            Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(26.dp)) {
                Row(Modifier.padding(4.dp)) {
                    SegmentTab(
                        label = "SMS backup",
                        active = tab == Tab.Sms,
                        modifier = Modifier.weight(1f)
                    ) { tab = Tab.Sms }
                    SegmentTab(
                        label = "File analysis",
                        active = tab == Tab.Files,
                        modifier = Modifier.weight(1f)
                    ) { tab = Tab.Files }
                }
            }

            if (tab == Tab.Sms) SmsSection(onNotice) else AnalysisSection(onNotice)

            Spacer(Modifier.height(32.dp))
        }
    }
}

private enum class Tab { Sms, Files }

@Composable
private fun SegmentTab(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (active) MaterialTheme.colorScheme.primaryContainer
                else androidx.compose.ui.graphics.Color.Transparent
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = if (active) PrimaryMint else OnSurfaceMuted,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun SmsSection(onNotice: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Import: the user picks a backup file; nothing is read from the SMS inbox.
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        SmsBackup.displayName(context, uri) to SmsBackup.parse(context, uri)
                    }
                }
                result.onSuccess { (name, parsed) ->
                    SmsStore.setImport(context, name, parsed.items)
                    val skippedNote = if (parsed.skipped > 0) " · ${parsed.skipped} skipped" else ""
                    onNotice("Imported ${parsed.items.size} SMS from $name$skippedNote")
                }.onFailure { error ->
                    onNotice("Couldn't import: ${error.message ?: "unreadable file"}")
                }
            }
        }
    }

    // Export: writes the messages you imported to a file you choose.
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/xml")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)
                            ?.use { out -> SmsBackup.export(out, SmsStore.items) }
                            ?: error("Can't open the destination")
                    }.isSuccess
                }
                onNotice(
                    if (saved) "Exported ${SmsStore.items.size} SMS to the file you chose"
                    else "Export failed. Nothing was changed."
                )
            }
        }
    }
    val backupTypes = arrayOf("text/xml", "application/xml", "text/plain", "application/octet-stream")

    Text("Import an SMS backup.", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Android does not allow a general scan for deleted SMS. " +
            "Choose a backup you already have.",
        style = MaterialTheme.typography.bodyLarge,
        color = OnSurfaceMuted
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Supports XML backups. CSV and JSON are not supported yet.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceMuted
        )
    }

    OutlinedButton(
        onClick = { importLauncher.launch(backupTypes) },
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Icon(
            Icons.Outlined.FolderOpen,
            contentDescription = null,
            tint = PrimaryMint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text("Choose backup file", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
    }

    if (!SmsStore.hasImport) {
        // 13C — SMS list-specific empty state
        RecoveryMessageState(
            icon = Icons.Outlined.Description,
            title = "No SMS backup imported",
            body = "Choose a backup file you already have. Android does not " +
                "allow a general scan for deleted SMS.",
            primaryLabel = "Choose backup file",
            onPrimary = { importLauncher.launch(backupTypes) },
            secondaryLabel = "Supported formats",
            onSecondary = { onNotice("Only XML backups work in this build. CSV and JSON come later.") }
        )
        return
    }

    // Chosen backup file card
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.Description,
                contentDescription = null,
                tint = PrimaryMint,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(SmsStore.fileName.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text(
                    "${SmsStore.items.size} messages · imported",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }
    }

    SectionLabel("BACKUP CONTENTS")

    if (SmsStore.hasImport) {
        OutlinedButton(
            onClick = { exportLauncher.launch("DR-RESTORE-sms-export.xml") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Icon(
                Icons.Outlined.Description,
                contentDescription = null,
                tint = PrimaryMint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Export these messages (XML)", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
        }
    }

    val records = SmsStore.records()
    records.forEach { record -> SmsRecordCard(record) }

    // Export / inbox-write honesty banner
    Surface(color = WarningContainer, shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = WarningAmber,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Export as text or CSV",
                    color = WarningAmber,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "Writing to the SMS inbox requires Android's SMS app role.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }
    }
}

@Composable
private fun SmsRecordCard(record: SmsRecord) {
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(record.sender, style = MaterialTheme.typography.titleMedium)
                Text(
                    "· ${record.dateLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
            Text(record.body, style = MaterialTheme.typography.bodyLarge)
            RecoverBadges(record.confidence, record.source)
        }
    }
}

@Composable
private fun AnalysisSection(onNotice: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var check by remember { mutableStateOf<FileCheck?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val result = withContext(Dispatchers.IO) { FileCheck.run(context, uri) }
                busy = false
                if (result == null) onNotice("That file couldn't be checked.")
                else check = result
            }
        }
    }

    Text("Check a file.", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Choose a file to see its type and whether it looks complete. " +
            "Only the file you choose is read.",
        style = MaterialTheme.typography.bodyLarge,
        color = OnSurfaceMuted
    )

    OutlinedButton(
        onClick = { picker.launch(arrayOf("*/*")) },
        enabled = !busy,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Icon(
            Icons.Outlined.FolderOpen,
            contentDescription = null,
            tint = PrimaryMint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text("Choose file", color = PrimaryMint, fontWeight = FontWeight.SemiBold)
    }

    if (busy) {
        CircularProgressIndicator(color = PrimaryMint)
    }

    val current = check
    if (current == null) {
        Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("No file checked yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Labels come from the file itself. No whole-device scan runs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }
        return
    }

    SectionLabel("FILE CHECK")
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Outlined.Description,
                contentDescription = null,
                tint = PrimaryMint,
                modifier = Modifier.size(28.dp)
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(current.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatSize(current.size)} · ${current.detail}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
                RecoverBadges(current.confidence, Source.Imported)
            }
        }
    }
}

/** Result of checking one file the user picked. The copy is read in the app cache and deleted after. */
private data class FileCheck(
    val name: String,
    val size: Long,
    val detail: String,
    val confidence: Confidence
) {
    companion object {
        /** Files above this size are not copied; checking them would take too long. */
        private const val MAX_BYTES = 512L * 1024 * 1024

        fun run(context: Context, uri: Uri): FileCheck? {
            val (name, declared) = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null, null, null
            )?.use { c ->
                if (c.moveToFirst()) {
                    (c.getString(0) ?: "file") to (if (c.isNull(1)) -1L else c.getLong(1))
                } else {
                    "file" to -1L
                }
            } ?: ("file" to -1L)
            if (declared > MAX_BYTES) return null

            val tmp = File(context.cacheDir, "file_check.tmp")
            return try {
                // Cap while copying: the size may be unknown, so the declared size alone is not enough.
                var tooLarge = false
                val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                    tmp.outputStream().use { out ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            total += read
                            if (total > MAX_BYTES) {
                                tooLarge = true
                                break
                            }
                            out.write(buffer, 0, read)
                        }
                    }
                    true
                } ?: false
                if (!copied || tooLarge) return null
                val size = tmp.length()
                val sig = if (size > 0L) FileSignature.inspect(tmp) else null
                val type = sig?.detectedType
                val detail = when {
                    size == 0L -> "empty file"
                    type == null -> "unknown file type · can't verify"
                    else -> "$type · ${sig?.integrity?.label}"
                }
                val confidence = when {
                    size == 0L -> Confidence.Partial
                    type == null -> Confidence.Partial
                    sig?.integrity == Integrity.OK -> Confidence.Intact
                    else -> Confidence.Partial
                }
                FileCheck(name, size, detail, confidence)
            } catch (e: Exception) {
                null
            } finally {
                tmp.delete()
            }
        }
    }
}
