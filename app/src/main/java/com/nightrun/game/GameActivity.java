package com.nightrun.game;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.IOException;
import java.net.URLConnection;

public final class GameActivity extends Activity {
    private static final String ASSET_HOST = "appassets.androidplatform.net";
    private static final String ASSET_PREFIX = "/assets/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        WebView webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(7, 10, 24));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setWebViewClient(new LocalAssetClient());
        setContentView(webView);
        webView.loadUrl("https://" + ASSET_HOST + "/assets/index.html");
    }

    private final class LocalAssetClient extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(
                WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl();
            if (!ASSET_HOST.equals(uri.getHost())) {
                return errorResponse(403, "Forbidden");
            }

            String path = uri.getPath();
            if (path == null || !path.startsWith(ASSET_PREFIX)) {
                return errorResponse(404, "Not found");
            }

            String assetPath = path.substring(ASSET_PREFIX.length());
            if (assetPath.isEmpty() || assetPath.contains("..") || assetPath.contains("\\")) {
                return errorResponse(404, "Not found");
            }

            try {
                String mimeType = URLConnection.guessContentTypeFromName(assetPath);
                if (assetPath.endsWith(".js")) {
                    mimeType = "application/javascript";
                } else if (assetPath.endsWith(".json")) {
                    mimeType = "application/json";
                } else if (mimeType == null) {
                    mimeType = "application/octet-stream";
                }
                return new WebResourceResponse(
                        mimeType, "UTF-8", getAssets().open(assetPath));
            } catch (IOException exception) {
                return errorResponse(404, "Not found");
            }
        }

        private WebResourceResponse errorResponse(int statusCode, String reasonPhrase) {
            return new WebResourceResponse(
                    "text/plain",
                    "UTF-8",
                    statusCode,
                    reasonPhrase,
                    null,
                    new java.io.ByteArrayInputStream(new byte[0]));
        }
    }
}
