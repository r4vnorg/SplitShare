package com.example.splitshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.splitshare.domain.MoneyFormatter
import com.example.splitshare.ui.components.InitialAvatar
import com.example.splitshare.ui.components.SyncStatusBadge
import com.example.splitshare.ui.components.explanation
import com.example.splitshare.viewmodel.AppViewModelProvider
import com.example.splitshare.viewmodel.ExpenseDetailViewModel

/** S10 Expense detail (US7): amount, split, and a clear sync status with Retry when it FAILED. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpenseDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Expense") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = MoneyFormatter.format(uiState.amountMinor),
                    style = MaterialTheme.typography.displaySmall,
                )
                Text(
                    text = uiState.description.ifBlank { "Expense" },
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Paid by ${uiState.payerName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    SyncStatusBadge(uiState.syncStatus)
                    Text(uiState.syncStatus.explanation(), style = MaterialTheme.typography.bodyMedium)
                    if (uiState.canRetry) {
                        Button(onClick = viewModel::retry) {
                            Text("Retry now")
                        }
                    }
                }
            }

            Text(text = "Split between", style = MaterialTheme.typography.titleMedium)
            Column {
                uiState.splits.forEach { split ->
                    ListItem(
                        headlineContent = { Text(split.personName) },
                        leadingContent = { InitialAvatar(name = split.personName, size = 36.dp) },
                        trailingContent = { Text(MoneyFormatter.format(split.shareMinor), style = MaterialTheme.typography.titleMedium) },
                    )
                }
            }
        }
    }
}
