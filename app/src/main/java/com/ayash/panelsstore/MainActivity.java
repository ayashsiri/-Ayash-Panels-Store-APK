package com.ayash.panelsstore;

import android.app.Activity;
import android.os.Bundle;
import android.os.Message;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.graphics.Color;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView webView;

    private final String WEBSITE =
        "https://ayashsiri.github.io/Ayash-Panel-Store/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(5, 12, 27));
        getWindow().setNavigationBarColor(Color.rgb(5, 12, 27));
        getWindow().getDecorView().setSystemUiVisibility(0);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);

        // Disable zoom in/out and pinch zoom
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, WebResourceRequest request) {

                return handleUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, String url) {

                return handleUrl(url);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public boolean onCreateWindow(
                WebView view,
                boolean isDialog,
                boolean isUserGesture,
                Message resultMsg) {

                WebView popupWebView = new WebView(MainActivity.this);

                popupWebView.setWebViewClient(new WebViewClient() {

                    @Override
                    public boolean shouldOverrideUrlLoading(
                        WebView view, WebResourceRequest request) {

                        openExternalLink(request.getUrl().toString());
                        return true;
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(
                        WebView view, String url) {

                        openExternalLink(url);
                        return true;
                    }
                });

                WebView.WebViewTransport transport =
                    (WebView.WebViewTransport) resultMsg.obj;

                transport.setWebView(popupWebView);
                resultMsg.sendToTarget();

                return true;
            }
        });

        webView.loadUrl(WEBSITE);
    }

    private boolean handleUrl(String url) {

        if (url == null) return false;

        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme();

        if (scheme == null) return false;

        if (url.contains("Ayash-Verification")) {
            openExternalLink(url);
            return true;
        }

        if (scheme.equals("http") || scheme.equals("https")) {

            if (url.startsWith(WEBSITE)) {
                return false;
            }

            openExternalLink(url);
            return true;
        }

        if (scheme.equals("intent")) {
            try {
                Intent intent = Intent.parseUri(
                    url, Intent.URI_INTENT_SCHEME
                );

                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    String fallback = intent.getStringExtra(
                        "browser_fallback_url"
                    );

                    if (fallback != null) {
                        openExternalLink(fallback);
                    }
                }
            } catch (Exception e) {
                Toast.makeText(
                    this,
                    "Unable to open link",
                    Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        openExternalLink(url);
        return true;
    }

    private void openExternalLink(String url) {

        try {
            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            );

            startActivity(intent);

        } catch (Exception e) {

            try {
                Intent browser = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                );

                browser.addCategory(Intent.CATEGORY_BROWSABLE);
                startActivity(browser);

            } catch (Exception ex) {
                Toast.makeText(
                    this,
                    "No app available to open this link",
                    Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
