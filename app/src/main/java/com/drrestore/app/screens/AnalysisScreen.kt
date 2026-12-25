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
import com.drrestore.app.data.AnalysisEntry
import com.drrestore.app.data.DemoData
import com.drrestore.app.data.DemoState
import com.drrestore.app.data.SmsRecord
import com.drrestore.app.ui.components.DemoDataChip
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
    onDemoNote: (String) -> Unit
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

            if (tab == Tab.Sms) SmsSection(onDemoNote) else AnalysisSection(onDemoNote)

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
private fun SmsSection(onDemoNote: (String) -> Unit) {
    val empty = DemoState.emptyLists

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
            "Supports XML/CSV/JSON backups you export yourself.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceMuted
        )
        DemoDataChip()
    }

    OutlinedButton(
        onClick = { onDemoNote("Demo: system file picker arrives in Phase 4") },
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

    if (empty) {
        // 13C — SMS list-specific empty state
        RecoveryMessageState(
            icon = Icons.Outlined.Description,
            title = "No SMS backup imported",
            body = "Choose a backup file you already have. Android does not " +
                "allow a general scan for deleted SMS.",
            primaryLabel = "Choose backup file",
            onPrimary = { onDemoNote("Demo: system file picker arrives in Phase 4") },
            secondaryLabel = "Supported formats",
            onSecondary = { onDemoNote("Demo: XML, CSV and JSON are supported") }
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
                Text(DemoData.smsBackupFileName, style = MaterialTheme.typography.titleMedium)
                Text(
                    DemoData.smsBackupMeta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }
    }

    SectionLabel("BACKUP CONTENTS")

    DemoData.smsRecords.forEach { record -> SmsRecordCard(record) }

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
private fun AnalysisSection(onDemoNote: (String) -> Unit) {
    val empty = DemoState.emptyLists

    Text("Check a recovery export.", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Choose a file to inspect readability and preview quality. " +
            "No whole-device scan is performed.",
        style = MaterialTheme.typography.bodyLarge,
        color = OnSurfaceMuted
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Labels are read from the export itself.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceMuted
        )
        DemoDataChip()
    }

    OutlinedButton(
        onClick = { onDemoNote("Demo: system file picker arrives in Phase 4") },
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

    if (empty) {
        // 13D — file-analysis list-specific empty state
        RecoveryMessageState(
            icon = Icons.Outlined.Info,
            title = "Choose a file to analyze",
            body = "Inspect a recovery export or image file. Labels come from " +
                "the file itself — no whole-device scan runs.",
            primaryLabel = "Choose file",
            onPrimary = { onDemoNote("Demo: system file picker arrives in Phase 4") },
            secondaryLabel = "How labels work",
            onSecondary = {
                onDemoNote("Demo: intact/partial/thumbnail-only describe usability")
            }
        )
        return
    }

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
                Text(DemoData.analysisFileName, style = MaterialTheme.typography.titleMedium)
                Text(
                    DemoData.analysisFileMeta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        }
    }

    SectionLabel("ANALYSIS RESULTS · ${DemoData.analysisEntries.size} ITEMS")

    DemoData.analysisEntries.forEach { entry -> AnalysisCard(entry) }
}

@Composable
private fun AnalysisCard(entry: AnalysisEntry) {
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = OnSurfaceMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(entry.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    entry.metaLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
                RecoverBadges(entry.confidence, entry.source)
            }
        }
    }
}
