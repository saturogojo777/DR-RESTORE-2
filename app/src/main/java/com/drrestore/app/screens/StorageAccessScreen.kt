package com.drrestore.app.screens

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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.data.DemoState
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer
import kotlinx.coroutines.delay

private const val STATE_NOT_GRANTED = 0
private const val STATE_CHECKING = 1
private const val STATE_DENIED = 2
private const val STATE_GRANTED = 3

/**
 * 03 All files access — explains the special permission, offers grant/skip.
 * Phase 1 simulates the settings round-trip; Phase 2 opens the real intent.
 */
@Composable
fun StorageAccessScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onDemoNote: (String) -> Unit
) {
    var state by remember { mutableIntStateOf(STATE_NOT_GRANTED) }
    var attempts by remember { mutableIntStateOf(0) }

    // Settings round-trip: first attempt denied (S03), second granted — demo only.
    LaunchedEffect(state) {
        if (state == STATE_CHECKING) {
            delay(1200)
            attempts += 1
            state = if (attempts == 1) STATE_DENIED else STATE_GRANTED
            DemoState.storageAccessLevel = if (state == STATE_GRANTED) 2 else 0
        }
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
                    if (state == STATE_GRANTED) Icons.Outlined.CheckCircle
                    else Icons.Outlined.FileDownload,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                if (state == STATE_GRANTED) "Access granted" else "All files access",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            if (state == STATE_GRANTED) {
                Text(
                    "Readable shared-storage scanning is available. " +
                        "Android provider restrictions still apply.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceMuted,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    "Find readable hidden files and caches in shared storage.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceMuted,
                    textAlign = TextAlign.Center
                )

                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "WHY DR-RESTORE NEEDS IT",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryMint,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Android requires this special permission in Settings. " +
                            "You stay in control of what can be read.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (state == STATE_DENIED) {
                InfoCard(
                    icon = Icons.Outlined.WarningAmber,
                    iconTint = WarningAmber,
                    container = WarningContainer,
                    title = "Full access wasn't granted",
                    body = "Denied is not an app failure. You can try again or continue " +
                        "with Android's photo and folder pickers."
                )
            }

            if (state != STATE_GRANTED) {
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

            when (state) {
                STATE_CHECKING -> {
                    Text(
                        "Checking access...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceMuted,
                        modifier = Modifier.heightIn(min = 52.dp)
                    )
                }

                STATE_GRANTED -> {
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
                }

                else -> {
                    Button(
                        onClick = {
                            onDemoNote("Demo build: Phase 2 opens Android special access settings")
                            state = STATE_CHECKING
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
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (state == STATE_DENIED) "Try again"
                            else "Open Android settings",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    TextButton(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            "→  Skip · Use photo & folder picker",
                            color = PrimaryMint,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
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
                    "No root · No uploads · Change anytime",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted
                )
            }

            Spacer(Modifier.height(32.dp))
        }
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
    Surface(color = container, shape = RoundedCornerShape(16.dp)) {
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
