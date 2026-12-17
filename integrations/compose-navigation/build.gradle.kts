/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

import dev.mokkery.MockMode

plugins {
    // Build
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.compose.compiler)
    id("datadog-build-config")
    id("datadog-ios-frameworks")

    // Publish
    `maven-publish`
    signing

    // Analysis tools
    id("ktlint")
    id("detekt-conventions")
    alias(libs.plugins.dependencyLicense)

    // Tests
    alias(libs.plugins.mokkery)

    // Internal Generation
    id("api-surface")
    id("transitive-dependencies")
}

datadogFrameworks {
    framework("DatadogRUM") {
        linkOnly = true
    }
    framework("DatadogCore") {
        linkOnly = true
    }
    framework("DatadogCrashReporting") {
        linkOnly = true
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            api(projects.features.rum)
            implementation(libs.cmp.runtime.forSdk)
            implementation(libs.cmp.navigation.runtime.forSdk)
            implementation(libs.cmp.lifecycle.runtime.compose.forSdk)
        }
        androidMain.dependencies {
            implementation(libs.datadog.android.rum)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(projects.tools.unit)
        }
        androidHostTest.dependencies {
            implementation(libs.bundles.jUnit5)
            implementation(libs.bundles.jvmTestTools)
        }
    }

    android {
        namespace = "com.datadog.kmp.compose.navigation"
    }
}

mokkery {
    defaultMockMode = MockMode.autofill
    ignoreFinalMembers = true
}

datadogBuildConfig {
    pomDescription = "The Navigation for Compose Multiplatform integration to use with the Datadog monitoring " +
        "library for Kotlin Multiplatform."
}
