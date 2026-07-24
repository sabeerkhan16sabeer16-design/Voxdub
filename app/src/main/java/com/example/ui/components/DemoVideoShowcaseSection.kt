package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassBorderActiveBrush
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassFillAccent
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.IndigoPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SampleDemoVideo(
    val id: String,
    val title: String,
    val category: String,
    val imageRes: Int,
    val durationText: String,
    val originalLanguage: String,
    val originalSubtitle: String,
    val dubbedLanguages: Map<String, String> // Code -> Subtitle Text
)

val SampleDemoVideos = listOf(
    SampleDemoVideo(
        id = "product_pitch",
        title = "SaaS Product Demo 🚀",
        category = "Tech Pitch",
        imageRes = R.drawable.img_lipsync_tech_1784834484662,
        durationText = "00:45",
        originalLanguage = "🇺🇸 English",
        originalSubtitle = "Introducing LingoLens AI: Translate video scripts into 50+ languages with neural lip-sync.",
        dubbedLanguages = mapOf(
            "es" to "Presentando LingoLens AI: Traduce guiones de video a más de 50 idiomas con sincronización labial.",
            "ja" to "LingoLens AIのご紹介：ニューラルリップシンクで50以上の言語に動画を翻訳します。",
            "de" to "Wir stellen LingoLens AI vor: Übersetzen Sie Videoskripte in über 50 Sprachen mit Lippensynchronisation.",
            "fr" to "Présentation de LingoLens AI : Traduisez des scénarios vidéo dans plus de 50 langues."
        )
    ),
    SampleDemoVideo(
        id = "travel_vlog",
        title = "Kyoto Travel Vlog ✈️",
        category = "Creator Vlog",
        imageRes = R.drawable.img_lipsync_tech_1784834484662,
        durationText = "01:20",
        originalLanguage = "🇺🇸 English",
        originalSubtitle = "Walking through the serene bamboo grove of Arashiyama in Kyoto, Japan.",
        dubbedLanguages = mapOf(
            "es" to "Caminando por el sereno bosque de bambú de Arashiyama en Kioto, Japón.",
            "ja" to "京都・嵐山の静かな竹林の小道を散策しています。",
            "de" to "Spaziergang durch den ruhigen Bambooswald von Arashiyama in Kyoto, Japan.",
            "fr" to "Promenade à travers la paisible bambouseraie d'Arashiyama à Kyoto, au Japon."
        )
    ),
    SampleDemoVideo(
        id = "masterclass",
        title = "AI Neural Masterclass 🎓",
        category = "Education",
        imageRes = R.drawable.img_lipsync_tech_1784834484662,
        durationText = "02:15",
        originalLanguage = "🇺🇸 English",
        originalSubtitle = "Today's lecture covers deep speaker voice cloning and phoneme lip alignment.",
        dubbedLanguages = mapOf(
            "es" to "La lección de hoy cubre la clonación profunda de voz del hablante y la alineación labial.",
            "ja" to "本日の講義では、ディープスピーカー音声クローニングと音素リップアライメントについて解説します。",
            "de" to "Die heutige Vorlesung behandelt tiefes Sprecher-Voice-Cloning und Phonem-Lippenausrichtung.",
            "fr" to "Le cours d'aujourd'hui couvre le clonage vocal approfondi et l'alignement des phonèmes."
        )
    )
)

@Composable
fun DemoVideoShowcaseSection(
    onTryDemoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedVideoIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var selectedDubLangCode by remember { mutableStateOf("es") } // "es", "ja", "de", "fr", "en"
    var progressSeconds by remember { mutableStateOf(14) }
    
    // Feature toggles
    var autoTranslateOn by remember { mutableStateOf(true) }
    var aiDubbingOn by remember { mutableStateOf(true) }
    var lipSyncOn by remember { mutableStateOf(true) }
    var subtitlesOn by remember { mutableStateOf(true) }

    val currentVideo = SampleDemoVideos[selectedVideoIndex]
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Progress bar simulation loop when playing
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying) {
                delay(1000)
                progressSeconds = (progressSeconds + 1) % 45
            }
        }
    }

    val currentActiveSubtitle = if (selectedDubLangCode == "en") {
        currentVideo.originalSubtitle
    } else {
        currentVideo.dubbedLanguages[selectedDubLangCode] ?: currentVideo.originalSubtitle
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        // Section Header Badge & Title
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE DEMO SHOWCASE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            Text(
                text = "Experience Auto Translation & Lip-Sync in Action",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Text(
                text = "Switch languages in real-time to hear voice dubbing and test lip alignment accuracy.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFF94A3B8),
                    fontSize = 12.5.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, start = 20.dp, end = 20.dp)
            )
        }

        // Video Sample Switcher Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SampleDemoVideos.forEachIndexed { index, video ->
                val isSelected = selectedVideoIndex == index
                Surface(
                    color = if (isSelected) Color(0xFF4F46E5) else Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(16.dp),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CyanAccent) else androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedVideoIndex = index
                            isPlaying = false
                            progressSeconds = 12
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = video.category,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) CyanAccent else Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Hero Video Player Display Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GlassFillDark),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(24.dp), spotColor = CyanAccent)
                .border(width = 1.5.dp, brush = GlassBorderActiveBrush, shape = RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Player Screen Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(Color.Black)
                ) {
                    Image(
                        painter = painterResource(id = currentVideo.imageRes),
                        contentDescription = "Demo Video Thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Dark gradient overlay for player UI contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.3f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )

                    // Top Bar Overlay (Language badges)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isPlaying) Color(0xFF10B981) else Color(0xFFF59E0B))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlaying) "AI STREAMING (48kHz)" else "DEMO READY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF4F46E5).copy(alpha = 0.8f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "LIP-SYNC: ${if (lipSyncOn) "99.4% MATCH" else "OFF"}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Center Play / Pause Button Overlay
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(8.dp, CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF4F46E5), CyanAccent)),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play Demo Video",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Bottom Subtitle Overlay inside player
                    if (subtitlesOn) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAB308).copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = currentActiveSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFFFEF08A),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Player Bottom Time & Progress Line
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        // Animated equalizer bars if playing
                        if (isPlaying && aiDubbingOn) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                repeat(16) { barIndex ->
                                    val barHeight = (8 + (barIndex * 3) % 14).dp
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(barHeight)
                                            .padding(horizontal = 0.5.dp)
                                            .background(CyanAccent, RoundedCornerShape(2.dp))
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                            }
                        }

                        // Progress bar
                        LinearProgressIndicator(
                            progress = { progressSeconds / 45f },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = CyanAccent,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }
                }

                // Player Controls & Language Dub Switcher Toolbar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Select Audio Dubbing Target Language:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val dubOptions = listOf(
                            "es" to "🇪🇸 Spanish",
                            "ja" to "🇯🇵 Japanese",
                            "de" to "🇩🇪 German",
                            "fr" to "🇫🇷 French",
                            "en" to "🇺🇸 Original EN"
                        )

                        dubOptions.forEach { (code, label) ->
                            val isSelected = selectedDubLangCode == code
                            Surface(
                                color = if (isSelected) Color(0xFF4F46E5) else Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(12.dp),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CyanAccent) else androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedDubLangCode = code
                                        Toast.makeText(context, "Switched audio dub to $label", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.5.sp
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Feature Toggles Row
                    Text(
                        text = "Interactive AI Engine Toggles:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = aiDubbingOn,
                                onClick = { aiDubbingOn = !aiDubbingOn },
                                label = { Text("AI Dubbing", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF4F46E5).copy(alpha = 0.4f),
                                    selectedLabelColor = CyanAccent
                                )
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            FilterChip(
                                selected = lipSyncOn,
                                onClick = { lipSyncOn = !lipSyncOn },
                                label = { Text("Lip-Sync", fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF4F46E5).copy(alpha = 0.4f),
                                    selectedLabelColor = CyanAccent
                                )
                            )
                        }

                        FilterChip(
                            selected = subtitlesOn,
                            onClick = { subtitlesOn = !subtitlesOn },
                            label = { Text("Captions", fontSize = 11.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Subtitles, contentDescription = null, modifier = Modifier.size(14.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4F46E5).copy(alpha = 0.4f),
                                selectedLabelColor = CyanAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // CTA Button to jump to Translation Studio
                    Button(
                        onClick = onTryDemoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Try Translating Your Own Video Now",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
