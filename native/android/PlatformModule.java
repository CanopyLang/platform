// PlatformModule.java — common platform APIs behind Native.Platform (module "Platform").
//
// Linking (openURL) + Clipboard (set/get) via the shared C1 native-module mechanism. These touch
// the Activity / system services, so unlike the worker-thread capabilities (Http/StorageSecure)
// they run on the MAIN thread (a main-looper Handler), then resolve back through the same
// resolveModule hop.
//
// Wire contract (must match src/Native/Platform.can):
//   openURL      {url}    -> null
//   openAppSettings {}    -> null   (Settings.ACTION_APPLICATION_DETAILS_SETTINGS for this package)
//   setClipboard {text}   -> null
//   getClipboard {}       -> {text:<string>}

package com.canopyhost.modules;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.canopyhost.ModuleReply;
import com.canopyhost.MainActivity;

import org.json.JSONObject;

public final class PlatformModule {

  private static final Handler MAIN = new Handler(Looper.getMainLooper());

  public static void invoke(String method, String argsJson, String callId) {
    MAIN.post(() -> {
      try {
        JSONObject a = new JSONObject(argsJson == null || argsJson.isEmpty() ? "{}" : argsJson);
        Context ctx = MainActivity.appContext();
        switch (method) {
          case "openURL": {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(a.getString("url")));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            ModuleReply.ok(callId);
            break;
          }
          case "openAppSettings": {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", ctx.getPackageName(), null));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            ModuleReply.ok(callId);
            break;
          }
          case "setClipboard": {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("canopy", a.getString("text")));
            ModuleReply.ok(callId);
            break;
          }
          case "getClipboard": {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            CharSequence text = "";
            if (cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
              text = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
            }
            JSONObject out = new JSONObject();
            out.put("text", text == null ? "" : text.toString());
            ModuleReply.ok(callId, out.toString());
            break;
          }
          default:
            ModuleReply.err(callId, "module_not_found", "Platform." + method);
        }
      } catch (Throwable t) {
        ModuleReply.err(callId, t);
      }
    });
  }

  private PlatformModule() {}
}
