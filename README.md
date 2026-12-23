# Content Provider and Client

Two apps demonstrate cross-process data access through Android’s ContentResolver.

[Download debug builds](https://github.com/YeshwanthRajSelvaraj/android-content-provider/releases/latest) · Minimum Android API 24

## Build from source

Use JDK 21 and Android Studio with the Android SDK. Set ANDROID_HOME or open the project in Android Studio to configure the SDK. Install the platform requested by Gradle. The first build downloads dependencies.

\`\`\`sh
git clone https://github.com/YeshwanthRajSelvaraj/android-content-provider.git
cd android-content-provider
./gradlew assembleDebug testDebugUnitTest
\`\`\`

On Windows use \`gradlew.bat\` in place of \`./gradlew\`. Unit test tasks may report NO-SOURCE in modules without tests.

## Install and check

Connect one test device or start an emulator. With platform-tools on PATH, run

\`\`\`sh
adb install -r ProviderApp/build/outputs/apk/debug/ProviderApp-debug.apk
adb install -r ClientApp/build/outputs/apk/debug/ClientApp-debug.apk
\`\`\`

Install both APKs on the same device. Open the provider first, then use the client to query the provider.

## Project layout

- [ProviderApp](ProviderApp/src/main) contains the manifest, code and resources for \`com.example.providerapp\`.
- [ClientApp](ClientApp/src/main) contains the manifest, code and resources for \`com.example.clientapp\`.

Release APKs are debug builds for testing. Local builds use your own debug key. Switching signatures may require uninstalling the previous build, which clears local data.
