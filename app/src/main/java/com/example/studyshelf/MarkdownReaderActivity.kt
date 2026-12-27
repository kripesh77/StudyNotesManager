package com.example.studyshelf

import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import uniffi.studyshelf_core.markdownToHtml

class MarkdownReaderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        setContentView(webView)
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = false
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return true // block all navigation
            }
        }
        val uri = intent.getParcelableExtra<Uri>("md_uri")
        if (uri != null) {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
            val darkMode = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
            val html = markdownToHtml(text, darkMode)
            val bg = if (darkMode) "#1e1e1e" else "#ffffff"
            val fg = if (darkMode) "#e0e0e0" else "#000000"
            val fullHtml = """<!DOCTYPE html><html><head><meta charset="utf-8">
                <link rel="stylesheet" href="file:///android_asset/katex/katex.min.css">
                <meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'self' file:; style-src 'self' 'unsafe-inline' file:; img-src 'self' content: file:; font-src 'self' file:;">
                <style>
                    body { font-family: sans-serif; padding: 16px; background: $bg; color: $fg; }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1px solid #888; padding: 8px; }
                    pre { background: #333; color: #eee; padding: 12px; overflow-x: auto; border-radius: 4px; }
                    code { background: #333; color: #eee; padding: 2px 4px; border-radius: 2px; }
                    img { max-width: 100%; }
                </style></head><body>$html
                <script src="file:///android_asset/katex/katex.min.js"></script>
                <script src="file:///android_asset/katex/auto-render.min.js"></script>
                <script>
                    document.addEventListener("DOMContentLoaded", function() {
                        renderMathInElement(document.body, {
                            delimiters: [
                                {left: "$", right: "$", display: true},
                                {left: "$", right: "$", display: false},
                                {left: "\\[", right: "\\]", display: true},
                                {left: "\\(", right: "\\)", display: false}
                            ]
                        });
                    });
                </script>
                </body></html>"""
            webView.loadDataWithBaseURL("file:///android_asset/", fullHtml, "text/html", "UTF-8", null)
        }
    }
}
