/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.rum.tracking

import com.datadog.android.rum.tracking.ComponentPredicate as NativeComponentPredicate

internal val <T> ComponentPredicate<T>.native: NativeComponentPredicate<T>
    get() {
        val kmpPredicate = this
        return object : NativeComponentPredicate<T> {
            override fun accept(component: T) = kmpPredicate.accept(component)

            override fun getViewName(component: T) = kmpPredicate.getViewName(component)
        }
    }
