package com.stellaratlas.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 1001;
    private static final String BASE_URL = "file:///android_asset/www/";
    private static final String ASSET_PATH = "www/stellar-atlas.html";

    private WebView webView;
    private LinearLayout statusPanel;
    private TextView statusTitle;
    private TextView statusMessage;
    private Button retryButton;
    private ValueCallback<Uri[]> uploadCallback;
    private boolean pageError;
    private boolean triedFileFallback;
    private String lastPageError = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(4, 5, 13));
        getWindow().setNavigationBarColor(Color.rgb(4, 5, 13));

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(4, 5, 13));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(4, 5, 13));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.addView(webView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        statusPanel = new LinearLayout(this);
        statusPanel.setOrientation(LinearLayout.VERTICAL);
        statusPanel.setGravity(Gravity.CENTER);
        statusPanel.setPadding(36, 36, 36, 36);
        statusPanel.setBackgroundColor(Color.rgb(4, 5, 13));

        statusTitle = new TextView(this);
        statusTitle.setText("\u661f\u5c7f");
        statusTitle.setTextColor(Color.rgb(239, 246, 255));
        statusTitle.setTextSize(24);
        statusTitle.setGravity(Gravity.CENTER);
        statusPanel.addView(statusTitle);

        statusMessage = new TextView(this);
        statusMessage.setText("\u6b63\u5728\u8fdb\u5165\u661f\u5c7f\u2026");
        statusMessage.setTextColor(Color.rgb(166, 190, 220));
        statusMessage.setTextSize(14);
        statusMessage.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        messageParams.topMargin = 16;
        statusPanel.addView(statusMessage, messageParams);

        retryButton = new Button(this);
        retryButton.setText("\u91cd\u65b0\u52a0\u8f7d");
        retryButton.setVisibility(View.GONE);
        retryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadApp();
            }
        });
        LinearLayout.LayoutParams retryParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        retryParams.topMargin = 22;
        statusPanel.addView(retryButton, retryParams);

        root.addView(statusPanel, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(false);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        if (Build.VERSION.SDK_INT >= 19) {
            WebView.setWebContentsDebuggingEnabled(false);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                if (!pageError && isAppUrl(url)) showLoading();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!isAppUrl(url)) return;
                if (pageError) {
                    showError("\u9875\u9762\u52a0\u8f7d\u5931\u8d25\n" + lastPageError);
                } else {
                    hideStatus();
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request == null || !request.isForMainFrame()) return;
                String detail = error == null ? "" : String.valueOf(error.getDescription());
                lastPageError = detail;
                String current = view.getUrl();
                if (current != null && current.startsWith(BASE_URL) && !triedFileFallback) {
                    loadFileFallback();
                } else if (isAppUrl(current)) {
                    pageError = true;
                    showError("\u9875\u9762\u52a0\u8f7d\u5931\u8d25\n" + detail);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && (url.startsWith("file:") || url.startsWith(BASE_URL))) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return shouldOverrideUrlLoading(view, request.getUrl().toString());
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                WebView view,
                ValueCallback<Uri[]> filePathCallback,
                FileChooserParams fileChooserParams
            ) {
                if (uploadCallback != null) uploadCallback.onReceiveValue(null);
                uploadCallback = filePathCallback;

                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                boolean multiple = fileChooserParams.getMode() == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE;
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiple);
                try {
                    startActivityForResult(Intent.createChooser(intent, "Select photo"), FILE_CHOOSER_REQUEST);
                    return true;
                } catch (Exception error) {
                    uploadCallback = null;
                    Toast.makeText(MainActivity.this, "No image picker available", Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        });

        webView.addJavascriptInterface(new NativeBridge(), "StellarNative");
        loadApp();
    }

    private boolean isAppUrl(String url) {
        if (url == null) return false;
        return url.startsWith(BASE_URL) || url.startsWith("file:///android_asset/");
    }

    private void loadApp() {
        pageError = false;
        triedFileFallback = false;
        lastPageError = "";
        showLoading();
        try {
            String html = readAsset(ASSET_PATH);
            webView.loadDataWithBaseURL(BASE_URL, html, "text/html", "UTF-8", null);
        } catch (Exception error) {
            lastPageError = String.valueOf(error.getMessage());
            loadFileFallback();
        }
    }

    private void loadFileFallback() {
        if (triedFileFallback) return;
        triedFileFallback = true;
        pageError = false;
        showLoading();
        webView.loadUrl("file:///android_asset/" + ASSET_PATH);
    }

    private String readAsset(String name) throws Exception {
        InputStream input = getAssets().open(name);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), "UTF-8");
        } finally {
            input.close();
        }
    }

    private void showLoading() {
        statusTitle.setText("\u661f\u5c7f");
        statusMessage.setText("\u6b63\u5728\u8fdb\u5165\u661f\u5c7f\u2026");
        retryButton.setVisibility(View.GONE);
        statusPanel.setVisibility(View.VISIBLE);
    }

    private void showError(String detail) {
        statusTitle.setText("\u9875\u9762\u52a0\u8f7d\u5931\u8d25");
        statusMessage.setText(detail);
        retryButton.setVisibility(View.VISIBLE);
        statusPanel.setVisibility(View.VISIBLE);
    }

    private void hideStatus() {
        statusPanel.setVisibility(View.GONE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_REQUEST) {
            if (uploadCallback == null) return;
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null) {
                ClipData clipData = data.getClipData();
                if (clipData != null) {
                    results = new Uri[clipData.getItemCount()];
                    for (int i = 0; i < clipData.getItemCount(); i++) {
                        results[i] = clipData.getItemAt(i).getUri();
                    }
                } else if (data.getData() != null) {
                    results = new Uri[] { data.getData() };
                }
            }
            uploadCallback.onReceiveValue(results);
            uploadCallback = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        try {
            if (webView != null) {
                webView.removeJavascriptInterface("StellarNative");
                webView.loadUrl("about:blank");
                webView.destroy();
                webView = null;
            }
        } catch (Exception ignored) {
        }
        super.onDestroy();
    }

    public class NativeBridge {
        @JavascriptInterface
        public void copyText(final String text) {
            if (text == null) return;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        manager.setPrimaryClip(ClipData.newPlainText("Stellar Atlas key", text));
                        Toast.makeText(MainActivity.this, "Key copied", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {
                    }
                }
            });
        }
    }
}
