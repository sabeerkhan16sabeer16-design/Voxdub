package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.theme.VioletSecondary

data class VideoLanguageItem(
    val code: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val region: String,
    val voiceModel: String,
    val isPopular: Boolean = false,
    val category: String = "Global"
)

val WorldVideoLanguages = listOf(
    VideoLanguageItem("en", "English", "English", "🇺🇸", "US / UK / Global", "Neural Master Voice", isPopular = true, category = "Popular"),
    VideoLanguageItem("es", "Spanish", "Español", "🇪🇸", "Spain / Latin America", "Castilian Neural Dub", isPopular = true, category = "Popular"),
    VideoLanguageItem("ja", "Japanese", "日本語", "🇯🇵", "Japan", "Anime & Corporate Sync", isPopular = true, category = "Asia"),
    VideoLanguageItem("de", "German", "Deutsch", "🇩🇪", "Germany / Austria", "High Clarity Narrative", isPopular = true, category = "Europe"),
    VideoLanguageItem("fr", "French", "Français", "🇫🇷", "France / Canada", "Warm Parisian Tone", isPopular = true, category = "Europe"),
    VideoLanguageItem("zh", "Chinese (Mandarin)", "中文", "🇨🇳", "China / Taiwan", "Beijing Balanced Neural", isPopular = true, category = "Asia"),
    VideoLanguageItem("hi", "Hindi", "हिंदी", "🇮🇳", "India", "Delhi Expressive Studio", isPopular = true, category = "Asia"),
    VideoLanguageItem("ar", "Arabic", "العربية", "🇸🇦", "Middle East & North Africa", "Modern Standard Voice", isPopular = true, category = "Americas & ME"),
    VideoLanguageItem("pt", "Portuguese", "Português", "🇧🇷", "Brazil / Portugal", "Brazilian Natural Dynamics", isPopular = true, category = "Americas & ME"),
    VideoLanguageItem("it", "Italian", "Italiano", "🇮🇹", "Italy", "Tuscan Smooth Speech", isPopular = true, category = "Europe"),
    VideoLanguageItem("ko", "Korean", "한국어", "🇰🇷", "South Korea", "K-Dub Cinematic", isPopular = true, category = "Asia"),
    VideoLanguageItem("ru", "Russian", "Русский", "🇷🇺", "Eastern Europe", "Deep Tone Articulation", isPopular = false, category = "Europe"),
    VideoLanguageItem("tr", "Turkish", "Türkçe", "🇹🇷", "Turkey", "Anatolian Clear Voice", isPopular = false, category = "Americas & ME"),
    VideoLanguageItem("nl", "Dutch", "Nederlands", "🇳🇱", "Netherlands / Belgium", "Amsterdam Natural", isPopular = false, category = "Europe"),
    VideoLanguageItem("pl", "Polish", "Polski", "🇵🇱", "Poland", "Central European Accent", isPopular = false, category = "Europe"),
    VideoLanguageItem("sv", "Swedish", "Svenska", "🇸🇪", "Sweden", "Nordic Studio Quality", isPopular = false, category = "Europe"),
    VideoLanguageItem("vi", "Vietnamese", "Tiếng Việt", "🇻🇳", "Vietnam", "Southern & Northern Dub", isPopular = false, category = "Asia"),
    VideoLanguageItem("th", "Thai", "ไทย", "🇹🇭", "Thailand", "Bangkok Fluent Sync", isPopular = false, category = "Asia"),
    VideoLanguageItem("id", "Indonesian", "Bahasa Indonesia", "🇮🇩", "Indonesia", "Standard Bahasa Voice", isPopular = false, category = "Asia"),
    VideoLanguageItem("bn", "Bengali", "বাংলা", "🇧🇩", "Bangladesh / India", "Dhaka Studio Voice", isPopular = false, category = "Asia"),
    VideoLanguageItem("ta", "Tamil", "தமிழ்", "🇮🇳", "India / Sri Lanka", "South Asian Dub", isPopular = false, category = "Asia"),
    VideoLanguageItem("gu", "Gujarati", "ગુજરાતી", "🇮🇳", "India", "Regional Neural Voice", isPopular = false, category = "Asia"),
    VideoLanguageItem("uk", "Ukrainian", "Українська", "🇺🇦", "Ukraine", "Eastern Euro HD", isPopular = false, category = "Europe"),
    VideoLanguageItem("el", "Greek", "Ελληνικά", "🇬🇷", "Greece", "Mediterranean Voice", isPopular = false, category = "Europe"),
    VideoLanguageItem("he", "Hebrew", "עברית", "🇮🇱", "Israel", "Middle East Standard", isPopular = false, category = "Americas & ME"),
    VideoLanguageItem("ro", "Romanian", "Română", "🇷🇴", "Romania", "Balkan Soft Accent", isPopular = false, category = "Europe"),
    VideoLanguageItem("cs", "Czech", "Čeština", "🇨🇿", "Czechia", "Bohemian Direct Voice", isPopular = false, category = "Europe"),
    VideoLanguageItem("tl", "Filipino", "Tagalog", "🇵🇭", "Philippines", "Manila Dynamic Sync", isPopular = false, category = "Asia"),
    VideoLanguageItem("ur", "Urdu", "اردو", "🇵🇰", "Pakistan", "Poetic Expression Voice", isPopular = false, category = "Asia")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoLanguageSelectorCard(
    selectedSourceLang: String,
    selectedTargetLang: String,
    onSourceLangChanged: (String) -> Unit,
    onTargetLangChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSwapLanguages: (() -> Unit)? = null
) {
    var showSourceDropdownModal by remember { mutableStateOf(false) }
    var showTargetDropdownModal by remember { mutableStateOf(false) }
    
    val context = LocalContext.current

    // Resolve current language item objects
    val currentSourceItem = WorldVideoLanguages.find { it.name.equals(selectedSourceLang, ignoreCase = true) }
        ?: WorldVideoLanguages[0]
    val currentTargetItem = WorldVideoLanguages.find { it.name.equals(selectedTargetLang, ignoreCase = true) }
        ?: WorldVideoLanguages[1]

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassFillDark),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorderActiveBrush, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4F46E5).copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Video Translation Languages",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Select source audio & target neural dubbing language",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 10.5.sp
                            )
                        )
                    }
                }

                Surface(
                    color = VioletSecondary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, VioletSecondary)
                ) {
                    Text(
                        text = "50+ Languages",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyanAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dual Language Selector Boxes Row with Center Swap Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Source Language Box
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showSourceDropdownModal = true }
                        .testTag("source_language_dropdown")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ORIGINAL AUDIO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentSourceItem.flag, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = currentSourceItem.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = currentSourceItem.nativeName,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF64748B),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Swap Action Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF3B82F6)))
                        )
                        .clickable {
                            if (onSwapLanguages != null) {
                                onSwapLanguages()
                            } else {
                                val temp = selectedSourceLang
                                onSourceLangChanged(selectedTargetLang)
                                onTargetLangChanged(temp)
                            }
                            Toast.makeText(context, "Swapped languages!", Toast.LENGTH_SHORT).show()
                        }
                        .shadow(4.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Swap Source and Target Languages",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Target Language Box
                Surface(
                    color = GlassFillAccent,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderActiveBrush),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showTargetDropdownModal = true }
                        .testTag("target_language_dropdown")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TARGET AI DUB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyanAccent,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentTargetItem.flag, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = currentTargetItem.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = currentTargetItem.nativeName,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = CyanAccent.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Popular Quick Selection Chips
            Text(
                text = "Quick Target Language Presets:",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFCBD5E1),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(WorldVideoLanguages.filter { it.isPopular }) { item ->
                    val isSelected = selectedTargetLang.equals(item.name, ignoreCase = true)
                    Surface(
                        color = if (isSelected) Color(0xFF4F46E5) else Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(10.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, CyanAccent) else androidx.compose.foundation.BorderStroke(1.dp, GlassBorderBrush),
                        modifier = Modifier.clickable { onTargetLangChanged(item.name) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.flag, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else Color(0xFFCBD5E1),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Neural Audio Quality Badge Bar
            Surface(
                color = Color.Black.copy(alpha = 0.25f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Model: ${currentTargetItem.voiceModel}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lip-Sync Active",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF34D399),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }

    // Modal Scrollable & Searchable Dropdown for Source Language
    if (showSourceDropdownModal) {
        ScrollableLanguageSelectionModal(
            title = "Select Video Source Language",
            subtitle = "Choose the language spoken in your original video track",
            currentSelected = selectedSourceLang,
            onLanguageSelected = {
                onSourceLangChanged(it.name)
                showSourceDropdownModal = false
            },
            onDismiss = { showSourceDropdownModal = false }
        )
    }

    // Modal Scrollable & Searchable Dropdown for Target Language
    if (showTargetDropdownModal) {
        ScrollableLanguageSelectionModal(
            title = "Select AI Dubbing Target Language",
            subtitle = "Choose from 50+ languages with neural voice cloning and lip alignment",
            currentSelected = selectedTargetLang,
            onLanguageSelected = {
                onTargetLangChanged(it.name)
                showTargetDropdownModal = false
            },
            onDismiss = { showTargetDropdownModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrollableLanguageSelectionModal(
    title: String,
    subtitle: String,
    currentSelected: String,
    onLanguageSelected: (VideoLanguageItem) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    val categories = listOf("All", "Popular", "Asia", "Europe", "Americas & ME")

    val filteredLanguages = remember(searchQuery, selectedCategoryFilter) {
        WorldVideoLanguages.filter { item ->
            val matchesSearch = item.name.contains(searchQuery, ignoreCase = true) ||
                    item.nativeName.contains(searchQuery, ignoreCase = true) ||
                    item.code.contains(searchQuery, ignoreCase = true) ||
                    item.region.contains(searchQuery, ignoreCase = true)

            val matchesCategory = if (selectedCategoryFilter == "All") {
                true
            } else if (selectedCategoryFilter == "Popular") {
                item.isPopular
            } else {
                item.category.equals(selectedCategoryFilter, ignoreCase = true)
            }

            matchesSearch && matchesCategory
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A),
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF94A3B8),
                        fontSize = 11.5.sp
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search language or country (e.g. Spanish, 日本語)...",
                            color = Color(0xFF64748B),
                            fontSize = 12.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray)
                            }
                        }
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
                        .padding(bottom = 10.dp)
                )

                // Category Tabs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = selectedCategoryFilter == cat
                        Surface(
                            color = if (isSel) Color(0xFF4F46E5) else Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSel) CyanAccent else Color(0xFF334155)
                            ),
                            modifier = Modifier
                                .clickable { selectedCategoryFilter = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSel) Color.White else Color(0xFF94A3B8),
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 10.5.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Divider(color = Color(0xFF1E293B))

                // Scrollable Languages List
                if (filteredLanguages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching languages found for '$searchQuery'",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(filteredLanguages, key = { it.code + it.name }) { item ->
                            val isSelected = currentSelected.equals(item.name, ignoreCase = true)

                            Surface(
                                color = if (isSelected) Color(0xFF1E1B4B) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLanguageSelected(item) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.flag, fontSize = 22.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = item.name,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = if (isSelected) CyanAccent else Color.White,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                        fontSize = 13.5.sp
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "(${item.nativeName})",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = Color(0xFF64748B),
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                            Text(
                                                text = "${item.region} • ${item.voiceModel}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color(0xFF94A3B8),
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = CyanAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Divider(color = Color(0xFF1E293B).copy(alpha = 0.5f))
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
