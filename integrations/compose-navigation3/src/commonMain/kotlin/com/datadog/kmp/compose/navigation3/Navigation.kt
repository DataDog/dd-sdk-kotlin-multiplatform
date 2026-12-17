/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.datadog.kmp.compose.navigation3.internal.BackStackViewTracker
import com.datadog.kmp.compose.navigation3.internal.NoOpAttributesResolver
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * A side effect which should be used to track view navigation with the Navigation 3 for Compose setup.
 *
 * The top key of [backStack] is tracked as a RUM View. The active view is stopped when the hosting lifecycle is paused
 * (for example when the application goes to the background) and started again when it is resumed. It is also stopped
 * when this effect leaves the composition or when the back stack becomes empty. A key rejected by [keyPredicate] keeps
 * the previous view active.
 *
 * @param T the type of the key of navigation back stack.
 * @param backStack back stack of the navigation to watch.
 * @param keyPredicate to accept the back stack key that will be taken into account as
 * valid RUM View events.
 * @param backStackKeyResolver to resolve stable keys for the back stack keys.
 * @param attributesResolver to resolve attributes for the current back stack key.
 */
@Composable
@NonRestartableComposable
fun <T : Any> NavigationViewTrackingEffect(
    backStack: List<T>,
    keyPredicate: ComponentPredicate<T> = AcceptAllNavKeyPredicate(),
    backStackKeyResolver: BackStackKeyResolver<T> = HashcodeBackStackKeyResolver(),
    attributesResolver: AttributesResolver<T> = NoOpAttributesResolver()
) {
    val currentKeyPredicate by rememberUpdatedState(keyPredicate)
    val currentBackStackKeyResolver by rememberUpdatedState(backStackKeyResolver)
    val currentAttributesResolver by rememberUpdatedState(attributesResolver)
    val lifecycleOwner = LocalLifecycleOwner.current
    val tracker = remember(lifecycleOwner) {
        BackStackViewTracker(
            keyPredicateProvider = { currentKeyPredicate },
            backStackKeyResolverProvider = { currentBackStackKeyResolver },
            attributesResolverProvider = { currentAttributesResolver },
            rumMonitorProvider = { RumMonitor.get() }
        )
    }
    DisposableEffect(lifecycleOwner, tracker) {
        lifecycleOwner.lifecycle.addObserver(tracker)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(tracker)
            tracker.onDispose()
        }
    }
    val topKey = backStack.lastOrNull()
    SideEffect {
        tracker.onTopKeyChanged(topKey)
    }
}
