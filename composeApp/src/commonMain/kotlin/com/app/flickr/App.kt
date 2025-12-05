package com.app.flickr

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.app.flickr.presentation.navigation.AppNavigation
import org.koin.core.module.Module

@Composable
fun App(platformModules: List<Module> = emptyList()) {
    MaterialTheme {
        AppNavigation()
    }
}
