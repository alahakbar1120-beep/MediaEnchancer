package com.mediaenchancer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediaenchancer.processing.EnhancementViewModel
import com.mediaenchancer.ui.theme.MediaEnchancerTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: EnhancementViewModel = viewModel()
            val dark by vm.darkTheme.collectAsState()
            MediaEnchancerTheme(darkTheme = dark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(vm)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: EnhancementViewModel) {
    val selected by vm.selectedUris.collectAsState()
    val lang by vm.language.collectAsState()
    val dark by vm.darkTheme.collectAsState()

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris -> vm.setSelected(uris) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MediaEnchancer") },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }) { Text(lang.uppercase(Locale.ROOT)) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("ru", "en", "uk").forEach { code ->
                                DropdownMenuItem(text = { Text(code) }, onClick = {
                                    vm.setLanguage(code); expanded = false
                                })
                            }
                        }
                    }
                    IconButton(onClick = { vm.toggleTheme() }) {
                        Text(if (dark) "☾" else "☀")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Selected: ${selected.size}/8")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(selected) { uri ->
                    Card(Modifier.size(72.dp)) {
                        Box(Modifier.fillMaxSize()) { Text(uri.lastPathSegment ?: "") }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Pick photos") }
                if (selected.isNotEmpty()) {
                    OutlinedButton(onClick = { vm.clearSelected() }) { Text("Clear") }
                }
            }

            Spacer(Modifier.height(16.dp))
            SettingsBlock(vm)

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { vm.startProcessing() },
                enabled = selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("Enhance") }

            Spacer(Modifier.height(8.dp))
            Text(vm.statusText.collectAsState().value)
        }
    }
}

@Composable
fun SettingsBlock(vm: EnhancementViewModel) {
    val mode by vm.enhanceMode.collectAsState()
    val noise by vm.noiseMode.collectAsState()
    val quality by vm.quality.collectAsState()
    val sharpness by vm.sharpness.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Enhancement", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("same", "2x", "4x").forEach { m ->
                FilterChip(selected = mode == m, onClick = { vm.enhanceMode.value = m }, label = { Text(m) })
            }
        }
        Text("Noise")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("off", "reduce", "remove").forEach { n ->
                FilterChip(selected = noise == n, onClick = { vm.noiseMode.value = n }, label = { Text(n) })
            }
        }
        Text("Quality")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("less", "medium", "more").forEach { q ->
                FilterChip(selected = quality == q, onClick = { vm.quality.value = q }, label = { Text(q) })
            }
        }
        Text("Sharpness: ${sharpness.toInt()}")
        Slider(value = sharpness, onValueChange = { vm.sharpness.value = it }, valueRange = 0f..100f)
    }
}