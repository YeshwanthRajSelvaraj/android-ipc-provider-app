# Content Provider

Share records across two application processes through a ContentProvider contract.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/content-provider-android-app/releases/tag/debug-1) &middot; [Build instructions](#build-and-install) &middot; [End-to-end verification](#end-to-end-verification)

## End-to-End Architecture

A content URI identifies data exposed by a provider. Android routes a resolver request to the owning process.

```mermaid
flowchart TD
    A["Provider form"] -->|User Input / Trigger| B["SQLite and ContentProvider"]
    B -->|Validation & Processing| C["ContentResolver query across Binder"]
    C -->|Persistence / System Output| D["Client record list"]
    classDef input fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef core fill:#f1f5f9,stroke:#475569,color:#0f172a
    classDef result fill:#ccfbf1,stroke:#0f766e,color:#134e4a
    class A input
    class B,C core
    class D result
```

## Annotated UI Walkthrough

Each numbered red circle highlights the interactive component and its role in the end-to-end flow.
### ProviderApp
| Annotated Screen | Result State |
|---|---|
| ![ProviderApp annotated](docs/ProviderApp-annotated.png) | ![ProviderApp result](docs/ProviderApp-result.png) |

| Step | Component | Behavior |
|---|---|---|
| **1** | Provider Input Form | Collects Name, Record ID, and Department for cross-app storage. |
| **2** | Insert via ContentProvider | Persists the row into SQLite and notifies ContentResolver observers. |

### ClientApp
| Annotated Screen | Result State |
|---|---|
| ![ClientApp annotated](docs/ClientApp-annotated.png) | ![ClientApp result](docs/ClientApp-result.png) |

| Step | Component | Behavior |
|---|---|---|
| **1** | Fetch from Provider | Queries content:// URI across process boundaries via ContentResolver. |
| **2** | Queried Records | Renders rows returned by ProviderApp over Android Binder IPC. |


## Build and install

Use JDK 21, Android Studio and an Android SDK. Install the SDK platform listed below, accept its licenses and set ANDROID_HOME. Gradle downloads dependencies on the first build. No API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| ProviderApp | `com.example.providerapp` | 24 | 36.1 | [Java](ProviderApp/src/main/java) |
| ClientApp | `com.example.clientapp` | 24 | 36.1 | [Java](ClientApp/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/content-provider-android-app.git
cd content-provider-android-app
./gradlew assembleDebug testDebugUnitTest
adb install -r ProviderApp/build/outputs/apk/debug/ProviderApp-debug.apk
adb install -r ClientApp/build/outputs/apk/debug/ClientApp-debug.apk
```

On Windows use `gradlew.bat` instead of `./gradlew`. Connect one test device or boot an emulator before running adb. Locally generated debug keys can differ from the release key. Uninstalling a mismatched build removes its local data.

## End-to-End Verification

Install both APKs. Insert Iris, REC-404, Systems in ProviderApp. In ClientApp fetch records and check for Iris. Only use synthetic data in this inter-app demo.

### Verification Checklist

Record the Android API level, granted permissions, test inputs, expected result, and observed result. Repeat after restarting the activity to confirm state persistence. Distinguish a denied permission or unavailable sensor from a logic error. Gradle reports `NO-SOURCE` when a module has no unit tests.

Debug builds are provided for local testing and verification.
