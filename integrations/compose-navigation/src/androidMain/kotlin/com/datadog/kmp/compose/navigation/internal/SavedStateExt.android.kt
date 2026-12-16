/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.savedstate.SavedState
import com.datadog.android.rum.tracking.convertToRumViewAttributes

// SavedState is android.os.Bundle on Android, reading it may throw, which dd-sdk-android handles
internal actual fun SavedState?.toViewAttributes(): Map<String, Any?> = convertToRumViewAttributes()
