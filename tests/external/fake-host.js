// Test-only fake of the canopy/native host dispatcher (__canopy_call), so the Native.Platform
// wire contract (module "Platform", method names, args JSON, reply shape) is checked without a
// device. It mirrors the ABI documented in canopy/native external/native-module.js:
//   __canopy_call(module, method, argsJson, callId) -> 0 accepted / -1 not found
//   __canopy_resolve(callId, errJson, resultJson)    (self-installed by native-module.js)
//
// Imported from tests via:
//   foreign import javascript "tests/external/fake-host.js" as FakeHost


function _FakeHost_global() {
    return (typeof globalThis !== 'undefined') ? globalThis
         : (typeof global !== 'undefined') ? global : this;
}


/**
 * Install a fake host that implements the "Platform" module the way PlatformModule.java does
 * (an in-memory clipboard; openURL and openAppSettings just record the call) and records every call as
 * "module.method argsJson". Replaces any previously installed fake.
 * @canopy-type Task Never ()
 * @name install
 */
var install = _Scheduler_binding(function (callback) {
    var g = _FakeHost_global();
    var state = { clipboard: '', log: [] };
    g.__canopyFakeHost = state;
    g.__canopy_call = function (moduleName, method, argsJson, callId) {
        state.log.push(moduleName + '.' + method + ' ' + argsJson);
        if (moduleName !== 'Platform') { return -1; }
        var args = JSON.parse(argsJson);
        var reply;
        if (method === 'openURL' || method === 'openAppSettings') { reply = 'null'; }
        else if (method === 'setClipboard') { state.clipboard = args.text; reply = 'null'; }
        else if (method === 'getClipboard') { reply = JSON.stringify({ text: state.clipboard }); }
        else { return -1; }
        // The real host replies asynchronously on the JS thread; do the same.
        setTimeout(function () { g.__canopy_resolve(callId, '', reply); }, 0);
        return 0;
    };
    g.__canopy_cancel = function () {};
    callback(_Scheduler_succeed(_Utils_Tuple0));
});


/**
 * Remove the fake host, so calls behave as on a platform without the native module.
 * @canopy-type Task Never ()
 * @name uninstall
 */
var uninstall = _Scheduler_binding(function (callback) {
    var g = _FakeHost_global();
    delete g.__canopy_call;
    delete g.__canopy_cancel;
    delete g.__canopyFakeHost;
    callback(_Scheduler_succeed(_Utils_Tuple0));
});


/**
 * The calls the fake host received since install, oldest first, as "module.method argsJson".
 * @canopy-type Task Never (List String)
 * @name calls
 */
var calls = _Scheduler_binding(function (callback) {
    var state = _FakeHost_global().__canopyFakeHost;
    callback(_Scheduler_succeed(_List_fromArray(state ? state.log.slice() : [])));
});
