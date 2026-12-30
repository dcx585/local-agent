package com.minis.localagent;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private final BroadcastReceiver resultReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            Bundle b = i.getBundleExtra("result");
            String stdout = "", stderr = ""; int code = -1;
            if (b != null) {
                stdout = b.getString("stdout", "");
                stderr = b.getString("stderr", "");
                code = b.getInt("exitCode", -1);
            }
            final String js = "window.onTermuxResult&&onTermuxResult("
                + JSONObject.quote(stdout) + "," + JSONObject.quote(stderr) + "," + code + ")";
            runOnUiThread(() -> web.evaluateJavascript(js, null));
        }
    };

    public class Bridge {
        @JavascriptInterface public void runCommand(String cmd) {
            Intent result = new Intent("com.minis.localagent.TERMUX_RESULT").setPackage(getPackageName());
            PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this, 0, result,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
            Intent i = new Intent("com.termux.RUN_COMMAND");
            i.setComponent(new ComponentName("com.termux", "com.termux.app.RunCommandService"));
            i.putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash");
            i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{"-lc", cmd});
            i.putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home");
            i.putExtra("com.termux.RUN_COMMAND_BACKGROUND", true);
            i.putExtra("com.termux.RUN_COMMAND_PENDING_INTENT", pi);
            try { startService(i); }
            catch (Exception e) {
                final String js = "window.onTermuxResult&&onTermuxResult('',"
                    + JSONObject.quote("启动 Termux 失败：" + e.getMessage() + "。确认已装 Termux 且开启 allow-external-apps") + ",-1)";
                runOnUiThread(() -> web.evaluateJavascript(js, null));
            }
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        registerReceiver(resultReceiver, new IntentFilter("com.minis.localagent.TERMUX_RESULT"),
            Context.RECEIVER_EXPORTED);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.loadUrl("file:///android_asset/app.html");
        setContentView(web);
    }
    @Override protected void onDestroy() {
        unregisterReceiver(resultReceiver);
        super.onDestroy();
    }
}
