/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.sample.ui

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.datadog.kmp.compose.action.trackClick
import com.datadog.kmp.rum.ExperimentalRumApi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalRumApi::class)
@Composable
internal actual fun SampleTopBar(title: String, isBackNavigationAvailable: Boolean, onNavigateBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (isBackNavigationAvailable) {
                TextButton(onClick = trackClick("Back", onClick = onNavigateBack)) { Text("Back") }
            }
        }
    )
}
