/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.savedstate.SavedState
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * Tracks the destinations of [navController] as RUM views while the hosting lifecycle is resumed. Follows
 * `ComposeNavigationObserver` from `dd-sdk-android-compose`: a destination which isn't tracked keeps the previous view
 * active, as the previous screen may still be visible (dialog destinations, short technical steps). Unlike it, on
 * pause and on dispose, the view stopped is the one this observer started, not the current destination, and that view
 * is started again on resume if the current destination still isn't tracked.
 */
internal class ComposeNavigationObserver(
    // the parameters of the effect may change after the observer is created, so the latest ones are read on each use
    private val isArgumentsTrackingEnabledProvider: () -> Boolean,
    private val destinationPredicateProvider: () -> ComponentPredicate<NavDestination>,
    private val navController: NavController,
    // RUM may be enabled after the observer is created, so the monitor is resolved on each use
    private val rumMonitorProvider: () -> RumMonitor
) : LifecycleEventObserver, NavController.OnDestinationChangedListener {

    // all the callbacks are called on the main thread
    private var activeViewKey: String? = null
    private var lastStartedView: TrackedView? = null

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_RESUME) {
            // once listener is added, it will receive current destination if available
            navController.addOnDestinationChangedListener(this)
        } else if (event == Lifecycle.Event.ON_PAUSE) {
            stopActiveView()
            navController.removeOnDestinationChangedListener(this)
        }
    }

    override fun onDestinationChanged(
        controller: NavController,
        destination: NavDestination,
        arguments: SavedState?
    ) {
        val view = resolveView(destination, arguments)
        if (view != null) {
            startView(view)
        } else if (activeViewKey == null) {
            // no view is active only on resume, when the current destination is replayed to the listener
            lastStartedView?.let { startView(it) }
        }
    }

    fun onDispose() {
        // ON_PAUSE isn't dispatched when the effect leaves the composition while the lifecycle is resumed
        navController.removeOnDestinationChangedListener(this)
        stopActiveView()
    }

    private fun resolveView(destination: NavDestination, arguments: SavedState?): TrackedView? {
        val route = destination.route ?: return null
        return resolveViewName(destination, route)?.let { viewName ->
            val argumentsAttributes = if (isArgumentsTrackingEnabledProvider()) {
                arguments.toViewAttributes()
            } else {
                emptyMap()
            }
            TrackedView(key = route, name = viewName, argumentsAttributes = argumentsAttributes)
        }
    }

    private fun resolveViewName(destination: NavDestination, route: String): String? {
        val destinationPredicate = destinationPredicateProvider()
        return if (destinationPredicate.accept(destination)) {
            destinationPredicate.getViewName(destination)?.takeIf { it.isNotBlank() } ?: route
        } else {
            null
        }
    }

    private fun startView(view: TrackedView) {
        val attributes = buildMap {
            // a restarted view must not send arguments if their tracking was disabled after it was first started
            if (isArgumentsTrackingEnabledProvider()) putAll(view.argumentsAttributes)
            put(INSTRUMENTATION_TYPE_ATTRIBUTE, COMPOSE_INSTRUMENTATION_TYPE)
        }
        rumMonitorProvider().startView(key = view.key, name = view.name, attributes = attributes)
        activeViewKey = view.key
        lastStartedView = view
    }

    private fun stopActiveView() {
        activeViewKey?.let { rumMonitorProvider().stopView(it) }
        activeViewKey = null
    }

    private class TrackedView(val key: String, val name: String, val argumentsAttributes: Map<String, Any?>)

    internal companion object {
        // cross-platform attribute read by dd-sdk-android and dd-sdk-ios to report the view instrumentation in
        // telemetry. dd-sdk-ios removes it from the view attributes, dd-sdk-android (as of 3.17.0) keeps it there.
        internal const val INSTRUMENTATION_TYPE_ATTRIBUTE = "_dd.instrumentation_type"

        // same value as the one reported by the Compose integration of dd-sdk-android
        internal const val COMPOSE_INSTRUMENTATION_TYPE = "compose"
    }
}
