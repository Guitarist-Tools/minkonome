package com.mgechev.minkonome.ui.sheets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.R
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun AboutContent(
    palette: MinkonomePalette,
    onBack: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val accent = Color(0xFF9CA5FF)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.secondarySurface)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to Settings",
                    tint = palette.primaryText,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = "About",
                color = palette.primaryText,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.secondarySurface)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = palette.primaryText, fontSize = 14.sp)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.about_app_icon),
                contentDescription = "Minkonome icon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(20.dp)),
            )
            Text("Minkonome", color = palette.primaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Version 1.0.0 · Guitarist Tools", color = palette.secondaryText, fontSize = 13.sp)
        }

        val cardShape = RoundedCornerShape(18.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("100% Free & Open Source", color = palette.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Built for musicians who want one rock-solid pulse without distractions. Every feature is completely free forever - no subscriptions, no paywalls, no ads, and zero data tracking.",
                color = palette.secondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(palette.cardBackground)
                .border(1.dp, palette.hairlineBorder, cardShape)
                .padding(horizontal = 16.dp),
        ) {
            AboutLinkRow(
                title = "GitHub Repository",
                subtitle = "github.com/Guitarist-Tools/minkonome",
                icon = Icons.Outlined.Code,
                accent = accent,
                palette = palette,
                onClick = { uriHandler.openUri("https://github.com/Guitarist-Tools/minkonome") },
            )
            HorizontalDivider(color = palette.hairlineBorder)
            AboutLinkRow(
                title = "Guitarist Tools",
                subtitle = "guitarist.tools",
                icon = Icons.Outlined.MusicNote,
                accent = accent,
                palette = palette,
                onClick = { uriHandler.openUri("https://guitarist.tools") },
            )
            HorizontalDivider(color = palette.hairlineBorder)
            AboutLinkRow(
                title = "Privacy Policy",
                subtitle = "Zero data collection",
                icon = Icons.Outlined.PrivacyTip,
                accent = accent,
                palette = palette,
                onClick = { uriHandler.openUri("https://github.com/Guitarist-Tools/minkonome/blob/main/PRIVACY.md") },
            )
            HorizontalDivider(color = palette.hairlineBorder)
            AboutLinkRow(
                title = "Report an Issue",
                subtitle = "Feedback and feature requests",
                icon = Icons.Outlined.BugReport,
                accent = accent,
                palette = palette,
                onClick = { uriHandler.openUri("https://github.com/Guitarist-Tools/minkonome/issues") },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AboutLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    palette: MinkonomePalette,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = palette.primaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = palette.secondaryText, fontSize = 12.sp)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = null,
            tint = palette.tertiaryText,
            modifier = Modifier.size(16.dp),
        )
    }
}
