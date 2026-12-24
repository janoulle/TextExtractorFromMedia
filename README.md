# Text Extractor From Media

This historical sample displays cached images and reads their text. Tweet lookup is unavailable. No Twitter account or provider secret is configured, and the current application cannot access the internet.

## Security port

The old build embedded Twitter consumer-secret fields, initialized a retired client and logged shared text, provider identifiers, errors and recognized image text. The client, embedded configuration and content logging are removed. Shared text can only prefill a bounded, validated ID; it cannot start a provider request. The form states that lookup is unavailable. Existing source history remains in Git; no ignored credential file was read or changed.

AndroidX, Material 1.14.0, ConstraintLayout 2.2.2, RecyclerView 1.4.0 and Glide 5.0.10 replace the old support stack. Bundled ML Kit text recognition 16.0.1 replaces Firebase Vision 17 and does not require an account or a downloaded model. Unused Guava, AssertJ, Volley and annotation-generated Glide wrappers are removed. JUnit is 4.13.2. Parcelize and its runtime use Kotlin 2.4.20, which also selects the matching built-in compiler. Glide's current artifacts require Kotlin 2.4 metadata; the Android plugin's default 2.2 compiler cannot read it. Image dimensions retain their correct width and height.

Only files in the application's private cache can reach the existing recognition screen. Image bounds are checked before bitmap allocation. Cache names no longer include source URLs. Missing images and recognition failures show short messages without source content or stack traces. Network permissions from transitive libraries are removed in the merged manifest. These controls do not claim that legacy provider lookup has been restored.

## Setup and recovery

Use JDK 21.0.13.1+2 from `.java-version`, Android Platform 37.2, Build Tools 36.0.0 and the checksum-pinned Gradle 9.9.4 wrapper. Android Gradle Plugin is 9.5.3. Android 6.0 (API 23) is the new minimum; the old minimum was 21. Set `ANDROID_HOME` and run `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug` on a disposable machine. No `twitter.properties`, Google Services file, provider account or release signing key is needed. Restore source and the committed lock from Git; generated builds and synthetic evidence stay ignored.

Hosted validation uses pinned public tools, command-line tools 22.0 and verified AVD targets. Builds, native emulator stories and offline scans run without network in unprivileged containers. The initial lock candidate must be reviewed and committed before merge. Tests use only generated synthetic pixels, synthetic URLs and an empty emulator. They cover invalid input, shared-text containment, missing-image recovery and actual bundled text recognition. The existing metadata-mapping unit test uses non-square synthetic dimensions. No repository code runs on the owner's Mac.

## Remaining boundary

The existing recognition screen is implemented for private cached image items. This port does not add a new image picker or a new external provider. End-to-end Twitter-to-image retrieval is contained, not restored. A maintained provider API and secure backend would be required before lookup resumes; never put an API secret in an application package. Provider access, metered API usage, a new backend, real images, physical-device behavior and distribution remain unverified and outside this patch's validation.

The selected SDKs reuse [Google's bundled text recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android) and standard Android image/view APIs. The unbundled model option adds a runtime download, and the old Firebase Vision API adds obsolete dependencies. Bundling keeps the existing recognition operation available without either requirement. Native SDK and model updates must be reviewed again before distribution.

The emulator CPU quota follows the actual disposable runner CPU count. Standard private runners expose two CPUs, while the public greeting-app runner exposes four. No larger paid runner is selected.

Compiler selection follows [Android’s built-in Kotlin guidance](https://developer.android.com/build/migrate-to-built-in-kotlin#kotlin-version). Metadata checks remain enabled; dependencies are not downgraded to hide the mismatch.

The fresh AVD config sets `disk.dataPartition.size=2048M` before its first boot. The command-line partition flag alone did not bound API 24 userdata, whose default still requested over 7 GiB. Only empty disposable emulator state is configured.

Lint corrections preserve responsive input constraints and API 23 compatibility. Image selection uses the standard lifecycle coroutine scope and an IO dispatcher; Glide owns bounded bitmap requests and releases them after private-cache writing. Cancellation does not become a user-facing error, and failures never include image paths or contents. No worker pool or retry framework is added.

A fifth native story taps an actual synthetic cached image in the existing list. It must complete the background cache write, open recognition and return the expected text. This exercises the corrected image-selection path rather than relying only on direct recognition-screen launch.


The final hosted recipe uses a smaller, versioned Ubuntu 24.04 image with only headless Android/JDK system libraries, rather than a full browser image. Google's emulator container recipe supplies the dependency pattern; its full streaming image adds unneeded services. The JDK and SDK remain pinned, read-only mounts. Actual builds/tests still have no network or root privileges. See [Google's container recipe](https://github.com/google/android-emulator-container-scripts/blob/master/emu/templates/Dockerfile).

The emulator enforces a 6 GiB userdata minimum for API 24 and later, overriding the earlier 2 GiB request. The current fresh-AVD configuration therefore requests 6 GiB. The [upstream minimum](https://android.googlesource.com/platform/external/qemu/+/emu-master-dev/android-qemu2-glue/main.cpp) and actual startup log establish this limit. Before boot, the job removes only its completed build's rebuildable Gradle transform cache. It preserves source, locks, APKs, reports, screenshots and logs. No owner machine, existing virtual device or retained evidence is cleaned up.
