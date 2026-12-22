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

// This is common code on purpose, instead of androidMain and iosMain actuals: any code in a source set shared by the
// iOS targets (iosMain, appleMain) makes the compileIosMainKotlinMetadata task run on publishing, and it fails there
// (warnings are errors) because the Compose Multiplatform dependencies bring duplicated KLIBs (JetBrains redirection
// artifacts next to the Google androidx ones they redirect to, with the same unique_name).

/**
 * Converts navigation arguments to RUM view attributes, each argument `name` becoming a `view.arguments.<name>`
 * attribute. Returns an empty map if the arguments can't be read.
 */
internal fun SavedState?.toViewAttributes(): Map<String, Any?> {
    if (this == null) return emptyMap()
    // On Android, SavedState is a Bundle, and reading it unparcels the customer's argument values, which can throw
    // BadParcelableException (a RuntimeException) or LinkageError (an Error, e.g. NoClassDefFoundError). dd-sdk-android
    // catches exactly these two (see Bundle.convertToRumViewAttributes), but they can't be referenced from common code,
    // so Throwable is caught instead: a navigation argument must never crash the host application.
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    return try {
        read { toMap() }.entries.associate { (key, value) -> "$ARGUMENT_TAG.$key" to value.toAttributeValue() }
    } catch (e: Throwable) {
        emptyMap()
    }
}

// values are passed to the native SDKs as they are, and dd-sdk-ios can't encode Kotlin objects (nested SavedState,
// arrays, enums, ...): use their string representation, as dd-sdk-android does when serializing attributes
private fun Any?.toAttributeValue(): Any? = when (this) {
    null, is String, is Boolean, is Number -> this
    else -> toString()
}
