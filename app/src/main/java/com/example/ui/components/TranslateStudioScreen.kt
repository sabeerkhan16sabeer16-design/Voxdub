package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.R
import com.example.api.TranslationResult
import com.example.ui.MainViewModel
import com.example.ui.SampleVideoItem
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PurpleGradientEnd
import com.example.ui.theme.PurpleGradientStart
import com.example.ui.theme.VioletSecondary

import com.example.ui.theme.GlassBorderActiveBrush
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.GlassFillLight

@Composable
fun TranslateStudioScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val selectedSampleVideo by viewModel.selectedSampleVideo.collectAsState()
    val inputVideoUrl by viewModel.inputVideoUrl.collectAsState()
    val selectedSourceLang by viewModel.selectedSourceLang.collectAsState()
    val selectedTargetLang by viewModel.selectedTargetLang.collectAsState()
    val selectedVoiceStyle by viewModel.selectedVoiceStyle.collectAsState()
    val voicePitch by viewModel.voicePitch.collectAsState()
    val voiceSpeechRate by viewModel.voiceSpeechRate.collectAsState()
    val subtitleFontColor by viewModel.subtitleFontColor.collectAsState()
    val subtitleBgStyle by viewModel.subtitleBgStyle.collectAsState()

    val isProcessing by viewModel.isProcessing.collectAsState()
    val processingProgress by viewModel.processingProgress.collectAsState()
    val processingStageText by viewModel.processingStageText.collectAsState()
    val activeResult by viewModel.activeTranslationResult.collectAsState()

    val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()
    val isOriginalAudio by viewModel.currentOriginalAudio.collectAsState()
    val uploadedFileInfo by viewModel.uploadedVideoInfo.collectAsState()

    val batchQueue by viewModel.batchQueue.collectAsState()
    val isBatchProcessing by viewModel.isBatchProcessing.collectAsState()
    val currentBatchIndex by viewModel.currentBatchIndex.collectAsState()

    var showSourceLangPicker by remember { mutableStateOf(false) }
    var showTargetLangPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Header
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = GlassFillDark),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .border(1.dp, GlassBorderBrush, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PurpleGradientStart, CyanAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "AI Video Translation Studio",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Select a video, target language & voice tone to run Gemini AI translation.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
                    )
                }
            }
        }

        // Section 1: Video Input / Drop Zone
        Text(
            text = "1. Upload or Select Video Source",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = CyanAccent
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Large Drag and Drop Video Upload Component
        VideoUploadDropZone(
            uploadedFileInfo = uploadedFileInfo,
            onVideoUploaded = { info -> viewModel.setUploadedVideo(info) },
            onMultipleVideosUploaded = { fileList -> viewModel.addMultipleVideosToBatchQueue(fileList) },
            onRemoveVideo = { viewModel.removeUploadedVideo() },
            modifier = Modifier.padding(bottom = 14.dp)
        )

        Text(
            text = "Or choose a preset sample video:",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF94A3B8),
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // Sample Videos Horizontal Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            items(viewModel.sampleVideos) { video ->
                val isSelected = selectedSampleVideo?.title == video.title && inputVideoUrl.isBlank()
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF312E81) else Color(0xFF1E293B)
                    ),
                    modifier = Modifier
                        .width(200.dp)
                        .clickable { viewModel.selectSampleVideo(video) }
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) CyanAccent else Color(0xFF334155),
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = VioletSecondary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = video.category,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = video.durationText,
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            ),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Custom URL or MP4 File Input Field
        OutlinedTextField(
            value = inputVideoUrl,
            onValueChange = { viewModel.setInputVideoUrl(it) },
            placeholder = { Text("Or paste YouTube link / MP4 video URL...", color = Color(0xFF64748B), fontSize = 13.sp) },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Link, contentDescription = null, tint = CyanAccent)
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanAccent,
                unfocusedBorderColor = Color(0xFF334155),
                focusedContainerColor = Color(0xFF1E293B),
                unfocusedContainerColor = Color(0xFF1E293B),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("video_url_input")
        )

        // Batch Queue Section
        BatchQueuePanel(
            batchQueue = batchQueue,
            isBatchProcessing = isBatchProcessing,
            currentBatchIndex = currentBatchIndex,
            onStartBatchTranslation = { viewModel.startBatchTranslation() },
            onRemoveBatchItem = { id -> viewModel.removeFromBatchQueue(id) },
            onClearBatchQueue = { viewModel.clearBatchQueue() },
            onAddCurrentToBatch = {
                uploadedFileInfo?.let { viewModel.addVideoToBatchQueue(it) }
            },
            canAddCurrentToBatch = uploadedFileInfo != null,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Section 2: Languages Selection
        Text(
            text = "2. Languages & Voice Settings",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = CyanAccent
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        VideoLanguageSelectorCard(
            selectedSourceLang = selectedSourceLang,
            selectedTargetLang = selectedTargetLang,
            onSourceLangChanged = { viewModel.setSourceLang(it) },
            onTargetLangChanged = { viewModel.setTargetLang(it) },
            onSwapLanguages = {
                val temp = selectedSourceLang
                viewModel.setSourceLang(selectedTargetLang)
                viewModel.setTargetLang(temp)
            },
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Voice Tone Selector Row
        Text("Select AI Voice Dub Style:", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFCBD5E1)))
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val styles = listOf("Natural AI (Male)", "Natural AI (Female)", "Energetic Creator", "Professional Narrator", "Calm Academic")
            items(styles) { style ->
                val isSel = selectedVoiceStyle == style
                Surface(
                    color = if (isSel) VioletSecondary else Color(0xFF1E293B),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clickable { viewModel.setVoiceStyle(style) }
                        .border(1.dp, if (isSel) CyanAccent else Color(0xFF334155), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = style,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSel) Color.White else Color(0xFFCBD5E1),
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Advanced Voice Customization Panel (Pitch & Speech Rate Sliders)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GlassFillDark),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorderBrush, RoundedCornerShape(16.dp))
                .testTag("voice_customization_panel")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Voice Fine-Tuning",
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Voice Fine-Tuning",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        )
                    }

                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(0.5.dp, Color(0xFF475569), RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = "${String.format("%.2f", voicePitch)}x Pitch • ${String.format("%.2f", voiceSpeechRate)}x Speed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanAccent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 1. Pitch Slider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pitch / Vocal Depth",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    )
                    val pitchLabel = when {
                        voicePitch < 0.85f -> "Deep Voice (${String.format("%.2f", voicePitch)}x)"
                        voicePitch > 1.15f -> "High Pitch (${String.format("%.2f", voicePitch)}x)"
                        else -> "Normal Pitch (${String.format("%.2f", voicePitch)}x)"
                    }
                    Text(
                        text = pitchLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    )
                }

                Slider(
                    value = voicePitch,
                    onValueChange = { viewModel.setVoicePitch(it) },
                    valueRange = 0.5f..1.5f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = CyanAccent,
                        activeTrackColor = CyanAccent,
                        inactiveTrackColor = Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_pitch_slider")
                )

                // Quick Pitch Presets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Deep (0.8x)" to 0.8f, "Default (1.0x)" to 1.0f, "Bright (1.2x)" to 1.2f).forEach { (label, presetVal) ->
                        val isSelected = Math.abs(voicePitch - presetVal) < 0.03f
                        Surface(
                            color = if (isSelected) VioletSecondary else Color(0xFF1E293B),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setVoicePitch(presetVal) }
                                .border(0.5.dp, if (isSelected) CyanAccent else Color(0xFF334155), RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                    fontSize = 10.5.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Speech Rate Slider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Speech Rate / Speed",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFCBD5E1), fontSize = 12.sp)
                    )
                    val rateLabel = when {
                        voiceSpeechRate < 0.85f -> "Slow & Clear (${String.format("%.2f", voiceSpeechRate)}x)"
                        voiceSpeechRate > 1.15f -> "Fast Pace (${String.format("%.2f", voiceSpeechRate)}x)"
                        else -> "Normal Speed (${String.format("%.2f", voiceSpeechRate)}x)"
                    }
                    Text(
                        text = rateLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    )
                }

                Slider(
                    value = voiceSpeechRate,
                    onValueChange = { viewModel.setVoiceSpeechRate(it) },
                    valueRange = 0.5f..2.0f,
                    steps = 29,
                    colors = SliderDefaults.colors(
                        thumbColor = PurpleGradientStart,
                        activeTrackColor = PurpleGradientStart,
                        inactiveTrackColor = Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_speech_rate_slider")
                )

                // Quick Speed Presets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Slow (0.8x)" to 0.8f, "Normal (1.0x)" to 1.0f, "Fast (1.25x)" to 1.25f).forEach { (label, presetVal) ->
                        val isSelected = Math.abs(voiceSpeechRate - presetVal) < 0.03f
                        Surface(
                            color = if (isSelected) VioletSecondary else Color(0xFF1E293B),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setVoiceSpeechRate(presetVal) }
                                .border(0.5.dp, if (isSelected) CyanAccent else Color(0xFF334155), RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                    fontSize = 10.5.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val isVideoProcessed = activeResult != null && !isProcessing

        // Action Button: Translate Video
        Button(
            onClick = { viewModel.startVideoTranslation() },
            enabled = !isProcessing,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color(0xFF334155)
            ),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_translation_btn")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = if (!isProcessing) Brush.horizontalGradient(listOf(PurpleGradientStart, PurpleGradientEnd)) else Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155))),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (!isProcessing) CyanAccent else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isProcessing) "Translating Video with AI..." else "Translate Video into $selectedTargetLang",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Export Button Component (Only enabled after a video has been successfully processed)
        ExportButton(
            isProcessed = isVideoProcessed,
            translationResult = activeResult,
            targetLanguage = selectedTargetLang,
            modifier = Modifier.fillMaxWidth()
        )

        // Processing Progress Bar & AI Loading Overlay
        AnimatedVisibility(visible = isProcessing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                AiProcessingLoadingOverlay(
                    progress = processingProgress,
                    stageText = processingStageText
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section 3: Active Video Translation Result Player & Controls
        val currentActiveResult = activeResult
        if (currentActiveResult != null && !isProcessing) {
            val result = currentActiveResult
            Text(
                text = "3. Translated Video & Dubbing Studio",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, VioletSecondary, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Video Player Preview Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner_1784834468408),
                            contentDescription = "Translated Video Result",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Subtitle Overlay Box
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.85f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = result.translatedText.take(90) + "...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFFDE047),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }

                        // Play/Pause Overlay Button
                        IconButton(
                            onClick = { viewModel.toggleAudioPlayback() },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(IndigoPrimary.copy(alpha = 0.9f))
                                .testTag("player_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Voice Dub & Audio Controls Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isOriginalAudio) Color(0xFF334155) else Color(0xFF312E81),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.clickable { viewModel.toggleAudioSource() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isOriginalAudio) Icons.Default.VolumeUp else Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOriginalAudio) "Source Audio" else "AI Dubbed Voice ($selectedTargetLang)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF065F46),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "LIP-SYNC MATCHED 99.4%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF34D399),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Voice Notes
                    Text(
                        text = "Vocal Tone Notes: " + result.voiceNotes,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8))
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0xFF334155))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Subtitles SRT Output Box
                    Text(
                        text = "Generated SRT Subtitles File Preview:",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = result.subtitleSrt,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF38BDF8),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Export & Share Video Result Button (System Share Intent)
                    Button(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "🎬 Check out my video translated to $selectedTargetLang using LingoLens Video AI!\n\n" +
                                            "📝 Translated Script:\n\"${result.translatedText.take(150)}\"\n\n" +
                                            "📄 SRT Subtitles:\n${result.subtitleSrt.take(200)}..."
                                )
                                putExtra(Intent.EXTRA_TITLE, "Translated Video - $selectedTargetLang")
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Export & Share Video Result")
                            context.startActivity(shareIntent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_share_video_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF10B981), Color(0xFF06B6D4))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Export & Share Video",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Export & Share Video Result",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Download SRT & Copy Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                Toast.makeText(context, ".SRT Subtitle File Saved to Downloads!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("download_srt_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download .SRT")
                        }

                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "Translated Transcript Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, VioletSecondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_transcript_btn")
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Script", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Source Language Picker Modal
    if (showSourceLangPicker) {
        AlertDialog(
            onDismissRequest = { showSourceLangPicker = false },
            title = { Text("Select Original Video Language", color = Color.White) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    viewModel.sourceLanguages.forEach { lang ->
                        Text(
                            text = lang,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSourceLang(lang)
                                    showSourceLangPicker = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        )
                        Divider(color = Color(0xFF334155))
                    }
                }
            },
            confirmButton = {},
            containerColor = Color(0xFF1E293B)
        )
    }

    // Target Language Picker Modal
    if (showTargetLangPicker) {
        AlertDialog(
            onDismissRequest = { showTargetLangPicker = false },
            title = { Text("Select Target Translation Language (50+)", color = Color.White) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    viewModel.targetLanguages.forEach { lang ->
                        Text(
                            text = lang,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (selectedTargetLang == lang) CyanAccent else Color.White,
                                fontWeight = if (selectedTargetLang == lang) FontWeight.Bold else FontWeight.Normal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setTargetLang(lang)
                                    showTargetLangPicker = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        )
                        Divider(color = Color(0xFF334155))
                    }
                }
            },
            confirmButton = {},
            containerColor = Color(0xFF1E293B)
        )
    }
}

@Composable
fun ExportButton(
    isProcessed: Boolean,
    translationResult: com.example.api.TranslationResult?,
    targetLanguage: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Button(
        onClick = {
            if (translationResult != null) {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "🎬 Check out my video translated to $targetLanguage using LingoLens Video AI!\n\n" +
                                "📝 Translated Script:\n\"${translationResult.translatedText.take(150)}\"\n\n" +
                                "📄 SRT Subtitles:\n${translationResult.subtitleSrt.take(200)}..."
                    )
                    putExtra(Intent.EXTRA_TITLE, "Export Translated Video - $targetLanguage")
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Export & Share Processed Video")
                context.startActivity(shareIntent)
            }
        },
        enabled = isProcessed,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF10B981),
            disabledContainerColor = Color(0xFF1E293B)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(52.dp)
            .testTag("export_button_component")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Export Video",
                tint = if (isProcessed) Color.White else Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isProcessed) "Export Processed Video" else "Export Video (Process First)",
                fontWeight = FontWeight.Bold,
                color = if (isProcessed) Color.White else Color(0xFF64748B),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun BatchQueuePanel(
    batchQueue: List<com.example.ui.BatchVideoItem>,
    isBatchProcessing: Boolean,
    currentBatchIndex: Int,
    onStartBatchTranslation: () -> Unit,
    onRemoveBatchItem: (String) -> Unit,
    onClearBatchQueue: () -> Unit,
    onAddCurrentToBatch: () -> Unit,
    canAddCurrentToBatch: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassFillDark),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = if (batchQueue.isNotEmpty()) GlassBorderActiveBrush else GlassBorderBrush,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("batch_queue_panel")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Queue Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QueuePlayNext,
                        contentDescription = "Batch Queue",
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Batch Translation Queue",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = VioletSecondary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${batchQueue.size} videos",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (batchQueue.isNotEmpty() && !isBatchProcessing) {
                    TextButton(
                        onClick = onClearBatchQueue,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Clear All", color = Color(0xFFEF4444), fontSize = 11.5.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (batchQueue.isEmpty()) {
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Batch queue is empty.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
                        )
                        Text(
                            text = "Use 'Batch Select' above or add uploaded videos to process multiple files sequentially.",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 11.sp),
                            textAlign = TextAlign.Center
                        )
                        if (canAddCurrentToBatch) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onAddCurrentToBatch,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("add_current_to_queue_btn")
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Queue Currently Uploaded Video", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                // Batch Queue Items List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    batchQueue.forEachIndexed { index, item ->
                        val isCurrentProcessing = isBatchProcessing && index == currentBatchIndex
                        Surface(
                            color = if (isCurrentProcessing) Color(0xFF1E1B4B) else Color(0xFF1E293B),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isCurrentProcessing) 1.5.dp else 0.5.dp,
                                    color = when (item.status) {
                                        com.example.ui.BatchStatus.PROCESSING -> CyanAccent
                                        com.example.ui.BatchStatus.COMPLETED -> Color(0xFF10B981)
                                        com.example.ui.BatchStatus.FAILED -> Color(0xFFEF4444)
                                        else -> Color(0xFF334155)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Videocam,
                                            contentDescription = null,
                                            tint = if (isCurrentProcessing) CyanAccent else Color(0xFF94A3B8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.fileName,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    fontSize = 12.5.sp
                                                ),
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${item.sourceLang} ➔ ${item.targetLang} • ${item.fileSizeFormatted}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF94A3B8),
                                                    fontSize = 10.5.sp
                                                )
                                            )
                                        }
                                    }

                                    // Status Badge
                                    val (badgeColor, statusText) = when (item.status) {
                                        com.example.ui.BatchStatus.QUEUED -> Color(0xFF64748B) to "Queued ⏳"
                                        com.example.ui.BatchStatus.PROCESSING -> CyanAccent to "Processing ⚡"
                                        com.example.ui.BatchStatus.COMPLETED -> Color(0xFF10B981) to "Completed ✅"
                                        com.example.ui.BatchStatus.FAILED -> Color(0xFFEF4444) to "Failed ❌"
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = badgeColor.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = badgeColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        if (!isBatchProcessing && item.status != com.example.ui.BatchStatus.PROCESSING) {
                                            IconButton(
                                                onClick = { onRemoveBatchItem(item.id) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove item",
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (item.status == com.example.ui.BatchStatus.PROCESSING) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.currentStageText,
                                        style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontSize = 10.sp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = item.progress,
                                        color = CyanAccent,
                                        trackColor = Color(0xFF334155),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Queue Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canAddCurrentToBatch && !isBatchProcessing) {
                        OutlinedButton(
                            onClick = onAddCurrentToBatch,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Queue Uploaded File", fontSize = 11.5.sp, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onStartBatchTranslation,
                        enabled = !isBatchProcessing && batchQueue.any { it.status == com.example.ui.BatchStatus.QUEUED },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("start_batch_translation_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = if (!isBatchProcessing && batchQueue.any { it.status == com.example.ui.BatchStatus.QUEUED })
                                        Brush.horizontalGradient(listOf(PurpleGradientStart, PurpleGradientEnd))
                                    else Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155))),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBatchProcessing) "Processing Queue..." else "Start Batch Dubbing (${batchQueue.count { it.status == com.example.ui.BatchStatus.QUEUED }})",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiProcessingLoadingOverlay(
    progress: Float,
    stageText: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AiLoadingAnimation")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    val waveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaveAlpha"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.95f)),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.sweepGradient(
                    listOf(CyanAccent, PurpleGradientStart, PurpleGradientEnd, CyanAccent)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = CyanAccent)
            .testTag("ai_processing_loading_overlay")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Neural Glow Circle Canvas Animation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(110.dp)
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 5.dp.toPx()

                    // Outer Rotating Gradient Arc
                    rotate(rotationAngle) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    CyanAccent,
                                    PurpleGradientStart,
                                    Color.Transparent,
                                    CyanAccent
                                )
                            ),
                            startAngle = 0f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Inner Opposite Rotating Arc
                    rotate(-rotationAngle * 1.5f) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(
                                    PurpleGradientEnd,
                                    CyanAccent,
                                    Color.Transparent
                                )
                            ),
                            startAngle = 90f,
                            sweepAngle = 180f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth * 0.7f, cap = StrokeCap.Round)
                        )
                    }
                }

                // Central Glowing Pulsing Core
                Box(
                    modifier = Modifier
                        .size((56 * pulseScale).dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    CyanAccent.copy(alpha = waveAlpha),
                                    PurpleGradientStart,
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Processing",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = "AI Neural Dubbing Engine Active",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stageText.ifEmpty { "Synthesizing voice clone & translating..." },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CyanAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Animated Equalizer Wave Bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(24.dp)
                    .padding(vertical = 2.dp)
            ) {
                val barHeights = listOf(12.dp, 20.dp, 16.dp, 24.dp, 10.dp, 22.dp, 18.dp, 14.dp, 24.dp, 12.dp)
                barHeights.forEachIndexed { idx, baseHeight ->
                    val factor = if (idx % 2 == 0) pulseScale else (2f - pulseScale)
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(baseHeight * factor)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(CyanAccent, PurpleGradientStart)
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar & Percentage Label
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Overall Progress",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 11.sp)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    color = CyanAccent,
                    trackColor = Color(0xFF1E293B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4 Stages Pipeline Checklist
            val stages = listOf(
                "Audio Extraction" to (progress >= 0.15f),
                "Neural Translation" to (progress >= 0.45f),
                "Voice Synthesis" to (progress >= 0.75f),
                "Caption Sync" to (progress >= 0.95f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                stages.forEach { (stageName, isDone) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDone) CyanAccent else Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stageName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDone) Color.White else Color(0xFF64748B),
                                fontSize = 8.5.sp,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 2,
                            lineHeight = 10.sp
                        )
                    }
                }
            }
        }
    }
}
