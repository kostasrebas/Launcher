package com.example.studylibrary;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.webkit.*;
import org.json.*;
import java.net.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "phone");
        web.setFitsSystemWindows(true);
        setContentView(web);
        web.loadUrl("file:///android_asset/home.html");
    }

    @Override
    public void onBackPressed() { }   // a home screen has nowhere to go back to

    class Bridge {
        @JavascriptInterface
        public String apps() throws JSONException {
            JSONArray out = new JSONArray();
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo r : getPackageManager().queryIntentActivities(i, 0))
                out.put(new JSONObject().put("n", r.loadLabel(getPackageManager()).toString())
                        .put("p", r.activityInfo.packageName));
            return out.toString();
        }

        @JavascriptInterface
        public void open(String pkg) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) startActivity(i);
        }

        @JavascriptInterface
        public boolean post(String url, String json) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(2000);
                c.setReadTimeout(3000);
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                c.getOutputStream().write(json.getBytes("UTF-8"));
                return c.getResponseCode() == 200;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
