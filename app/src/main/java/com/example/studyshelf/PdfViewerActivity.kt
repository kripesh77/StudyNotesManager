package com.example.studyshelf

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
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
            pdfView.setBackgroundColor(toArgb(MaterialTheme.colorScheme.surface))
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

    private fun toArgb(color: androidx.compose.ui.graphics.Color): Int {
        val r = (color.red * 255).roundToInt()
        val g = (color.green * 255).roundToInt()
        val b = (color.blue * 255).roundToInt()
        val a = (color.alpha * 255).roundToInt()
        return Color.argb(a, r, g, b)
    }
}
                .nightMode(false)
                .load()
            }
        }
    }
}
