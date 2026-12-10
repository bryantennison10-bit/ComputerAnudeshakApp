package com.himanshusuman.anudeshak;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setBuiltInZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Agar note file open karna hai to NoteActivity mein kholo
                if (url.startsWith("file:///android_asset/") && url.endsWith(".html")
                        && !url.endsWith("index.html")) {
                    Intent intent = new Intent(MainActivity.this, NoteActivity.class);
                    intent.putExtra("url", url);
                    startActivity(intent);
                    return true;
                }
                view.loadUrl(url);
                return false;
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    // NoteActivity se wapas aane par, agar SPA "screen-note" par blank/stuck reh gaya ho,
    // to uska apna back-button (noteBackBtn) click karke sahi screen par le aao.
    @Override
    protected void onResume() {
        super.onResume();
        webView.evaluateJavascript(
            "(function(){" +
            "  var noteScreen = document.getElementById('screen-note');" +
            "  if (noteScreen && noteScreen.classList.contains('active')) {" +
            "    var b = document.getElementById('noteBackBtn');" +
            "    if (b) { b.click(); } else if (typeof goHome === 'function') { goHome(); }" +
            "  }" +
            "})();",
            null
        );
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
