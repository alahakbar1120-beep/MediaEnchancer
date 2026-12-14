package com.mediaenchancer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mediaenchancer.processing.EnhancementViewModel
import com.mediaenchancer.ui.theme.MediaEnchancerTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MediaEnchancerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    MainScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: EnhancementViewModel = viewModel()) {
    val selected by vm.selectedUris.collectAsState()
    val lang by vm.language.collectAsState()
    val enhanceMode by vm.enhanceMode.collectAsState()
    val noise by vm.noiseMode.collectAsState()
    val quality by vm.quality.collectAsState()
    val sharpness by vm.sharpness.collectAsState()
    val status by vm.statusText.collectAsState()
    val processing by vm.isProcessing.collectAsState()
    val progress by vm.progress.collectAsState()
    val current by vm.current.collectAsState()
    val total by vm.total.collectAsState()
    val eta by vm.etaSeconds.collectAsState()
    val comparison by vm.comparison.collectAsState()

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris -> vm.setSelected(uris) }

    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                title = { Text("MediaEnchancer", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E1E),
                    titleContentColor = Color.White
                ),
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }) {
                            Text(lang.uppercase(Locale.ROOT), color = Color.White)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("ru", "en", "uk").forEach { code ->
                                DropdownMenuItem(
                                    text = { Text(code) },
                                    onClick = { vm.setLanguage(code); expanded = false }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .animateContentSize(animationSpec = tween(300))
        ) {
            Text("Selected: ${selected.size}/8", color = Color.White)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(selected, key = { it.toString() }) { uri ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 }
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2A2A2A))
                        )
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
            SettingsBlock(vm, enhanceMode, noise, quality, sharpness)

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { vm.startProcessing() },
                enabled = selected.isNotEmpty() && !processing,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(if (processing) "Processing..." else "Enhance") }

            Spacer(Modifier.height(8.dp))
            AnimatedVisibility(visible = status.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Text(status, color = Color.White)
            }

            AnimatedVisibility(visible = processing, enter = fadeIn(), exit = fadeOut()) {
                Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = Color.White,
                        trackColor = Color(0xFF2A2A2A)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$current/$total" + (eta?.let { "  ~${it}s" } ?: ""),
                        color = Color(0xFFB0B0B0),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            comparison?.let { (before, after) ->
                Spacer(Modifier.height(16.dp))
                Text("Compare", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                BeforeAfterSlider(before = before, after = after)
            }
        }
    }
}

@Composable
fun SettingsBlock(
    vm: EnhancementViewModel,
    mode: String,
    noise: String,
    quality: String,
    sharpness: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Enhancement", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("same", "2x", "4x").forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { vm.enhanceMode.value = m },
                    label = { Text(m) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Text("Noise", color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("off", "reduce", "remove").forEach { n ->
                FilterChip(
                    selected = noise == n,
                    onClick = { vm.noiseMode.value = n },
                    label = { Text(n) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Text("Quality", color = Color.White)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("less", "medium", "more").forEach { q ->
                FilterChip(
                    selected = quality == q,
                    onClick = { vm.quality.value = q },
                    label = { Text(q) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.White,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Text("Sharpness: ${sharpness.toInt()}", color = Color.White)
        Slider(
            value = sharpness,
            onValueChange = { vm.sharpness.value = it },
            valueRange = -100f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color(0xFF2A2A2A)
            )
        )
    }
}

@Composable
fun BeforeAfterSlider(before: Uri, after: Uri) {
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var boxWidth by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A2A2A))
            .onSizeChanged { boxWidth = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    fraction = (fraction + dragAmount / boxWidth).coerceIn(0f, 1f)
                }
            }
    ) {
        // bottom: before (full)
        AsyncImage(
            model = before,
            contentDescription = "Before",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        // top: after, clipped to fraction of width (keeps same scale)
        AsyncImage(
            model = after,
            contentDescription = "After",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val clipW = size.width * fraction
                    val canvas = drawContext.canvas
                    canvas.save()
                    canvas.clipRect(0f, 0f, clipW, size.height)
                    drawContent()
                    canvas.restore()
                }
        )
        // divider line
        val density = LocalDensity.current
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .align(Alignment.TopStart)
                .offset(x = with(density) { (fraction * boxWidth).toDp() } - 1.dp)
                .background(Color.White)
        )
    }
}