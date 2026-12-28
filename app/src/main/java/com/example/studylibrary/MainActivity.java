package com.example.studylibrary;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class MainActivity extends Activity {
    private ValueCallback<Uri[]> picker;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                startActivityForResult(p.createIntent(), 1);
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "phone");
        web.setFitsSystemWindows(true);
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onActivityResult(int code, int result, Intent data) {
        if (picker != null) picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
        picker = null;
    }

    class Bridge {
        // Returns the reply, "rejected" for a bad entry, or "" if the laptop can't be reached
        @JavascriptInterface
        public String request(String url, String json) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(1500);
                c.setReadTimeout(4000);
                if (!json.isEmpty()) {
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/json");
                    try (OutputStream o = c.getOutputStream()) { o.write(json.getBytes("UTF-8")); }
                }
                if (c.getResponseCode() == 400) return "rejected";
                try (Scanner s = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) { return s.next(); }
            } catch (Exception e) {
                return "";
            }
        }
    }
}
