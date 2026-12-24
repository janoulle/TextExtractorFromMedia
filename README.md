# Text Extractor From Media

This historical sample displays cached images and reads their text. Tweet lookup is unavailable. No Twitter account or provider secret is configured, and the current application cannot access the internet.

## Security port

The old build embedded Twitter consumer-secret fields, initialized a retired client and logged shared text, provider identifiers, errors and recognized image text. The client, embedded configuration and content logging are removed. Shared text can only prefill a bounded, validated ID; it cannot start a provider request. The form states that lookup is unavailable. Existing source history remains in Git; no ignored credential file was read or changed.

AndroidX, Material 1.14.0, ConstraintLayout 2.2.2, RecyclerView 1.4.0 and Glide 5.0.10 replace the old support stack. Bundled ML Kit text recognition 16.0.1 replaces Firebase Vision 17 and does not require an account or a downloaded model. Unused Guava, AssertJ, Volley and annotation-generated Glide wrappers are removed. JUnit is 4.13.2. Parcelize and its runtime use Kotlin 2.4.20, which also selects the matching built-in compiler. Glide's current artifacts require Kotlin 2.4 metadata; the Android plugin's default 2.2 compiler cannot read it. Image dimensions retain their correct width and height.

Only files in the application's private cache can reach the existing recognition screen. Image bounds are checked before bitmap allocation. Cache names no longer include source URLs. Missing images and recognition failures show short messages without source content or stack traces. Network permissions from transitive libraries are removed in the merged manifest. These controls do not claim that legacy provider lookup has been restored.

## Setup and recovery

Use JDK 21.0.13.1+2 from `.java-version`, Android Platform 37.2, Build Tools 36.0.0 and the checksum-pinned Gradle 9.9.4 wrapper. Android Gradle Plugin is 9.5.3. Android 6.0 (API 23) is the new minimum; the old minimum was 21. Set `ANDROID_HOME` and run `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug` on a disposable machine. No `twitter.properties`, Google Services file, provider account or release signing key is needed. Restore source and the committed lock from Git; generated builds and synthetic evidence stay ignored.

Hosted validation uses pinned public tools, command-line tools 22.0 and verified AVD targets. Builds, native emulator stories and offline scans run without network in unprivileged containers. The initial lock candidate must be reviewed and committed before merge. Tests use only generated synthetic pixels, synthetic URLs and an empty emulator. Five stories cover invalid input, shared-text containment, missing-image recovery, actual bundled text recognition and selecting a cached image through the real background-processing journey. The existing metadata-mapping unit test uses non-square synthetic dimensions. No repository code runs on the owner's Mac.

## Remaining boundary

The existing recognition screen is implemented for private cached image items. This port does not add a new image picker or a new external provider. End-to-end Twitter-to-image retrieval is contained, not restored. A maintained provider API and secure backend would be required before lookup resumes; never put an API secret in an application package. Provider access, metered API usage, a new backend, real images, physical-device behavior and distribution remain unverified and outside this patch's validation.

The selected SDKs reuse [Google's bundled text recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) and standard Android image/view APIs. The unbundled model option adds a runtime download, and the old Firebase Vision API adds obsolete dependencies. Bundling keeps the existing recognition operation available without either requirement. Native SDK and model updates must be reviewed again before distribution.

The emulator CPU quota follows the actual disposable runner CPU count. Standard private runners expose two CPUs, while the public greeting-app runner exposes four. No larger paid runner is selected.


## Validation implementation

[Kotlin version selection](https://developer.android.com/build/migrate-to-built-in-kotlin#kotlin-version) aligns the compiler, Parcelize and runtime at 2.4.20, as required by current library metadata. Metadata checks remain enabled. Lifecycle 2.11.1 supplies the standard cancellation-safe coroutine scope; Glide manages bounded bitmap requests on an IO dispatcher and releases them after cache writing. Missing images and failures never disclose paths or image text.

The immutable Ubuntu 24.04 test image provides only headless Android/JDK libraries, following [Google's emulator dependency pattern](https://github.com/google/android-emulator-container-scripts/blob/master/emu/templates/Dockerfile). A full browser image exhausted standard runner storage. Pinned SDK and JDK installations are read-only mounts. Command-line tools 22.0 and an actual AVD-target check prevent the old minor-version metadata bug. Supported software rendering, the platform's fresh 6 GiB userdata minimum and the actual runner CPU count are used. Only completed disposable public Gradle dependency/transform caches are removed before boot; source, locks, APKs, reports, screenshots and logs remain. No owner machine or existing device is cleaned up.

Responsive constraints and API 23-compatible file checks are required by lint. The actual cached-image tap must complete background work, open recognition and return text from generated pixels. There are no real photos, provider calls, camera permissions or new image-picker flow in these checks.

Build and emulator failures are reported as failed steps. The independent read-only audit still runs afterward, and a successful audit cannot make a failed application test green. Removing the finished build’s downloadable module/wrapper cache supplies the additional disk space required by the enforced userdata minimum; all validation evidence remains.

The standard private runner still needed about 0.5 GiB after releasing module downloads. The job therefore removes its entire completed Gradle build cache, while retaining the separate daemon logs and every source/APK/test/audit artifact. A disk-usage check records the remaining capacity before emulator startup. This cleanup is confined to the fresh disposable job workspace.

The fresh virtual SD card is 64 MiB; the primary user-data partition still uses the required 6 GiB minimum. After compilation, the job also releases only named dex/native compiled intermediates. Final APKs, source, locks, test reports, screenshots and logs stay intact. The emulator’s own free-space and security checks remain enabled.

The hosted emulator recipe also releases only the disposable runner image's unused `/usr/share/dotnet` SDK after checking its exact path. It preserves the Android SDK, source and all test evidence. The emulator's required userdata size and free-space checks stay enabled.

Android 6 uses the standard core-library desugaring dependency for Glide's Java function APIs. Cached-image selection uses Glide `fitCenter()` within 4096 by 4096 pixels before writing the private recognition cache, so a wide image stays below the recognizer's 20-million-pixel safety limit. See [Android API desugaring](https://developer.android.com/studio/write/java8-support) and [Glide transformations](https://bumptech.github.io/glide/doc/transformations.html).
