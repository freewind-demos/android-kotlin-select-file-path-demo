package com.example.selectfilepathdemo.infra.system

import android.net.Uri
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.contract.ActivityResultContracts

class FilePickerSystemApi(
    caller: ActivityResultCaller,
    private val onFilePicked: (Uri?) -> Unit,
) {

    private val openDocumentLauncher = caller.registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        onFilePicked(uri)
    }

    fun openFilePicker() {
        openDocumentLauncher.launch(arrayOf("*/*"))
    }
}
