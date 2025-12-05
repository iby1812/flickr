package com.app.flickr.presentation.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
actual fun rememberPermissionHandler(): PermissionHandler {
    var isGranted by remember { mutableStateOf(false) }
    val coroutineScope = CoroutineScope(Dispatchers.Main)

    fun checkPermissionStatus() {
        coroutineScope.launch {
            val settings = UNUserNotificationCenter.currentNotificationCenter().getNotificationSettings()
            isGranted = settings.authorizationStatus == UNAuthorizationStatusAuthorized
        }
    }

    LaunchedEffect(Unit) {
        checkPermissionStatus()
    }

    return object : PermissionHandler {
        override val isGranted: Boolean
            get() = isGranted

        override fun launchRequest() {
            coroutineScope.launch {
                val center = UNUserNotificationCenter.currentNotificationCenter()
                val settings = center.getNotificationSettings()
                if (settings.authorizationStatus == UNAuthorizationStatusNotDetermined) {
                    val (granted, _) = center.requestAuthorizationWithOptions(
                        UNAuthorizationOptionAlert or UNAuthorizationOptionBadge or UNAuthorizationOptionSound
                    )
                    isGranted = granted
                } else {
                    // Optional: Guide user to settings if denied
                }
            }
        }
    }
}

private suspend fun UNUserNotificationCenter.getNotificationSettings(): platform.UserNotifications.UNNotificationSettings {
    return suspendCoroutine { continuation ->
        getNotificationSettingsWithCompletionHandler { settings ->
            continuation.resume(settings!!)
        }
    }
}

private suspend fun UNUserNotificationCenter.requestAuthorizationWithOptions(options: platform.UserNotifications.UNAuthorizationOptions): Pair<Boolean, NSError?> {
    return suspendCoroutine { continuation ->
        requestAuthorizationWithOptions(options) { granted, error ->
            continuation.resume(Pair(granted, error))
        }
    }
}
