/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.savedstate.SavedState
import androidx.savedstate.savedState
import com.datadog.tools.random.randomBoolean
import com.datadog.tools.random.randomInt
import com.datadog.tools.random.randomLong
import com.datadog.tools.random.randomUInt
import kotlin.test.Test
import kotlin.test.assertEquals

class SavedStateExtTest {

    @Test
    fun `M return empty map W toViewAttributes and no arguments`() {
        // Given
        val arguments: SavedState? = null

        // When / Then
        assertEquals(emptyMap(), arguments.toViewAttributes())
    }

    @Test
    fun `M prefix argument names W toViewAttributes`() {
        // Given
        val fakeString = "value_${randomUInt()}"
        val fakeInt = randomInt()
        val fakeLong = randomLong()
        val fakeBoolean = randomBoolean()
        val arguments = savedState {
            putString("string", fakeString)
            putInt("int", fakeInt)
            putLong("long", fakeLong)
            putBoolean("boolean", fakeBoolean)
            putNull("null")
        }

        // When
        val attributes = arguments.toViewAttributes()

        // Then
        assertEquals(
            mapOf(
                "$ARGUMENT_TAG.string" to fakeString,
                "$ARGUMENT_TAG.int" to fakeInt,
                "$ARGUMENT_TAG.long" to fakeLong,
                "$ARGUMENT_TAG.boolean" to fakeBoolean,
                "$ARGUMENT_TAG.null" to null
            ),
            attributes
        )
    }

    @Test
    fun `M use string representation of values not encodable by dd-sdk-ios W toViewAttributes`() {
        // Given
        val fakeNested = savedState { putInt("nested", randomInt()) }
        val fakeIntArray = intArrayOf(randomInt(), randomInt())
        val arguments = savedState {
            putSavedState("savedState", fakeNested)
            putIntArray("intArray", fakeIntArray)
        }

        // When
        val attributes = arguments.toViewAttributes()

        // Then
        assertEquals(
            mapOf(
                "$ARGUMENT_TAG.savedState" to fakeNested.toString(),
                "$ARGUMENT_TAG.intArray" to fakeIntArray.toString()
            ),
            attributes
        )
    }
}
