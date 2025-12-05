package com.app.flickr.presentation.permissions

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPermissionHandler(): PermissionHandler

interface PermissionHandler {
    val isGranted: Boolean
    fun launchRequest()
}