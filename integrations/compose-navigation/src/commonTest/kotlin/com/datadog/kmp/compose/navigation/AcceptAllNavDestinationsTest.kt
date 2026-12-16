/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation

import androidx.navigation.NavDestination
import com.datadog.tools.random.randomUInt
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AcceptAllNavDestinationsTest {

    private val testedPredicate = AcceptAllNavDestinations()

    private val fakeDestination = NavDestination(navigatorName = "composable").apply {
        route = "screen_${randomUInt()}"
    }

    @Test
    fun `M accept destination W accept`() {
        // When / Then
        assertTrue(testedPredicate.accept(fakeDestination))
    }

    @Test
    fun `M return null W getViewName`() {
        // When / Then
        assertNull(testedPredicate.getViewName(fakeDestination))
    }
}
