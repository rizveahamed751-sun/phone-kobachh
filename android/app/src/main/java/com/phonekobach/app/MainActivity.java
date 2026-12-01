package com.phonekobach.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * Phone Kobach — Android shell.
 * Shows the bundled web app (assets/index.html) full screen and works with no internet.
 * Calls open the dialler, links open the browser or the right app, and the
 * web app can copy text and open the Android share sheet through "PKNative".
 */
public class MainActivity extends Activity {

    private static final String HOME = "file:///android_asset/index.html";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#F4F1FF"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // saved details and step progress (localStorage)
        s.setAllowFileAccess(false);           // bundled assets still load; other files do not
        s.setAllowContentAccess(false);
        s.setGeolocationEnabled(false);
        s.setSupportMultipleWindows(false);
        // Respect the phone's large-text setting, but cap it so buttons don't overflow.
        float scale = getResources().getConfiguration().fontScale;
        s.setTextZoom(Math.min(130, Math.round(scale * 100)));

        // Only our own bundled page is ever loaded in this WebView, so only it can use the bridge.
        web.addJavascriptInterface(new Bridge(), "PKNative");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return openOutside(request.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return openOutside(Uri.parse(url));
            }
        });

        if (state != null) {
            web.restoreState(state);
        } else {
            web.loadUrl(HOME);
        }
    }

    /** Keep the app's own page inside; send everything else to the right app. */
    private boolean openOutside(Uri uri) {
        String url = uri.toString();
        if (url.startsWith("file:///android_asset/")) {
            return false;
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        Intent intent;
        if (scheme.equals("tel")) {
            intent = new Intent(Intent.ACTION_DIAL, uri);           // opens dialler, user presses call
        } else if (scheme.equals("mailto")) {
            intent = new Intent(Intent.ACTION_SENDTO, uri);
        } else if (scheme.equals("http") || scheme.equals("https")) {
            intent = new Intent(Intent.ACTION_VIEW, uri);           // browser, or WhatsApp for wa.me
        } else {
            return true;                                            // ignore anything else
        }
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_LONG).show();
        }
        return true;
    }

    /** Phone back key = one screen back inside the app; exits from the home screen. */
    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) {
            web.saveState(out);
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    /** Methods the web app can call as window.PKNative.copy(text) / share(text). */
    private class Bridge {
        @JavascriptInterface
        public void copy(final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Phone Kobach", text));
                    }
                }
            });
        }

        @JavascriptInterface
        public void share(final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    try {
                        startActivity(Intent.createChooser(send, getString(R.string.share_title)));
                    } catch (ActivityNotFoundException e) {
                        Toast.makeText(MainActivity.this, R.string.no_app, Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }
}
