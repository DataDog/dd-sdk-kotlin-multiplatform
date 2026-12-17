/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3.internal

import com.datadog.kmp.compose.navigation3.AttributesResolver

internal class NoOpAttributesResolver<T : Any> : AttributesResolver<T> {
    override fun resolveAttributes(key: T): Map<String, Any?> = emptyMap()
}
