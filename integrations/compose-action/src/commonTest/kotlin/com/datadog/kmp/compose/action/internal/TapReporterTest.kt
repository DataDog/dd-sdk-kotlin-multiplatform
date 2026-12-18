/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action.internal

import com.datadog.kmp.rum.RumActionType
import com.datadog.kmp.rum.RumMonitor
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.random.Random
import kotlin.test.Test

class TapReporterTest {

    private val mockRumMonitor = mock<RumMonitor>()

    private val fakeTargetName = randomName()
    private val fakeAttributes = mapOf<String, Any?>(randomName() to randomName())

    @Test
    fun `M add TAP action with target title W report`() {
        // Given
        val testedTapReporter = TapReporter(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            attributesProvider = { fakeAttributes }
        )

        // When
        testedTapReporter.report()

        // Then
        verify {
            mockRumMonitor.addAction(
                RumActionType.TAP,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    @Test
    fun `M add action with current name and attributes W report and values updated`() {
        // Given
        var targetName = randomName()
        var attributes = mapOf<String, Any?>(randomName() to randomName())
        val testedTapReporter = TapReporter(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { targetName },
            attributesProvider = { attributes }
        )
        targetName = fakeTargetName
        attributes = fakeAttributes

        // When
        testedTapReporter.report()

        // Then
        verify {
            mockRumMonitor.addAction(
                RumActionType.TAP,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    private fun randomName(): String = List(Random.nextInt(1, 20)) { ('a'..'z').random() }.joinToString("")
}
