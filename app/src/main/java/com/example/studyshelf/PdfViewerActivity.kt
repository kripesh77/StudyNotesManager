package com.example.studyshelf

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.pdf.viewer.fragment.PdfViewerFragment

class PdfViewerActivity : AppCompatActivity() {
    @Suppress("NewApi") // PdfViewerFragment requires API 31+ at runtime; testing on API 29
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.getParcelableExtra<Uri>("pdf_uri")
        if (uri == null) {
            finish()
            return
        }
        val fragment = PdfViewerFragment()
        supportFragmentManager.commit {
            replace(android.R.id.content, fragment)
        }
        supportFragmentManager.executePendingTransactions()
        fragment.documentUri = uri
    }
}
