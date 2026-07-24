package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiTranslationService
import com.example.api.TranslationResult
import com.example.data.AppDatabase
import com.example.data.TranslationProject
import com.example.data.TranslationRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SampleVideoItem(
    val title: String,
    val category: String,
    val durationText: String,
    val originalLang: String,
    val videoUrlOrSource: String,
    val thumbnailDesc: String
)

data class UploadedFileInfo(
    val fileName: String,
    val fileSizeFormatted: String,
    val durationText: String,
    val mimeType: String,
    val uriString: String? = null
)

data class PricingPlanItem(
    val name: String,
    val monthlyPrice: String,
    val yearlyPrice: String,
    val badge: String? = null,
    val features: List<String>,
    val isPopular: Boolean = false
)

data class TestimonialItem(
    val author: String,
    val role: String,
    val avatarInitials: String,
    val ratingStars: Int = 5,
    val review: String
)

data class FaqItem(
    val id: Int,
    val question: String,
    val answer: String,
    val category: String = "General",
    var isExpanded: Boolean = false
)

enum class BatchStatus {
    QUEUED,
    PROCESSING,
    COMPLETED,
    FAILED
}

data class BatchVideoItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fileName: String,
    val fileSizeFormatted: String,
    val uriString: String? = null,
    val sourceLang: String = "English",
    val targetLang: String = "Spanish",
    val status: BatchStatus = BatchStatus.QUEUED,
    val progress: Float = 0f,
    val currentStageText: String = "Queued",
    val result: com.example.api.TranslationResult? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TranslationRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TranslationRepository(database.translationProjectDao())
    }

    val savedProjects: StateFlow<List<TranslationProject>> = repository.allProjects
        .let { flow ->
            val state = MutableStateFlow<List<TranslationProject>>(emptyList())
            viewModelScope.launch {
                flow.collect { state.value = it }
            }
            state.asStateFlow()
        }

    // Navigation State
    private val _selectedTab = MutableStateFlow(0) // 0: Studio, 1: Landing Showcase, 2: History, 3: Settings
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    // Credits & Subscription
    private val _userCredits = MutableStateFlow(3)
    val userCredits: StateFlow<Int> = _userCredits.asStateFlow()

    private val _userPlan = MutableStateFlow("Free Trial")
    val userPlan: StateFlow<String> = _userPlan.asStateFlow()

    // Studio Form State
    val sourceLanguages = listOf(
        "English", "Spanish", "Hindi", "French", "German", "Japanese", "Chinese (Mandarin)",
        "Arabic", "Portuguese", "Russian", "Italian", "Korean", "Turkish", "Dutch", "Polish",
        "Swedish", "Vietnamese", "Thai", "Indonesian", "Bengali", "Tamil", "Gujarati"
    )

    val targetLanguages = listOf(
        "Spanish", "Hindi", "French", "German", "Japanese", "Chinese (Mandarin)", "Arabic",
        "Portuguese", "Russian", "Italian", "Korean", "Turkish", "Dutch", "Polish",
        "Swedish", "Vietnamese", "Thai", "Indonesian", "Bengali", "Tamil", "Gujarati",
        "Hebrew", "Greek", "Czech", "Romanian", "Ukrainian", "Filipino", "Urdu"
    )

    val sampleVideos = listOf(
        SampleVideoItem(
            title = "AI & Future of Human Creativity",
            category = "Tech Keynote",
            durationText = "02:15",
            originalLang = "English",
            videoUrlOrSource = "https://youtu.be/sample_ai_keynote",
            thumbnailDesc = "Futuristic AI presentation"
        ),
        SampleVideoItem(
            title = "Authentic Italian Pasta Masterclass",
            category = "Cooking & Lifestyle",
            durationText = "04:30",
            originalLang = "Italian",
            videoUrlOrSource = "https://youtu.be/sample_cooking",
            thumbnailDesc = "Chef preparing fresh pasta"
        ),
        SampleVideoItem(
            title = "Quantum Physics Made Simple for Beginners",
            category = "E-Learning",
            durationText = "03:45",
            originalLang = "English",
            videoUrlOrSource = "https://youtu.be/sample_physics",
            thumbnailDesc = "Digital atoms and chalkboard"
        ),
        SampleVideoItem(
            title = "Tokyo Travel Vlog: Hidden Alleyways & Street Food",
            category = "Travel & Vlog",
            durationText = "05:10",
            originalLang = "Japanese",
            videoUrlOrSource = "https://youtu.be/sample_tokyo_vlog",
            thumbnailDesc = "Neon lights of Tokyo"
        )
    )

    private val _inputVideoUrl = MutableStateFlow("")
    val inputVideoUrl: StateFlow<String> = _inputVideoUrl.asStateFlow()

    fun setInputVideoUrl(url: String) {
        _inputVideoUrl.value = url
    }

    private val _uploadedVideoInfo = MutableStateFlow<UploadedFileInfo?>(null)
    val uploadedVideoInfo: StateFlow<UploadedFileInfo?> = _uploadedVideoInfo.asStateFlow()

    fun setUploadedVideo(fileInfo: UploadedFileInfo?) {
        _uploadedVideoInfo.value = fileInfo
        if (fileInfo != null) {
            _inputVideoUrl.value = fileInfo.fileName
            _selectedSampleVideo.value = null
        }
    }

    fun removeUploadedVideo() {
        _uploadedVideoInfo.value = null
        _inputVideoUrl.value = ""
        if (sampleVideos.isNotEmpty()) {
            _selectedSampleVideo.value = sampleVideos[0]
        }
    }

    private val _selectedSampleVideo = MutableStateFlow<SampleVideoItem?>(sampleVideos[0])
    val selectedSampleVideo: StateFlow<SampleVideoItem?> = _selectedSampleVideo.asStateFlow()

    fun selectSampleVideo(video: SampleVideoItem) {
        _selectedSampleVideo.value = video
        _inputVideoUrl.value = video.videoUrlOrSource
    }

    private val _selectedSourceLang = MutableStateFlow("English")
    val selectedSourceLang: StateFlow<String> = _selectedSourceLang.asStateFlow()

    fun setSourceLang(lang: String) {
        _selectedSourceLang.value = lang
    }

    private val _selectedTargetLang = MutableStateFlow("Spanish")
    val selectedTargetLang: StateFlow<String> = _selectedTargetLang.asStateFlow()

    fun setTargetLang(lang: String) {
        _selectedTargetLang.value = lang
    }

    private val _selectedVoiceStyle = MutableStateFlow("Natural AI (Male)")
    val selectedVoiceStyle: StateFlow<String> = _selectedVoiceStyle.asStateFlow()

    fun setVoiceStyle(style: String) {
        _selectedVoiceStyle.value = style
    }

    // Voice Pitch & Speech Rate Customization Sliders
    private val _voicePitch = MutableStateFlow(1.0f) // Range: 0.5f to 1.5f
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    fun setVoicePitch(pitch: Float) {
        _voicePitch.value = pitch
    }

    private val _voiceSpeechRate = MutableStateFlow(1.0f) // Range: 0.5f to 2.0f
    val voiceSpeechRate: StateFlow<Float> = _voiceSpeechRate.asStateFlow()

    fun setVoiceSpeechRate(rate: Float) {
        _voiceSpeechRate.value = rate
    }

    // Subtitle Customization
    private val _subtitleFontColor = MutableStateFlow("Yellow (#FFEB3B)")
    val subtitleFontColor: StateFlow<String> = _subtitleFontColor.asStateFlow()

    fun setSubtitleFontColor(color: String) {
        _subtitleFontColor.value = color
    }

    private val _subtitleBgStyle = MutableStateFlow("Dark Pill (#80000000)")
    val subtitleBgStyle: StateFlow<String> = _subtitleBgStyle.asStateFlow()

    fun setSubtitleBgStyle(style: String) {
        _subtitleBgStyle.value = style
    }

    // Processing State
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _processingProgress = MutableStateFlow(0f)
    val processingProgress: StateFlow<Float> = _processingProgress.asStateFlow()

    private val _processingStageText = MutableStateFlow("")
    val processingStageText: StateFlow<String> = _processingStageText.asStateFlow()

    private val _activeTranslationResult = MutableStateFlow<TranslationResult?>(null)
    val activeTranslationResult: StateFlow<TranslationResult?> = _activeTranslationResult.asStateFlow()

    // Batch Queue State
    private val _batchQueue = MutableStateFlow<List<BatchVideoItem>>(emptyList())
    val batchQueue: StateFlow<List<BatchVideoItem>> = _batchQueue.asStateFlow()

    private val _isBatchProcessing = MutableStateFlow(false)
    val isBatchProcessing: StateFlow<Boolean> = _isBatchProcessing.asStateFlow()

    private val _currentBatchIndex = MutableStateFlow(0)
    val currentBatchIndex: StateFlow<Int> = _currentBatchIndex.asStateFlow()

    fun addVideoToBatchQueue(fileInfo: UploadedFileInfo) {
        val newItem = BatchVideoItem(
            fileName = fileInfo.fileName,
            fileSizeFormatted = fileInfo.fileSizeFormatted,
            uriString = fileInfo.uriString,
            sourceLang = _selectedSourceLang.value,
            targetLang = _selectedTargetLang.value,
            status = BatchStatus.QUEUED
        )
        _batchQueue.value = _batchQueue.value + newItem
        _statusMessage.value = "Added '${fileInfo.fileName}' to Batch Queue (${_batchQueue.value.size} items)."
    }

    fun addMultipleVideosToBatchQueue(fileInfos: List<UploadedFileInfo>) {
        val newItems = fileInfos.map { file ->
            BatchVideoItem(
                fileName = file.fileName,
                fileSizeFormatted = file.fileSizeFormatted,
                uriString = file.uriString,
                sourceLang = _selectedSourceLang.value,
                targetLang = _selectedTargetLang.value,
                status = BatchStatus.QUEUED
            )
        }
        _batchQueue.value = _batchQueue.value + newItems
        _statusMessage.value = "Added ${newItems.size} videos to Batch Queue (${_batchQueue.value.size} total)."
    }

    fun addSampleVideoToBatchQueue(sample: SampleVideoItem) {
        val newItem = BatchVideoItem(
            fileName = sample.title,
            fileSizeFormatted = "Sample Video",
            uriString = sample.videoUrlOrSource,
            sourceLang = sample.originalLang,
            targetLang = _selectedTargetLang.value,
            status = BatchStatus.QUEUED
        )
        _batchQueue.value = _batchQueue.value + newItem
        _statusMessage.value = "Added '${sample.title}' to Batch Queue."
    }

    fun removeFromBatchQueue(id: String) {
        if (_isBatchProcessing.value) return
        _batchQueue.value = _batchQueue.value.filter { it.id != id }
        _statusMessage.value = "Video removed from batch queue."
    }

    fun clearBatchQueue() {
        if (_isBatchProcessing.value) return
        _batchQueue.value = emptyList()
        _statusMessage.value = "Batch queue cleared."
    }

    fun startBatchTranslation() {
        val queuedItems = _batchQueue.value.filter { it.status == BatchStatus.QUEUED || it.status == BatchStatus.FAILED }
        if (queuedItems.isEmpty()) {
            _statusMessage.value = "No queued videos to process."
            return
        }

        viewModelScope.launch {
            _isBatchProcessing.value = true
            _isProcessing.value = true

            val queueList = _batchQueue.value.toMutableList()

            for (i in queueList.indices) {
                val item = queueList[i]
                if (item.status == BatchStatus.COMPLETED) continue

                _currentBatchIndex.value = i

                // Stage 1
                queueList[i] = queueList[i].copy(
                    status = BatchStatus.PROCESSING,
                    progress = 0.10f,
                    currentStageText = "1/4 Extracting audio stream..."
                )
                _batchQueue.value = queueList.toList()
                _processingProgress.value = 0.10f
                _processingStageText.value = "Batch [${i + 1}/${queueList.size}]: Extracting '${item.fileName}'..."
                delay(600)

                // Stage 2
                queueList[i] = queueList[i].copy(
                    progress = 0.40f,
                    currentStageText = "2/4 AI neural translation to ${item.targetLang}..."
                )
                _batchQueue.value = queueList.toList()
                _processingProgress.value = 0.40f
                _processingStageText.value = "Batch [${i + 1}/${queueList.size}]: Translating to ${item.targetLang}..."
                delay(700)

                // Stage 3
                queueList[i] = queueList[i].copy(
                    progress = 0.70f,
                    currentStageText = "3/4 Synthesizing dubbed audio voice..."
                )
                _batchQueue.value = queueList.toList()
                _processingProgress.value = 0.70f
                _processingStageText.value = "Batch [${i + 1}/${queueList.size}]: Synthesizing dubbed voice..."
                delay(600)

                // Stage 4
                queueList[i] = queueList[i].copy(
                    progress = 0.90f,
                    currentStageText = "4/4 Aligning captions and lip sync..."
                )
                _batchQueue.value = queueList.toList()
                _processingProgress.value = 0.90f
                _processingStageText.value = "Batch [${i + 1}/${queueList.size}]: Generating SRT captions..."
                delay(500)

                // Perform AI translation via Gemini
                val result = GeminiTranslationService.translateVideoContent(
                    videoTitle = item.fileName,
                    sourceLang = item.sourceLang,
                    targetLang = item.targetLang
                )

                _activeTranslationResult.value = result

                queueList[i] = queueList[i].copy(
                    status = BatchStatus.COMPLETED,
                    progress = 1.0f,
                    currentStageText = "Completed",
                    result = result
                )
                _batchQueue.value = queueList.toList()

                // Save translated video to history DB
                val project = TranslationProject(
                    title = item.fileName,
                    sourceLanguage = item.sourceLang,
                    targetLanguage = item.targetLang,
                    videoUrlOrPath = item.uriString ?: item.fileName,
                    originalTranscript = result.sourceText,
                    translatedTranscript = result.translatedText,
                    subtitleSrt = result.subtitleSrt,
                    voiceTone = _selectedVoiceStyle.value,
                    durationSeconds = 120,
                    status = "COMPLETED"
                )
                repository.saveProject(project)

                if (_userCredits.value > 0) {
                    _userCredits.value = _userCredits.value - 1
                }

                delay(500)
            }

            _isBatchProcessing.value = false
            _isProcessing.value = false
            _statusMessage.value = "Batch processing complete! All queued videos translated."
        }
    }

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // Audio Dubbing Playback Simulation
    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    private val _currentOriginalAudio = MutableStateFlow(false) // false: Target language audio, true: Original audio
    val currentOriginalAudio: StateFlow<Boolean> = _currentOriginalAudio.asStateFlow()

    fun toggleAudioPlayback() {
        _isAudioPlaying.value = !_isAudioPlaying.value
    }

    fun toggleAudioSource() {
        _currentOriginalAudio.value = !_currentOriginalAudio.value
    }

    fun startVideoTranslation() {
        val videoTitle = if (_inputVideoUrl.value.isNotBlank()) {
            "Custom URL: " + _inputVideoUrl.value.take(30)
        } else {
            _selectedSampleVideo.value?.title ?: "AI Video Translation Project"
        }

        viewModelScope.launch {
            _isProcessing.value = true
            _processingProgress.value = 0.05f
            _processingStageText.value = "1/4 Extracting audio stream and voice characteristics..."
            delay(600)

            _processingProgress.value = 0.35f
            _processingStageText.value = "2/4 Running Gemini AI neural translation into ${_selectedTargetLang.value}..."
            delay(800)

            _processingProgress.value = 0.65f
            _processingStageText.value = "3/4 Generating voice dubbing & pitch-matched speech synthesis..."
            delay(700)

            _processingProgress.value = 0.88f
            _processingStageText.value = "4/4 Aligning frame-accurate lip-sync & sub-millisecond captions..."
            delay(600)

            val result = GeminiTranslationService.translateVideoContent(
                videoTitle = videoTitle,
                sourceLang = _selectedSourceLang.value,
                targetLang = _selectedTargetLang.value
            )

            _activeTranslationResult.value = result
            _processingProgress.value = 1.0f
            _isProcessing.value = false

            // Save to Room Database
            val project = TranslationProject(
                title = videoTitle,
                sourceLanguage = _selectedSourceLang.value,
                targetLanguage = _selectedTargetLang.value,
                videoUrlOrPath = _inputVideoUrl.value.ifBlank { "Sample Video" },
                originalTranscript = result.sourceText,
                translatedTranscript = result.translatedText,
                subtitleSrt = result.subtitleSrt,
                voiceTone = _selectedVoiceStyle.value,
                durationSeconds = 135,
                status = "COMPLETED"
            )
            repository.saveProject(project)

            if (_userCredits.value > 0) {
                _userCredits.value = _userCredits.value - 1
            }
            _statusMessage.value = "Video translated successfully into ${_selectedTargetLang.value}!"
        }
    }

    fun deleteProject(id: Int) {
        viewModelScope.launch {
            repository.deleteProject(id)
            _statusMessage.value = "Project deleted from history."
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _statusMessage.value = "Translation history cleared."
        }
    }

    // Pricing & Plan Selector
    private val _isYearlyBilling = MutableStateFlow(false)
    val isYearlyBilling: StateFlow<Boolean> = _isYearlyBilling.asStateFlow()

    fun toggleBillingPeriod() {
        _isYearlyBilling.value = !_isYearlyBilling.value
    }

    fun upgradePlan(planName: String) {
        _userPlan.value = planName
        if (planName == "Pro Plan") {
            _userCredits.value = 30
        } else if (planName == "Business Plan") {
            _userCredits.value = 999
        }
        _statusMessage.value = "Upgraded to $planName! Plan features activated."
    }

    // FAQ State
    private val _faqList = MutableStateFlow(
        listOf(
            FaqItem(
                id = 1,
                question = "Is this really free?",
                answer = "Yes! LingoLens Video AI is 100% completely free. There are no pricing plans, no subscriptions, no hidden charges, and no credit card required.",
                isExpanded = true
            ),
            FaqItem(
                id = 2,
                question = "What languages are supported?",
                answer = "We support over 50+ languages including English, Spanish, Japanese, French, German, Mandarin Chinese, Hindi, Arabic, Portuguese, Italian, Korean, and many regional dialects.",
                isExpanded = false
            ),
            FaqItem(
                id = 3,
                question = "Do I need to sign up?",
                answer = "No! You do not need to sign up or create an account. You can start translating, dubbing, and generating subtitles for your videos right away.",
                isExpanded = false
            ),
            FaqItem(
                id = 4,
                question = "How do I export and share my translated video?",
                answer = "Simply tap the 'Export & Share Video Result' button on any completed translation to share your video, script, and subtitles through standard Android system share options (email, messaging apps, drive, etc.).",
                isExpanded = false
            )
        )
    )
    val faqList: StateFlow<List<FaqItem>> = _faqList.asStateFlow()

    private val _faqSearchQuery = MutableStateFlow("")
    val faqSearchQuery: StateFlow<String> = _faqSearchQuery.asStateFlow()

    fun setFaqSearchQuery(query: String) {
        _faqSearchQuery.value = query
    }

    fun toggleFaqExpand(faqId: Int) {
        _faqList.value = _faqList.value.map {
            if (it.id == faqId) it.copy(isExpanded = !it.isExpanded) else it
        }
    }

    // Newsletter State
    private val _newsletterEmail = MutableStateFlow("")
    val newsletterEmail: StateFlow<String> = _newsletterEmail.asStateFlow()

    fun setNewsletterEmail(email: String) {
        _newsletterEmail.value = email
    }

    private val _newsletterSubscribed = MutableStateFlow(false)
    val newsletterSubscribed: StateFlow<Boolean> = _newsletterSubscribed.asStateFlow()

    fun subscribeNewsletter() {
        if (_newsletterEmail.value.isNotBlank() && _newsletterEmail.value.contains("@")) {
            _newsletterSubscribed.value = true
            _statusMessage.value = "Thank you for subscribing to VoxDub AI updates!"
        } else {
            _statusMessage.value = "Please enter a valid email address."
        }
    }

    // Testimonials Data
    val testimonials = listOf(
        TestimonialItem(
            author = "Sarah Jenkins",
            role = "Tech Creator (1.2M Subscribers)",
            avatarInitials = "SJ",
            ratingStars = 5,
            review = "VoxDub AI transformed my YouTube strategy! I localized my keynotes into Spanish and Hindi in minutes, and our international view time quadrupled."
        ),
        TestimonialItem(
            author = "Dr. Marco Rossi",
            role = "E-Learning Course Instructor",
            avatarInitials = "MR",
            ratingStars = 5,
            review = "The AI voice dubbing matches my natural cadence so closely that students in Tokyo and Berlin think I speak Japanese and German natively!"
        ),
        TestimonialItem(
            author = "Elena Rostova",
            role = "Global Marketing Director",
            avatarInitials = "ER",
            ratingStars = 5,
            review = "We released our product launch campaign in 12 languages on the exact same day. The lip-sync quality and auto-subtitles saved us $30,000 in agency costs."
        )
    )
}
