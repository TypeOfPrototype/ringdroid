package com.ringdroidNG.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val NeonGreen = Color(0xFFA3FB51)
val DarkBackground = Color(0xFF0A0C08)
val SurfaceColor = Color(0xFF1A1C18)

@Composable
fun FileSelectScreen(
    onFileSelected: (String) -> Unit
) {
    TheVaultScreen(onFileSelected)
}

@Composable
fun TheVaultScreen(onFileSelected: (String) -> Unit) {
    // Mock Data
    val files = listOf(
        AudioFile("Download_04.mp3", "02:30", "3.2MB", "/sdcard/Download_04.mp3"),
        AudioFile("synth_wave_v2.mp3", "03:12", "5.0MB", "/sdcard/synth_wave_v2.mp3"),
        AudioFile("voice_memo_004.wav", "00:45", "12MB", "/sdcard/voice_memo_004.wav")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "THE VAULT",
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 8.dp)
            )
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = NeonGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = true,
                onClick = {},
                label = { Text("ALL") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonGreen,
                    selectedLabelColor = Color.Black
                )
            )
            FilterChip(
                selected = false,
                onClick = {},
                label = { Text("RECORDINGS") },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceColor,
                    labelColor = Color.Gray
                )
            )
        }

        // List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "TODAY",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(files) { file ->
                FileItem(file, onFileSelected)
            }
        }
    }
}

@Composable
fun FileItem(file: AudioFile, onClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick(file.path) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceColor),
            contentAlignment = Alignment.Center
        ) {
            // Placeholder icon
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = NeonGreen)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(file.name, color = Color.White, fontWeight = FontWeight.Bold)
            Text("${file.duration} • ${file.size}", color = Color.Gray, fontSize = 12.sp)
        }

        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}

data class AudioFile(val name: String, val duration: String, val size: String, val path: String)
