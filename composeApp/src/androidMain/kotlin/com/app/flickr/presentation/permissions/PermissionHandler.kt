package com.app.flickr.presentation.permissions

import android.Manifest
import android.os.Build
import androidx.compose.runtime.Composable
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

// 1. Define a local interface for the common properties/functions
private interface AppPermissionState {
    val isGranted: Boolean
    fun launchPermissionRequest()
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
actual fun rememberPermissionHandler(): PermissionHandler {
    // 2. The variable will now have the type 'AppPermissionState'
    val permissionState: AppPermissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Use the real permission state from Accompanist
        val accompanistState = rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
        object : AppPermissionState {
            override val isGranted: Boolean
                get() = accompanistState.status.isGranted
            override fun launchPermissionRequest() {
                accompanistState.launchPermissionRequest()
            }
        }
    } else {
        // For older OS versions, return a dummy object that always reports 'granted'
        object : AppPermissionState {
            override val isGranted: Boolean = true
            override fun launchPermissionRequest() { /* Do nothing */ }
        }
    }

    return object : PermissionHandler {
        override val isGranted: Boolean
            get() = permissionState.isGranted

        override fun launchRequest() {
            permissionState.launchPermissionRequest()
        }
    }
}
