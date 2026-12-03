package com.example.splitshare.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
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
import com.example.splitshare.viewmodel.LoginViewModel

/** S1 Login (US3): log in with an existing profile, or choose to sign up. */
@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onCreateProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AuthLayout(
        title = "Welcome to SplitShare",
        subtitle = "Split shared expenses with your friends, even when you're offline.",
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Email") },
            isError = uiState.error != null,
            supportingText = uiState.error?.let { error -> @Composable { Text(error) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { viewModel.logIn(onLoggedIn = onLoggedIn) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Log in")
        }

        Text(text = "New to SplitShare?", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        OutlinedButton(
            onClick = onCreateProfile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Sign up")
        }
    }
}
