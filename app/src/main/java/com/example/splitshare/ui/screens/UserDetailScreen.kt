package com.example.splitshare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.splitshare.ui.components.InitialAvatar
import com.example.splitshare.viewmodel.AppViewModelProvider
import com.example.splitshare.viewmodel.UserDetailViewModel

/** Profile of the signed-in user, with log out. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    onBack: () -> Unit,
    afterLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UserDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAlertDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            InitialAvatar(name = uiState.name, size = 80.dp)
            Text(text = uiState.name, style = MaterialTheme.typography.headlineSmall)

            Column(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(uiState.email) },
                    overlineContent = { Text("Email") },
                    leadingContent = { Icon(Icons.Default.Email, contentDescription = null) },
                )
                if (uiState.phone.isNotBlank()) {
                    ListItem(
                        headlineContent = { Text(uiState.phone) },
                        overlineContent = { Text("Phone") },
                        leadingContent = { Icon(Icons.Default.Phone, contentDescription = null) },
                    )
                }
            }

            OutlinedButton(onClick = { showAlertDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Log out")
            }
        }
    }

    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = { showAlertDialog = false },
            title = { Text("Log out?") },
            text = {
                Text("Changes that haven't synced yet will be lost. Wait until everything shows as synced to keep them.")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.logOut(afterLogout) }) {
                    Text("Log out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlertDialog = false }) {
                    Text("Stay logged in")
                }
            },
        )
    }
}
