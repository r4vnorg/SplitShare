package com.example.splitshare.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.splitshare.domain.model.SyncStatus
import com.example.splitshare.ui.theme.SplitShareColors

/** User-facing description of a [SyncStatus]: one wording and one look for the whole app. */
private data class SyncPresentation(
    val label: String,
    val icon: ImageVector,
    val content: Color,
    val container: Color,
)

@Composable
private fun SyncStatus.presentation(): SyncPresentation {
    val colors = SplitShareColors.sync
    return when (this) {
        SyncStatus.SYNCED -> SyncPresentation("Synced", Icons.Default.CheckCircle, colors.synced, colors.syncedContainer)
        SyncStatus.FAILED -> SyncPresentation("Sync failed", Icons.Default.Warning, colors.failed, colors.failedContainer)
        SyncStatus.PENDING, SyncStatus.SOFT_CREATE, SyncStatus.SOFT_DELETE ->
            SyncPresentation("Waiting to sync", Icons.Default.Refresh, colors.pending, colors.pendingContainer)
    }
}

/**
 * Small pill showing whether a local change has reached the server (reliability feedback):
 * "Synced", "Waiting to sync" (saved on the device, will be sent when online) or "Sync failed".
 */
@Composable
fun SyncStatusBadge(status: SyncStatus, modifier: Modifier = Modifier) {
    val presentation = status.presentation()
    Surface(shape = CircleShape, color = presentation.container, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = presentation.icon,
                contentDescription = null,
                tint = presentation.content,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = presentation.label,
                style = MaterialTheme.typography.labelSmall,
                color = presentation.content,
            )
        }
    }
}

/** Longer explanation of a status, for detail screens and banners. */
fun SyncStatus.explanation(): String = when (this) {
    SyncStatus.SYNCED -> "Saved on the server."
    SyncStatus.FAILED -> "We couldn't send this after several tries. Check your connection and retry."
    SyncStatus.PENDING, SyncStatus.SOFT_CREATE, SyncStatus.SOFT_DELETE ->
        "Saved on this device. It will be sent automatically when you're online."
}
