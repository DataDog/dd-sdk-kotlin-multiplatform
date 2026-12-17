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
import com.datadog.kmp.compose.navigation.internal.ComposeNavigationObserver.Companion.COMPOSE_INSTRUMENTATION_TYPE
import com.datadog.kmp.compose.navigation.internal.ComposeNavigationObserver.Companion.INSTRUMENTATION_TYPE_ATTRIBUTE
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate
import com.datadog.tools.random.randomUInt
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verify.VerifyMode.Companion.not
import dev.mokkery.verifyNoMoreCalls
import kotlin.test.BeforeTest
import kotlin.test.Test

class ComposeNavigationObserverTest {

    private val mockRumMonitor = mock<RumMonitor>()
    private val mockNavController = mock<NavController>()
    private val mockDestinationPredicate = mock<ComponentPredicate<NavDestination>>()
    private val mockLifecycleOwner = mock<LifecycleOwner>()

    private val fakeRoute = randomRoute()
    private val fakeDestination = NavDestination(navigatorName = "composable").apply { route = fakeRoute }
    private val instrumentationTypeAttributes = mapOf(INSTRUMENTATION_TYPE_ATTRIBUTE to COMPOSE_INSTRUMENTATION_TYPE)

    private lateinit var testedObserver: ComposeNavigationObserver

    @BeforeTest
    fun `set up`() {
        every { mockDestinationPredicate.accept(fakeDestination) } returns true
        every { mockDestinationPredicate.getViewName(fakeDestination) } returns null
        testedObserver = createObserver(isArgumentsTrackingEnabled = true)
    }

    // region onDestinationChanged

    @Test
    fun `M start view named after the route W onDestinationChanged and no custom view name`() {
        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with custom name W onDestinationChanged and custom view name`() {
        // Given
        val fakeViewName = randomRoute()
        every { mockDestinationPredicate.getViewName(fakeDestination) } returns fakeViewName

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view named after the route W onDestinationChanged and blank custom view name`() {
        // Given
        every { mockDestinationPredicate.getViewName(fakeDestination) } returns " "

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
    }

    @Test
    fun `M not start view W onDestinationChanged and destination not accepted`() {
        // Given
        every { mockDestinationPredicate.accept(fakeDestination) } returns false

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M not start view W onDestinationChanged and destination without route`() {
        // Given
        val destinationWithoutRoute = NavDestination(navigatorName = "composable")
        every { mockDestinationPredicate.accept(destinationWithoutRoute) } returns true

        // When
        testedObserver.onDestinationChanged(mockNavController, destinationWithoutRoute, arguments = null)

        // Then
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M keep active view W onDestinationChanged and destination not accepted`() {
        // Given
        val rejectedDestination = NavDestination(navigatorName = "composable").apply { route = randomRoute() }
        every { mockDestinationPredicate.accept(rejectedDestination) } returns false
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // When
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)

        // Then
        verify(not) { mockRumMonitor.stopView(any(), any()) }
    }

    @Test
    fun `M restart last started view W onDestinationChanged after ON_PAUSE and destination not accepted`() {
        // Given
        val rejectedDestination = NavDestination(navigatorName = "composable").apply { route = randomRoute() }
        every { mockDestinationPredicate.accept(rejectedDestination) } returns false
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // When
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)

        // Then
        verify(exactly(2)) { mockRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with current predicate W onDestinationChanged and predicate changed after creation`() {
        // Given
        val fakeViewName = randomRoute()
        val mockLaterDestinationPredicate = mock<ComponentPredicate<NavDestination>>()
        every { mockLaterDestinationPredicate.accept(fakeDestination) } returns true
        every { mockLaterDestinationPredicate.getViewName(fakeDestination) } returns fakeViewName
        var currentDestinationPredicate = mockDestinationPredicate
        testedObserver = ComposeNavigationObserver(
            isArgumentsTrackingEnabledProvider = { true },
            destinationPredicateProvider = { currentDestinationPredicate },
            navController = mockNavController,
            rumMonitorProvider = { mockRumMonitor }
        )
        currentDestinationPredicate = mockLaterDestinationPredicate

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verify { mockRumMonitor.startView(fakeRoute, fakeViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with current RUM monitor W onDestinationChanged and RUM monitor changed after creation`() {
        // Given
        val mockLaterRumMonitor = mock<RumMonitor>()
        var currentRumMonitor = mockRumMonitor
        testedObserver = ComposeNavigationObserver(
            isArgumentsTrackingEnabledProvider = { true },
            destinationPredicateProvider = { mockDestinationPredicate },
            navController = mockNavController,
            rumMonitorProvider = { currentRumMonitor }
        )
        currentRumMonitor = mockLaterRumMonitor

        // When
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // Then
        verify { mockLaterRumMonitor.startView(fakeRoute, fakeRoute, instrumentationTypeAttributes) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    // endregion

    // region onStateChanged

    @Test
    fun `M add destination listener W onStateChanged and ON_RESUME`() {
        // When
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // Then
        verify { mockNavController.addOnDestinationChangedListener(testedObserver) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M stop active view and remove destination listener W onStateChanged and ON_PAUSE`() {
        // Given
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // When
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verify {
            mockRumMonitor.stopView(fakeRoute, emptyMap())
            mockNavController.removeOnDestinationChangedListener(testedObserver)
        }
    }

    @Test
    fun `M only remove destination listener W onStateChanged and ON_PAUSE and no active view`() {
        // When
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verify { mockNavController.removeOnDestinationChangedListener(testedObserver) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M stop started view W onStateChanged and ON_PAUSE after destination not accepted`() {
        // Given
        val rejectedDestination = NavDestination(navigatorName = "composable").apply { route = randomRoute() }
        every { mockDestinationPredicate.accept(rejectedDestination) } returns false
        every { mockNavController.currentDestination } returns rejectedDestination
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)
        testedObserver.onDestinationChanged(mockNavController, rejectedDestination, arguments = null)

        // When
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verify(exactly(1)) { mockRumMonitor.stopView(fakeRoute, emptyMap()) }
        verify(not) { mockRumMonitor.stopView(any(), any()) }
    }

    @Test
    fun `M ignore event W onStateChanged and other lifecycle events`() {
        // Given
        val otherEvents = Lifecycle.Event.entries - Lifecycle.Event.ON_RESUME - Lifecycle.Event.ON_PAUSE

        // When
        otherEvents.forEach { testedObserver.onStateChanged(mockLifecycleOwner, it) }

        // Then
        verify(not) { mockNavController.addOnDestinationChangedListener(any()) }
        verify(not) { mockNavController.removeOnDestinationChangedListener(any()) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    // endregion

    // region onDispose

    @Test
    fun `M stop active view and remove destination listener W onDispose`() {
        // Given
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)

        // When
        testedObserver.onDispose()

        // Then
        verify {
            mockNavController.removeOnDestinationChangedListener(testedObserver)
            mockRumMonitor.stopView(fakeRoute, emptyMap())
        }
    }

    @Test
    fun `M not stop view again W onDispose after ON_PAUSE`() {
        // Given
        testedObserver.onDestinationChanged(mockNavController, fakeDestination, arguments = null)
        testedObserver.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // When
        testedObserver.onDispose()

        // Then
        verify(exactly(1)) { mockRumMonitor.stopView(any(), any()) }
    }

    @Test
    fun `M only remove destination listener W onDispose and no active view`() {
        // When
        testedObserver.onDispose()

        // Then
        verify { mockNavController.removeOnDestinationChangedListener(testedObserver) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    // endregion

    private fun createObserver(isArgumentsTrackingEnabled: Boolean) = ComposeNavigationObserver(
        isArgumentsTrackingEnabledProvider = { isArgumentsTrackingEnabled },
        destinationPredicateProvider = { mockDestinationPredicate },
        navController = mockNavController,
        rumMonitorProvider = { mockRumMonitor }
    )

    private fun randomRoute() = "screen_${randomUInt()}"
}
