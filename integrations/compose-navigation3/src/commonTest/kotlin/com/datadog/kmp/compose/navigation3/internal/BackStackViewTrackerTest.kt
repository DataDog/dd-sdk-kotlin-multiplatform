/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3.internal

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.datadog.kmp.compose.navigation3.AttributesResolver
import com.datadog.kmp.compose.navigation3.BackStackKeyResolver
import com.datadog.kmp.compose.navigation3.internal.BackStackViewTracker.Companion.COMPOSE_INSTRUMENTATION_TYPE
import com.datadog.kmp.compose.navigation3.internal.BackStackViewTracker.Companion.INSTRUMENTATION_TYPE_ATTRIBUTE
import com.datadog.kmp.rum.RumMonitor
import com.datadog.kmp.rum.tracking.ComponentPredicate
import com.datadog.tools.random.randomInt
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

class BackStackViewTrackerTest {

    private val mockRumMonitor = mock<RumMonitor>()
    private val mockKeyPredicate = mock<ComponentPredicate<FakeKey>>()
    private val mockBackStackKeyResolver = mock<BackStackKeyResolver<FakeKey>>()
    private val mockLifecycleOwner = mock<LifecycleOwner>()

    private val fakeKey = FakeKey(id = "screen_${randomUInt()}")
    private val fakeViewKey = "view_${randomUInt()}"
    private val fakeDefaultViewName = checkNotNull(FakeKey::class.qualifiedName)
    private val instrumentationTypeAttributes = mapOf(INSTRUMENTATION_TYPE_ATTRIBUTE to COMPOSE_INSTRUMENTATION_TYPE)

    private lateinit var testedTracker: BackStackViewTracker<FakeKey>

    @BeforeTest
    fun `set up`() {
        every { mockKeyPredicate.accept(fakeKey) } returns true
        every { mockKeyPredicate.getViewName(fakeKey) } returns null
        every { mockBackStackKeyResolver.getStableKey(fakeKey) } returns fakeViewKey
        testedTracker = createTracker()
    }

    // region onTopKeyChanged

    @Test
    fun `M start view named after the key class W onTopKeyChanged and resumed`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify { mockRumMonitor.startView(fakeViewKey, fakeDefaultViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with custom name W onTopKeyChanged and custom view name`() {
        // Given
        val fakeViewName = "name_${randomUInt()}"
        every { mockKeyPredicate.getViewName(fakeKey) } returns fakeViewName
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify { mockRumMonitor.startView(fakeViewKey, fakeViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view named after the key class W onTopKeyChanged and blank custom view name`() {
        // Given
        every { mockKeyPredicate.getViewName(fakeKey) } returns " "
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify { mockRumMonitor.startView(fakeViewKey, fakeDefaultViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with resolved attributes W onTopKeyChanged and attributes resolver`() {
        // Given
        val fakeAttributes = mapOf("id" to fakeKey.id, "position" to randomInt())
        val mockAttributesResolver = mock<AttributesResolver<FakeKey>>()
        every { mockAttributesResolver.resolveAttributes(fakeKey) } returns fakeAttributes
        testedTracker = createTracker(attributesResolver = mockAttributesResolver)
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify {
            mockRumMonitor.startView(fakeViewKey, fakeDefaultViewName, fakeAttributes + instrumentationTypeAttributes)
        }
    }

    @Test
    fun `M not start view W onTopKeyChanged and not resumed`() {
        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M not start view again W onTopKeyChanged and same key`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onTopKeyChanged(fakeKey.copy())

        // Then
        verify(exactly(1)) { mockRumMonitor.startView(any(), any(), any()) }
    }

    @Test
    fun `M keep active view W onTopKeyChanged and key not accepted`() {
        // Given
        val rejectedKey = FakeKey(id = "rejected_${randomUInt()}")
        every { mockKeyPredicate.accept(rejectedKey) } returns false
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onTopKeyChanged(rejectedKey)

        // Then
        verify(exactly(1)) { mockRumMonitor.startView(any(), any(), any()) }
        verify(not) { mockRumMonitor.stopView(any(), any()) }
    }

    @Test
    fun `M stop active view W onTopKeyChanged and empty back stack`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onTopKeyChanged(null)

        // Then
        verify { mockRumMonitor.stopView(fakeViewKey, emptyMap()) }
    }

    @Test
    fun `M start view with current key predicate W onTopKeyChanged and key predicate changed after creation`() {
        // Given
        val fakeViewName = "name_${randomUInt()}"
        val mockLaterKeyPredicate = mock<ComponentPredicate<FakeKey>>()
        every { mockLaterKeyPredicate.accept(fakeKey) } returns true
        every { mockLaterKeyPredicate.getViewName(fakeKey) } returns fakeViewName
        var currentKeyPredicate = mockKeyPredicate
        testedTracker = BackStackViewTracker(
            keyPredicateProvider = { currentKeyPredicate },
            backStackKeyResolverProvider = { mockBackStackKeyResolver },
            attributesResolverProvider = { NoOpAttributesResolver() },
            rumMonitorProvider = { mockRumMonitor }
        )
        currentKeyPredicate = mockLaterKeyPredicate
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify { mockRumMonitor.startView(fakeViewKey, fakeViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view with current RUM monitor W onTopKeyChanged and RUM monitor changed after creation`() {
        // Given
        val mockLaterRumMonitor = mock<RumMonitor>()
        var currentRumMonitor = mockRumMonitor
        testedTracker = BackStackViewTracker(
            keyPredicateProvider = { mockKeyPredicate },
            backStackKeyResolverProvider = { mockBackStackKeyResolver },
            attributesResolverProvider = { NoOpAttributesResolver() },
            rumMonitorProvider = { currentRumMonitor }
        )
        currentRumMonitor = mockLaterRumMonitor
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // When
        testedTracker.onTopKeyChanged(fakeKey)

        // Then
        verify { mockLaterRumMonitor.startView(fakeViewKey, fakeDefaultViewName, instrumentationTypeAttributes) }
        verifyNoMoreCalls(mockRumMonitor)
    }

    // endregion

    // region onStateChanged

    @Test
    fun `M not restart view W onStateChanged and ON_RESUME after empty back stack`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)
        testedTracker.onTopKeyChanged(null)
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // Then
        verify(exactly(1)) { mockRumMonitor.startView(any(), any(), any()) }
    }

    @Test
    fun `M restart last started view W onStateChanged and ON_RESUME and top key not accepted`() {
        // Given
        val rejectedKey = FakeKey(id = "rejected_${randomUInt()}")
        every { mockKeyPredicate.accept(rejectedKey) } returns false
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)
        testedTracker.onTopKeyChanged(rejectedKey)
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // Then
        verify(exactly(2)) { mockRumMonitor.startView(fakeViewKey, fakeDefaultViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M start view of top key W onStateChanged and ON_RESUME`() {
        // Given
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)

        // Then
        verify { mockRumMonitor.startView(fakeViewKey, fakeDefaultViewName, instrumentationTypeAttributes) }
    }

    @Test
    fun `M stop active view W onStateChanged and ON_PAUSE`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verify { mockRumMonitor.stopView(fakeViewKey, emptyMap()) }
    }

    @Test
    fun `M stop started view W onStateChanged and ON_PAUSE after key not accepted`() {
        // Given
        val rejectedKey = FakeKey(id = "rejected_${randomUInt()}")
        every { mockKeyPredicate.accept(rejectedKey) } returns false
        every { mockBackStackKeyResolver.getStableKey(rejectedKey) } returns "view_${randomUInt()}"
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)
        testedTracker.onTopKeyChanged(rejectedKey)

        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verify(exactly(1)) { mockRumMonitor.stopView(fakeViewKey, emptyMap()) }
        verify(not) { mockRumMonitor.stopView(any(), any()) }
    }

    @Test
    fun `M not stop view W onStateChanged and ON_PAUSE and no active view`() {
        // When
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // Then
        verifyNoMoreCalls(mockRumMonitor)
    }

    @Test
    fun `M ignore event W onStateChanged and other lifecycle events`() {
        // Given
        val otherEvents = Lifecycle.Event.entries - Lifecycle.Event.ON_RESUME - Lifecycle.Event.ON_PAUSE
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        otherEvents.forEach { testedTracker.onStateChanged(mockLifecycleOwner, it) }

        // Then
        verifyNoMoreCalls(mockRumMonitor)
    }

    // endregion

    // region onDispose

    @Test
    fun `M stop active view W onDispose`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)

        // When
        testedTracker.onDispose()

        // Then
        verify { mockRumMonitor.stopView(fakeViewKey, emptyMap()) }
    }

    @Test
    fun `M not stop view again W onDispose after ON_PAUSE`() {
        // Given
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_RESUME)
        testedTracker.onTopKeyChanged(fakeKey)
        testedTracker.onStateChanged(mockLifecycleOwner, Lifecycle.Event.ON_PAUSE)

        // When
        testedTracker.onDispose()

        // Then
        verify(exactly(1)) { mockRumMonitor.stopView(any(), any()) }
    }

    // endregion

    private fun createTracker(
        attributesResolver: AttributesResolver<FakeKey> = NoOpAttributesResolver()
    ) = BackStackViewTracker(
        keyPredicateProvider = { mockKeyPredicate },
        backStackKeyResolverProvider = { mockBackStackKeyResolver },
        attributesResolverProvider = { attributesResolver },
        rumMonitorProvider = { mockRumMonitor }
    )

    private data class FakeKey(val id: String)
}
