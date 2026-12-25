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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.delay

/**
 * 01 Splash — initializes the theme, then routes first run → Onboarding.
 * No permissions are granted here. Loading is short by design.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit, onError: (String) -> Unit) {
    LaunchedEffect(Unit) {
        delay(1800)
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp)
        ) {
            Spacer(Modifier.weight(1f))

            // Logo
            Box(
                Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.FileDownload,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "DR-RESTORE",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "A second chance for your data.",
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurfaceMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(56.dp))

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = PrimaryMint,
                trackColor = PrimaryContainerDark
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "Checking device access...",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted
            )

            Spacer(Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    "ON-DEVICE · PRIVATE BY DESIGN",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
