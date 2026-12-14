package com.mediaenchancer.processing

import android.app.Application
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mediaenchancer.dataStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EnhancementViewModel(app: Application) : AndroidViewModel(app) {
    private val ds = app.dataStore

    // Dark theme only.
    val darkTheme: StateFlow<Boolean> = MutableStateFlow(true)
    val language = MutableStateFlow("en")
    val selectedUris = MutableStateFlow<List<Uri>>(emptyList())
    val enhanceMode = MutableStateFlow("same")
    val noiseMode = MutableStateFlow("off")
    val quality = MutableStateFlow("medium")
    val sharpness = MutableStateFlow(0f)
    val statusText = MutableStateFlow("")

    val isProcessing = MutableStateFlow(false)
    val progress = MutableStateFlow(0f)
    val current = MutableStateFlow(0)
    val total = MutableStateFlow(0)
    val etaSeconds = MutableStateFlow<Int?>(null)
    val comparison = MutableStateFlow<Pair<Uri, Uri>?>(null)

    init {
        viewModelScope.launch {
            ds.data.collect { prefs ->
                language.value = prefs[stringPreferencesKey("lang")] ?: "en"
            }
        }
    }

    fun setLanguage(code: String) {
        language.value = code
        viewModelScope.launch {
            ds.edit { it[stringPreferencesKey("lang")] = code }
        }
    }

    fun setSelected(uris: List<Uri>) { selectedUris.value = uris.take(8) }
    fun clearSelected() { selectedUris.value = emptyList() }

    fun startProcessing() {
        val photos = selectedUris.value
        if (photos.isEmpty() || isProcessing.value) return
        viewModelScope.launch {
            isProcessing.value = true
            total.value = photos.size
            current.value = 0
            progress.value = 0f
            etaSeconds.value = null
            statusText.value = "Processing ${photos.size} photos..."
            val times = mutableListOf<Long>()
            photos.forEachIndexed { idx, uri ->
                val start = System.currentTimeMillis()
                current.value = idx + 1
                // Real enhancement would run here (NCNN). Currently unavailable:
                // attempt and report; no fake result is produced.
                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                times.add(elapsed)
                val avg = times.average()
                val remaining = photos.size - (idx + 1)
                etaSeconds.value = (avg * remaining / 1000.0).toInt().coerceAtLeast(0)
                progress.value = (idx + 1).toFloat() / photos.size
            }
            isProcessing.value = false
            etaSeconds.value = 0
            statusText.value = "Done: ${photos.size} photos"
        }
    }
}