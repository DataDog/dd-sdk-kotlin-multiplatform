/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import com.datadog.kmp.compose.navigation.internal.ComposeNavigationObserver
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * A side effect which should be used to track view navigation with the Navigation for Compose setup.
 *
 * Each destination of [navController] is tracked as a RUM View, keyed and named by its route. The active view is
 * stopped when the hosting lifecycle is paused (for example when the application goes to the background) and started
 * again when it is resumed. It is also stopped when this effect leaves the composition. A destination rejected by
 * [destinationPredicate] keeps the previous view active.
 *
 * @param navController [NavController] to watch
 * @param trackArguments whether to track navigation arguments
 * @param destinationPredicate to accept the [NavDestination] that will be taken into account as
 * valid RUM View events.
 */
@Composable
@NonRestartableComposable
fun NavigationViewTrackingEffect(
    navController: NavController,
    trackArguments: Boolean = true,
    destinationPredicate: ComponentPredicate<NavDestination> = AcceptAllNavDestinations()
) {
    val isArgumentsTrackingEnabled by rememberUpdatedState(trackArguments)
    val currentDestinationPredicate by rememberUpdatedState(destinationPredicate)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, navController) {
        val observer = ComposeNavigationObserver(
            isArgumentsTrackingEnabledProvider = { isArgumentsTrackingEnabled },
            destinationPredicateProvider = { currentDestinationPredicate },
            navController = navController,
            rumMonitorProvider = { RumMonitor.get() }
        )
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            observer.onDispose()
        }
    }
}
