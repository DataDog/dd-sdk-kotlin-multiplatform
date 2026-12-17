/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation3

import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * A [ComponentPredicate] that accepts all keys of navigation back stack, using the default view name for each of them.
 *
 * This predicate is used when you want to track all navigation keys without any filtering.
 *
 * @param T the type of the key of navigation back stack.
 */
class AcceptAllNavKeyPredicate<T : Any> : ComponentPredicate<T> {
    override fun accept(component: T): Boolean = true

    override fun getViewName(component: T): String? = null
}
