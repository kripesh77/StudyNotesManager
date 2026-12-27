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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.studyshelf.data.FileRepository
import com.example.studyshelf.data.PrefStorage

class FileTreeActivity : ComponentActivity() {

    companion object {
        const val EXTRA_TREE_URI = "studyshelf_tree_uri"
        const val EXTRA_TREE_DOC_ID = "studyshelf_tree_doc_id"
        const val REQUEST_IMPORT = 1001
    }

    private lateinit var rootUri: Uri

    private val currentDocId: String by lazy {
        intent.getStringExtra(EXTRA_TREE_DOC_ID) ?: ""
    }

    private lateinit var viewModel: FileTreeViewModel

    private val pickImportLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { importFile(it) }
    }

    private val pickFolderLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // ignore
            }
            PrefStorage.init(this).saveRootUri(uri)
            PrefStorage.init(this).savePermissionTaken(true)
            val intent = Intent(this, FileTreeActivity::class.java).apply {
                putExtra(EXTRA_TREE_URI, uri)
                putExtra(EXTRA_TREE_DOC_ID, DocumentsContract.getTreeDocumentId(uri))
            }
            startActivity(intent)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent.getParcelableExtra<Uri>(EXTRA_TREE_URI)
        if (uri == null) {
            Toast.makeText(this, "Folder no longer available. Please pick a folder again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        rootUri = uri
        val repository = FileRepository(contentResolver)
        viewModel = ViewModelProvider(this, FileTreeViewModelFactory(repository, uri, currentDocId))[FileTreeViewModel::class.java]
        val rootDocId = DocumentsContract.getTreeDocumentId(uri)
        val showBackAtRoot = currentDocId.isNotEmpty() && currentDocId != rootDocId

        setContent {
            StudyShelfTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FileTreeScreen(
                        viewModel = viewModel,
                        onItemClick = { item -> openItem(item) },
                        onItemLongClick = { item -> showItemOptions(item) },
                        onCreateFolder = { showCreateFolderDialog() },
                        onImport = { pickImportFile() },
                        onChangeFolder = { pickFolder() },
                        onBack = { finish() },
                        showBack = showBackAtRoot
                    )
                }
            }
        }
    }

    private fun openItem(item: FileRepository.TreeItem) {
        if (item.isDirectory) {
            val intent = Intent(this, FileTreeActivity::class.java).apply {
                putExtra(EXTRA_TREE_URI, rootUri)
                putExtra(EXTRA_TREE_DOC_ID, item.uri.lastPathSegment)
            }
            startActivity(intent)
        } else if (item.displayName.endsWith(".md", ignoreCase = true)) {
            val intent = Intent(this, MarkdownViewerActivity::class.java).apply {
                putExtra("md_uri", item.uri)
            }
            startActivity(intent)
        } else {
            val intent = Intent(this, PdfViewerActivity::class.java).apply {
                putExtra("pdf_uri", item.uri)
            }
            startActivity(intent)
        }
    }

    private fun showItemOptions(item: FileRepository.TreeItem) {
        val options = arrayOf("Rename", "Move", "Delete")
        android.app.AlertDialog.Builder(this)
            .setTitle(item.displayName)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showRenameDialog(item)
                    1 -> showMoveDialog(item)
                    2 -> showDeleteDialog(item)
                }
            }
            .show()
    }

    private fun showRenameDialog(item: FileRepository.TreeItem) {
        val input = android.widget.EditText(this).apply { setText(item.displayName) }
        android.app.AlertDialog.Builder(this)
            .setTitle("Rename")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                viewModel.renameDocument(item.uri, input.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showMoveDialog(item: FileRepository.TreeItem) {
        Toast.makeText(this, "Move: select target folder", Toast.LENGTH_SHORT).show()
    }

    private fun showDeleteDialog(item: FileRepository.TreeItem) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete ${item.displayName}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteDocument(item.uri)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCreateFolderDialog() {
        val input = android.widget.EditText(this).apply { hint = "Folder name" }
        android.app.AlertDialog.Builder(this)
            .setTitle("Create Folder")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                viewModel.createFolder(input.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun pickImportFile() {
        pickImportLauncher.launch(arrayOf("*/*"))
    }

    private fun pickFolder() {
        try {
            pickFolderLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No file picker available. Install a file manager.", Toast.LENGTH_LONG).show()
        }
    }

    private fun importFile(sourceUri: Uri) {
        val cursor = contentResolver.query(sourceUri, null, null, null, null)
        val displayName = cursor?.use {
            val idx = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && it.moveToFirst()) it.getString(idx) else null
        }
        val fileName = displayName ?: "imported_file"
        viewModel.importFile(sourceUri, fileName)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMPORT && resultCode == Activity.RESULT_OK) {
            data?.data?.let { importFile(it) }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FileTreeScreen(
    viewModel: FileTreeViewModel,
    onItemClick: (FileRepository.TreeItem) -> Unit,
    onItemLongClick: (FileRepository.TreeItem) -> Unit,
    onCreateFolder: () -> Unit,
    onImport: () -> Unit,
    onChangeFolder: () -> Unit,
    onBack: () -> Unit,
    showBack: Boolean
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "StudyShelf") },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            navigationIcon = {
                if (showBack) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            actions = {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                IconButton(onClick = onChangeFolder) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_folder_open),
                        contentDescription = "Change folder",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onCreateFolder) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_create_folder),
                        contentDescription = "Create new folder",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onImport) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_upload_file),
                        contentDescription = "Upload file",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                }
            }
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(
                items = uiState.items,
                key = { it.uri.toString() }
            ) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onItemClick(item) },
                            onLongClick = { onItemLongClick(item) }
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.isDirectory) "\uD83D\uDCC1" else "\uD83D\uDCC4",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                    ) {
                        Text(text = item.displayName, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (item.isDirectory) "folder" else "%.1f KB · ${item.mimeType ?: ""}".format(item.size / 1024.0),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }
        }
    }
}
