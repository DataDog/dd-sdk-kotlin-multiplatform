/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action.internal

import com.datadog.kmp.rum.RumActionType
import com.datadog.kmp.rum.RumMonitor

internal class TapReporter(
    private val rumMonitorProvider: () -> RumMonitor,
    private val targetNameProvider: () -> String,
    private val attributesProvider: () -> Map<String, Any?>
) {

    fun report() {
        val targetName = targetNameProvider()
        rumMonitorProvider().addAction(
            RumActionType.TAP,
            targetName,
            attributesProvider() + mapOf(ACTION_TARGET_TITLE to targetName)
        )
    }
}
