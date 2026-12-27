package com.example.studyshelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.studyshelf.data.FileRepository
import com.example.studyshelf.data.PrefStorage
import com.example.studyshelf.data.SortMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FileTreeUiState(
    val items: List<FileRepository.TreeItem> = emptyList(),
    val error: String? = null,
    val isLoading: Boolean = false
)

class FileTreeViewModel(
    private val context: Context,
    private val repository: FileRepository,
    private val treeUri: android.net.Uri,
    private val currentDocId: String
) : ViewModel() {

    private val prefs = PrefStorage.init(context)
    private val savedMode = SortMode.valueOf(prefs.loadSortMode())

    private val _sortMode = MutableStateFlow(savedMode)
    val sortMode: StateFlow<SortMode> = _sortMode.stateIn(
        viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = savedMode
    )

    private val _uiState = MutableStateFlow(FileTreeUiState(isLoading = true))
    val uiState: StateFlow<FileTreeUiState> = _uiState.stateIn(
        viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = FileTreeUiState(isLoading = true)
    )

    init {
        loadChildren()
    }

    private fun update(block: FileTreeUiState.() -> FileTreeUiState) {
        _uiState.update { it.copy(error = null).block() }
    }

    fun loadChildren() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val items = repository.listChildren(treeUri, currentDocId)
                val sorted = repository.sortItems(items, _sortMode.value)
                _uiState.update { FileTreeUiState(items = sorted, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { FileTreeUiState(items = emptyList(), isLoading = false, error = e.message) }
            }
        }
    }

    fun toggleSort() {
        viewModelScope.launch {
            val next = when (_sortMode.value) {
                SortMode.NameAsc -> SortMode.NameDesc
                SortMode.NameDesc -> SortMode.SizeAsc
                SortMode.SizeAsc -> SortMode.SizeDesc
                SortMode.SizeDesc -> SortMode.NameAsc
            }
            _sortMode.update { next }
            prefs.saveSortMode(next.name)
            loadChildren()
        }
    }

    fun createFolder(name: String) {
        viewModelScope.launch {
            try {
                repository.createFolder(treeUri, currentDocId, name)
                loadChildren()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Create failed: ${e.message}") }
            }
        }
    }

    fun renameDocument(uri: android.net.Uri, newName: String) {
        viewModelScope.launch {
            try {
                repository.renameDocument(uri, newName)
                loadChildren()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Rename failed: ${e.message}") }
            }
        }
    }

    fun moveDocument(uri: android.net.Uri, targetDocId: String) {
        viewModelScope.launch {
            try {
                repository.moveDocument(uri, treeUri, targetDocId)
                loadChildren()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Move failed: ${e.message}") }
            }
        }
    }

    fun deleteDocument(uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                repository.deleteDocument(uri)
                loadChildren()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Delete failed: ${e.message}") }
            }
        }
    }

    fun importFile(sourceUri: android.net.Uri, fileName: String) {
        viewModelScope.launch {
            try {
                repository.importFile(sourceUri, treeUri, currentDocId, fileName)
                loadChildren()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Import failed: ${e.message}") }
            }
        }
    }
}

class FileTreeViewModelFactory(
    private val context: Context,
    private val repository: FileRepository,
    private val treeUri: android.net.Uri,
    private val currentDocId: String
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return FileTreeViewModel(context, repository, treeUri, currentDocId) as T
    }
}
