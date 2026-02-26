package com.ringdroidNG.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ringdroidNG.ui.editor.EditorUiState
import com.ringdroidNG.ui.editor.EditorViewModel
import java.io.File

// Reusing colors from FileSelectScreen
val NeonGreenEditor = Color(0xFFA3FB51)
val DarkBackgroundEditor = Color(0xFF0A0C08)

@Composable
fun EditorScreen(
    filePath: String,
    onSave: () -> Unit,
    viewModel: EditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(filePath) {
        viewModel.loadAudio(filePath)
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(DarkBackgroundEditor)) {

        when (val state = uiState) {
            is EditorUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = NeonGreenEditor
                )
            }
            is EditorUiState.Error -> {
                Text(
                    text = "Error: ${state.message}",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Red
                )
            }
            is EditorUiState.Success -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { /* Back */ }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                File(filePath).name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                "44.1kHz • 24-bit",
                                color = NeonGreenEditor,
                                fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = { /* Menu */ }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                        }
                    }

                    // Time Display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("00:01.", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Text("42", color = NeonGreenEditor, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    }

                    // Waveform
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                            .background(NeonGreenEditor.copy(alpha = 0.05f))
                    ) {
                        WaveformView(
                            waveformData = state.waveformData,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        )

                        // Fake selection overlay for visual
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(100.dp) // Dynamic based on selection
                                .align(Alignment.Center)
                                .background(NeonGreenEditor.copy(alpha = 0.1f))
                        )
                    }

                    // Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { /* Rewind */ }) {
                            Icon(Icons.Default.FastRewind, contentDescription = null, tint = NeonGreenEditor)
                        }

                        // Play Button
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(NeonGreenEditor)
                                .clickable { viewModel.setPlaying(!state.isPlaying) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = DarkBackgroundEditor,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        IconButton(onClick = { /* Forward */ }) {
                            Icon(Icons.Default.FastForward, contentDescription = null, tint = NeonGreenEditor)
                        }
                    }
                }

                // FAB
                FloatingActionButton(
                    onClick = {
                        val parent = File(filePath).parentFile
                        val outFile = File(parent, "trimmed_" + File(filePath).name)
                        viewModel.saveSelection(outFile) {
                            onSave()
                        }
                    },
                    containerColor = NeonGreenEditor,
                    contentColor = DarkBackgroundEditor,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                }
            }
        }
    }
}

@Composable
fun WaveformView(
    waveformData: IntArray,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f

        if (waveformData.isEmpty()) return@Canvas

        val pointsToDraw = width.toInt() / 4 // Spacing
        val step = (waveformData.size / pointsToDraw).coerceAtLeast(1)
        val maxVal = waveformData.maxOrNull() ?: 1
        val scale = if (maxVal > 0) (height / 2f) / maxVal else 1f

        for (i in 0 until pointsToDraw) {
            val index = (i * step).coerceAtMost(waveformData.size - 1)
            val value = waveformData[index]
            val x = i * 4f
            val barHeight = value * scale

            // Draw rounded bars like in the design
            drawLine(
                color = NeonGreenEditor,
                start = androidx.compose.ui.geometry.Offset(x, centerY - barHeight),
                end = androidx.compose.ui.geometry.Offset(x, centerY + barHeight),
                strokeWidth = 3f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}
