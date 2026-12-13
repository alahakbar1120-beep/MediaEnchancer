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

    val darkTheme = MutableStateFlow(false)
    val language = MutableStateFlow("en")
    val selectedUris = MutableStateFlow<List<Uri>>(emptyList())
    val enhanceMode = MutableStateFlow("same")
    val noiseMode = MutableStateFlow("off")
    val quality = MutableStateFlow("medium")
    val sharpness = MutableStateFlow(20f)
    val statusText = MutableStateFlow("")

    init {
        viewModelScope.launch {
            ds.data.collect { prefs ->
                darkTheme.value = prefs[stringPreferencesKey("dark")] == "true"
                language.value = prefs[stringPreferencesKey("lang")] ?: "en"
            }
        }
    }

    fun toggleTheme() {
        darkTheme.value = !darkTheme.value
        viewModelScope.launch {
            ds.edit { it[stringPreferencesKey("dark")] = darkTheme.value.toString() }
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
        statusText.value = "Processing ${selectedUris.value.size} photos..."
    }
}