/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.sample.ui

import androidx.compose.runtime.Composable
import com.datadog.kmp.compose.navigation3.AttributesResolver
import com.datadog.kmp.compose.navigation3.BackStackKeyResolver
import com.datadog.kmp.compose.navigation3.NavigationViewTrackingEffect
import com.datadog.kmp.rum.tracking.ComponentPredicate
import com.datadog.kmp.sample.SampleScreen
import com.datadog.kmp.sample.viewOpenedAtAttributes

@Composable
internal fun RumViewTrackingEffect(backStack: List<SampleScreen>) {
    NavigationViewTrackingEffect(
        backStack = backStack,
        keyPredicate = ScreenNamePredicate,
        backStackKeyResolver = ScreenNameKeyResolver,
        attributesResolver = ViewOpenedAtAttributesResolver
    )
}

// keeps the view names used by the other sample apps, instead of the default class name of the key
private object ScreenNamePredicate : ComponentPredicate<SampleScreen> {
    override fun accept(component: SampleScreen): Boolean = true

    override fun getViewName(component: SampleScreen): String = component.screenName
}

// the key is used as the RUM view URL: a readable one, the same on all platforms, instead of the default hash code.
// Each screen is at most once in the back stack, so the key is unique.
private object ScreenNameKeyResolver : BackStackKeyResolver<SampleScreen> {
    override fun getStableKey(item: SampleScreen): String = item.screenName
}

private object ViewOpenedAtAttributesResolver : AttributesResolver<SampleScreen> {
    override fun resolveAttributes(key: SampleScreen): Map<String, Any?> = viewOpenedAtAttributes()
}
