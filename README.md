# canopy/platform

The **native implementation** of `canopy/native`'s `Native.Platform` capability (open URL,
clipboard), packaged for `canopy-native` **autolinking** (AUTO-D-JNI). This package is the native
analogue of a web capability that ships its own `external/*.js`: it carries its own native impl
under `native/android/PlatformModule.java` (+ `native/ios/CanopyPlatformModule.mm`) and DECLARES it
in `native.json`.

Adding `canopy/platform` to an app's dependencies is all it takes — `canopy-native` discovers it in
the dependency graph, folds its `native/android` + `native/ios` sources into the app build, and
generates the `registerModule("Platform")` call, with **zero edits to `canopy/native` or the host
shell**.

The pure-Canopy side (`Native.Platform`) is exposed by `canopy/native` core (so existing apps that
`import Native.Platform` keep working unchanged); this package supplies only the native impl + manifest.
