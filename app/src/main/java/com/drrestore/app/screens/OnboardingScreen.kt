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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drrestore.app.ui.theme.OnSurfaceMuted
import com.drrestore.app.ui.theme.PrimaryContainerDark
import com.drrestore.app.ui.theme.PrimaryMint
import com.drrestore.app.ui.theme.SecondaryLavender
import com.drrestore.app.ui.theme.SurfaceContainerDark
import com.drrestore.app.ui.theme.SurfaceHighestDark
import com.drrestore.app.ui.theme.WarningAmber
import com.drrestore.app.ui.theme.WarningContainer
import kotlinx.coroutines.launch

private data class Slide(val headline: String, val body: String)

private val slides = listOf(
    Slide(
        "Find a way back.",
        "Look for readable deleted, hidden and cached files on this device."
    ),
    Slide(
        "Clear about our limits.",
        "We work with accessible storage, backups and image files only."
    ),
    Slide(
        "You choose the access.",
        "Grant only what you are comfortable with. Change it anytime."
    )
)

/**
 * 02 Onboarding — 3 slides: capabilities, honest limits, permissions.
 * No permission is auto-granted; slide 3 keeps a limited path open.
 */
@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onDone: (toPermissions: Boolean) -> Unit,
    onSettingsFailed: (String) -> Unit
) {
    val pagerState = rememberPagerState { slides.size }
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.FileDownload,
                    contentDescription = "DR-RESTORE",
                    tint = PrimaryMint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Skip", color = OnSurfaceMuted, style = MaterialTheme.typography.bodyLarge)
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            when (index) {
                0 -> CapabilitiesSlide(slides[0])
                1 -> LimitsSlide(slides[1])
                else -> PermissionsSlide(slides[2])
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { i ->
                val active = i == page
                Box(
                    Modifier
                        .padding(horizontal = 5.dp)
                        .size(if (active) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (active) PrimaryMint else SurfaceHighestDark)
                )
            }
        }

        Button(
            onClick = {
                when (page) {
                    0 -> scope.launch { pagerState.animateScrollToPage(1) }
                    1 -> scope.launch { pagerState.animateScrollToPage(2) }
                    else -> onDone(true)
                }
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
            Text(
                when (page) {
                    0 -> "Next"
                    1 -> "Got it"
                    else -> "Set permissions"
                },
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (page == 2) {
            TextButton(
                onClick = { onDone(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Not now · Continue with limited access", color = OnSurfaceMuted)
            }
        } else {
            Spacer(Modifier.height(48.dp))
        }

        Text(
            "Slide ${page + 1} of ${slides.size}",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceMuted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CapabilitiesSlide(slide: Slide) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceContainerDark),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                PhotoCard()
                PhotoCard()
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(PrimaryMint)
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(SecondaryLavender)
            )
        }

        Text(slide.headline, style = MaterialTheme.typography.headlineMedium)
        Text(slide.body, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceMuted)

        BulletRow(Icons.Outlined.CheckCircle, "Photos & files you can access")
        BulletRow(Icons.Outlined.NotificationsNone, "WhatsApp alerts you receive")

        Spacer(Modifier.weight(1f))
        Text(
            "No root. No cloud upload. No guarantees.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted
        )
    }
}

@Composable
private fun LimitsSlide(slide: Slide) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceContainerDark),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Icon(Icons.Outlined.CheckCircle, null, tint = PrimaryMint,
                    modifier = Modifier.size(36.dp))
                Icon(Icons.Outlined.VisibilityOff, null, tint = WarningAmber,
                    modifier = Modifier.size(36.dp))
                Icon(Icons.Outlined.Lock, null, tint = OnSurfaceMuted,
                    modifier = Modifier.size(36.dp))
            }
        }

        Text(slide.headline, style = MaterialTheme.typography.headlineMedium)
        Text(slide.body, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceMuted)

        ScopeCard(
            title = "Supported",
            tint = PrimaryMint,
            container = PrimaryContainerDark,
            lines = listOf(
                "Readable shared storage & selected folders",
                "User-selected backup and image exports",
                "WhatsApp alerts observed after access"
            )
        )
        ScopeCard(
            title = "Not supported",
            tint = WarningAmber,
            container = WarningContainer,
            lines = listOf(
                "Private app data or secure folders",
                "Encrypted or overwritten data",
                "Guaranteed raw recovery without root"
            )
        )
    }
}

@Composable
private fun PermissionsSlide(slide: Slide) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceContainerDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.PhotoLibrary,
                contentDescription = null,
                tint = SecondaryLavender,
                modifier = Modifier.size(56.dp)
            )
        }

        Text(slide.headline, style = MaterialTheme.typography.headlineMedium)
        Text(slide.body, style = MaterialTheme.typography.bodyLarge, color = OnSurfaceMuted)

        PermissionRow(
            Icons.Outlined.PhotoLibrary,
            "Photos & videos",
            "Pick the media folders we may scan."
        )
        PermissionRow(
            Icons.Outlined.Lock,
            "All files access",
            "Optional: readable hidden files and caches."
        )
        PermissionRow(
            Icons.Outlined.NotificationsNone,
            "Notification access",
            "Optional: keep WhatsApp alerts you receive."
        )

        Spacer(Modifier.weight(1f))
        Text(
            "Every permission is optional. Skipping keeps a limited path open.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceMuted
        )
    }
}

@Composable
private fun PhotoCard() {
    Column(
        Modifier
            .size(width = 130.dp, height = 150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceHighestDark)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(PrimaryContainerDark)
        )
        Box(
            Modifier
                .fillMaxWidth(0.8f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceContainerDark)
        )
        Box(
            Modifier
                .fillMaxWidth(0.55f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceContainerDark)
        )
    }
}

@Composable
private fun BulletRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryMint, modifier = Modifier.size(22.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ScopeCard(
    title: String,
    tint: Color,
    container: Color,
    lines: List<String>
) {
    Surface(color = container, shape = RoundedCornerShape(16.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                title,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            lines.forEach { line ->
                Text("• $line", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
            }
        }
    }
}

@Composable
private fun PermissionRow(icon: ImageVector, title: String, subtitle: String) {
    Surface(color = SurfaceContainerDark, shape = RoundedCornerShape(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryMint, modifier = Modifier.size(26.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceMuted)
            }
        }
    }
}
