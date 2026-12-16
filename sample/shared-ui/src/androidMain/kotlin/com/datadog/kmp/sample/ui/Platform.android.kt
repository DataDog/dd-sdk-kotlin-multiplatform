/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.sample.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.datadog.android.sessionreplay.TextAndInputPrivacy
import com.datadog.android.sessionreplay.compose.sessionReplayTextAndInputPrivacy
import com.datadog.kmp.sample.createTrackedWebView

internal actual fun Modifier.maskAllTextInSessionReplay(): Modifier =
    sessionReplayTextAndInputPrivacy(TextAndInputPrivacy.MASK_ALL)

@Composable
internal actual fun TrackedWebView(modifier: Modifier) {
    AndroidView(
        modifier = modifier,
        factory = ::createTrackedWebView,
        // a new WebView is created each time the screen is shown, so release the old one when leaving it
        onRelease = { webView -> webView.destroy() }
    )
}
