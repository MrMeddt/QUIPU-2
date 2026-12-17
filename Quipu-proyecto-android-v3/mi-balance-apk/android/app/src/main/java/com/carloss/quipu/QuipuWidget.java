package com.carloss.quipu;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class QuipuWidget extends AppWidgetProvider {
    public static final String PREFS = "quipu_widget";
    public static final String EXTRA_ACTION = "quipu_action";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, QuipuWidget.class));
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    private static RemoteViews build(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_quipu);
        String month = p.getString("month", "");
        v.setTextViewText(R.id.w_title, month.isEmpty() ? "QUIPU" : "QUIPU \u00b7 " + month.toUpperCase());
        v.setTextViewText(R.id.w_balance, p.getString("balance", "S/ 0.00"));
        v.setTextViewText(R.id.w_income, "+ " + p.getString("income", "S/ 0.00"));
        v.setTextViewText(R.id.w_expense, "\u2212 " + p.getString("expense", "S/ 0.00"));
        v.setOnClickPendingIntent(R.id.w_root, pending(context, "open", 1));
        v.setOnClickPendingIntent(R.id.w_add_expense, pending(context, "expense", 2));
        v.setOnClickPendingIntent(R.id.w_add_income, pending(context, "income", 3));
        return v;
    }

    private static PendingIntent pending(Context context, String action, int code) {
        Intent i = new Intent(context, MainActivity.class);
        i.setAction("com.carloss.quipu.WIDGET_" + action.toUpperCase());
        i.putExtra(EXTRA_ACTION, action);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(context, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
