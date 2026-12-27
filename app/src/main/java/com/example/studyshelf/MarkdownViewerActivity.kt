package com.example.studyshelf

import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.swmansion.enriched.markdown.compose.EnrichedMarkdownText
import com.swmansion.enriched.markdown.compose.markdownStyle
import com.swmansion.enriched.markdown.compose.patches.BlockquoteStyleScope
import com.swmansion.enriched.markdown.compose.patches.CodeBlockStyleScope
import com.swmansion.enriched.markdown.compose.patches.CodeStyleScope
import com.swmansion.enriched.markdown.compose.patches.EmphasisStyleScope
import com.swmansion.enriched.markdown.compose.patches.LinkStyleScope
import com.swmansion.enriched.markdown.compose.patches.StrongStyleScope
import com.swmansion.enriched.markdown.compose.patches.TableStyleScope
import com.swmansion.enriched.markdown.compose.patches.TextStyleScope
import com.swmansion.enriched.markdown.codehighlight.CodeHighlightPlugin
import com.swmansion.enriched.markdown.math.compose.inlineMath
import com.swmansion.enriched.markdown.math.compose.math
import com.swmansion.enriched.markdown.math.LatexMathPlugin

class MarkdownViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = readMarkdownUri() ?: intent.data
        val text = uri?.let { readText(it) } ?: ""
        setContent {
            StudyShelfTheme {
                val colorScheme = MaterialTheme.colorScheme
                val style = remember(colorScheme) {
                    buildMarkdownStyle(colorScheme)
                }
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (text.isEmpty()) {
                        Text(
                            "Could not open this file.\nCheck that you have read access and try again.",
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        com.swmansion.enriched.markdown.compose.MarkdownPlugins(LatexMathPlugin, CodeHighlightPlugin) {
                            EnrichedMarkdownText(
                                markdown = text,
                                style = style,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState())
                            )
                        }
                    }
                }
            }
        }
    }

    private fun buildMarkdownStyle(colorScheme: ColorScheme): com.swmansion.enriched.markdown.compose.MarkdownStyle {
        return markdownStyle {
            val onSurface = colorScheme.onSurface
            val surface = colorScheme.surface
            val primary = colorScheme.primary

            paragraph { color = onSurface }
            h1 { color = onSurface }
            h2 { color = onSurface }
            h3 { color = onSurface }
            h4 { color = onSurface }
            h5 { color = onSurface }
            h6 { color = onSurface }
            strong { color = onSurface }
            emphasis { color = onSurface }
            link { color = primary }
            code { color = onSurface; backgroundColor = surface }
            codeBlock { color = onSurface; backgroundColor = surface }
            blockquote { color = onSurface; backgroundColor = surface }
            table {
                color = onSurface
                headerBackgroundColor = surface
                headerTextColor = primary
                rowEvenBackgroundColor = surface
                rowOddBackgroundColor = colorScheme.background
            }

            math {
                color = onSurface
                backgroundColor = surface
            }
            inlineMath {
                color = onSurface
            }
        }
    }

    private fun readMarkdownUri(): Uri? {
        val intent = intent
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("md_uri", Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("md_uri") as? Uri
        }
    }

    private fun readText(uri: Uri): String {
        return try {
            contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}