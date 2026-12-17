/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3

import com.datadog.tools.random.randomUInt
import kotlin.test.Test
import kotlin.test.assertEquals

class HashcodeBackStackKeyResolverTest {

    private val testedResolver = HashcodeBackStackKeyResolver<FakeKey>()

    @Test
    fun `M return the same key for equal items W getStableKey`() {
        // Given
        val fakeKey = FakeKey(id = "screen_${randomUInt()}")

        // When
        val stableKey = testedResolver.getStableKey(fakeKey)

        // Then
        assertEquals(fakeKey.hashCode().toString(), stableKey)
        assertEquals(stableKey, testedResolver.getStableKey(fakeKey.copy()))
    }

    private data class FakeKey(val id: String)
}
