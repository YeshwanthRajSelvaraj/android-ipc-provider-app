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

