package com.example.splitshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.splitshare.domain.model.GroupInfo
import com.example.splitshare.domain.model.SyncStatus
import com.example.splitshare.ui.components.EmptyState
import com.example.splitshare.ui.components.InitialAvatar
import com.example.splitshare.ui.components.SyncStatusBadge
import com.example.splitshare.ui.theme.SplitShareColors
import com.example.splitshare.viewmodel.AppViewModelProvider
import com.example.splitshare.viewmodel.GroupListViewModel

/** S4 Group list (home screen, US4). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupListScreen(
    onCreateGroup: () -> Unit,
    onGroupClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GroupListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Your groups") },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateGroup,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New group") },
            )
        },
    ) { innerPadding ->
        if (uiState.groups.isEmpty() && !uiState.isLoading) {
            EmptyState(
                title = "No groups yet",
                hint = "Create a group for a trip, a flat or a dinner, then add expenses to split them.",
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val unsynced = uiState.groups.count { it.group.syncStatus != SyncStatus.SYNCED }
                if (unsynced > 0) {
                    item(key = "sync-banner") {
                        SyncBanner(
                            failed = uiState.groups.count { it.group.syncStatus == SyncStatus.FAILED },
                            waiting = unsynced - uiState.groups.count { it.group.syncStatus == SyncStatus.FAILED },
                        )
                    }
                }
                items(uiState.groups, key = { it.group.id }) { info ->
                    GroupCard(info = info, onClick = { onGroupClick(info.group.id) })
                }
            }
        }
    }
}

@Composable
private fun GroupCard(info: GroupInfo, onClick: () -> Unit) {
    val memberCount = info.participants.size
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            InitialAvatar(name = info.group.name)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = info.group.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "$memberCount ${if (memberCount == 1) "member" else "members"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Only call attention to groups that aren't safely on the server yet.
            if (info.group.syncStatus != SyncStatus.SYNCED) SyncStatusBadge(info.group.syncStatus)
        }
    }
}

/** Summary of unsent changes, so users know nothing is lost while offline. */
@Composable
private fun SyncBanner(failed: Int, waiting: Int) {
    val colors = SplitShareColors.sync
    val hasFailed = failed > 0
    val text = when {
        hasFailed && waiting > 0 -> "$failed failed and $waiting waiting to sync"
        hasFailed -> "$failed ${if (failed == 1) "group" else "groups"} failed to sync. Check your connection."
        else -> "$waiting ${if (waiting == 1) "group is" else "groups are"} saved on this device and will sync when you're online."
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (hasFailed) colors.failedContainer else colors.pendingContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (hasFailed) colors.failed else colors.pending,
            modifier = Modifier.padding(12.dp),
        )
    }
}
