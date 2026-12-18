/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.datadog.kmp.compose.action.internal.TapReporter
import com.datadog.kmp.rum.ExperimentalRumApi
import com.datadog.kmp.rum.RumMonitor

/**
 * Wraps a click handler (`onClick: () -> Unit`, as taken by `Button`, `IconButton` or `Modifier.clickable`) so that
 * each click is reported as a RUM Action of type [com.datadog.kmp.rum.RumActionType.TAP] before [onClick] is called.
 *
 * Overloads of this function wrap handlers taking one, two or three parameters, such as `onCheckedChange` of
 * `Switch`.
 *
 * @param targetName Name of the clicked component, used as the action name.
 * @param attributes Additional custom attributes to attach to the action.
 * @param onClick The click handler to wrap.
 * @return the click handler to pass to the component.
 */
@ExperimentalRumApi
@Composable
fun trackClick(
    targetName: String,
    attributes: Map<String, Any?> = emptyMap(),
    onClick: () -> Unit
): () -> Unit {
    val tapReporter = rememberTapReporter(targetName, attributes)
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tapReporter) {
        {
            tapReporter.report()
            currentOnClick()
        }
    }
}

/**
 * Wraps a click handler taking one parameter (for example `onCheckedChange: (Boolean) -> Unit` of `Switch`) so that
 * each click is reported as a RUM Action of type [com.datadog.kmp.rum.RumActionType.TAP] before [onClick] is called.
 *
 * Name the parameter of the [onClick] lambda (`trackClick("Dark mode") { checked -> … }`): a lambda using the
 * implicit `it` parameter resolves to the overload without parameters.
 *
 * @param T the type of the parameter of the click handler
 * @param targetName Name of the clicked component, used as the action name.
 * @param attributes Additional custom attributes to attach to the action.
 * @param onClick The click handler to wrap.
 * @return the click handler to pass to the component.
 */
@ExperimentalRumApi
@Composable
fun <T> trackClick(
    targetName: String,
    attributes: Map<String, Any?> = emptyMap(),
    onClick: (T) -> Unit
): (T) -> Unit {
    val tapReporter = rememberTapReporter(targetName, attributes)
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tapReporter) {
        { param ->
            tapReporter.report()
            currentOnClick(param)
        }
    }
}

/**
 * Wraps a click handler taking two parameters so that each click is reported as a RUM Action of type
 * [com.datadog.kmp.rum.RumActionType.TAP] before [onClick] is called.
 *
 * @param T1 the type of the first parameter of the click handler
 * @param T2 the type of the second parameter of the click handler
 * @param targetName Name of the clicked component, used as the action name.
 * @param attributes Additional custom attributes to attach to the action.
 * @param onClick The click handler to wrap.
 * @return the click handler to pass to the component.
 */
@ExperimentalRumApi
@Composable
fun <T1, T2> trackClick(
    targetName: String,
    attributes: Map<String, Any?> = emptyMap(),
    onClick: (T1, T2) -> Unit
): (T1, T2) -> Unit {
    val tapReporter = rememberTapReporter(targetName, attributes)
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tapReporter) {
        { param1, param2 ->
            tapReporter.report()
            currentOnClick(param1, param2)
        }
    }
}

/**
 * Wraps a click handler taking three parameters so that each click is reported as a RUM Action of type
 * [com.datadog.kmp.rum.RumActionType.TAP] before [onClick] is called.
 *
 * @param T1 the type of the first parameter of the click handler
 * @param T2 the type of the second parameter of the click handler
 * @param T3 the type of the third parameter of the click handler
 * @param targetName Name of the clicked component, used as the action name.
 * @param attributes Additional custom attributes to attach to the action.
 * @param onClick The click handler to wrap.
 * @return the click handler to pass to the component.
 */
@ExperimentalRumApi
@Composable
fun <T1, T2, T3> trackClick(
    targetName: String,
    attributes: Map<String, Any?> = emptyMap(),
    onClick: (T1, T2, T3) -> Unit
): (T1, T2, T3) -> Unit {
    val tapReporter = rememberTapReporter(targetName, attributes)
    val currentOnClick by rememberUpdatedState(onClick)
    return remember(tapReporter) {
        { param1, param2, param3 ->
            tapReporter.report()
            currentOnClick(param1, param2, param3)
        }
    }
}

@Composable
private fun rememberTapReporter(targetName: String, attributes: Map<String, Any?>): TapReporter {
    val currentTargetName by rememberUpdatedState(targetName)
    val currentAttributes by rememberUpdatedState(attributes)
    return remember {
        TapReporter(
            rumMonitorProvider = { RumMonitor.get() },
            targetNameProvider = { currentTargetName },
            attributesProvider = { currentAttributes }
        )
    }
}
