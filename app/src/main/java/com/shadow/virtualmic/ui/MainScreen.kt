package com.shadow.virtualmic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadow.virtualmic.audio.SoundEngine
import com.shadow.virtualmic.audio.SoundRepository
import com.shadow.virtualmic.model.SoundItem
import com.shadow.virtualmic.ui.theme.*

@Composable
fun MainScreen(
    soundEngine: SoundEngine,
    isShizukuGranted: Boolean,
    onRequestShizuku: () -> Unit,
    isOverlayRunning: Boolean,
    onToggleOverlay: () -> Unit,
    onPickMultipleCustomAudio: () -> Unit,
    customSounds: List<SoundItem>,
    onOpenTelegram: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var currentPlaying by remember { mutableStateOf<String?>(null) }

    val allSounds = remember(customSounds) {
        SoundRepository.BUILT_IN_SOUNDS + customSounds
    }

    val categories = remember(allSounds) {
        listOf("All") + allSounds.map { it.category }.distinct()
    }

    val filteredSounds = remember(selectedCategory, allSounds) {
        if (selectedCategory == "All") allSounds
        else allSounds.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Header Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "VIRTUAL ",
                color = PinkAccent,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = "SOUND",
                color = CyanAccent,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
        }

        Text(
            text = "Play soundboard into game mic & speaker simultaneously",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 16.dp)
        )

        // Action Controls (Shizuku & Floating Bubble)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onRequestShizuku,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isShizukuGranted) Color(0xFF0D251D) else DarkCard,
                    contentColor = if (isShizukuGranted) Color(0xFF39FF14) else CyanAccent
                ),
                border = BorderStroke(1.dp, if (isShizukuGranted) Color(0xFF39FF14) else CyanAccent)
            ) {
                Text(
                    text = if (isShizukuGranted) "✓ Shizuku OK" else "Use Shizuku",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onToggleOverlay,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOverlayRunning) Color(0xFF261225) else DarkCard,
                    contentColor = if (isOverlayRunning) PinkAccent else CyanAccent
                ),
                border = BorderStroke(1.dp, if (isOverlayRunning) PinkAccent else DarkBorder)
            ) {
                Text(
                    text = if (isOverlayRunning) "Stop Bubble" else "Floating Bubble",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Stop All & Multi-Add Custom Audio Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    try {
                        soundEngine.stopSound()
                        currentPlaying = null
                    } catch (_: Exception) {}
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E1014),
                    contentColor = DangerRed
                ),
                border = BorderStroke(1.dp, DangerRed)
            ) {
                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Stop Audio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onPickMultipleCustomAudio,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkCard,
                    contentColor = CyanAccent
                ),
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Multiple", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Categories Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (isSelected) CyanAccent else DarkCard)
                        .border(
                            1.dp,
                            if (isSelected) CyanAccent else DarkBorder,
                            RoundedCornerShape(99.dp)
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color(0xFF001015) else TextLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Soundboard Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredSounds, key = { it.id }) { sound ->
                val isPlaying = currentPlaying == sound.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPlaying) Color(0xFF0E2730) else DarkCard)
                        .border(
                            1.dp,
                            if (isPlaying) CyanAccent else DarkBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            try {
                                if (isPlaying) {
                                    soundEngine.stopSound()
                                    currentPlaying = null
                                } else {
                                    currentPlaying = sound.id
                                    soundEngine.playSound(sound) {
                                        currentPlaying = null
                                    }
                                }
                            } catch (_: Exception) {
                                currentPlaying = null
                            }
                        }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (isPlaying) PinkAccent else CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = sound.title,
                                color = TextLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = sound.category,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Developer Profile Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DarkCard)
                .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                .clickable { onOpenTelegram() }
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "𝙼𝚁 𝚂𝙷𝙰𝙳𝙾𝚆 • Contact Telegram",
                color = PinkAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
