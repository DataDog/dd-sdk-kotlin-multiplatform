# 1.10.0 / 2026-12-22

* [FEATURE] RUM: Add Compose Multiplatform navigation tracking integrations. See [#378](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/378)
  * Rename Navigation 3 tracking effect to `NavigationViewTrackingEffect`. See [#381](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/381)
  * Add Compose Multiplatform sample app. See [#371](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/371)
* [FEATURE] RUM: Add action tracking for Compose Multiplatform. See [#382](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/382)
* [MAINTENANCE] Cap Gradle workers for `ktlint` CI job to fix OOMKilled. See [#367](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/367)
* [MAINTENANCE] Update Gradle to 9.9.2. See [#373](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/373)
* [MAINTENANCE] Add AI agent instructions and skills. See [#374](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/374)
* [MAINTENANCE] Proxy CI dependencies through depot. See [#372](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/372)
* [MAINTENANCE] Enable parallel Gradle execution. See [#375](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/375)
* [MAINTENANCE] Add agent skill for native SDK updates. See [#376](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/376)
* [MAINTENANCE] Update Datadog Android SDK to 3.17.0, iOS SDK to 3.23.0. See [#377](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/377)
* [MAINTENANCE] Add Datadog MCP server configuration. See [#380](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/380)
* [MAINTENANCE] Add Compose tracking parity with `dd-sdk-android` note to `AGENTS.md`. See [#383](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/383)

# 1.9.0 / 2026-11-16

**Note**: This version bumps the minimum supported iOS and tvOS version from 12.0 to 15.0.

* [FEATURE] RUM: Add timeseries collection support with `RumConfiguration.Builder#setTimeseriesConfiguration` API. See [#329](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/329)
* [FEATURE] Add Coil 3 integration. See [#353](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/353)
* [FEATURE] Session Replay: Add Android heatmaps support with `SessionReplayConfiguration.Builder#setHeatmapsEnabled` API. See [#306](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/306)
* [IMPROVEMENT] RUM: Add `session.hasTimeseries`, `session.isMainProcess` and `error.resource.graphql` properties to RUM event models. See [#366](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/366)
* [MAINTENANCE] Bump minimum iOS/tvOS deployment target to 15.0. See [#328](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/328)
* [MAINTENANCE] Replace CocoaPods with Swift Package Manager for managing iOS dependencies. See [#337](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/337)
* [MAINTENANCE] Use Kotlin 2.2 language level by default. See [#344](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/344)
* [MAINTENANCE] Run KLIB compiler metadata check for Apple targets on CI. See [#345](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/345)
* [MAINTENANCE] Migrate static analysis to Gradle-native `ktlint` and `detekt`. See [#352](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/352)
* [MAINTENANCE] Bump `ktlint` to 1.8.0. See [#354](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/354)
* [MAINTENANCE] Bump Kubernetes CPU and memory limits for Gradle CI jobs. See [#355](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/355)
* [MAINTENANCE] Update test tooling. See [#307](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/307)
* [MAINTENANCE] Migrate macOS CI runners to Tahoe. See [#356](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/356)
* [MAINTENANCE] Fix SPM task outputs queried before completion from IDE. See [#360](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/360)
* [MAINTENANCE] Use JDK 21 toolchain. See [#351](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/351)
* [MAINTENANCE] Use lazy task configuration in build logic. See [#361](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/361)
* [MAINTENANCE] Update `dd-trace-java` to 1.68.1. See [#362](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/362)
* [MAINTENANCE] Update Datadog iOS SDK to 3.21.0, Datadog Android SDK to 3.16.0. See [#359](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/359)

# 1.8.0 / 2026-08-10

* [IMPROVEMENT] Add `Configuration#setVersion` API. See [#300](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/300)
* [IMPROVEMENT] Add `UK1` datacenter support. See [#299](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/299)
* [MAINTENANCE] Update Kotlin, AGP and Gradle versions. See [#290](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/290)
* [MAINTENANCE] Generate compiler metadata information for Android and iOS/tvOS output binaries. See [#292](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/292)
* [MAINTENANCE] Update AGP version to 9.2.1, Gradle version to 9.5.1. See [#293](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/293)
* [MAINTENANCE] Use signed images in CI. See [#296](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/296)
* [MAINTENANCE] Update Datadog iOS SDK to 3.14.0, Datadog Android SDK to 3.12.1. See [#298](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/298)
* [MAINTENANCE] Bump iOS SDK used to version 3.15.0. See [#301](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/301)

# 1.7.0 / 2026-06-10

* [IMPROVEMENT] Add `US2_FED` support. See [#275](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/275)
* [IMPROVEMENT] Add configuration option to collect accessibility properties in RUM. See [#276](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/276)
* [IMPROVEMENT] Zero-pad B3 trace and span IDs to fixed hex width. See [#279](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/279)
* [IMPROVEMENT] Add `isLowRam`, `logicalCpuCount`, `totalRam` device properties for Logs and RUM. See [#278](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/278)
* [IMPROVEMENT] Fix WebView bindings generation. See [#281](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/281)
* [IMPROVEMENT] Add `logger` error source for iOS. See [#282](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/282)
* [IMPROVEMENT] Ktor instrumentation: Use `arc4random` for the seed generation on iOS. See [#285](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/285)
* [DOCS] Update wrong `textAndInputPrivacy` API doc in Session Replay and enable accessibility collection in the sample app. See [#283](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/283)
* [MAINTENANCE] Update GitHub actions non-major dependencies. See [#267](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/267)
* [MAINTENANCE] Update dependency `org.assertj:assertj-core` to v3.27.7 [security]. See [#265](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/265)
* [MAINTENANCE] Reduce `xcodebuild` output in the pod build task. See [#271](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/271)
* [MAINTENANCE] Downgrade `setup-gradle` GitHub action version. See [#272](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/272)
* [MAINTENANCE] Update `actions/checkout` action to v6. See [#268](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/268)
* [MAINTENANCE] Update `actions/setup-java` action to v5. See [#269](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/269)
* [MAINTENANCE] Update iOS SDK to 3.11.1, Android SDK to 3.10.0. See [#273](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/273)
* [MAINTENANCE] Update `detekt` and `ktlint` tooling, static analysis template version. See [#274](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/274)
* [MAINTENANCE] Add missing copyright. See [#277](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/277)
* [MAINTENANCE] Update iOS SDK to version 3.12.0. See [#280](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/280)
* [MAINTENANCE] Add repo-wide Claude permissions. See [#284](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/284)

# 1.6.0 / 2026-04-22

* [IMPROVEMENT] Support app startup activity predicate on Android. See [#257](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/257)
* [IMPROVEMENT] Support `setSlowFramesConfiguration` API for Android. See [#258](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/258)
* [IMPROVEMENT] Lazy capture of RUM monitor in Ktor instrumentation. See [#262](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/262)
* [MAINTENANCE] Build iOS native modules only once. See [#242](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/242)
* [MAINTENANCE] Migrate from Sonoma CI runner to Sequoia. See [#253](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/253)
* [MAINTENANCE] Update iOS SDK to version 3.9.0. See [#254](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/254)
* [MAINTENANCE] Update iOS SDK to version 3.9.1. See [#255](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/255)
* [MAINTENANCE] Update Datadog Android SDK to 3.9.0. See [#256](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/256)

# 1.5.0 / 2026-02-09

* [FEATURE] Add `RumMonitor` `reportAppFullyDisplayed`, `addViewAttributes`, `removeViewAttributes` methods. See [#230](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/230)
* [FEATURE] Add `user.id` and `account.id` to the baggage header. See [#234](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/234)
* [BUGFIX] Reset `userId` and `accountId` on stop SDK instance for iOS. See [#236](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/236)
* [IMPROVEMENT] Report RUM session stop. See [#221](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/221)
* [IMPROVEMENT] Remove `kotlinx.datetime` usage. See [#232](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/232)
* [MAINTENANCE] Next dev iteration. See [#217](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/217)
* [MAINTENANCE] Merge `release/1.4.0` branch into `develop` branch. See [#219](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/219)
* [MAINTENANCE] Update native iOS and Android SDKs to version 3.5.0. See [#229](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/229)
* [MAINTENANCE] Update iOS SDK to version 3.6.1, Android SDK to version 3.6.0. See [#235](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/235)
* [DOCS] Update the list of native SDK versions used for 1.4.0 release. See [#220](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/220)
* [DOCS] Update Android API version in README. See [#224](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/224)

# 1.4.0 / 2025-10-07

**Note**: This version updates major versions of the native Datadog iOS and Datadog Android SDKs used. As part of this change `minSdk` on Android is bumped from 21 to 23.

* [FEATURE] Add custom endpoint API. See [#207](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/207)
* [FEATURE] Add memory warnings tracking support for iOS. See [#208](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/208)
* [FEATURE] Support Feature Operations API. See [#213](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/213)
* [FEATURE] Add API to measure view loading time. See [#214](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/214)
* [IMPROVEMENT] Add `LogEvent.accountInfo` property mapping for iOS models. See [#204](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/204)
* [IMPROVEMENT] Add `Os.versionMajor` property to `LogEvent`. See [#212](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/212)
* [IMPROVEMENT] Use sync methods to write error to RUM/Logs during the crash on Apple platforms. See [#215](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/215)
* [MAINTENANCE] Update iOS SDK version to 3.0.0. See [#203](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/203)
* [MAINTENANCE] Update Android SDK version to 3.0.0, `minSdk` is bumped to 23. See [#205](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/205)
* [MAINTENANCE] Bump language version to 2.0, align `copy()` method visibility for public classes with internal constructor. See [#206](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/206)
* [MAINTENANCE] Update Kotlin to version 2.1.21. See [#209](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/209)
* [MAINTENANCE] Update iOS and Android SDKs to version 3.1.0. See [#211](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/211)
* [DOCS] Update `CONTRIBUTING` doc and `local_ci` script. See [#210](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/210)

# 1.3.0 / 2025-09-01

* [FEATURE] Core: Add `Datadog.clearUserInfo` API. See [#192](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/192)
* [FEATURE] RUM: Add automatic tracking of SwiftUI views and actions. See [#193](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/193)
* [FEATURE] Ktor: Add RUM Session ID to the trace context propagation headers. See [#195](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/195)
* [IMPROVEMENT] Ktor: Add RUM Session ID in the `baggage` header only for Datadog and TraceContext style propagation. See [#197](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/197)
* [DOCS] Update links to the docs. See [#188](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/188)
* [MAINTENANCE] Update base docker image to jammy. See [#181](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/181)
* [MAINTENANCE] Update docker image for ci-image job to jammy. See [#184](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/184)
* [MAINTENANCE] Use project-specific macOS runner. See [#186](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/186)
* [MAINTENANCE] Migrate publication to Central Publisher portal. See [#185](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/185)
* [MAINTENANCE] Update `gradle-dependency-license` plugin to version 0.4.0. See [#189](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/189)
* [MAINTENANCE] Add Github action to automatically close stale issues. See [#190](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/190)
* [MAINTENANCE] Update iOS SDK to 2.30.0, Android SDK to 2.25.0. See [#191](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/191)
* [MAINTENANCE] Update Datadog Android SDK to version 2.26.0. See [#196](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/196)
* [MAINTENANCE] Fix flaky `DefaultSwiftUIRUMActionsPredicateTest`. See [#198](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/198)

# 1.2.0 / 2025-06-26

* [FEATURE] Add `AP2` datacenter support. See [#176](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/176)
* [FEATURE] Add support for `account` info APIs. See [#177](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/177)
* [MAINTENANCE] Add workflow: Changelog update to Confluence. See [#173](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/173)
* [MAINTENANCE] Update Android SDK to 2.23.0, iOS SDK to 2.29.0. See [#174](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/174)
* [MAINTENANCE] Update build infrastructure. See [#175](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/175)

# 1.1.0 / 2025-04-17

* [FEATURE] Add API to track anonymous user. See [#166](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/166)
* [IMPROVEMENT] Add `setUserInfo` API with mandatory user ID. See [#167](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/167)
* [MAINTENANCE] Script to automatically create/update `NATIVE_SDK_VERSIONS.md`. See [#164](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/164)
* [MAINTENANCE] Update Datadog iOS SDK to 2.26.0, Datadog Android SDK to 2.20.0. See [#165](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/165)

# 1.0.0 / 2025-03-03

* [MAINTENANCE] Add Android sample app name. See [#147](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/147)
* [MAINTENANCE] Update `github/codeql-action` to latest version. See [#152](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/152)
* [MAINTENANCE] Pin github actions to commit hash. See [#153](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/153)
* [MAINTENANCE] Update Ktor instrumentation API surface with proper signature of the `datadogKtorPlugin` overload. See [#146](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/146)
* [MAINTENANCE] Update iOS SDK to 2.23.0. See [#157](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/157)
* [MAINTENANCE] Update AGP version to 8.8.2. See [#158](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/158)

# 0.5.0 / 2025-02-04

* [FEATURE] Session Replay: Add Session Replay `startRecordingImmediately` configuration API. See [#129](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/129)
* [FEATURE] RUM: Support tracking Watchdog terminations on iOS/tvOS. See [#135](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/135)
* [FEATURE] Ktor instrumentation: Trace context injection control. See [#141](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/141)
* [FEATURE] Ktor 3 support. See [#143](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/143)
* [IMPROVEMENT] Core: Update additional properties handling from json schema. See [#118](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/118)
* [IMPROVEMENT] Supporting tests for core module. See [#133](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/133)
* [IMPROVEMENT] Support redirects in Ktor instrumentation. See [#136](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/136)
* [IMPROVEMENT] Ktor instrumentation: Rename `traceSamplingRate` to `traceSampleRate`. See [#137](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/137)
* [IMPROVEMENT] Add Ktor plugin initializer with default tracing header types. See [#138](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/138)
* [IMPROVEMENT] Ktor instrumentation: Use deterministic trace sampling. See [#139](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/139)
* [IMPROVEMENT] Ktor instrumentation: Use thread-safe random. See [#140](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/140)
* [IMPROVEMENT] Add unit tests for tracing headers injection in Ktor instrumentation. See [#142](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/142)
* [MAINTENANCE] Next dev iteration. See [#123](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/123)
* [MAINTENANCE] Update Datadog iOS SDK to 2.21.0. See [#127](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/127)
* [MAINTENANCE] Disable Gradle build cache for CodeQL job. See [#130](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/130)
* [MAINTENANCE] Update iOS SDK to 2.22.0, Android SDK to 2.17.0. See [#132](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/132)
* [MAINTENANCE] Attach Datadog Java Agent to test jobs. See [#134](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/134)
* [MAINTENANCE] Update Android SDK to 2.18.0, iOS SDK to 2.22.1. See [#144](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/144)

# 0.4.0 / 2024-12-09

* [FEATURE] Session Replay: Support fine-grained masking and privacy overrides. See [#112](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/112)
* [FEATURE] Support tvOS target. See [#115](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/115)
* [FEATURE] RUM: Add RUM Resource attributes provider for Ktor instrumentation. See [#116](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/116)
* [FEATURE] Core: Support proxy. See [#117](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/117)
* [IMPROVEMENT] Support mutable additional properties. See [#113](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/113)
* [IMPROVEMENT] Style Android sample app similar to iOS. See [#114](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/114)
* [IMPROVEMENT] Avoid using `HttpRequestData` for resource attributes collection in Ktor instrumentation. See [#119](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/119)
* [MAINTENANCE] Next dev iteration. See [#101](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/101)
* [MAINTENANCE] Switch to Android API 35. See [#102](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/102)
* [MAINTENANCE] Migrate Slack notifier to k8s runner. See [#104](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/104)
* [MAINTENANCE] Kotlin 2.0.21 & AGP 8.6.1. See [#105](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/105)
* [MAINTENANCE] Update transitive dependencies after Kotlin 2.0.21 update. See [#109](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/109)
* [MAINTENANCE] Update iOS SDK to 2.20.0, Android SDK to 2.16.0. See [#112](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/112)
* [MAINTENANCE] Update Gradle to 8.11.1, AGP to 8.7.3. See [#120](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/120)
* [MAINTENANCE] Fix flaky Ktor instrumentation tests for redirects. See [#121](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/121)

# 0.0.3 / 2024-10-10

* [FEATURE] Add Ktor network errors tracking. See [#92](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/92)
* [FEATURE] Report response size in Ktor instrumentation. See [#93](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/93)
* [FEATURE] Support wider domain matching for traced hosts. See [#99](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/99)
* [BUGFIX] Don't use `kotlinx.datetime` on Android. See [#97](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/97)
* [BUGFIX] Propagate tracing attributes to RUM. See [#98](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/98)
* [DOCS] Setup `CONTRIBUTING` docs, update `README`. See [#88](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/88)
* [DOCS] Apply editorial fixes. See [#91](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/91)
* [MAINTENANCE] Remove Github -> Gitlab git URL overwrite for macOS runner. See [#79](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/79)
* [MAINTENANCE] Next dev iteration. See [#78](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/78)
* [MAINTENANCE] Handle case when no Github -> Gitlab overwrite. See [#80](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/80)
* [MAINTENANCE] Add Slack notification for the release publishing. See [#83](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/83)
* [MAINTENANCE] Merge `release/0.0.2` branch into `develop` branch. See [#85](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/85)
* [MAINTENANCE] Remove git URL rewrite cleanup. See [#86](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/86)
* [MAINTENANCE] Lift `CrashReporter` linker workaround to the convention plugin. See [#87](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/87)
* [MAINTENANCE] Setup CodeQL check. See [#34](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/34)
* [MAINTENANCE] Escape comma in the licenses list. See [#89](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/89)
* [MAINTENANCE] Rename master to main branch in CodeQL config. See [#90](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/90)
* [MAINTENANCE] Update org name in the iOS sample app attributes. See [#95](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/95)

# 0.0.2 / 2024-09-17

* [FEATURE] Support RUM event mappers. See [#68](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/68)
* [FEATURE] Add Session Replay support. See [#74](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/74)
* [FEATURE] Support event mapping for Logs. See [#71](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/71)
* [IMPROVEMENT] Support event model generation from JSON schema. See [#59](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/59)
* [IMPROVEMENT] Add Log event JSON schema. See [#60](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/60)
* [IMPROVEMENT] Update Logs API surface with event model declaration. See [#61](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/61)
* [IMPROVEMENT] Generate mapping functions for mapping native models to common models. See [#66](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/66)
* [IMPROVEMENT] Handle nullable enum properties conversion in the ObjC RUM API to common enums. See [#67](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/67)
* [IMPROVEMENT] Provide fallback values for enums in case of native -> common models conversion. See [#70](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/70)
* [MAINTENANCE] Merge release `0.0.1` into `develop` branch. See [#56](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/56)
* [MAINTENANCE] Next dev iteration. See [#57](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/57)
* [MAINTENANCE] Update `com.datadoghq.dependency-license` plugin to version 0.3. See [#58](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/58)
* [MAINTENANCE] Remove Android SDK installation via brew from Gitlab CI definition. See [#63](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/63)
* [MAINTENANCE] Gradle 8.9 & Android SDK tools update. See [#62](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/62)
* [MAINTENANCE] Update Android SDK to 2.12.0. See [#64](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/64)
* [MAINTENANCE] Kotlin 2.0.20 and Mokkery 2.3.0. See [#65](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/65)
* [MAINTENANCE] AGP 8.6.0. See [#69](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/69)
* [MAINTENANCE] Setup Session Replay module. See [#72](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/72)
* [MAINTENANCE] Stop generating podspec for public modules. See [#73](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/73)
* [MAINTENANCE] Explicitly set `antlr-runtime` transitive dependency version. See [#76](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/76)
* [MAINTENANCE] Update iOS SDK to 2.17.0, Android SDK to 2.13.1. See [#75](https://github.com/DataDog/dd-sdk-kotlin-multiplatform/pull/75)

# 0.0.1 / 2024-07-19

* Initial release
