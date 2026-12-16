/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.sample.ui

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.datadog.kmp.sample.PlatformActions
import com.datadog.kmp.sample.SampleScreen

/**
 * Root of the sample application UI, shared between Android and iOS.
 *
 * @param platformActions native platform actions to display along with the shared ones.
 */
@Composable
fun SampleApp(platformActions: PlatformActions = PlatformActions.NONE) {
    SampleTheme {
        val backStack = rememberSaveable(saver = BackStackSaver) { mutableStateListOf(SampleScreen.HOME) }
        RumViewTrackingEffect(backStack)

        val navigateBack = {
            if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        }

        Scaffold(
            topBar = {
                SampleTopBar(
                    title = backStack.last().screenName,
                    isBackNavigationAvailable = backStack.size > 1,
                    onNavigateBack = { navigateBack() }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { contentPadding ->
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.fillMaxSize().padding(contentPadding),
                onBack = { navigateBack() },
                transitionSpec = { slideTransition(isForward = true) },
                popTransitionSpec = { slideTransition(isForward = false) },
                predictivePopTransitionSpec = { slideTransition(isForward = false) },
                entryProvider = { screen ->
                    NavEntry(screen) {
                        when (screen) {
                            SampleScreen.HOME -> HomeScreen(onNavigate = { nextScreen -> backStack.add(nextScreen) })
                            SampleScreen.LOGS -> LogsScreen(platformActions.logs)
                            SampleScreen.CRASH -> CrashScreen(platformActions.crash)
                            SampleScreen.RUM -> RumScreen(platformActions.rum)
                            SampleScreen.WEBVIEW -> TrackedWebView(Modifier.fillMaxSize())
                        }
                    }
                }
            )
        }
    }
}

private const val TRANSITION_DURATION_MS = 300

private val BackStackSaver = listSaver<SnapshotStateList<SampleScreen>, String>(
    save = { backStack -> backStack.map { it.name } },
    restore = { names -> names.map { SampleScreen.valueOf(it) }.toMutableStateList() }
)

private fun slideTransition(isForward: Boolean): ContentTransform {
    val direction = if (isForward) 1 else -1
    val enter = slideInHorizontally(
        initialOffsetX = { fullWidth -> direction * fullWidth },
        animationSpec = tween(TRANSITION_DURATION_MS)
    ) + fadeIn()
    val exit = slideOutHorizontally(
        targetOffsetX = { fullWidth -> -direction * fullWidth },
        animationSpec = tween(TRANSITION_DURATION_MS)
    ) + fadeOut()
    return enter togetherWith exit
}
