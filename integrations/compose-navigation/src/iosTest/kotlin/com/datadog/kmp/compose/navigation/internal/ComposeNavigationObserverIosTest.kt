/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.savedstate.savedState
import com.datadog.kmp.compose.navigation.internal.ComposeNavigationObserver.Companion.COMPOSE_INSTRUMENTATION_TYPE
import com.datadog.kmp.compose.navigation.internal.ComposeNavigationObserver.Companion.INSTRUMENTATION_TYPE_ATTRIBUTE
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate
import com.datadog.tools.random.randomUInt
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Covers navigation arguments, which can't be created in the Android host tests (SavedState is android.os.Bundle
 * there). Other cases are covered by [ComposeNavigationObserverTest].
 */
class ComposeNavigationObserverIosTest {

    private val mockRumMonitor = mock<RumMonitor>()
    private val mockNavController = mock<NavController>()
    private val mockDestinationPredicate = mock<ComponentPredicate<NavDestination>>()
    private val mockLifecycleOwner = mock<LifecycleOwner>()

    private val fakeRoute = "screen_${randomUInt()}"
    private val fakeDestination = NavDestination(navigatorName = "composable").apply { route = fakeRoute }
    private val instrumentationTypeAttributes = mapOf(INSTRUMENTATION_TYPE_ATTRIBUTE to COMPOSE_INSTRUMENTATION_TYPE)
    private val fakeArguments = savedState { putString("id", "id_${randomUInt()}") }

    @BeforeTest
    fun `set up`() {
        every { mockDestinationPredicate.accept(fakeDestination) } returns true
        every { mockDestinationPredicate.getViewName(fakeDestination) } returns null
    }

    @Test
    fun `M start view with arguments as attributes W onDestinationChanged and arguments tracking enabled`() {
        // Given
        val testedObserver = createObserver(isArgumentsTrackingEnabled = true)

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, fakeArguments)

        // Then
        verify {
            mockRumMonitor.startView(
                fakeRoute,
                fakeRoute,
                fakeArguments.toViewAttributes() + instrumentationTypeAttributes
            )
        }
    }

    @Test
    fun `M start view without attributes W onDestinationChanged and arguments tracking disabled`() {
        // Given
        val testedObserver = createObserver(isArgumentsTrackingEnabled = false)

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, fakeArguments)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
    }

    @Test
    fun `M restart view without arguments W onDestinationChanged after ON_PAUSE and arguments tracking disabled`() {
        // Given
        var isArgumentsTrackingEnabled = true
        val testedObserver = ComposeNavigationObserver(
            isArgumentsTrackingEnabledProvider = { isArgumentsTrackingEnabled },
            destinationPredicateProvider = { mockDestinationPredicate },
            navController = mockNavController,
            rumMonitorProvider = { mockRumMonitor }
        )
        val rejectedDestination = NavDestination(navigatorName = "composable").apply {
            route =
                "rejected_${randomUInt()}"
        }
        every { mockDestinationPredicate.accept(rejectedDestination) } returns false
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, fakeArguments)
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)
        isArgumentsTrackingEnabled = false

        // When
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
    }

    private fun createObserver(isArgumentsTrackingEnabled: Boolean) = ComposeNavigationObserver(
        isArgumentsTrackingEnabledProvider = { isArgumentsTrackingEnabled },
        destinationPredicateProvider = { mockDestinationPredicate },
        navController = mockNavController,
        rumMonitorProvider = { mockRumMonitor }
    )
}
