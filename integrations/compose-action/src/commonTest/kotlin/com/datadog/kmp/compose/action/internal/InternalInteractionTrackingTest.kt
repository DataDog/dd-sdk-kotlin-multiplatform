/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.action.internal

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.lazy.LazyListState
import com.datadog.kmp.compose.action.InteractionType
import com.datadog.kmp.rum.ExperimentalRumApi
import com.datadog.kmp.rum.RumActionType
import com.datadog.kmp.rum.RumMonitor
import com.datadog.tools.random.randomBoolean
import com.datadog.tools.random.randomEnumValue
import com.datadog.tools.random.randomFloat
import com.datadog.tools.random.randomInt
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode.Companion.order
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalRumApi::class, ExperimentalCoroutinesApi::class)
class InternalInteractionTrackingTest {

    private val mockRumMonitor = mock<RumMonitor>()
    private val mockInteractionSource = mock<InteractionSource>()

    private val fakeTargetName = randomName()
    private val fakeAttributes = mapOf<String, Any?>(randomName() to randomName())
    private val fakeIsRtl = randomBoolean()
    private val fakeReverseDirection = randomBoolean()

    // region trackDragInteraction

    @Test
    fun `M call onStopOrCancel with start props W trackDragInteraction and drag stopped`() = runTest {
        // Given
        val start = DragInteraction.Start()
        stubInteractions(flowOf(start, DragInteraction.Stop(start)))
        val fakeStartProps = randomName()
        val stoppedProps = mutableListOf<String>()

        // When
        trackDragInteraction(mockInteractionSource, onStart = { fakeStartProps }, onStopOrCancel = stoppedProps::add)

        // Then
        assertEquals(listOf(fakeStartProps), stoppedProps)
    }

    @Test
    fun `M call onStopOrCancel with start props W trackDragInteraction and drag cancelled`() = runTest {
        // Given
        val start = DragInteraction.Start()
        stubInteractions(flowOf(start, DragInteraction.Cancel(start)))
        val fakeStartProps = randomName()
        val stoppedProps = mutableListOf<String>()

        // When
        trackDragInteraction(mockInteractionSource, onStart = { fakeStartProps }, onStopOrCancel = stoppedProps::add)

        // Then
        assertEquals(listOf(fakeStartProps), stoppedProps)
    }

    @Test
    fun `M call onStopOrCancel with matching start props W trackDragInteraction and interleaved drags`() = runTest {
        // Given
        val firstStart = DragInteraction.Start()
        val secondStart = DragInteraction.Start()
        stubInteractions(
            flowOf(firstStart, secondStart, DragInteraction.Stop(firstStart), DragInteraction.Cancel(secondStart))
        )
        val startProps = mutableListOf(randomName(), randomName())
        val expectedStoppedProps = startProps.toList()
        val stoppedProps = mutableListOf<String>()

        // When
        trackDragInteraction(
            mockInteractionSource,
            onStart = { startProps.removeAt(0) },
            onStopOrCancel = stoppedProps::add
        )

        // Then
        assertEquals(expectedStoppedProps, stoppedProps)
    }

    @Test
    fun `M call onStopOrCancel for ongoing drags W trackDragInteraction and tracking cancelled`() = runTest {
        // Given
        stubInteractions(endlessFlowOf(DragInteraction.Start(), DragInteraction.Start()))
        val startProps = mutableListOf(randomName(), randomName())
        val expectedStoppedProps = startProps.toList()
        val stoppedProps = mutableListOf<String>()
        val trackingJob = launch {
            trackDragInteraction(
                mockInteractionSource,
                onStart = { startProps.removeAt(0) },
                onStopOrCancel = stoppedProps::add
            )
        }
        runCurrent()

        // When
        trackingJob.cancelAndJoin()

        // Then
        assertEquals(expectedStoppedProps, stoppedProps)
    }

    @Test
    fun `M not call onStopOrCancel W trackDragInteraction and stop of another drag`() = runTest {
        // Given
        stubInteractions(endlessFlowOf(DragInteraction.Start(), DragInteraction.Stop(DragInteraction.Start())))
        val stoppedProps = mutableListOf<String>()

        // When
        val trackingJob = launch {
            trackDragInteraction(mockInteractionSource, onStart = { randomName() }, onStopOrCancel = stoppedProps::add)
        }
        runCurrent()

        // Then
        assertEquals(emptyList(), stoppedProps)
        trackingJob.cancel()
    }

    // endregion

    // region trackSwipe

    @Test
    fun `M report SWIPE action W trackSwipe`() = runTest {
        // Given
        val fakeDirection = randomEnumValue<Direction>()
        val fakeDistance = randomFloat(from = 1f, until = 1000f)
        val isGestureForward = fakeDirection.isGestureForward(fakeReverseDirection, fakeIsRtl)
        val fromAnchor = if (isGestureForward) SwipeAnchor.START else SwipeAnchor.END
        val toAnchor = if (isGestureForward) SwipeAnchor.END else SwipeAnchor.START
        val state = AnchoredDraggableState(
            initialValue = fromAnchor,
            anchors = DraggableAnchors {
                SwipeAnchor.START at 0f
                SwipeAnchor.END at fakeDistance
            }
        )
        stubInteractions(dragFlow { state.dispatchRawDelta(if (isGestureForward) fakeDistance else -fakeDistance) })

        // When
        trackSwipe(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Swipe(state, fakeDirection.orientation, fakeReverseDirection),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify(order) {
            mockRumMonitor.startAction(RumActionType.SWIPE, fakeTargetName, emptyMap())
            mockRumMonitor.stopAction(
                RumActionType.SWIPE,
                fakeTargetName,
                fakeAttributes + mapOf(
                    ACTION_TARGET_TITLE to fakeTargetName,
                    ACTION_GESTURE_FROM_STATE to fromAnchor.toString(),
                    ACTION_GESTURE_TO_STATE to toAnchor.toString(),
                    ACTION_GESTURE_DIRECTION to fakeDirection.attributeValue
                )
            )
        }
    }

    @Test
    fun `M report SWIPE action without direction W trackSwipe and offset unchanged`() = runTest {
        // Given
        val fakeAnchor = randomEnumValue<SwipeAnchor>()
        val state = AnchoredDraggableState(
            initialValue = fakeAnchor,
            anchors = DraggableAnchors {
                SwipeAnchor.START at 0f
                SwipeAnchor.END at randomFloat(from = 1f, until = 1000f)
            }
        )
        stubInteractions(dragFlow())

        // When
        trackSwipe(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Swipe(state, randomEnumValue<Orientation>(), fakeReverseDirection),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify {
            mockRumMonitor.stopAction(
                RumActionType.SWIPE,
                fakeTargetName,
                fakeAttributes + mapOf(
                    ACTION_TARGET_TITLE to fakeTargetName,
                    ACTION_GESTURE_FROM_STATE to fakeAnchor.toString(),
                    ACTION_GESTURE_TO_STATE to fakeAnchor.toString()
                )
            )
        }
    }

    @Test
    fun `M report SWIPE action without direction W trackSwipe and anchors not set`() = runTest {
        // Given
        val fakeAnchor = randomEnumValue<SwipeAnchor>()
        val state = AnchoredDraggableState(initialValue = fakeAnchor)
        stubInteractions(dragFlow())

        // When
        trackSwipe(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Swipe(state, randomEnumValue<Orientation>(), fakeReverseDirection),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify {
            mockRumMonitor.stopAction(
                RumActionType.SWIPE,
                fakeTargetName,
                fakeAttributes + mapOf(
                    ACTION_TARGET_TITLE to fakeTargetName,
                    ACTION_GESTURE_FROM_STATE to fakeAnchor.toString(),
                    ACTION_GESTURE_TO_STATE to fakeAnchor.toString()
                )
            )
        }
    }

    @Test
    fun `M stop action with start name and stop attributes W trackSwipe and values updated during the drag`() =
        runTest {
            // Given
            val fakeAnchor = randomEnumValue<SwipeAnchor>()
            val state = AnchoredDraggableState(initialValue = fakeAnchor)
            var targetName = fakeTargetName
            var attributes = mapOf<String, Any?>(randomName() to randomName())
            stubInteractions(
                dragFlow {
                    targetName = randomName()
                    attributes = fakeAttributes
                }
            )

            // When
            trackSwipe(
                rumMonitorProvider = { mockRumMonitor },
                targetNameProvider = { targetName },
                interactionSource = mockInteractionSource,
                interactionType = InteractionType.Swipe(state, randomEnumValue<Orientation>(), fakeReverseDirection),
                isRtl = fakeIsRtl,
                attributesProvider = { attributes }
            )

            // Then
            verify {
                mockRumMonitor.stopAction(
                    RumActionType.SWIPE,
                    fakeTargetName,
                    fakeAttributes + mapOf(
                        ACTION_TARGET_TITLE to fakeTargetName,
                        ACTION_GESTURE_FROM_STATE to fakeAnchor.toString(),
                        ACTION_GESTURE_TO_STATE to fakeAnchor.toString()
                    )
                )
            }
        }

    // endregion

    // region trackScroll

    @Test
    fun `M report SCROLL action W trackScroll`() = runTest {
        // Given
        val fakeDirection = randomEnumValue<Direction>()
        val fakeDistance = randomFloat(from = 1f, until = 1000f)
        val isGestureForward = fakeDirection.isGestureForward(fakeReverseDirection, fakeIsRtl)
        val state = ScrollState(initial = 1000)
        // a forward gesture moves the content towards its start, decreasing the scroll position
        stubInteractions(dragFlow { state.dispatchRawDelta(if (isGestureForward) -fakeDistance else fakeDistance) })

        // When
        trackScroll(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Scroll(state, fakeDirection.orientation, fakeReverseDirection),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify(order) {
            mockRumMonitor.startAction(RumActionType.SCROLL, fakeTargetName, emptyMap())
            mockRumMonitor.stopAction(
                RumActionType.SCROLL,
                fakeTargetName,
                fakeAttributes + mapOf(
                    ACTION_TARGET_TITLE to fakeTargetName,
                    ACTION_GESTURE_DIRECTION to fakeDirection.attributeValue
                )
            )
        }
    }

    @Test
    fun `M report SCROLL action without direction W trackScroll and position unchanged`() = runTest {
        // Given
        stubInteractions(dragFlow())

        // When
        trackScroll(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Scroll(
                ScrollState(initial = randomInt(from = 0, until = 1000)),
                randomEnumValue<Orientation>(),
                fakeReverseDirection
            ),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify {
            mockRumMonitor.stopAction(
                RumActionType.SCROLL,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    @Test
    fun `M report SCROLL action without direction W trackScroll and unknown scrollable state`() = runTest {
        // Given
        stubInteractions(dragFlow())

        // When
        trackScroll(
            rumMonitorProvider = { mockRumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Scroll(
                ScrollableState { it },
                randomEnumValue<Orientation>(),
                fakeReverseDirection
            ),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify {
            mockRumMonitor.stopAction(
                RumActionType.SCROLL,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    @Test
    fun `M stop action W trackScroll and tracking cancelled during the drag`() = runTest {
        // Given
        stubInteractions(endlessFlowOf(DragInteraction.Start()))
        val trackingJob = launch {
            trackScroll(
                rumMonitorProvider = { mockRumMonitor },
                targetNameProvider = { fakeTargetName },
                interactionSource = mockInteractionSource,
                interactionType = InteractionType.Scroll(
                    ScrollableState { it },
                    randomEnumValue<Orientation>(),
                    fakeReverseDirection
                ),
                isRtl = fakeIsRtl,
                attributesProvider = { fakeAttributes }
            )
        }
        runCurrent()

        // When
        trackingJob.cancelAndJoin()

        // Then
        verify(order) {
            mockRumMonitor.startAction(RumActionType.SCROLL, fakeTargetName, emptyMap())
            mockRumMonitor.stopAction(
                RumActionType.SCROLL,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    @Test
    fun `M report to current monitor W trackScroll and monitor changed during the drag`() = runTest {
        // Given
        val mockOtherRumMonitor = mock<RumMonitor>()
        var rumMonitor = mockRumMonitor
        stubInteractions(dragFlow { rumMonitor = mockOtherRumMonitor })

        // When
        trackScroll(
            rumMonitorProvider = { rumMonitor },
            targetNameProvider = { fakeTargetName },
            interactionSource = mockInteractionSource,
            interactionType = InteractionType.Scroll(
                ScrollableState { it },
                randomEnumValue<Orientation>(),
                fakeReverseDirection
            ),
            isRtl = fakeIsRtl,
            attributesProvider = { fakeAttributes }
        )

        // Then
        verify { mockRumMonitor.startAction(RumActionType.SCROLL, fakeTargetName, emptyMap()) }
        verify {
            mockOtherRumMonitor.stopAction(
                RumActionType.SCROLL,
                fakeTargetName,
                fakeAttributes + mapOf(ACTION_TARGET_TITLE to fakeTargetName)
            )
        }
    }

    // endregion

    // region currentPosition

    @Test
    fun `M pack item index and offset W currentPosition and LazyListState`() {
        // Given
        val fakeIndex = randomInt(from = 0, until = Int.MAX_VALUE)
        val fakeOffset = randomInt(from = 0, until = Int.MAX_VALUE)

        // When
        val position = LazyListState(fakeIndex, fakeOffset).currentPosition

        // Then
        assertEquals(fakeIndex.toLong() * (1L shl 32) + fakeOffset, position)
    }

    @Test
    fun `M order positions by item index then offset W currentPosition and LazyListState`() {
        // Given
        val fakeIndex = randomInt(from = 0, until = Int.MAX_VALUE - 1)
        val fakeOffset = randomInt(from = 0, until = Int.MAX_VALUE)
        val fakeNextItemOffset = randomInt(from = 0, until = Int.MAX_VALUE)

        // When
        val position = checkNotNull(LazyListState(fakeIndex, fakeOffset).currentPosition)
        val nextItemPosition = checkNotNull(LazyListState(fakeIndex + 1, fakeNextItemOffset).currentPosition)

        // Then
        assertTrue(position < nextItemPosition)
    }

    @Test
    fun `M return scroll value W currentPosition and ScrollState`() {
        // Given
        val fakeValue = randomInt(from = 0, until = Int.MAX_VALUE)

        // When
        val position = ScrollState(initial = fakeValue).currentPosition

        // Then
        assertEquals(fakeValue.toLong(), position)
    }

    @Test
    fun `M return null W currentPosition and other ScrollableState`() {
        // When
        val position = ScrollableState { it }.currentPosition

        // Then
        assertNull(position)
    }

    // endregion

    // region trackingKey

    @Test
    fun `M return equal keys W trackingKey and instances with the same values`() {
        // Given
        val state = ScrollState(initial = 0)
        val fakeOrientation = randomEnumValue<Orientation>()

        // When
        val key = InteractionType.Scroll(state, fakeOrientation, fakeReverseDirection).trackingKey
        val otherKey = InteractionType.Scroll(state, fakeOrientation, fakeReverseDirection).trackingKey

        // Then
        assertEquals(key, otherKey)
    }

    @Test
    fun `M return different keys W trackingKey and instances with different states`() {
        // Given
        val fakeOrientation = randomEnumValue<Orientation>()

        // When
        val key = InteractionType.Scroll(ScrollState(initial = 0), fakeOrientation, fakeReverseDirection).trackingKey
        val otherKey =
            InteractionType.Scroll(ScrollState(initial = 0), fakeOrientation, fakeReverseDirection).trackingKey

        // Then
        assertNotEquals(key, otherKey)
    }

    @Test
    fun `M return different keys W trackingKey and instances with different directions`() {
        // Given
        val state = AnchoredDraggableState(initialValue = randomEnumValue<SwipeAnchor>())
        val fakeOrientation = randomEnumValue<Orientation>()

        // When
        val key = InteractionType.Swipe(state, fakeOrientation, fakeReverseDirection).trackingKey
        val otherKey = InteractionType.Swipe(state, fakeOrientation, !fakeReverseDirection).trackingKey

        // Then
        assertNotEquals(key, otherKey)
    }

    // endregion

    private fun stubInteractions(interactions: Flow<Interaction>) {
        every { mockInteractionSource.interactions } returns interactions
    }

    private fun flowOf(vararg interactions: Interaction): Flow<Interaction> = flow {
        interactions.forEach { emit(it) }
    }

    private fun endlessFlowOf(vararg interactions: Interaction): Flow<Interaction> = flow {
        interactions.forEach { emit(it) }
        awaitCancellation()
    }

    private fun dragFlow(duringDrag: () -> Unit = {}): Flow<Interaction> = flow {
        val start = DragInteraction.Start()
        emit(start)
        duringDrag()
        emit(DragInteraction.Stop(start))
    }

    private fun randomName(): String = List(Random.nextInt(1, 20)) { ('a'..'z').random() }.joinToString("")

    private enum class SwipeAnchor { START, END }

    private enum class Direction(val orientation: Orientation, val attributeValue: String) {
        UP(Orientation.Vertical, "up"),
        DOWN(Orientation.Vertical, "down"),
        LEFT(Orientation.Horizontal, "left"),
        RIGHT(Orientation.Horizontal, "right");

        /**
         * Whether a gesture in this direction moves along the increasing coordinates of the component (towards its
         * end), given the layout direction and the reversed direction flag.
         */
        fun isGestureForward(reverseDirection: Boolean, isRtl: Boolean): Boolean {
            val isTowardsScreenEnd = this == DOWN || this == RIGHT
            val isMirrored = orientation == Orientation.Horizontal && isRtl
            return isTowardsScreenEnd != isMirrored != reverseDirection
        }
    }
}
