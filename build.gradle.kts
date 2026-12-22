import com.datadog.build.ProjectConfig
import com.datadog.build.utils.taskConfig
import io.github.gradlenexus.publishplugin.AbstractNexusStagingRepositoryTask

/*
 * Unless explicitly stated otherwise all files in this repository are licensed under the Apache License Version 2.0.
 * This product includes software developed at Datadog (https://www.datadoghq.com/).
 * Copyright 2016-Present Datadog, Inc.
 */

plugins {
    // trick: for the same plugin versions in all sub-modules
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.dependencyLicense) apply false
    alias(libs.plugins.mokkery) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.nexusPublish)
    id("datadog-ios-build-spm")
    id("ktlint")
    id("detekt-conventions")
    // false - just to load classes into a classpath
    id("datadog-build-config") apply false
}

datadogSpmBuild {
    sdkVersion.set(libs.versions.datadog.ios.get())
}

nexusPublishing {
    repositories {
        sonatype {
            val sonatypeUsername = System.getenv("CENTRAL_PUBLISHER_USERNAME")
            val sonatypePassword = System.getenv("CENTRAL_PUBLISHER_PASSWORD")
            stagingProfileId.set("378eecbbe2cf9")
            if (sonatypeUsername != null) username.set(sonatypeUsername)
            if (sonatypePassword != null) password.set(sonatypePassword)
            // see https://github.com/gradle-nexus/publish-plugin#publishing-to-maven-central-via-sonatype-central
            // For official documentation:
            // staging repo publishing https://central.sonatype.org/publish/publish-portal-ossrh-staging-api/#configuration
            nexusUrl.set(uri("https://ossrh-staging-api.central.sonatype.com/service/local/"))
        }
    }
}

// nexus-publish plugin creates repository tasks only for the root project, so we cannot set a
// sub-project-specific description
project.taskConfig<AbstractNexusStagingRepositoryTask> {
    repositoryDescription.set(
        "${ProjectConfig.GROUP_ID}:dd-sdk-kotlin-multiplatform:${ProjectConfig.VERSION.name}"
    )
}

tasks.register("checkGeneratedFiles") {
    description = "Check generated files"
    dependsOn("checkApiSurfaceChangesAll")
    dependsOn("checkCompilerMetadataChangesAll")
    dependsOn("checkTransitiveDependenciesListAll")
}

val buildPluginsBuild = gradle.includedBuild("build-plugins")

tasks.register("ktlintCheckAll") {
    description = "Runs ktlint check for both main and included (`:build-plugins`) builds."
    dependsOn(allprojects.mapNotNull { it.tasks.named { it == "ktlintCheck" } })
    dependsOn(buildPluginsBuild.task(":ktlintCheck"))
}

tasks.register("detektAll") {
    description = "Runs Detekt for both main and included (`:build-plugins`) builds."
    dependsOn(allprojects.mapNotNull { it.tasks.named { it == "detekt" } })
    dependsOn(buildPluginsBuild.task(":detekt"))
}

tasks.register("ktlintFormatAll") {
    description = "Runs code formatting with ktlint for both main and included (`:build-plugins`) builds."
    dependsOn(allprojects.mapNotNull { it.tasks.named { it == "ktlintFormat" } })
    dependsOn(buildPluginsBuild.task(":ktlintFormat"))
}

/**
 * Creates a task aggregating a task on all projects.
 * @param aggregationTaskName the name of the aggregating task
 * @param projectTaskName the name of the task to aggregate from each module
 * @param pluginName the name of the plugin to expect on modules
 */
fun registerPluginSpecificAggregationTask(
    aggregationTaskName: String,
    projectTaskName: String,
    pluginName: String
) {
    tasks.register(aggregationTaskName) {
        description = "Umbrella task to run $projectTaskName in all applicable projects."
        val aggregationTask = this
        allprojects.forEach {
            it.pluginManager.withPlugin(pluginName) {
                val projectTask = it.tasks.named(projectTaskName)
                aggregationTask.dependsOn(projectTask)
            }
        }
    }
}

@Suppress("PropertyName", "VariableNaming")
val API_SURFACE_PLUGIN_NAME = "api-surface"

registerPluginSpecificAggregationTask(
    "checkApiSurfaceChangesAll",
    "checkApiSurfaceChanges",
    API_SURFACE_PLUGIN_NAME
)
registerPluginSpecificAggregationTask(
    "generateApiSurfaceAll",
    "generateApiSurface",
    API_SURFACE_PLUGIN_NAME
)
registerPluginSpecificAggregationTask(
    "checkCompilerMetadataChangesAll",
    "checkCompilerMetadataChanges",
    API_SURFACE_PLUGIN_NAME
)
registerPluginSpecificAggregationTask(
    "checkKlibCompilerMetadataChangesAll",
    "checkKlibCompilerMetadataChanges",
    API_SURFACE_PLUGIN_NAME
)
registerPluginSpecificAggregationTask(
    "generateCompilerMetadataAll",
    "generateCompilerMetadata",
    API_SURFACE_PLUGIN_NAME
)

registerPluginSpecificAggregationTask(
    "listTransitiveDependenciesAll",
    "listTransitiveDependencies",
    "transitive-dependencies"
)

registerPluginSpecificAggregationTask(
    "checkTransitiveDependenciesListAll",
    "checkTransitiveDependenciesList",
    "transitive-dependencies"
)

val publishableProjects = listOf(
    projects.core,
    projects.features.logs,
    projects.features.rum,
    projects.features.webview,
    projects.features.sessionReplay,
    projects.integrations.ktor,
    projects.integrations.ktor3,
    projects.integrations.coil3,
    projects.integrations.composeAction,
    projects.integrations.composeNavigation,
    projects.integrations.composeNavigation3
)

// will cover Android-specific tests + tests from common source set
val jvmUnitTestAllTask = tasks.register("jvmUnitTestAll") {
    description = "Runs all JVM-targeted unit tests accross all projects where applicable."
    val subProjectsTestTasks = publishableProjects.map {
        "${it.targetProjectIdentity.buildTreePath.asString()}:testAndroidHostTest"
    }
    dependsOn(subProjectsTestTasks, buildPluginsBuild.task(":test"))
}

val iosUnitTestAllTask = tasks.register("iosUnitTestAll") {
    description = "Runs iOS unit tests accross all projects where applicable."
    val subProjectsTestTasks = publishableProjects.map {
        "${it.targetProjectIdentity.buildTreePath.asString()}:iosSimulatorArm64Test"
    }
    dependsOn(subProjectsTestTasks)
}

val tvosUnitTestAllTask = tasks.register("tvosUnitTestAll") {
    description = "Runs tvOS unit tests accross all projects where applicable."
    val subProjectsTestTasks = publishableProjects
        // by some reason something like `projects.features.webview == projects.features.webview` evaluates to false
        .filter {
            it.targetProjectIdentity.buildTreePath.asString() !in setOf(
                ":features:session-replay",
                ":features:webview",
                ":integrations:coil3",
                ":integrations:compose-action",
                ":integrations:compose-navigation",
                ":integrations:compose-navigation3"
            )
        }
        .map { "${it.targetProjectIdentity.buildTreePath.asString()}:tvosSimulatorArm64Test" }
    dependsOn(subProjectsTestTasks)
}

val appleUnitTestAllTask = tasks.register("appleUnitTestAll") {
    description = "Runs iOS+tvOS unit tests accross all projects where applicable."
    dependsOn(iosUnitTestAllTask, tvosUnitTestAllTask)
}

tasks.register("unitTestAll") {
    description = "Runs unit tests accross all projects."
    dependsOn(jvmUnitTestAllTask, appleUnitTestAllTask)
}

// Compilations of the shared source sets (commonMain, appleMain, iosMain, ...) run only when publishing, not for tests,
// and can fail on their own (e.g. on KLIB resolver warnings). The Apple ones are compiled only on macOS.
tasks.register("compileKotlinMetadataAll") {
    description = "Compiles the metadata of the shared source sets in all publishable projects, as publishing does."
    val sharedSourceSetCompilationName = Regex("compile\\w+MainKotlinMetadata")
    publishableProjects.forEach {
        val sharedSourceSetCompilations = project(
            it.targetProjectIdentity.buildTreePath.asString()
        ).tasks.named { name ->
            name.matches(sharedSourceSetCompilationName)
        }
        dependsOn(sharedSourceSetCompilations)
    }
}

tasks.register("lintCheckAll") {
    description = "Runs lint check accross all projects."
    // TODO RUM-16772 Right now it will fail, because KMP Android Library plugin doesn't create lint tasks it seems,
    //  despite having lint configuration in the target
    val subProjectsLintTasks = publishableProjects.map {
        "${it.targetProjectIdentity.buildTreePath.asString()}:lint"
    }
    dependsOn(subProjectsLintTasks)
}
