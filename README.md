# canopy/platform

Common platform APIs for Canopy native apps: open a URL (RN `Linking.openURL`) or this app's system
settings page, and read or write the clipboard (RN `Clipboard`). Under rule R1 of the
consolidation plan (`canopy/native/plans/CONSOLIDATION.md`), the package owns every part of the
capability:

| Part | File |
|---|---|
| Canopy API | `src/Native/Platform.can` (module `Native.Platform`) |
| Android impl | `native/android/PlatformModule.java` |
| iOS impl | `native/ios/CanopyPlatformModule.mm` |
| Autolink manifest | `native.json` (module `Platform`, kind `jni`) |

The module keeps its `Native.` prefix. Rule R2 makes this a documented exception, because core
already has a module named `Platform`.

## Usage

Add `canopy/platform` to the app's dependencies and import the module:

```elm
import Native.Platform
import Task

Task.attempt GotClipboard Native.Platform.getClipboard
Task.attempt (\_ -> Noop) (Native.Platform.openURL "https://canopy-lang.org")
```

`canopy-native` finds the package in the dependency graph, adds its `native/android` and
`native/ios` sources to the app build and generates the `registerModule("Platform")` call. No
edits to `canopy/native` or the host shell are needed. If the native module is not linked, every
call fails with `Native.Module.ModuleNotFound "Platform"`.

## Wire contract

| Method | Args | Reply |
|---|---|---|
| `openURL` | `{"url": String}` | `null` |
| `openAppSettings` | `{}` | `null`. Opens this app's system settings page (Android `ACTION_APPLICATION_DETAILS_SETTINGS`, iOS `UIApplicationOpenSettingsURLString`), the way back after a permission was refused for good |
| `setClipboard` | `{"text": String}` | `null` |
| `getClipboard` | `{}` | `{"text": String}` (empty string when the clipboard has no text) |

## Tests

```sh
canopy test tests/
```

`Native.Testing.Host` (canopy/native 0.2.0) stands in for the host dispatcher. The tests check the
module name, method names, args JSON and reply decoding against the table above, and the
`ModuleNotFound` failure when no host is present. Since canopy/native 0.2.0 no longer exposes a
copy of `Native.Platform`, they exercise this package's own module.
