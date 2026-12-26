package com.drrestore.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.drrestore.app.restore.RestoreOutcome
import com.drrestore.app.ui.theme.ErrorSoft
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.WarningAmber

/**
 * S04 — restore in progress. Not dismissable by tapping outside, so a second
 * restore can't start while one is running. Originals are never touched.
 */
@Composable
fun RestoreProgressDialog(done: Int, total: Int) {
    val fraction: Float = if (total <= 0) 0f else done.toFloat() / total.toFloat()
    AlertDialog(
        onDismissRequest = {},
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text("Restoring $done of $total", style = MaterialTheme.typography.headlineMedium)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(
                    progress = fraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .semantics { contentDescription = "Restore progress $done of $total" },
                    color = PrimaryMint,
                    trackColor = SurfaceContainerDark
                )
                Text(
                    "Saving copies as new files. Originals stay untouched. Keep the app open.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }
        },
        confirmButton = {}
    )
}

/**
 * S05 / partial result. Shows counts, the destination, and each failed item with
 * its reason. Failures are never hidden behind a generic success message.
 */
@Composable
fun RestoreResultDialog(outcomes: List<RestoreOutcome>, onDone: () -> Unit) {
    val ok = outcomes.count { it.ok }
    val failed: List<RestoreOutcome> = outcomes.filterNot { it.ok }
    val allOk = outcomes.isNotEmpty() && failed.isEmpty()
    AlertDialog(
        onDismissRequest = onDone,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            Icon(
                if (allOk) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = if (allOk) PrimaryMint else WarningAmber
            )
        },
        title = {
            Text(
                when {
                    outcomes.isEmpty() -> "Nothing restored"
                    allOk -> "Restored $ok item${if (ok == 1) "" else "s"}"
                    else -> "Restored $ok, failed ${failed.size}"
                },
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (ok > 0) {
                    Text(
                        "Saved in Download/DR-RESTORE. SHA-256 recorded for verified copies. " +
                            "Originals were not changed or overwritten.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted
                    )
                }
                failed.forEach { item ->
                    Surface(
                        color = SurfaceContainerDark,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(
                                "Restore failed · ${item.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = ErrorSoft
                            )
                            Text(
                                item.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceMuted
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDone,
                modifier = Modifier.heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Done")
            }
        }
    )
}
