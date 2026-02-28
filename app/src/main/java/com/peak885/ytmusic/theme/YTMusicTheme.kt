package com.peak885.ytmusic.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material.MaterialTheme

@Composable
fun YTMusicTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme {
        content()
    }
}