package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.TranslationResult
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.IndigoPrimary

/**
 * ExportButton component that is ONLY enabled after a video has been successfully processed.
 * When enabled, clicking triggers an Android ACTION_SEND share intent to export the video translation.
 */
@Composable
fun ExportButton(
    isProcessed: Boolean,
    translationResult: TranslationResult?,
    targetLanguage: String,
    modifier: Modifier = Modifier,
    onExportTriggered: (() -> Unit)? = null
) {
    val context = LocalContext.current

    // Animated colors for enabled vs disabled states
    val gradientColors = if (isProcessed) {
        listOf(Color(0xFF10B981), Color(0xFF06B6D4)) // Vibrant Emerald to Cyan gradient
    } else {
        listOf(Color(0xFF334155), Color(0xFF1E293B)) // Muted Slate Grey disabled gradient
    }

    val textColor by animateColorAsState(
        targetValue = if (isProcessed) Color.White else Color(0xFF94A3B8),
        animationSpec = tween(durationMillis = 300),
        label = "export_text_color"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isProcessed) Color.White else Color(0xFF64748B),
        animationSpec = tween(durationMillis = 300),
        label = "export_icon_color"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("export_button_container")
    ) {
        Button(
            onClick = {
                if (isProcessed && translationResult != null) {
                    onExportTriggered?.invoke()

                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🎬 LingoLens Video AI Translation Export\n" +
                                    "🌐 Target Language: $targetLanguage\n\n" +
                                    "📝 Translated Script:\n\"${translationResult.translatedText}\"\n\n" +
                                    "📄 Subtitle SRT Preview:\n${translationResult.subtitleSrt}\n\n" +
                                    "🎙 Vocal Tone Notes:\n${translationResult.voiceNotes}"
                        )
                        putExtra(Intent.EXTRA_TITLE, "Export Translated Video - $targetLanguage")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Export & Share Video Result")
                    context.startActivity(shareIntent)
                    Toast.makeText(context, "Exporting video translation...", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        context,
                        "Please process video first before exporting",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            enabled = isProcessed,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = Color(0xFF64748B)
            ),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("export_video_action_btn")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(gradientColors),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .border(
                        width = if (isProcessed) 1.dp else 0.5.dp,
                        color = if (isProcessed) Color(0xFF34D399) else Color(0xFF475569),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = if (isProcessed) Icons.Default.Share else Icons.Default.Lock,
                        contentDescription = if (isProcessed) "Export & Share Video" else "Export Locked",
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isProcessed) "Export & Share Video Result" else "Export Disabled (Translate Video First)",
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        fontSize = 14.5.sp,
                        textAlign = TextAlign.Center
                    )

                    if (isProcessed) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Ready to Export",
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Subtext / Helper Status Line
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isProcessed)
                "✓ Video successfully processed! Tap above to share MP4 script & SRT captions via System Share."
            else
                "🔒 Export button unlocks automatically after video translation finishes.",
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isProcessed) Color(0xFF34D399) else Color(0xFF64748B),
                fontSize = 11.sp,
                fontWeight = if (isProcessed) FontWeight.SemiBold else FontWeight.Normal
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )
    }
}
