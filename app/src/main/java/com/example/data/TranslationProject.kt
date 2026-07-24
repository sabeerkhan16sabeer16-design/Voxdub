package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translation_projects")
data class TranslationProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val sourceLanguage: String = "English",
    val targetLanguage: String,
    val videoUrlOrPath: String,
    val originalTranscript: String,
    val translatedTranscript: String,
    val subtitleSrt: String,
    val voiceTone: String = "Natural AI",
    val durationSeconds: Int = 120,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED"
)
