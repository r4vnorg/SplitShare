package com.example.splitshare.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.splitshare.ui.components.AuthLayout
import com.example.splitshare.viewmodel.AppViewModelProvider
import com.example.splitshare.viewmodel.CreateProfileViewModel

/** S2 Create profile (US1). */
@Composable
fun CreateProfileScreen(
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AuthLayout(
        title = "Create your profile",
        subtitle = "Friends add you to groups using your email.",
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Name") },
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { error -> @Composable { Text(error) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Email") },
            isError = uiState.emailError != null,
            supportingText = uiState.emailError?.let { error -> @Composable { Text(error) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.phone,
            onValueChange = viewModel::onPhoneChange,
            label = { Text("Phone (optional)") },
            isError = uiState.phoneError != null,
            supportingText = uiState.phoneError?.let { error -> @Composable { Text(error) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )

        Button(onClick = { viewModel.save(onSaved) }, modifier = Modifier.fillMaxWidth()) {
            Text("Sign up")
        }
    }
}
