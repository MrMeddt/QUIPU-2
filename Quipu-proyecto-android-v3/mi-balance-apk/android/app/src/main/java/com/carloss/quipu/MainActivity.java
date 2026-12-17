package com.carloss.quipu;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(WidgetBridgePlugin.class);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        notifyPage();
    }

    // Avisa a la pagina que la app volvio al frente (por ejemplo desde el widget)
    private void notifyPage() {
        try {
            if (getBridge() == null) return;
            final WebView wv = getBridge().getWebView();
            if (wv == null) return;
            wv.postDelayed(new Runnable() {
                @Override
                public void run() {
                    wv.evaluateJavascript("window.quipuResume && window.quipuResume()", null);
                }
            }, 350);
        } catch (Exception ignored) {
        }
    }
}
