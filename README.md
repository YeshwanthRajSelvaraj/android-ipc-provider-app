# Content Provider

Share records across two application processes through a ContentProvider contract.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/android-ipc-provider-app/releases/tag/debug-1) &middot; [Architecture](#end-to-end-architecture) &middot; [Tech stack](#tech-stack) &middot; [Build and install](#build-and-install)

## End-to-End Architecture

A content URI identifies data exposed by a provider. Android routes a resolver request to the owning process.

```mermaid
flowchart LR
    subgraph PApp["ProviderApp Process"]
        PUI["Provider MainActivity"]
        CP["StudentContentProvider"]
        PDB["DatabaseHelper (SQLite)"]
    end
    subgraph IPC["Android Binder IPC"]
        URI["content:// Authority URI"]
        CR["ContentResolver"]
    end
    subgraph CApp["ClientApp Process"]
        CUI["Client MainActivity"]
    end
    PUI --> CP --> PDB
    CUI --> CR -->|query / update| URI -->|Binder| CP
```

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 |
| **UI Framework** | XML + Material Components (Dual APK) |
| **Core APIs & Libraries** | ContentProvider, ContentResolver, UriMatcher, SQLiteOpenHelper, Binder IPC |
| **Build System** | Gradle Kotlin DSL + JDK 21 |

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


## Build and Install

Use **JDK 21**, Android Studio, and an Android SDK with the target platform installed. Gradle downloads dependencies automatically on the first build, and no API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| `ProviderApp` | `com.example.providerapp` | 24 | 36.1 | [Java](ProviderApp/src/main/java) |
| `ClientApp` | `com.example.clientapp` | 24 | 36.1 | [Java](ClientApp/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/android-ipc-provider-app.git
cd android-ipc-provider-app
./gradlew assembleDebug testDebugUnitTest
adb install -r ProviderApp/build/outputs/apk/debug/ProviderApp-debug.apk
adb install -r ClientApp/build/outputs/apk/debug/ClientApp-debug.apk
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Connect a physical device or boot an emulator before running `adb`.

## End-to-End Verification

Install both APKs. Insert Iris, REC-404, Systems in ProviderApp. In ClientApp fetch records and check for Iris. Only use synthetic data in this inter-app demo.

### Verification Checklist

- Record the Android API level, granted runtime permissions, test inputs, expected outcome, and observed behavior.
- Restart the activity or process to confirm state persistence where applicable.
- Distinguish denied permissions or unavailable emulator sensors from application logic errors.

Debug builds are provided for local testing and verification.

---

If you find this project useful, please consider giving it a ⭐ star!
