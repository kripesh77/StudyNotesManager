package com.example.studyshelf.data

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.Environment
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class SortMode {
    NameAsc, NameDesc, SizeAsc, SizeDesc
}

class FileRepository(private val resolver: ContentResolver, private val dispatcher: CoroutineDispatcher = Dispatchers.Default) {

    data class TreeItem(
        val uri: Uri,
        val displayName: String,
        val isDirectory: Boolean,
        val mimeType: String?,
        val size: Long
    )

    fun sortItems(items: List<TreeItem>, mode: SortMode): List<TreeItem> = items.sortedWith(Comparator { a, b ->
        // directories first
        val dirCmp = if (a.isDirectory == b.isDirectory) 0 else if (a.isDirectory) -1 else 1
        if (dirCmp != 0) dirCmp else when (mode) {
            SortMode.NameAsc -> naturalCompare(a.displayName.lowercase(), b.displayName.lowercase())
            SortMode.NameDesc -> naturalCompare(b.displayName.lowercase(), a.displayName.lowercase())
            SortMode.SizeAsc -> if (a.size != b.size) if (a.size < b.size) -1 else 1 else 0
            SortMode.SizeDesc -> if (a.size != b.size) if (a.size > b.size) -1 else 1 else 0
        }
    })

    private fun naturalCompare(a: String, b: String): Int {
        val ai = a.toCharArray()
        val bi = b.toCharArray()
        var ia = 0
        var ib = 0
        while (ia < ai.size && ib < bi.size) {
            val ca = ai[ia]
            val cb = bi[ib]
            if (ca.isDigit() && cb.isDigit()) {
                var na: Long = 0
                while (ia < ai.size && ai[ia].isDigit()) { na = na * 10 + ai[ia].digitToInt(); ia++ }
                var nb: Long = 0
                while (ib < bi.size && bi[ib].isDigit()) { nb = nb * 10 + bi[ib].digitToInt(); ib++ }
                if (na != nb) return if (na < nb) -1 else 1
            } else {
                if (ca != cb) return if (ca < cb) -1 else 1
                ia++; ib++
            }
        }
        return if (ia < ai.size) 1 else if (ib < bi.size) -1 else 0
    }

    suspend fun takePersistablePermission(uri: Intent): Boolean = withContext(dispatcher) {
        resolver.takePersistableUriPermission(
            uri.data!!,
            uri.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        )
        true
    }

    suspend fun releasePersistablePermission(uri: Uri) = withContext(dispatcher) {
        resolver.releasePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
    }

    suspend fun listChildren(treeUri: Uri, docId: String): List<TreeItem> = withContext(dispatcher) {
        val childUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE
        )
        val sortOrder = "${DocumentsContract.Document.COLUMN_DISPLAY_NAME} COLLATE NOCASE ASC"

        resolver.query(childUri, projection, null, null, sortOrder).use { cursor ->
            if (cursor == null) emptyList() else {
                val items = mutableListOf<TreeItem>()
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID))
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME))
                    val mime = cursor.getString(cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE))
                    val size = cursor.getLong(cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE))
                    val itemUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    val isDirectory = DocumentsContract.Document.MIME_TYPE_DIR == mime
                    items.add(TreeItem(itemUri, name, isDirectory, mime, size))
                }
                items
            }
        }
    }

    suspend fun createFolder(treeUri: Uri, docId: String, name: String): Uri = withContext(dispatcher) {
        DocumentsContract.createDocument(resolver, DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId), DocumentsContract.Document.MIME_TYPE_DIR, name)!!
    }

    suspend fun createFile(treeUri: Uri, docId: String, name: String, mimeType: String): Uri = withContext(dispatcher) {
        DocumentsContract.createDocument(resolver, DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId), mimeType, name)!!
    }

    suspend fun renameDocument(uri: Uri, newName: String) = withContext(dispatcher) {
        DocumentsContract.renameDocument(resolver, uri, newName)
    }

    suspend fun moveDocument(uri: Uri, sourceTreeUri: Uri, targetDocId: String) = withContext(dispatcher) {
        val sourceId = uri.lastPathSegment!!
        DocumentsContract.moveDocument(resolver, uri, DocumentsContract.buildDocumentUriUsingTree(sourceTreeUri, sourceId), DocumentsContract.buildDocumentUriUsingTree(sourceTreeUri, targetDocId))
    }

    suspend fun deleteDocument(uri: Uri) = withContext(dispatcher) {
        DocumentsContract.deleteDocument(resolver, uri)
    }

    fun getExtension(uri: Uri, context: android.content.Context): String? {
        val mime = resolver.getType(uri)
        if (mime != null) return MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
        val path = uri.toString()
        val lastDot = path.lastIndexOf('.')
        return if (lastDot > 0) path.substring(lastDot + 1) else null
    }

    suspend fun importFile(sourceUri: Uri, targetTreeUri: Uri, docId: String, fileName: String): Uri = withContext(dispatcher) {
        // Check if file exists, add " (1)" if so
        var finalName = fileName
        val existing = listChildren(targetTreeUri, docId).map { it.displayName }
        if (existing.contains(fileName)) {
            val dotIdx = fileName.lastIndexOf('.')
            if (dotIdx > 0) {
                finalName = "${fileName.substring(0, dotIdx)} (1)${fileName.substring(dotIdx)}"
            } else {
                finalName = "$fileName (1)"
            }
        }
        val mime = resolver.getType(sourceUri) ?: "*/*"
        val targetUri = createFile(targetTreeUri, docId, finalName, mime)
        resolver.openFileDescriptor(sourceUri, "r").use { srcFd ->
            resolver.openFileDescriptor(targetUri, "w").use { dstFd ->
                val src = srcFd ?: return@use targetUri
                val dst = dstFd ?: return@use targetUri
                java.io.FileInputStream(src.fileDescriptor).use { inStream ->
                    java.io.FileOutputStream(dst.fileDescriptor).use { outStream ->
                        val buf = ByteArray(64 * 1024)
                        var read = inStream.read(buf)
                        while (read >= 0) {
                            if (read > 0) outStream.write(buf, 0, read)
                            read = inStream.read(buf)
                        }
                        outStream.flush()
                    }
                }
            }
        }
        targetUri
    }
}
