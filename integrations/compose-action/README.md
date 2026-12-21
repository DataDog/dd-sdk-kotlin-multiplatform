# Datadog Integration for Action Tracking in Compose Multiplatform

## Getting Started

To include the Datadog action tracking integration for [Compose Multiplatform][1] in your Kotlin Multiplatform project,
add the following to your shared module's `build.gradle.kts` file.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-rum:<latest-version>")
            implementation("com.datadoghq:dd-sdk-kotlin-multiplatform-compose-action:<latest-version>")
        }
    }
}
```

**Note**: This integration is supported on Android and iOS. It is not supported on `tvOS`.

**Note**: The APIs of this integration are experimental and may change in the future: opt in with
`@OptIn(ExperimentalRumApi::class)` to use them.

**Note**: The swipe and scroll tracking API takes Compose foundation types (`InteractionSource`, `ScrollableState`,
`AnchoredDraggableState`). This integration doesn't expose Compose foundation as an API dependency: to use it, your
module needs its own dependency on Compose foundation, as any module using these types does.

To track navigation, see the [Navigation](../compose-navigation/README.md) and
[Navigation 3](../compose-navigation3/README.md) integrations.

### Initial Setup

Set up RUM monitoring. See the [Datadog Kotlin Multiplatform RUM Collection documentation][2] for instructions.

### Tap tracking

Each tap is reported as a RUM Action of type `TAP`, named with the given target name, with the optional custom
attributes and the name as `action.target.title`.

Wrap the click handler of the component with `trackClick`, which has overloads for handlers taking zero to three
parameters:

```kotlin
Button(onClick = trackClick("Save") { save() }) {
    Text("Save")
}

Switch(
    checked = checked,
    onCheckedChange = trackClick("Dark mode", mapOf("checked" to checked)) { isChecked -> checked = isChecked }
)
```

Name the parameters of a lambda taking some: a lambda using the implicit `it` parameter resolves to the overload
without parameters and doesn't compile.

### Swipe and scroll tracking

Track the swipe and scroll interactions of a component as RUM Actions by calling `TrackInteractionEffect` with the
`InteractionSource` of the component:

```kotlin
@Composable
fun ItemList(items: List<Item>) {
    val listState = rememberLazyListState()
    TrackInteractionEffect(
        targetName = "Items list",
        interactionSource = listState.interactionSource,
        interactionType = InteractionType.Scroll(listState, Orientation.Vertical),
        attributes = mapOf("items.count" to items.size)
    )

    LazyColumn(state = listState) {
        // ...
    }
}
```

For a component using `Modifier.anchoredDraggable`, pass its `AnchoredDraggableState` and the
`MutableInteractionSource` given to the modifier:

```kotlin
val interactionSource = remember { MutableInteractionSource() }
TrackInteractionEffect(
    targetName = "Item card",
    interactionSource = interactionSource,
    interactionType = InteractionType.Swipe(anchoredDraggableState, Orientation.Horizontal)
)

Box(
    Modifier.anchoredDraggable(
        state = anchoredDraggableState,
        orientation = Orientation.Horizontal,
        interactionSource = interactionSource
    )
)
```

A RUM Action is started when a drag starts and stopped when it ends, or when the tracking stops during the drag (for
example when the component leaves the composition). The action carries the gesture direction
(`action.gesture.direction`, from the position of a `ScrollState` or `LazyListState`, or the offset of an
`AnchoredDraggableState`; left out when the position didn't change) and, for a swipe, the anchors it started from
(`action.gesture.from_state`) and moved to (`action.gesture.to_state`), as their `toString()` value. The `from_state`
anchor is the one the state last settled at, and the `to_state` anchor is the one closest to the offset when the drag
ends: an anchor that a fling settles on afterwards is not reported. The direction takes the layout direction into
account: set `reverseDirection` only if the content moves in the opposite direction to the gesture, as with the
`reverseDirection` parameter of `Modifier.scrollable`.

### Differences from `dd-sdk-android-compose`

`trackClick` and `TrackInteractionEffect` mirror the API of `dd-sdk-android-compose`, except that:

- `InteractionType.Swipe` takes an `AnchoredDraggableState` instead of the deprecated Material `SwipeableState`.
- The `trackClick` overloads for handlers taking parameters are specific to this library.

## Contributing

For details on contributing, read the
[Contributing Guide](../../CONTRIBUTING.md).

## License

[Apache License, v2.0](../../LICENSE)

[1]: https://kotlinlang.org/docs/multiplatform/compose-multiplatform.html
[2]: https://docs.datadoghq.com/real_user_monitoring/kotlin_multiplatform/
