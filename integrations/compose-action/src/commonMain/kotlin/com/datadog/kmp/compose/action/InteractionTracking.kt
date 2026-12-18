/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.datadog.kmp.compose.action.internal.trackScroll
import com.datadog.kmp.compose.action.internal.trackSwipe
import com.datadog.kmp.compose.action.internal.trackingKey
import com.datadog.kmp.rum.ExperimentalRumApi
import com.datadog.kmp.rum.RumMonitor

/**
 * A side effect which tracks the swipe or scroll interactions of a component as RUM Actions.
 *
 * A RUM Action of type [com.datadog.kmp.rum.RumActionType.SWIPE] or [com.datadog.kmp.rum.RumActionType.SCROLL] is
 * started when a drag starts on [interactionSource], and stopped when the drag stops or is cancelled, or when the
 * tracking stops during the drag. The stopped action carries the gesture direction and, for a swipe, the anchors it
 * moved from and to. To track taps, see [trackClick].
 *
 * @param targetName Name of the tracked component, used as the action name.
 * @param interactionSource [InteractionSource] of the tracked component, which emits its drag interactions. It must
 * be the one passed to the gesture modifier of the component (for example `Modifier.anchoredDraggable` or
 * `Modifier.scrollable`), or the one of its state (for example `LazyListState.interactionSource`).
 * @param interactionType Type of the interaction, see [InteractionType].
 * @param attributes Additional custom attributes to attach to the action.
 */
@ExperimentalRumApi
@Composable
fun TrackInteractionEffect(
    targetName: String,
    interactionSource: InteractionSource,
    interactionType: InteractionType,
    attributes: Map<String, Any?> = emptyMap()
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentTargetName by rememberUpdatedState(targetName)
    val currentAttributes by rememberUpdatedState(attributes)

    // keyed by the tracked values rather than by the interactionType instance, which is usually created inline
    LaunchedEffect(interactionSource, interactionType.trackingKey, isRtl) {
        val rumMonitorProvider = { RumMonitor.get() }
        when (interactionType) {
            is InteractionType.Swipe<*> -> trackSwipe(
                rumMonitorProvider = rumMonitorProvider,
                targetNameProvider = { currentTargetName },
                interactionSource = interactionSource,
                interactionType = interactionType,
                isRtl = isRtl,
                attributesProvider = { currentAttributes }
            )

            is InteractionType.Scroll -> trackScroll(
                rumMonitorProvider = rumMonitorProvider,
                targetNameProvider = { currentTargetName },
                interactionSource = interactionSource,
                interactionType = interactionType,
                isRtl = isRtl,
                attributesProvider = { currentAttributes }
            )
        }
    }
}
