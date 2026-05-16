package com.example.selectfilepathdemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.selectfilepathdemo.databinding.ActivityMainBinding
import com.example.selectfilepathdemo.domain.handler.FilePickerHandler
import com.example.selectfilepathdemo.domain.store.FilePickerStore
import com.example.selectfilepathdemo.domain.store.FilePickerState
import com.example.selectfilepathdemo.infra.persistence.SelectedFileCacheApi
import com.example.selectfilepathdemo.infra.system.FilePickerSystemApi
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val store = FilePickerStore()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val selectedFileCacheApi = SelectedFileCacheApi(
            contentResolver = contentResolver,
            cacheDir = cacheDir,
        )

        lateinit var handler: FilePickerHandler
        val filePickerSystemApi = FilePickerSystemApi(this) { uri ->
            handler.onFilePicked(uri)
        }

        handler = FilePickerHandler(
            scope = lifecycleScope,
            store = store,
            filePickerSystemApi = filePickerSystemApi,
            selectedFileCacheApi = selectedFileCacheApi,
        )

        binding.buttonSelector.setOnClickListener {
            handler.onSelectFileClick()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                store.state.collect(::render)
            }
        }
    }

    private fun render(state: FilePickerState) {
        binding.textStatusValue.text = state.status
        binding.textFileNameValue.text = state.fileName
        binding.textAbsolutePathValue.text = state.absolutePath
        binding.textOriginalUriValue.text = state.originalUri
    }
}
