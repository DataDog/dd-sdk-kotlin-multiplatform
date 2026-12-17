# Datadog Integration for Navigation in Compose Multiplatform

## Getting Started

To include the Datadog integration for the [Navigation library for Compose Multiplatform][1] in your Kotlin
Multiplatform project, add the following to your shared module's `build.gradle.kts` file.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-rum:<latest-version>")
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-compose-navigation:<latest-version>")
        }
    }
}
```

**Note**: This integration is supported on Android and iOS. It is not supported on `tvOS`.

If you use Navigation 3 instead, see the [Navigation 3 integration](../compose-navigation3/README.md).

### Initial Setup

Set up RUM monitoring. See the [Datadog Kotlin Multiplatform RUM Collection documentation][2] for instructions.

### Navigation tracking

Track the navigation destinations as RUM Views by calling `NavigationViewTrackingEffect` next to your `NavHost`:

```kotlin
@Composable
fun App() {
    val navController = rememberNavController()
    NavigationViewTrackingEffect(
        navController = navController,
        trackArguments = true,
        destinationPredicate = AcceptAllNavDestinations()
    )

    NavHost(navController = navController, startDestination = "home") {
        // ...
    }
}
```

Each destination is tracked as a RUM View keyed and named by its route. The active view is stopped when the
application goes to the background and started again when it comes back to the foreground. It is also stopped when
`NavigationViewTrackingEffect` leaves the composition. When `trackArguments` is `true`, the navigation arguments are
added to the view as `view.arguments.<name>` attributes.

To filter the tracked destinations or to give them custom names, pass your own `ComponentPredicate<NavDestination>` as
`destinationPredicate`. A destination it rejects keeps the previous view active, as the previous screen may still be
visible (for example below a dialog destination), and that view is started again when the application comes back to
the foreground.

To avoid tracking the same screens twice, disable the automatic view tracking on Android with
`useViewTrackingStrategy(null)` in your RUM configuration. On iOS, the screens of a Compose Multiplatform application
can't be tracked automatically, as they are rendered on a single canvas.

## Contributing

For details on contributing, read the
[Contributing Guide](../../CONTRIBUTING.md).

## License

[Apache License, v2.0](../../LICENSE)

[1]: https://kotlinlang.org/docs/multiplatform/compose-navigation-routing.html
[2]: https://docs.datadoghq.com/real_user_monitoring/kotlin_multiplatform/
