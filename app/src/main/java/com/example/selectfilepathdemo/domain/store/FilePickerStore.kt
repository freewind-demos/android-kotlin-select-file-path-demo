package com.example.selectfilepathdemo.domain.store

import com.example.selectfilepathdemo.infra.persistence.CachedSelectedFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FilePickerStore {

    private val mutableState = MutableStateFlow(FilePickerState())
    val state: StateFlow<FilePickerState> = mutableState.asStateFlow()

    fun onPickingStarted() {
        mutableState.update { current ->
            current.copy(status = "选择器已打开")
        }
    }

    fun onPickingCancelled() {
        mutableState.update { current ->
            current.copy(status = "已取消选择")
        }
    }

    fun onFileSelected(file: CachedSelectedFile) {
        mutableState.value = FilePickerState(
            fileName = file.displayName,
            absolutePath = file.cachedAbsolutePath,
            originalUri = file.originalUri,
            status = "已复制到 app cache。原始物理路径通常不可用",
        )
    }

    fun onPickFailed(message: String) {
        mutableState.update { current ->
            current.copy(status = "选择失败: $message")
        }
    }
}
