package com.mgechev.minkonome.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mgechev.minkonome.ui.theme.MinkonomePalette

@Composable
fun TopStatusBar(
    todayLabel: String,
    activeSessionLabel: String?,
    isLimitActive: Boolean,
    palette: MinkonomePalette,
    onOpenPractice: () -> Unit,
    onOpenFocusMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onOpenPractice)
                .padding(vertical = 4.dp),
        ) {
            Text(
                text = if (activeSessionLabel == null) "Today" else "Session",
                color = palette.primaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = activeSessionLabel ?: todayLabel,
                color = palette.secondaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TopIconButton(
                icon = Icons.Outlined.PlayCircle,
                label = "Focus mode",
                palette = palette,
                showBadge = false,
                onClick = onOpenFocusMode,
            )
            TopIconButton(
                icon = Icons.Outlined.Timer,
                label = "Practice timer",
                palette = palette,
                showBadge = isLimitActive,
                onClick = onOpenPractice,
            )
            TopIconButton(
                icon = Icons.Outlined.Settings,
                label = "Settings",
                palette = palette,
                showBadge = false,
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun TopIconButton(
    icon: ImageVector,
    label: String,
    palette: MinkonomePalette,
    showBadge: Boolean,
    onClick: () -> Unit,
) {
    Box(contentAlignment = Alignment.TopEnd) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(palette.elevatedSurface)
                .border(1.dp, palette.hairlineBorder, CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primaryText,
                modifier = Modifier.size(19.dp),
            )
        }
        if (showBadge) {
            Box(
                modifier = Modifier
                    .offset(x = (-2).dp, y = 2.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0A338)),
            )
        }
    }
}
