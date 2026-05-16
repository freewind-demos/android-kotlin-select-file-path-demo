package com.example.selectfilepathdemo.domain.handler

import android.net.Uri
import com.example.selectfilepathdemo.domain.store.FilePickerStore
import com.example.selectfilepathdemo.infra.persistence.SelectedFileCacheApi
import com.example.selectfilepathdemo.infra.system.FilePickerSystemApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class FilePickerHandler(
    private val scope: CoroutineScope,
    private val store: FilePickerStore,
    private val filePickerSystemApi: FilePickerSystemApi,
    private val selectedFileCacheApi: SelectedFileCacheApi,
) {

    fun onSelectFileClick() {
        store.onPickingStarted()
        filePickerSystemApi.openFilePicker()
    }

    fun onFilePicked(uri: Uri?) {
        if (uri == null) {
            store.onPickingCancelled()
            return
        }

        scope.launch {
            runCatching {
                selectedFileCacheApi.copyToCache(uri)
            }.onSuccess { cachedFile ->
                store.onFileSelected(cachedFile)
            }.onFailure { error ->
                store.onPickFailed(error.message ?: "unknown error")
            }
        }
    }
}
