package org.aircalc;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Thin shell around the web app.
 * Loads the GitHub Pages site, so every change to docs/index.html reaches users without a new APK
 * (the site's service worker keeps a copy for offline use). If the site can't be reached and nothing
 * is cached yet, the copy bundled in the APK (docs/) is shown instead.
 */
public class MainActivity extends Activity {
    private static final String LOCAL = "file:///android_asset/index.html";
    private WebView web;
    private String appUrl;
    private boolean fellBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appUrl = getString(R.string.app_url);
        web = new WebView(this);
        web.setBackgroundColor(0xFF12141A);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setTextZoom(100);   // keep layout fixed regardless of system font size
        s.setUserAgentString(s.getUserAgentString() + " AirCalcApp/" + BuildConfig.VERSION_CODE);
        web.setWebViewClient(new Client());
        setContentView(web);
        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl(appUrl.isEmpty() ? LOCAL : appUrl);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    private class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
            String url = req.getUrl().toString();
            if (url.startsWith("file:///android_asset/") || (!appUrl.isEmpty() && url.startsWith(appUrl))) {
                return false;                       // stays inside the app
            }
            try {                                   // GitHub issues, APK download, mailto: -> other apps
                startActivity(new Intent(Intent.ACTION_VIEW, req.getUrl()));
            } catch (ActivityNotFoundException ignored) {
            }
            return true;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
            if (req.isForMainFrame()) fallback(view);
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest req, WebResourceResponse resp) {
            if (req.isForMainFrame() && resp.getStatusCode() >= 400) fallback(view);
        }

        private void fallback(WebView view) {
            if (!fellBack) {
                fellBack = true;
                view.loadUrl(LOCAL);
            }
        }
    }
}
