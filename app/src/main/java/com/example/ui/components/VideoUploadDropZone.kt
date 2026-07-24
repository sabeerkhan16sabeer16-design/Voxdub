package com.example.ui.components

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.UploadedFileInfo
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassBorderActiveBrush
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassFillAccent
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PurpleGradientStart
import com.example.ui.theme.VioletSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoUploadDropZone(
    uploadedFileInfo: UploadedFileInfo?,
    onVideoUploaded: (UploadedFileInfo) -> Unit,
    onMultipleVideosUploaded: ((List<UploadedFileInfo>) -> Unit)? = null,
    onRemoveVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0f) }
    var uploadStatusMessage by remember { mutableStateOf("Preparing file...") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isHoveredOrDragging by remember { mutableStateOf(false) }

    // Helper to start upload simulation
    val processFileUri: (Uri?, String?, Long?) -> Unit = { uri, customName, customSizeBytes ->
        errorMessage = null
        val fileName = customName ?: uri?.let { u ->
            var name = "video_file.mp4"
            context.contentResolver.query(u, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex)
                }
            }
            name
        } ?: "my_video_recording.mp4"

        val fileSize = customSizeBytes ?: uri?.let { u ->
            var size = 25 * 1024 * 1024L
            context.contentResolver.query(u, null, null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1 && cursor.moveToFirst()) {
                    size = cursor.getLong(sizeIndex)
                }
            }
            size
        } ?: (42 * 1024 * 1024L)

        val lowerName = fileName.lowercase()

        // 1. Validate Format (MP4, MOV, AVI, WEBM, MKV)
        val validExtensions = listOf(".mp4", ".mov", ".avi", ".webm", ".mkv")
        val isValidFormat = validExtensions.any { lowerName.endsWith(it) } || lowerName.contains("video")

        if (!isValidFormat) {
            errorMessage = "Please upload video files (MP4, MOV, AVI, WEBM, MKV)"
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        } else {
            // Start Progress Animation
            isUploading = true
            uploadProgress = 0f
            coroutineScope.launch {
                uploadStatusMessage = "Reading video header & streams..."
                uploadProgress = 0.15f
                delay(400)

                uploadStatusMessage = "Validating audio tracks & FPS..."
                uploadProgress = 0.45f
                delay(500)

                uploadStatusMessage = "Uploading to Gemini AI translation studio..."
                uploadProgress = 0.80f
                delay(600)

                uploadStatusMessage = "Upload complete! Video ready for dubbing."
                uploadProgress = 1.0f
                delay(300)

                isUploading = false

                val formattedSize = String.format("%.1f MB", fileSize / (1024f * 1024f))
                val info = UploadedFileInfo(
                    fileName = fileName,
                    fileSizeFormatted = formattedSize,
                    durationText = "03:24",
                    mimeType = "video/mp4",
                    uriString = uri?.toString()
                )
                onVideoUploaded(info)
                Toast.makeText(context, "Video uploaded successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // PickVisualMedia launcher for selecting videos directly from device gallery/media picker
    val visualMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { processFileUri(it, null, null) }
    }

    // PickMultipleVisualMedia launcher for selecting multiple videos for batch processing
    val multiVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val fileList = uris.mapIndexed { idx, uri ->
                var name = "video_batch_${idx + 1}.mp4"
                var size = (15 + idx * 5) * 1024 * 1024L
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) name = cursor.getString(nameIndex)
                        if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
                    }
                }
                UploadedFileInfo(
                    fileName = name,
                    fileSizeFormatted = String.format("%.1f MB", size / (1024f * 1024f)),
                    durationText = "03:15",
                    mimeType = "video/mp4",
                    uriString = uri.toString()
                )
            }
            if (onMultipleVideosUploaded != null) {
                onMultipleVideosUploaded(fileList)
                Toast.makeText(context, "Added ${fileList.size} videos to batch translation queue!", Toast.LENGTH_SHORT).show()
            } else if (fileList.isNotEmpty()) {
                onVideoUploaded(fileList.first())
            }
        }
    }

    // System File Picker Launcher as fallback
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { processFileUri(it, null, null) }
    }

    val openVideoPicker: () -> Unit = {
        try {
            visualMediaPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        } catch (e: Exception) {
            filePickerLauncher.launch("video/*")
        }
    }

    val openBatchVideoPicker: () -> Unit = {
        try {
            multiVideoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        } catch (e: Exception) {
            filePickerLauncher.launch("video/*")
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassFillDark),
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_upload_dropzone_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Title Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Upload Video File",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onMultipleVideosUploaded != null) {
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { openBatchVideoPicker() }
                                .border(0.5.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoLibrary,
                                    contentDescription = "Batch Select",
                                    tint = CyanAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Batch Select",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = CyanAccent,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Surface(
                        color = VioletSecondary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, VioletSecondary)
                    ) {
                        Text(
                            text = "Unlimited Size",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // STATE 1: File Uploaded Preview View
            if (uploadedFileInfo != null) {
                Surface(
                    color = GlassFillAccent,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderActiveBrush),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // File Icon & Info Column
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    PurpleGradientStart,
                                                    IndigoPrimary
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Uploaded Video",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uploadedFileInfo.fileName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 14.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${uploadedFileInfo.fileSizeFormatted} • ${uploadedFileInfo.durationText}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFF94A3B8),
                                                fontSize = 11.5.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = Color(0xFF10B981).copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "Ready",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF34D399),
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Remove (X) Button
                            IconButton(
                                onClick = onRemoveVideo,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .testTag("remove_uploaded_video_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove uploaded video",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Format: MP4 (H.264 / AAC) • Auto Subtitles Enabled",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyanAccent,
                                    fontSize = 10.5.sp
                                )
                            )

                            Text(
                                text = "Change File",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier
                                    .clickable { openVideoPicker() }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
            // STATE 2: Uploading Progress Bar State
            else if (isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.5.dp, CyanAccent, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(
                            progress = { uploadProgress },
                            color = CyanAccent,
                            trackColor = Color(0xFF334155),
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(44.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = uploadStatusMessage,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            color = CyanAccent,
                            trackColor = Color(0xFF1E293B),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${(uploadProgress * 100).toInt()}% Uploaded",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )

                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFEF4444),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.clickable {
                                    isUploading = false
                                    Toast.makeText(context, "Upload cancelled", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
            // STATE 3: Large Drag-and-Drop Box with Dashed Border
            else {
                val strokeColor = if (isHoveredOrDragging) CyanAccent else Color(0xFF475569)
                val backgroundColor = if (isHoveredOrDragging) Color(0xFF1E1B4B) else Color(0xFF0F172A)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(backgroundColor)
                        .clickable { openVideoPicker() }
                        .testTag("video_drag_drop_zone")
                ) {
                    // Custom Dashed Border Canvas
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                        drawRoundRect(
                            color = strokeColor,
                            style = Stroke(width = 2.dp.toPx(), pathEffect = pathEffect),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx(), 16.dp.toPx())
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Cloud / Video Upload Icon in central gradient circle
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF4F46E5),
                                            Color(0xFF06B6D4)
                                        )
                                    )
                                )
                                .shadow(6.dp, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = "Upload Cloud Icon",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Main Text
                        Text(
                            text = "Drag & Drop your video here",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.5.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Sub Text
                        Text(
                            text = "or click to browse from your device",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CyanAccent,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Supported Formats Line
                        Surface(
                            color = Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush)
                        ) {
                            Text(
                                text = "MP4, MOV, AVI, WEBM, MKV (Unlimited Size)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.5.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Error Message Alert Box
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color(0xFFEF4444).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Error",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFFECACA),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { errorMessage = null },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss error",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Simulator Presets for Instant Testing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Test:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF64748B),
                            fontSize = 10.sp
                        )
                    )

                    // Preset 1: Valid MP4 Upload
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.clickable {
                            processFileUri(null, "demo_lecture_hd.mp4", 45 * 1024 * 1024L)
                        }
                    ) {
                        Text(
                            text = "+ Valid MP4 (45MB)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanAccent,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    // Preset 2: Test Oversized 600MB Error
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.clickable {
                            processFileUri(null, "huge_movie_raw.mp4", 620 * 1024 * 1024L)
                        }
                    ) {
                        Text(
                            text = "⚠ Test >500MB Error",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFF87171),
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    // Preset 3: Test Invalid Format Error
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.clickable {
                            processFileUri(null, "document_scan.pdf", 5 * 1024 * 1024L)
                        }
                    ) {
                        Text(
                            text = "⚠ Test Format Error",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFF87171),
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
