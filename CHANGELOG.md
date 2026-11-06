# Changelog

## 1.1.0 (unreleased)

- canopy/native 0.2.0 no longer exposes its copy of `Native.Platform` (CONSOLIDATION W2-4), so
  this package is the only home of the module, and an app that imports it must depend on
  `canopy/platform`. Requires canopy/native 0.2.0 or later.
- `PlatformModule.java` completes every call through `com.canopyhost.ModuleReply` (W2-3); its
  private resolve/reject copies are gone. No wire change.
- The tests use `Native.Testing.Host` from canopy/native; `tests/external/fake-host.js` is gone.
  8 tests.
- README: the "Transition" section is gone, and the stale "CONSOLIDATION.md rule R1" reference
  now names `canopy/native/plans/CONSOLIDATION.md`.

- Added `openAppSettings : Task NM.Error ()`: opens this app's system settings page (Android
  `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` with `package:<id>`; iOS
  `UIApplicationOpenSettingsURLString`, [MAC-VALIDATE]). Apps need it to recover a runtime
  permission the user refused for good, since the system no longer prompts. It is added to both
  copies of `Native.Platform` (this package and canopy/native 0.1.0, see Transition), with 2 new
  fake-host tests. Migration: none (additive).
- **The Canopy API now lives in this package** (CONSOLIDATION R1 and W2-4). `src/Native/Platform.can`
  is a verbatim copy of canopy/native 0.1.0's `Native.Platform` (`openURL`, `setClipboard`,
  `getClipboard`), and `canopy.json` exposes it. Before this change the package had no `src/` and
  `"exposed-modules": []`, so `canopy make` failed with NO EXPOSED MODULES and `canopy setup`
  reported "no source found".
- Added `tests/Test/Platform.can`, 6 device-free contract tests that use a fake host
  (`tests/external/fake-host.js`), and the `canopy/test` test dependency.
- README: describes the package's parts, the wire contract and the transition.
- Migration: none. The module name and API are unchanged. Apps that already depend on
  `canopy/platform` and import `Native.Platform` keep working.
- Transition: canopy/native 0.1.0 still exposes the same module, and the compiler resolves it to
  that copy (see the README). The copy in canopy/native is deleted in CONSOLIDATION W2-4.
- Verified against canopy/native with its `Native.Platform` removed (the state after W2-4) in an
  isolated `HOME`. All 6 tests pass. A mutated copy (`"uri"` instead of `"url"`, a misspelt module
  name) fails 4 of the 6, so the tests catch real regressions once canopy/native no longer
  shadows this module.
