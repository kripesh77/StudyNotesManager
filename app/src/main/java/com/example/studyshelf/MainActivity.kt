package com.example.studyshelf

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import uniffi.studyshelf_core.hello

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = TextView(this)
        text.text = "Loading…"
        setContentView(text)

        System.loadLibrary("studyshelf_core")

        uniffi.studyshelf_core.uniffiEnsureInitialized()

        val greeting = try {
            hello()
        } catch (e: Exception) {
            "Error: ${e.message}"
        }

        text.text = greeting
    }
}
