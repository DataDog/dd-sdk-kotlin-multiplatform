/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3

import com.datadog.tools.random.randomLong
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AcceptAllNavKeyPredicateTest {

    private val testedPredicate = AcceptAllNavKeyPredicate<Long>()

    private val fakeKey = randomLong()

    @Test
    fun `M accept key W accept`() {
        // When / Then
        assertTrue(testedPredicate.accept(fakeKey))
    }

    @Test
    fun `M return null W getViewName`() {
        // When / Then
        assertNull(testedPredicate.getViewName(fakeKey))
    }
}
