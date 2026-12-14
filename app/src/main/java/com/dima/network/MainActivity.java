package com.dima.network;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.webkit.WebSettings;

public class MainActivity extends Activity {
    private WebView webView;
    private LinearLayout errorView;
    private static final String HOME_URL = "https://dvoltty.github.io/dimaone/network.html";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showWebView();
    }

    private void showWebView() {
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setSupportZoom(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showError();
            }
        });
        setContentView(webView);
        webView.loadUrl(HOME_URL);
    }

    private void showError() {
        errorView = new LinearLayout(this);
        errorView.setOrientation(LinearLayout.VERTICAL);
        errorView.setGravity(Gravity.CENTER);
        errorView.setPadding(32, 32, 32, 32);
        errorView.setBackgroundColor(Color.rgb(7, 17, 31));

        TextView title = new TextView(this);
        title.setText("DIMA NETWORK");
        title.setTextColor(Color.rgb(245, 196, 94));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        errorView.addView(title);

        TextView message = new TextView(this);
        message.setText("Couldn't connect. Check your internet connection and try again.");
        message.setTextColor(Color.WHITE);
        message.setTextSize(16);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, 20, 0, 20);
        errorView.addView(message);

        TextView retry = new TextView(this);
        retry.setText("TAP TO RETRY");
        retry.setTextColor(Color.rgb(143, 198, 255));
        retry.setTextSize(15);
        retry.setGravity(Gravity.CENTER);
        retry.setPadding(20, 20, 20, 20);
        retry.setOnClickListener(v -> showWebView());
        errorView.addView(retry);
        setContentView(errorView);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
