/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation.internal

import androidx.savedstate.SavedState

/**
 * Converts navigation arguments to RUM view attributes, each argument `name` becoming a `view.arguments.<name>`
 * attribute. On Android, where [SavedState] is a `Bundle` which may fail to unparcel, returns an empty map if the
 * arguments can't be read.
 */
internal expect fun SavedState?.toViewAttributes(): Map<String, Any?>
