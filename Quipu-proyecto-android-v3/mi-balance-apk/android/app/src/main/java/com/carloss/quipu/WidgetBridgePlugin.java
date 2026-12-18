package com.carloss.quipu;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Window;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "WidgetBridge")
public class WidgetBridgePlugin extends Plugin {

    @PluginMethod
    public void update(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences.Editor e = ctx.getSharedPreferences(QuipuWidget.PREFS, Context.MODE_PRIVATE).edit();
        e.putString("balance", call.getString("balance", "S/ 0.00"));
        e.putString("income", call.getString("income", "S/ 0.00"));
        e.putString("expense", call.getString("expense", "S/ 0.00"));
        e.putString("month", call.getString("month", ""));
        e.apply();
        QuipuWidget.refreshAll(ctx);
        call.resolve();
    }

    @PluginMethod
    public void getLaunchAction(PluginCall call) {
        String action = "";
        if (getActivity() != null) {
            Intent intent = getActivity().getIntent();
            if (intent != null) {
                String a = intent.getStringExtra(QuipuWidget.EXTRA_ACTION);
                if (a != null) {
                    action = a;
                    intent.removeExtra(QuipuWidget.EXTRA_ACTION);
                }
            }
        }
        JSObject ret = new JSObject();
        ret.put("action", action);
        call.resolve(ret);
    }

    @PluginMethod
    public void openApp(PluginCall call) {
        String bank = call.getString("bank", "");
        String pkg = resolveBankPackage(bank);
        JSObject ret = new JSObject();
        if (pkg == null) {
            ret.put("opened", false);
            ret.put("reason", "unknown_bank");
            call.resolve(ret);
            return;
        }
        try {
            Context ctx = getContext();
            PackageManager pm = ctx.getPackageManager();
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(launch);
                ret.put("opened", true);
            } else {
                ret.put("opened", false);
                ret.put("reason", "not_installed");
            }
        } catch (Exception e) {
            ret.put("opened", false);
            ret.put("reason", "error");
        }
        call.resolve(ret);
    }

    private String resolveBankPackage(String bank) {
        if ("bcp".equals(bank)) return "com.bcp.bank.bcp";
        if ("interbank".equals(bank)) return "pe.com.interbank.mobilebanking";
        if ("yape".equals(bank)) return "com.bcp.innovacxion.yapeapp";
        return null;
    }

    @PluginMethod
    public void setBars(final PluginCall call) {
        final String color = call.getString("color", "#000000");
        final boolean light = Boolean.TRUE.equals(call.getBoolean("light", false));
        if (getActivity() == null) {
            call.resolve();
            return;
        }
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    Window w = getActivity().getWindow();
                    int c = Color.parseColor(color);
                    w.setStatusBarColor(c);
                    w.setNavigationBarColor(c);
                    WindowInsetsControllerCompat ctl = WindowCompat.getInsetsController(w, w.getDecorView());
                    ctl.setAppearanceLightStatusBars(light);
                    ctl.setAppearanceLightNavigationBars(light);
                } catch (Exception ignored) {
                }
                call.resolve();
            }
        });
    }
}