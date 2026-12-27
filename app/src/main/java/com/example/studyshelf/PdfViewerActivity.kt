package com.example.studyshelf

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView

class PdfViewerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pdfView = PDFView(this, null)
        setContentView(pdfView)
        val uri = intent.getParcelableExtra<Uri>("pdf_uri")
        if (uri != null) {
            val input = contentResolver.openInputStream(uri)
            if (input != null) {
            val prefs = getSharedPreferences("pdf_prefs", MODE_PRIVATE)
            val lastPage = prefs.getInt(uri.toString(), 0)
            pdfView.setBackgroundColor(if (isNightMode()) Color.parseColor("#1C1B1F") else Color.GRAY)
            pdfView.fromStream(input)
                .enableSwipe(true)
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .spacing(8)
                .defaultPage(lastPage)
                .onPageChange { page: Int, _ ->
                    prefs.edit().putInt(uri.toString(), page).apply()
                }
                .nightMode(false)
                .load()
            }
        }
    }

    private fun isNightMode(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}
