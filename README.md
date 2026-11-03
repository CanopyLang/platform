# canopy/platform

Common platform APIs for Canopy native apps: open a URL (RN `Linking.openURL`) or this app's system
settings page, and read or write the clipboard (RN `Clipboard`). Under
CONSOLIDATION.md rule R1, the package owns every part of
the capability:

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

## Transition (until CONSOLIDATION W2-4)

`canopy/native` 0.1.0 still exposes an identical copy of `Native.Platform`. The compiler does not
yet reject two packages that expose the same module (see `compiler/plans/open-bugs.md`). Instead
it silently resolves `Native.Platform` to canopy/native's copy, in apps and in this package's own
tests. The two copies are identical, so the behaviour is the same either way. W2-4 deletes the
copy in canopy/native and bumps it to 0.2. Do not change the API here until then; any change must
be made in both copies, or it will not take effect.

## Tests

```sh
canopy test tests/Test/Platform.can
```

`tests/external/fake-host.js` stands in for the host dispatcher. The tests check the module name,
method names, args JSON and reply decoding against the table above, and the `ModuleNotFound`
failure when no host is present. Until W2-4 lands, a normal run exercises canopy/native's copy. To
test this package's copy, run the suite against a `~/.canopy` where canopy/native has no
`Native.Platform` (as described in the CHANGELOG).
