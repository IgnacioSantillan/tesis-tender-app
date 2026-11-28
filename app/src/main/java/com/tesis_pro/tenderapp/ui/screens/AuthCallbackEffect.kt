package com.tesis_pro.tenderapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
internal fun AuthCallbackEffect(
    uri: String?,
    viewModel: AuthViewModel,
    openAuth: () -> Unit,
    consumed: (String) -> Unit,
) {
    LaunchedEffect(uri) {
        if (!uri.isNullOrBlank()) {
            viewModel.onAuthCallback(uri)
            openAuth()
            consumed(uri)
        }
    }
}
