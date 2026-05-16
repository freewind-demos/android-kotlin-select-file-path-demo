package com.example.selectfilepathdemo.domain.store

data class FilePickerState(
    val fileName: String = "-",
    val absolutePath: String = "-",
    val originalUri: String = "-",
    val status: String = "未选择文件",
)
