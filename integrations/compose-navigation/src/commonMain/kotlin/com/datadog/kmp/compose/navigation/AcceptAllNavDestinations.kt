/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

package com.datadog.kmp.compose.navigation

import androidx.navigation.NavDestination
import com.datadog.kmp.rum.tracking.ComponentPredicate

/**
 * A predefined [ComponentPredicate] which accepts all [NavDestination] to be tracked as a RUM View event, using the
 * route as the view name.
 * This is the default behaviour for [NavigationViewTrackingEffect].
 */
class AcceptAllNavDestinations : ComponentPredicate<NavDestination> {
    override fun accept(component: NavDestination): Boolean = true

    override fun getViewName(component: NavDestination): String? = null
}
