/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.datadog.kmp.compose.navigation3.AttributesResolver
import com.datadog.kmp.compose.navigation3.BackStackKeyResolver
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * Tracks the top key of a back stack as a RUM view while the hosting lifecycle is resumed. Follows
 * `Navigation3TrackingEffect` from `dd-sdk-android-compose`: a key which isn't tracked keeps the previous view active,
 * as the previous screen may still be visible. Unlike it, on pause and on dispose, the view stopped is the one this
 * tracker started, not the current top key, and that view is started again on resume if the top key still isn't
 * tracked. An empty back stack stops the active view, as no screen of the back stack is displayed anymore.
 */
internal class BackStackViewTracker<T : Any>(
    // the parameters of the effect may change after the tracker is created, so the latest ones are read on each use
    private val keyPredicateProvider: () -> ComponentPredicate<T>,
    private val backStackKeyResolverProvider: () -> BackStackKeyResolver<T>,
    private val attributesResolverProvider: () -> AttributesResolver<T>,
    // RUM may be enabled after the tracker is created, so the monitor is resolved on each use
    private val rumMonitorProvider: () -> RumMonitor
) : LifecycleEventObserver {

    // all the callbacks are called on the main thread
    private var topKey: T? = null
    private var isResumed = false
    private var activeViewKey: String? = null
    private var lastStartedKey: T? = null

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_RESUME) {
            isResumed = true
            topKey?.let { key ->
                if (!startView(key)) {
                    lastStartedKey?.let { startView(it) }
                }
            }
        } else if (event == Lifecycle.Event.ON_PAUSE) {
            isResumed = false
            stopActiveView()
        }
    }

    fun onTopKeyChanged(key: T?) {
        if (key == topKey) return
        topKey = key
        if (key == null) {
            stopActiveView()
            lastStartedKey = null
        } else if (isResumed) {
            startView(key)
        }
    }

    fun onDispose() {
        // ON_PAUSE isn't dispatched when the effect leaves the composition while the lifecycle is resumed
        stopActiveView()
    }

    private fun startView(key: T): Boolean {
        val view = resolveView(key) ?: return false
        rumMonitorProvider().startView(key = view.key, name = view.name, attributes = view.attributes)
        activeViewKey = view.key
        lastStartedKey = key
        return true
    }

    private fun resolveView(key: T): TrackedView? {
        val keyPredicate = keyPredicateProvider()
        return if (keyPredicate.accept(key)) {
            TrackedView(
                key = backStackKeyResolverProvider().getStableKey(key),
                name = keyPredicate.getViewName(key)?.takeIf { it.isNotBlank() } ?: defaultViewName(key),
                attributes = attributesResolverProvider().resolveAttributes(key) +
                    (INSTRUMENTATION_TYPE_ATTRIBUTE to COMPOSE_INSTRUMENTATION_TYPE)
            )
        } else {
            null
        }
    }

    private fun stopActiveView() {
        activeViewKey?.let { rumMonitorProvider().stopView(it) }
        activeViewKey = null
    }

    // same as dd-sdk-android, which uses the canonical class name of the key
    private fun defaultViewName(key: T): String = key::class.qualifiedName ?: key::class.simpleName ?: key.toString()

    private class TrackedView(val key: String, val name: String, val attributes: Map<String, Any?>)

    internal companion object {
        // cross-platform attribute read by dd-sdk-android and dd-sdk-ios to report the view instrumentation in
        // telemetry. dd-sdk-ios removes it from the view attributes, dd-sdk-android (as of 3.17.0) keeps it there.
        internal const val INSTRUMENTATION_TYPE_ATTRIBUTE = "_dd.instrumentation_type"

        // same value as the one reported by the Compose integration of dd-sdk-android
        internal const val COMPOSE_INSTRUMENTATION_TYPE = "compose"
    }
}
