/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action.internal

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.lazy.LazyListState
import com.datadog.kmp.compose.action.InteractionType
import com.datadog.kmp.rum.ExperimentalRumApi
import com.datadog.kmp.rum.RumActionType
import com.datadog.kmp.rum.RumMonitor
import kotlin.math.roundToInt

/**
 * Key identifying what is tracked for this [InteractionType]: instances created with the same values (for example
 * inline in a composable, on each recomposition) have equal keys, so that the tracking isn't restarted.
 */
@OptIn(ExperimentalRumApi::class)
internal val InteractionType.trackingKey: List<Any?>
    get() = when (this) {
        is InteractionType.Swipe<*> ->
            listOf(InteractionType.Swipe::class, anchoredDraggableState, orientation, reverseDirection)

        is InteractionType.Scroll ->
            listOf(InteractionType.Scroll::class, scrollableState, orientation, reverseDirection)
    }

@OptIn(ExperimentalRumApi::class)
@Suppress("LongParameterList")
internal suspend fun trackSwipe(
    rumMonitorProvider: () -> RumMonitor,
    targetNameProvider: () -> String,
    interactionSource: InteractionSource,
    interactionType: InteractionType.Swipe<*>,
    isRtl: Boolean,
    attributesProvider: () -> Map<String, Any?>
) {
    val state = interactionType.anchoredDraggableState
    trackDragInteraction(
        interactionSource,
        onStart = {
            val targetName = targetNameProvider()
            rumMonitorProvider().startAction(RumActionType.SWIPE, targetName, emptyMap())
            // settledValue is the anchor the state last settled at, as the current value of the Material
            // SwipeableState tracked by dd-sdk-android: if the drag starts during an animation, it is the anchor the
            // animation started from, not the one closest to the current offset
            SwipeStartProps(targetName, state.settledValue.toString(), state.offset.roundToIntOrNull())
        },
        onStopOrCancel = { startProps ->
            rumMonitorProvider().stopAction(
                RumActionType.SWIPE,
                startProps.targetName,
                attributesProvider() + mapOf(ACTION_TARGET_TITLE to startProps.targetName) +
                    resolveSwipeChangeAttributes(startProps, interactionType, isRtl)
            )
        }
    )
}

@OptIn(ExperimentalRumApi::class)
@Suppress("LongParameterList")
internal suspend fun trackScroll(
    rumMonitorProvider: () -> RumMonitor,
    targetNameProvider: () -> String,
    interactionSource: InteractionSource,
    interactionType: InteractionType.Scroll,
    isRtl: Boolean,
    attributesProvider: () -> Map<String, Any?>
) {
    trackDragInteraction(
        interactionSource,
        onStart = {
            val targetName = targetNameProvider()
            rumMonitorProvider().startAction(RumActionType.SCROLL, targetName, emptyMap())
            ScrollStartProps(targetName, interactionType.scrollableState.currentPosition)
        },
        onStopOrCancel = { startProps ->
            rumMonitorProvider().stopAction(
                RumActionType.SCROLL,
                startProps.targetName,
                attributesProvider() + mapOf(ACTION_TARGET_TITLE to startProps.targetName) +
                    resolveScrollChangeAttributes(startProps, interactionType, isRtl)
            )
        }
    )
}

internal suspend fun <T> trackDragInteraction(
    interactionSource: InteractionSource,
    onStart: () -> T,
    onStopOrCancel: (startProps: T) -> Unit
) {
    val ongoingInteractions = mutableMapOf<DragInteraction.Start, T>()
    try {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is DragInteraction.Start -> ongoingInteractions[interaction] = onStart()
                is DragInteraction.Stop -> ongoingInteractions.remove(interaction.start)?.let(onStopOrCancel)
                is DragInteraction.Cancel -> ongoingInteractions.remove(interaction.start)?.let(onStopOrCancel)
            }
        }
    } finally {
        // the tracking ends (for example when the tracked component leaves the composition) during a drag: stop the
        // started actions, which would otherwise stay open
        ongoingInteractions.values.forEach(onStopOrCancel)
        ongoingInteractions.clear()
    }
}

internal const val ACTION_TARGET_TITLE = "action.target.title"
internal const val ACTION_GESTURE_DIRECTION = "action.gesture.direction"
internal const val ACTION_GESTURE_FROM_STATE = "action.gesture.from_state"
internal const val ACTION_GESTURE_TO_STATE = "action.gesture.to_state"

private const val ITEM_INDEX_SHIFT = 32

internal val ScrollableState.currentPosition: Long?
    get() = when (this) {
        // The scroll may stay within the first visible item, so the item offset is needed too: the item index is
        // packed in the upper 32 bits and the offset relative to the item start (never negative) in the lower ones.
        is LazyListState ->
            (firstVisibleItemIndex.toLong() shl ITEM_INDEX_SHIFT) or firstVisibleItemScrollOffset.toLong()

        is ScrollState -> value.toLong()
        else -> null
    }

private fun Float.roundToIntOrNull(): Int? = if (isNaN()) null else roundToInt()

@OptIn(ExperimentalRumApi::class)
private fun resolveSwipeChangeAttributes(
    startProps: SwipeStartProps,
    interactionType: InteractionType.Swipe<*>,
    isRtl: Boolean
): Map<String, Any?> {
    val state = interactionType.anchoredDraggableState
    val startOffset = startProps.offset
    val endOffset = state.offset.roundToIntOrNull()
    // targetValue is the anchor closest to the offset when the drag stops: a fling settling on another anchor
    // afterwards is not reflected. Anchors are reported as strings, so that the native SDKs get a value they can
    // serialize: on Apple targets, other objects would reach dd-sdk-ios as Kotlin objects.
    val stateAttributes = mapOf(
        ACTION_GESTURE_FROM_STATE to startProps.anchor,
        ACTION_GESTURE_TO_STATE to state.targetValue.toString()
    )
    val directionSign = if (startOffset != null && endOffset != null) (endOffset - startOffset).toLong() else null
    return stateAttributes + resolveDirectionAttributes(
        directionSign,
        interactionType.orientation,
        interactionType.reverseDirection,
        isRtl
    )
}

@OptIn(ExperimentalRumApi::class)
private fun resolveScrollChangeAttributes(
    startProps: ScrollStartProps,
    interactionType: InteractionType.Scroll,
    isRtl: Boolean
): Map<String, Any?> {
    val startPosition = startProps.position
    val endPosition = interactionType.scrollableState.currentPosition
    // the gesture moves in the opposite direction to the scroll position
    val directionSign = if (startPosition != null && endPosition != null) -(endPosition - startPosition) else null
    return resolveDirectionAttributes(
        directionSign,
        interactionType.orientation,
        interactionType.reverseDirection,
        isRtl
    )
}

/**
 * Returns the direction attribute for a gesture moving towards the end of the component when [directionSign] is
 * positive, and towards its start when it is negative. Returns no attribute when the movement is unknown
 * ([directionSign] is `null`) or when there was none ([directionSign] is 0).
 */
private fun resolveDirectionAttributes(
    directionSign: Long?,
    orientation: Orientation,
    reverseDirection: Boolean,
    isRtl: Boolean
): Map<String, Any?> {
    if (directionSign == null || directionSign == 0L) {
        return emptyMap()
    }
    val isDirectionPositive = (directionSign > 0) != reverseDirection
    val direction = when (orientation) {
        Orientation.Vertical -> if (isDirectionPositive) "down" else "up"
        Orientation.Horizontal -> if (isDirectionPositive != isRtl) "right" else "left"
    }
    return mapOf(ACTION_GESTURE_DIRECTION to direction)
}

private class SwipeStartProps(val targetName: String, val anchor: String, val offset: Int?)

private class ScrollStartProps(val targetName: String, val position: Long?)
