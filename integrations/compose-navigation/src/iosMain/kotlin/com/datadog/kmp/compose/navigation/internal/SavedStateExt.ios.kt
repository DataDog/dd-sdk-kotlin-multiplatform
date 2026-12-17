/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.savedstate.SavedState
import androidx.savedstate.read

// same prefix as the one used by dd-sdk-android for navigation arguments
internal const val ARGUMENT_TAG = "view.arguments"

internal actual fun SavedState?.toViewAttributes(): Map<String, Any?> {
    if (this == null) return emptyMap()
    return read { toMap() }.entries.associate { (key, value) -> "$ARGUMENT_TAG.$key" to value.toAttributeValue() }
}

// values are passed to dd-sdk-ios as they are, and Kotlin objects (nested SavedState, arrays, enums, ...) can't be
// encoded there: use their string representation, as dd-sdk-android does when serializing attributes
private fun Any?.toAttributeValue(): Any? = when (this) {
    null, is String, is Boolean, is Number -> this
    else -> toString()
}
