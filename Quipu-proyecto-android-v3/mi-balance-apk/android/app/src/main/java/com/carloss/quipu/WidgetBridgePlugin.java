package com.carloss.quipu;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
}
