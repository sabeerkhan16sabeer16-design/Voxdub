package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassBorderActiveBrush
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.GlassFillAccent
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.IndigoPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TranslationSnippet(
    val id: String,
    val title: String,
    val sourceText: String,
    val translations: Map<String, String> // Target Language Code -> Translated Text
)

data class LanguageOption(
    val code: String,
    val name: String,
    val flag: String,
    val voiceSpeaker: String
)

val AvailableLanguages = listOf(
    LanguageOption("es", "Spanish", "🇪🇸", "Carlos (Studio Neural)"),
    LanguageOption("ja", "Japanese", "🇯🇵", "Yuki (Anime & Formal)"),
    LanguageOption("de", "German", "🇩🇪", "Lukas (Deep Narrative)"),
    LanguageOption("fr", "French", "🇫🇷", "Camille (Warm Natural)"),
    LanguageOption("hi", "Hindi", "🇮🇳", "Aarav (Clarity Pro)"),
    LanguageOption("zh", "Chinese", "🇨🇳", "Wei (Balanced Voice)"),
    LanguageOption("ar", "Arabic", "🇸🇦", "Tariq (Expressive)"),
    LanguageOption("pt", "Portuguese", "🇧🇷", "Gabriel (Dynamic)"),
    LanguageOption("it", "Italian", "🇮🇹", "Sofia (Smooth Tone)"),
    LanguageOption("ko", "Korean", "🇰🇷", "Min-ho (K-Dub Natural)")
)

val PresetSnippets = listOf(
    TranslationSnippet(
        id = "pitch",
        title = "Product Pitch 🚀",
        sourceText = "Welcome to our futuristic video translation studio. Effortlessly translate your videos into over 50 languages with natural AI voice dubbing and lip-sync alignment.",
        translations = mapOf(
            "es" to "Bienvenidos a nuestro estudio de traducción de video futurista. Traduce tus videos sin esfuerzo a más de 50 idiomas con doblaje de voz por IA y sincronización labial.",
            "ja" to "近未来的なビデオ翻訳スタジオへようこそ。AI音声吹き替えとリップシンク調整により、50以上の言語にビデオを簡単に翻訳できます。",
            "de" to "Willkommen in unserem futuristischen Video-Übersetzungsstudio. Übersetzen Sie Ihre Videos mühelos in über 50 Sprachen mit natürlicher KI-Sprachsynchronisation und Lippensynchronisation.",
            "fr" to "Bienvenue dans notre studio futuriste de traduction vidéo. Traduisez facilement vos vidéos dans plus de 50 langues avec un doublage vocal IA naturel et un alignement labial.",
            "hi" to "हमारे भविष्यवादी वीडियो अनुवाद स्टूडियो में आपका स्वागत है। प्राकृतिक AI वॉयस डबिंग और लिप-सिंक अलाइनमेंट के साथ 50 से अधिक भाषाओं में अपने वीडियो अनुवादित करें।",
            "zh" to "欢迎来到我们的未来派视频翻译工作室。借助自然的 AI 语音配音和唇形同步对齐，轻松将您的视频翻译成 50 多种语言。",
            "ar" to "مرحبًا بك في استوديو ترجمة الفيديو المستقبلي. تُرجم فيديوهاتك بسهولة إلى أكثر من 50 لغة مع الدبلجة الصوتية بالذكاء الاصطناعي ومحاذاة الشفاه.",
            "pt" to "Bem-vindo ao nosso estúdio futurista de tradução de vídeo. Traduza facilmente seus vídeos para mais de 50 idiomas com dublagem de voz por IA e sincronização labial.",
            "it" to "Benvenuti nel nostro futuristico studio di traduzione video. Traduci facilmente i tuoi video in oltre 50 lingue con doppiaggio vocale AI e sincronizzazione labiale.",
            "ko" to "최첨단 비디오 번역 스튜디오에 오신 것을 환영합니다. 자연스러운 AI 음성 더빙과 립싱크 맞춤으로 50개 이상의 언어로 쉽게 번역하세요."
        )
    ),
    TranslationSnippet(
        id = "vlog",
        title = "Travel Vlog ✈️",
        sourceText = "Hey everyone! Today we are exploring the vibrant streets and breathtaking sunset views. Make sure to subscribe for more global adventures!",
        translations = mapOf(
            "es" to "¡Hola a todos! Hoy exploramos las vibrantes calles y las vistas impresionantes del atardecer. ¡Asegúrate de suscribirte para más aventuras globales!",
            "ja" to "皆さんこんにちは！今日は活気あふれる街並みと息をのむような夕日の絶景を探索しています。世界の冒険をもっと見るためにチャンネル登録をお願いします！",
            "de" to "Hallo zusammen! Heute erkunden wir die lebendigen Straßen und den atemberaubenden Sonnenuntergang. Abonnieren Sie für weitere globale Abenteuer!",
            "fr" to "Salut tout le monde ! Aujourd'hui, nous explorons des rues animées et des couchers de soleil à couper le souffle. Abonnez-vous pour plus d'aventures !",
            "hi" to "नमस्ते दोस्तों! आज हम जीवंत गलियों और आश्चर्यजनक सूर्यास्त के दृश्यों की खोज कर रहे हैं। वैश्विक रोमांच के लिए सब्सक्राइब करना न भूलें!",
            "zh" to "大家好！今天我们正在探索充满活力的街道和令人叹为观止的日落美景。记得订阅以获取更多全球探险内容！",
            "ar" to "أهلاً بالجميع! اليوم نستكشف الشوارع النابضة بالحياة وإطلالات غروب الشمس الخلابة. تأكد من الاشتراك لمزيد من المغامرات العالمية!",
            "pt" to "Olá a todos! Hoje estamos explorando as ruas vibrantes e os pores do sol deslumbrantes. Inscreva-se para ver mais aventuras pelo mundo!",
            "it" to "Ciao a tutti! Oggi esploriamo strade vivaci e panorami mozzafiato al tramonto. Iscriviti per altre avventure in giro per il mondo!",
            "ko" to "안녕하세요 여러분! 오늘은 활기찬 거리와 숨막히는 일몰 풍경을 탐험하고 있습니다. 더 많은 글로벌 모험을 위해 구독하세요!"
        )
    ),
    TranslationSnippet(
        id = "tutorial",
        title = "Tech Masterclass 🎓",
        sourceText = "In this tutorial, we will learn how to leverage generative neural models to automate video subtitles and high-fidelity audio cloning.",
        translations = mapOf(
            "es" to "En este tutorial, aprenderemos cómo aprovechar los modelos neuronales generativos para automatizar los subtítulos de video y la clonación de audio de alta fidelidad.",
            "ja" to "このチュートリアルでは、生成ニューラルモデルを活用して動画字幕と高音質音声クローニングを自動化する方法を学びます。",
            "de" to "In diesem Tutorial lernen wir, wie Sie generative neuronale Modelle nutzen können, um Video-Untertitel und hochpräzise Sprachkloning zu automatisieren.",
            "fr" to "Dans ce tutoriel, nous allons apprendre à utiliser des modèles neuronaux génératifs pour automatiser les sous-titres vidéo et le clonage audio haute fidélité.",
            "hi" to "इस ट्यूटोरियल में, हम सीखेंगे कि वीडियो उपशीर्षक और उच्च-विश्वसनीयता ऑडियो क्लोनिंग को स्वचालित करने के लिए जनरेटिव न्यूरल मॉडल का लाभ कैसे उठाएं।",
            "zh" to "在本教程中，我们将学习如何利用生成式神经网络模型来自动生成视频字幕和高保真声音克隆。",
            "ar" to "في هذا البرنامج التعليمي، سنتعلم كيفية الاستفادة من النماذج العصبية التوليدية لترجمة الترجمة المرئية واستنساخ الصوت عالي الدقة.",
            "pt" to "Neste tutorial, aprenderemos como aproveitar modelos neurais gerativos para automatizar legendas de vídeo e clonagem de áudio de alta fidelidade.",
            "it" to "In questo tutorial impareremo come sfruttare i modelli neurali generativi per automatizzare i sottotitoli video e la clonazione audio ad alta fedeltà.",
            "ko" to "이 튜토리얼에서는 생성형 신경망 모델을 활용하여 비디오 자막과 고음질 음성 복제를 자동화하는 방법을 배웁니다."
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveTranslationSimulator(
    modifier: Modifier = Modifier
) {
    var selectedSnippet by remember { mutableStateOf(PresetSnippets[0]) }
    var selectedSourceLang by remember { mutableStateOf(LanguageOption("en", "English", "🇺🇸", "Original Voice")) }
    var selectedTargetLang by remember { mutableStateOf(AvailableLanguages[0]) }
    
    var sourceExpanded by remember { mutableStateOf(false) }
    var targetExpanded by remember { mutableStateOf(false) }
    
    var customSourceText by remember { mutableStateOf("") }
    var isCustomTextActive by remember { mutableStateOf(false) }

    var isTranslating by remember { mutableStateOf(false) }
    var isPlayingDubbing by remember { mutableStateOf(false) }
    
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val currentSourceText = if (isCustomTextActive && customSourceText.isNotBlank()) {
        customSourceText
    } else {
        selectedSnippet.sourceText
    }

    val translatedResultText = remember(selectedSnippet, selectedTargetLang, isCustomTextActive, customSourceText) {
        if (isCustomTextActive && customSourceText.isNotBlank()) {
            "(${selectedTargetLang.flag} Simulated AI Translation): " + customSourceText
                .replace("video", "vídeo")
                .replace("translation", "traducción")
                .replace("Hello", "Hola") + " [Neural Dubbed]"
        } else {
            selectedSnippet.translations[selectedTargetLang.code] 
                ?: "AI Translation generated successfully in ${selectedTargetLang.name}."
        }
    }

    // Trigger brief simulating state on language or snippet change
    fun triggerSimulatedTranslation() {
        coroutineScope.launch {
            isTranslating = true
            delay(400)
            isTranslating = false
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = GlassFillDark),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorderActiveBrush, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4F46E5).copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Interactive Translation Simulator",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Select languages & preview AI dubbing in real-time",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Surface(
                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "LIVE TEST",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preset Snippet Selector Chips
            Text(
                text = "Sample Content Presets:",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFCBD5E1),
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetSnippets.forEach { snippet ->
                    val isSelected = !isCustomTextActive && selectedSnippet.id == snippet.id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            isCustomTextActive = false
                            selectedSnippet = snippet
                            triggerSimulatedTranslation()
                        },
                        label = {
                            Text(
                                text = snippet.title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF4F46E5),
                            selectedLabelColor = Color.White,
                            containerColor = Color.White.copy(alpha = 0.06f),
                            labelColor = Color(0xFF94A3B8)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.White.copy(alpha = 0.15f),
                            selectedBorderColor = CyanAccent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dropdowns Row: Source Language vs Target Language
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Source Language Box
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sourceExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedSourceLang.flag, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedSourceLang.name,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                        }
                    }

                    DropdownMenu(
                        expanded = sourceExpanded,
                        onDismissRequest = { sourceExpanded = false },
                        modifier = Modifier
                            .background(Color(0xFF1E293B))
                            .heightIn(max = 280.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text("🇺🇸 English (Default)", color = Color.White) },
                            onClick = {
                                selectedSourceLang = LanguageOption("en", "English", "🇺🇸", "Original Voice")
                                sourceExpanded = false
                            }
                        )
                        AvailableLanguages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text("${lang.flag} ${lang.name}", color = Color.White) },
                                onClick = {
                                    selectedSourceLang = lang
                                    sourceExpanded = false
                                }
                            )
                        }
                    }
                }

                // Swap Icon / Arrow
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable {
                            val temp = selectedTargetLang
                            if (selectedSourceLang.code != "en") {
                                selectedTargetLang = selectedSourceLang
                            } else {
                                selectedTargetLang = AvailableLanguages[0]
                            }
                            triggerSimulatedTranslation()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Swap Languages",
                        tint = CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Target Language Box
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color(0xFF4F46E5).copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderActiveBrush),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { targetExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedTargetLang.flag, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedTargetLang.name,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = CyanAccent)
                        }
                    }

                    DropdownMenu(
                        expanded = targetExpanded,
                        onDismissRequest = { targetExpanded = false },
                        modifier = Modifier
                            .background(Color(0xFF1E293B))
                            .heightIn(max = 280.dp)
                    ) {
                        AvailableLanguages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text("${lang.flag} ${lang.name}", color = Color.White) },
                                onClick = {
                                    selectedTargetLang = lang
                                    targetExpanded = false
                                    triggerSimulatedTranslation()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Source Content Card
            Surface(
                color = Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SOURCE SCRIPT (${selectedSourceLang.flag} ${selectedSourceLang.name})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentSourceText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Target Translated Result Card with Audio Waveform simulation
            Surface(
                color = GlassFillAccent,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderActiveBrush),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI TRANSLATED & DUBBED (${selectedTargetLang.flag} ${selectedTargetLang.name})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFF4F46E5).copy(alpha = 0.4f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "99.4% Lip-Sync",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedContent(
                        targetState = isTranslating,
                        label = "translation_animation"
                    ) { translating ->
                        if (translating) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = CyanAccent,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Neural model synthesizing ${selectedTargetLang.name} dub...",
                                    style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent)
                                )
                            }
                        } else {
                            Text(
                                text = translatedResultText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Simulated Audio Dub Bar with Playback Control
                    Surface(
                        color = Color.Black.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        isPlayingDubbing = !isPlayingDubbing
                                        if (isPlayingDubbing) {
                                            coroutineScope.launch {
                                                delay(3000)
                                                isPlayingDubbing = false
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(CyanAccent, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingDubbing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play AI Voice Dub",
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = "Voice Clone: ${selectedTargetLang.voiceSpeaker}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = if (isPlayingDubbing) "Playing AI Dub Audio (48kHz Studio)..." else "Click to listen to AI voice clone",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFF94A3B8),
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }

                            // Copy Button
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(translatedResultText))
                                    Toast.makeText(context, "Translation copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy text",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
