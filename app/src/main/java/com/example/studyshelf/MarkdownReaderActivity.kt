package com.example.studyshelf

import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import uniffi.studyshelf_core.markdownToHtml

class MarkdownReaderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        setContentView(webView)
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = false
        val uri = intent.getParcelableExtra<Uri>("md_uri")
        if (uri != null) {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
            val html = markdownToHtml(text)
            val fullHtml = """<!DOCTYPE html><html><head><meta charset="utf-8"><style>
                body { font-family: sans-serif; padding: 16px; }
                table { border-collapse: collapse; width: 100%; }
                th, td { border: 1px solid #ccc; padding: 8px; }
                pre { background: #f4f4f4; padding: 12px; overflow-x: auto; }
                code { background: #f4f4f4; padding: 2px 4px; }
            </style></head><body>$html</body></html>"""
            webView.loadDataWithBaseURL(null, fullHtml, "text/html", "UTF-8", null)
        }
    }
}
