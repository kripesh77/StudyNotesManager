package com.example.studyshelf

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyshelf.data.PrefStorage

class MainActivity : ComponentActivity() {

    private lateinit var prefStorage: PrefStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefStorage = PrefStorage.init(this)

        val savedUri = prefStorage.loadRootUri()
        if (savedUri != null) {
            openFileTree(savedUri)
            return
        }

        setContent {
            StudyShelfTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        onPickFolder = { pickFolder() },
                        savedUri = prefStorage.loadRootUri()
                    )
                }
            }
        }
    }

    private val pickFolderLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            prefStorage.saveRootUri(uri)
            prefStorage.savePermissionTaken(true)
            openFileTree(uri)
        }
    }

    private fun pickFolder() {
        try {
            pickFolderLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No file picker app available. Install a file manager.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openFileTree(treeUri: Uri) {
        val rootName = treeUri.lastPathSegment?.substringAfterLast(":")?.ifEmpty { treeUri.lastPathSegment } ?: ""
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val intent = Intent(this, FileTreeActivity::class.java).apply {
            putExtra(FileTreeActivity.EXTRA_TREE_URI, treeUri)
            putExtra(FileTreeActivity.EXTRA_TREE_DOC_ID, rootDocId)
            putStringArrayListExtra(FileTreeActivity.EXTRA_TREE_PATH_NAMES, ArrayList(listOf(rootName)))
            putStringArrayListExtra(FileTreeActivity.EXTRA_TREE_PATH_DOC_IDS, ArrayList(listOf(rootDocId)))
        }
        startActivity(intent)
    }

    override fun onStart() {
        super.onStart()
        val savedUri = prefStorage.loadRootUri()
        if (savedUri != null) {
            openFileTree(savedUri)
        }
    }
}

@Composable
fun MainScreen(onPickFolder: () -> Unit, savedUri: Uri?) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = "StudyShelf", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        savedUri?.let {
            Text(text = "Root: ${it.lastPathSegment ?: it.toString()}", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
        Button(onClick = onPickFolder) {
            Text(text = "Pick Notes Folder")
        }
    }
}
