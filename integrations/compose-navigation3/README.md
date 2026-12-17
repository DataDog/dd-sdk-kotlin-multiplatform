# Datadog Integration for Navigation 3 in Compose Multiplatform

## Getting Started

To include the Datadog integration for [Navigation 3][1] in your Compose Multiplatform project, add the following to
your shared module's `build.gradle.kts` file.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-rum:<latest-version>")
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-compose-navigation3:<latest-version>")
        }
    }
}
```

**Note**: This integration is supported on Android and iOS. It is not supported on `tvOS`.

The integration only reads the back stack as a `List`, so it doesn't depend on any Navigation 3 artifact and works with
the Navigation 3 version used by your application.

If you use the Navigation library (Navigation 2) instead, see the [Navigation integration](../compose-navigation/README.md).

### Initial Setup

Set up RUM monitoring. See the [Datadog Kotlin Multiplatform RUM Collection documentation][2] for instructions.

### Navigation tracking

Track the back stack as RUM Views by calling `NavigationViewTrackingEffect` next to your `NavDisplay`:

```kotlin
@Composable
fun App() {
    val backStack = rememberNavBackStack(Home)
    NavigationViewTrackingEffect(
        backStack = backStack,
        keyPredicate = AcceptAllNavKeyPredicate(),
        backStackKeyResolver = HashcodeBackStackKeyResolver()
    )

    NavDisplay(backStack = backStack, entryProvider = entryProvider { /* ... */ })
}
```

The top key of the back stack is tracked as a RUM View, named after the class of the key. The active view is stopped
when the application goes to the background and started again when it comes back to the foreground. It is also stopped
when `NavigationViewTrackingEffect` leaves the composition, and when the back stack becomes empty.

- `keyPredicate` filters the tracked keys and gives them custom names. A key it rejects keeps the previous view active,
  as the previous screen may still be visible, and that view is started again when the application comes back to the
  foreground.
- `backStackKeyResolver` gives the RUM View key of each back stack key, which is also used as the view URL. The default
  one uses `hashCode()`, so the view URL is a number: return a stable, route-like string instead (for example `"home"`
  or `"product/details"`), without argument values to avoid high-cardinality URLs and personal data. With the default,
  make sure your keys implement `hashCode()` consistently (for example with data classes or data objects).
- `attributesResolver` adds attributes to the RUM View of each back stack key.

To avoid tracking the same screens twice, disable the automatic view tracking on Android with
`useViewTrackingStrategy(null)` in your RUM configuration. On iOS, the screens of a Compose Multiplatform application
can't be tracked automatically, as they are rendered on a single canvas.

## Contributing

For details on contributing, read the
[Contributing Guide](../../CONTRIBUTING.md).

## License

[Apache License, v2.0](../../LICENSE)

[1]: https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html
[2]: https://docs.datadoghq.com/real_user_monitoring/kotlin_multiplatform/
