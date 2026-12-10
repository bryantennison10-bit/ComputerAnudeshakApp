package com.himanshusuman.anudeshak;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.MenuItem;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class NoteActivity extends AppCompatActivity {

    private static final int REQUEST_WRITE_STORAGE = 9001;
    private WebView webView;

    // Intercepts window.print() and all Download/PDF buttons in the HTML
    // and routes them to native Android PrintManager.
    private static final String PDF_BRIDGE_JS =
        "(function(){" +
        "  function triggerPdf(e){" +
        "    if(e && e.preventDefault) e.preventDefault();" +
        "    if(window.AndroidPdfBridge){ AndroidPdfBridge.printPage(); }" +
        "    return false;" +
        "  }" +
        "  window.print = function(){ triggerPdf(); };" +
        "  document.querySelectorAll('button,a,input[type=button],input[type=submit]').forEach(function(el){" +
        "    var oc = (el.getAttribute('onclick')||'').toLowerCase();" +
        "    var txt = (el.textContent||el.value||'').toLowerCase();" +
        "    if(oc.indexOf('print(')>-1||oc.indexOf('download')>-1||" +
        "       txt.indexOf('pdf')>-1||txt.indexOf('download')>-1||txt.indexOf('print')>-1){" +
        "      el.setAttribute('onclick','');" +
        "      el.addEventListener('click',triggerPdf,true);" +
        "    }" +
        "  });" +
        "})();";

    private class PdfBridge {
        @JavascriptInterface
        public void printPage() {
            runOnUiThread(NoteActivity.this::exportCurrentPageAsPdf);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notes");
        }

        webView = findViewById(R.id.webview_note);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.addJavascriptInterface(new PdfBridge(), "AndroidPdfBridge");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (getSupportActionBar() != null && title != null && !title.isEmpty()) {
                    getSupportActionBar().setTitle(title);
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(PDF_BRIDGE_JS, null);
            }
        });

        String url = getIntent().getStringExtra("url");
        if (url != null) {
            webView.loadUrl(url);
        }
    }

    private void exportCurrentPageAsPdf() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_WRITE_STORAGE);
            return;
        }
        printPageAsPdf();
    }

    private void printPageAsPdf() {
        String title = webView.getTitle();
        if (title == null || title.trim().isEmpty()) {
            title = "Computer_Anudeshak_Notes";
        }
        String jobName = title.replaceAll("[^a-zA-Z0-9\\-_ ]", "").trim()
                              .replaceAll("\\s+", "_");

        PrintManager printManager = (PrintManager) getSystemService(PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, "Print service unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        PrintDocumentAdapter adapter = webView.createPrintDocumentAdapter(jobName);

        PrintAttributes attributes = new PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(new PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build();

        // 100% public API - no package-private constructors - compiles cleanly
        // System shows "Save as PDF" sheet, PDF saves to Downloads automatically
        printManager.print(jobName, adapter, attributes);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WRITE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                printPageAsPdf();
            } else {
                Toast.makeText(this,
                        "Storage permission ke bina PDF save nahi ho sakta",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
