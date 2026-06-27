package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Task
import com.example.data.TaskRepository
import com.example.util.NotificationHelper
import com.example.ui.theme.AppleAccent
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    private val sharedPrefs = application.getSharedPreferences("sehari_hari_ku_prefs", Context.MODE_PRIVATE)

    // UI Configuration States
    private val _isDarkMode = MutableStateFlow(sharedPrefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _accentColor = MutableStateFlow(AppleAccent.fromKey(sharedPrefs.getString("accent_color", "blue") ?: "blue"))
    val accentColor: StateFlow<AppleAccent> = _accentColor.asStateFlow()

    fun updateAccentColor(accent: AppleAccent) {
        _accentColor.value = accent
        sharedPrefs.edit().putString("accent_color", accent.key).apply()
    }

    private val _language = MutableStateFlow(sharedPrefs.getString("language", "id") ?: "id")
    val language: StateFlow<String> = _language.asStateFlow()

    fun updateLanguage(lang: String) {
        _language.value = lang
        sharedPrefs.edit().putString("language", lang).apply()
        
        // Re-initialize chatbot welcome message in selected language
        val welcomeKey = "ai_welcome_text"
        val welcomeText = com.example.util.Localization.getString(welcomeKey, lang)
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome",
                sender = MessageSender.AI,
                text = welcomeText
            )
        )
    }

    private val _userName = MutableStateFlow(sharedPrefs.getString("user_name", "Albert") ?: "Albert")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _dailyTarget = MutableStateFlow(sharedPrefs.getInt("daily_target", 3))
    val dailyTarget: StateFlow<Int> = _dailyTarget.asStateFlow()

    private val _userBio = MutableStateFlow(sharedPrefs.getString("user_bio", "Kunci kesuksesan adalah konsistensi harian!") ?: "Kunci kesuksesan adalah konsistensi harian!")
    val userBio: StateFlow<String> = _userBio.asStateFlow()

    private val _avatarType = MutableStateFlow(sharedPrefs.getString("avatar_type", "default") ?: "default")
    val avatarType: StateFlow<String> = _avatarType.asStateFlow()

    private val _avatarEmoji = MutableStateFlow(sharedPrefs.getString("avatar_emoji", "🤵") ?: "🤵")
    val avatarEmoji: StateFlow<String> = _avatarEmoji.asStateFlow()

    private val _customProfileImageUrl = MutableStateFlow(sharedPrefs.getString("custom_profile_image_url", "") ?: "")
    val customProfileImageUrl: StateFlow<String> = _customProfileImageUrl.asStateFlow()

    // Active Task for Editing (null if creating new)
    private val _editingTask = MutableStateFlow<Task?>(null)
    val editingTask: StateFlow<Task?> = _editingTask.asStateFlow()

    // Prefilled title from Voice dictation on Home
    private val _prefilledTitle = MutableStateFlow("")
    val prefilledTitle: StateFlow<String> = _prefilledTitle.asStateFlow()

    fun setPrefilledTitle(title: String) {
        _prefilledTitle.value = title
    }

    fun clearPrefilledTitle() {
        _prefilledTitle.value = ""
    }

    // Selection States for Home Dashboard
    val searchQuery = MutableStateFlow("")
    val selectedFilter = MutableStateFlow("Hari ini") // "Hari ini", "Besok", "Minggu ini", "Semua"
    val selectedDate = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    val selectedSortOption = MutableStateFlow("manual") // "manual", "creation_desc", "creation_asc", "priority_desc", "priority_asc", "alphabetical_asc", "alphabetical_desc"

    // Confetti flow event (triggers a quick animation)
    private val _confettiTrigger = MutableSharedFlow<Unit>(replay = 0)
    val confettiTrigger: SharedFlow<Unit> = _confettiTrigger.asSharedFlow()

    // Quotes in Indonesian for Apple style Daily Planner
    val quotes = listOf(
        "Mulai hari ini dengan tujuan kecil, selesaikan dengan kepuasan besar.",
        "Satu langkah kecil hari ini adalah awal dari pencapaian besar esok.",
        "Disiplin adalah jembatan antara cita-cita dan pencapaian.",
        "Fokuslah pada progres harian Anda, bukan pada kesempurnaan.",
        "Hari baru adalah lembaran baru. Tuliskan cerita terbaikmu hari ini.",
        "Jangan batasi tantanganmu, tantanglah batasanmu setiap hari.",
        "Setiap tugas yang selesai mendekatkanmu pada impianmu.",
        "Kerja keras mengalahkan bakat ketika bakat tidak bekerja keras.",
        "Kunci produktivitas adalah menyederhanakan apa yang harus dilakukan.",
        "Sehari-hari ku adalah cerminan masa depan ku.",
        "Semangat! Selesaikan tugas pertamamu dan saksikan momentum bekerja."
    )

    // Selected motivational quote of the day
    val dailyQuote: String
        get() {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            return quotes[dayOfYear % quotes.size]
        }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())
        NotificationHelper.createNotificationChannel(application)
    }

    // Main Tasks flow
    val allTasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered tasks flow based on search, date, selected filter, and sorting
    val filteredTasks: StateFlow<List<Task>> = combine(
        allTasks,
        searchQuery,
        selectedFilter,
        selectedDate,
        selectedSortOption
    ) { tasks, query, filter, date, sort ->
        var result = tasks

        // Apply Search
        if (query.isNotEmpty()) {
            result = result.filter { it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
        }

        // Apply Filter
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        val cal = Calendar.getInstance()

        // Besok date
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrowStr = sdf.format(cal.time)

        // Minggu ini range (next 7 days)
        val weekEndCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
        val weekEndStr = sdf.format(weekEndCal.time)

        when (filter) {
            "Hari ini" -> {
                result = result.filter { it.dueDate == todayStr }
            }
            "Besok" -> {
                result = result.filter { it.dueDate == tomorrowStr }
            }
            "Minggu ini" -> {
                result = result.filter { it.dueDate in todayStr..weekEndStr }
            }
            "Kalender" -> {
                result = result.filter { it.dueDate == date }
            }
            "Arsip" -> {
                // Archive view displays completed tasks across all dates
            }
            "Semua" -> {
                // No filters, show all
            }
        }

        // Separate completed tasks from active views to keep the planner clean
        result = if (filter == "Arsip") {
            result.filter { it.isCompleted }
        } else {
            result.filter { !it.isCompleted }
        }

        // Apply Sorting
        val priorityMap = mapOf("Tinggi" to 3, "Sedang" to 2, "Rendah" to 1)
        result = when (sort) {
            "manual" -> result.sortedWith(compareBy<Task> { it.position }.thenBy { it.dueDate }.thenBy { it.dueTime })
            "priority_desc" -> result.sortedByDescending { priorityMap[it.priority] ?: 0 }
            "priority_asc" -> result.sortedBy { priorityMap[it.priority] ?: 0 }
            "alphabetical_asc" -> result.sortedBy { it.title.lowercase() }
            "alphabetical_desc" -> result.sortedByDescending { it.title.lowercase() }
            "creation_asc" -> result.sortedBy { it.createdAt }
            "creation_desc" -> result.sortedByDescending { it.createdAt }
            else -> result.sortedWith(compareBy<Task> { it.position }.thenBy { it.dueDate }.thenBy { it.dueTime })
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calendar task markings (map of Date -> List of Tasks)
    val taskMarkings: StateFlow<Map<String, List<Task>>> = allTasks
        .map { tasks -> tasks.groupBy { it.dueDate } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Day Progress & Stats Flow
    val todayStats = allTasks.map { tasks ->
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val todayTasks = tasks.filter { it.dueDate == todayStr }
        val total = todayTasks.size
        val completed = todayTasks.count { it.isCompleted }
        val remaining = total - completed
        val progress = if (total > 0) (completed.toFloat() / total.toFloat()) else 0f
        
        TodayStats(
            total = total,
            completed = completed,
            remaining = remaining,
            progress = progress
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodayStats())

    // Streak and Achievements calculation
    val streakCount: StateFlow<Int> = allTasks.map { tasks ->
        calculateStreak(tasks)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val achievementBadges: StateFlow<List<AchievementBadge>> = combine(
        allTasks,
        streakCount,
        language
    ) { tasks, streak, lang ->
        val completedTotal = tasks.count { it.isCompleted }
        val badges = mutableListOf<AchievementBadge>()

        // Badge 1: Pemula (Selesaikan 1 tugas)
        badges.add(
            AchievementBadge(
                id = "pemula",
                title = com.example.util.Localization.getString("badge_pemula_title", lang),
                description = com.example.util.Localization.getString("badge_pemula_desc", lang),
                icon = "🎯",
                isUnlocked = completedTotal >= 1
            )
        )

        // Badge 2: Produktif (Selesaikan 5 tugas)
        badges.add(
            AchievementBadge(
                id = "produktif",
                title = com.example.util.Localization.getString("badge_produktif_title", lang),
                description = com.example.util.Localization.getString("badge_produktif_desc", lang),
                icon = "🔥",
                isUnlocked = completedTotal >= 5
            )
        )

        // Badge 3: Master Tugas (Selesaikan 10 tugas)
        badges.add(
            AchievementBadge(
                id = "master",
                title = com.example.util.Localization.getString("badge_master_title", lang),
                description = com.example.util.Localization.getString("badge_master_desc", lang),
                icon = "👑",
                isUnlocked = completedTotal >= 10
            )
        )

        // Badge 4: Pejuang Konsisten (Streak 3 hari)
        badges.add(
            AchievementBadge(
                id = "konsisten",
                title = com.example.util.Localization.getString("badge_konsisten_title", lang),
                description = com.example.util.Localization.getString("badge_konsisten_desc", lang),
                icon = "⚡",
                isUnlocked = streak >= 3
            )
        )

        // Badge 5: Target Sempurna (Selesaikan harian penuh dengan minimal 3 tugas)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val todayTasks = tasks.filter { it.dueDate == todayStr }
        val isTodaySempurna = todayTasks.isNotEmpty() && todayTasks.all { it.isCompleted } && todayTasks.size >= 3
        badges.add(
            AchievementBadge(
                id = "sempurna",
                title = com.example.util.Localization.getString("badge_sempurna_title", lang),
                description = com.example.util.Localization.getString("badge_sempurna_desc", lang),
                icon = "🎉",
                isUnlocked = isTodaySempurna
            )
        )

        badges
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Database Actions
    fun insertTask(
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDate: String,
        dueTime: String
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                category = category,
                priority = priority,
                dueDate = dueDate,
                dueTime = dueTime
            )
            val newId = repository.insertTask(task)
            NotificationHelper.scheduleReminder(getApplication(), task.copy(id = newId.toInt()))
        }
    }

    fun updateTasksPositions(reorderedTasks: List<Task>) {
        viewModelScope.launch {
            val updatedTasks = reorderedTasks.mapIndexed { index, task ->
                task.copy(position = index)
            }
            repository.updateTasks(updatedTasks)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
            if (task.isCompleted) {
                NotificationHelper.cancelReminder(getApplication(), task.id)
                _confettiTrigger.emit(Unit)
            } else {
                NotificationHelper.scheduleReminder(getApplication(), task)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            NotificationHelper.cancelReminder(getApplication(), task.id)
            repository.deleteTask(task)
        }
    }

    fun startEditingTask(task: Task) {
        _editingTask.value = task
    }

    fun stopEditingTask() {
        _editingTask.value = null
    }

    fun saveEditedTask(
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDate: String,
        dueTime: String
    ) {
        val current = _editingTask.value ?: return
        viewModelScope.launch {
            val updatedTask = current.copy(
                title = title,
                description = description,
                category = category,
                priority = priority,
                dueDate = dueDate,
                dueTime = dueTime
            )
            repository.updateTask(updatedTask)
            NotificationHelper.scheduleReminder(getApplication(), updatedTask)
            _editingTask.value = null
        }
    }

    // Toggle Task Completed
    fun toggleTaskCompleted(task: Task) {
        updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    // Settings Updates
    fun toggleDarkMode() {
        val nextMode = !_isDarkMode.value
        _isDarkMode.value = nextMode
        sharedPrefs.edit().putBoolean("dark_mode", nextMode).apply()
    }

    fun updateUserName(name: String) {
        _userName.value = name
        sharedPrefs.edit().putString("user_name", name).apply()
    }

    fun updateDailyTarget(target: Int) {
        _dailyTarget.value = target
        sharedPrefs.edit().putInt("daily_target", target).apply()
    }

    fun updateUserBio(bio: String) {
        _userBio.value = bio
        sharedPrefs.edit().putString("user_bio", bio).apply()
    }

    fun updateAvatarType(type: String) {
        _avatarType.value = type
        sharedPrefs.edit().putString("avatar_type", type).apply()
    }

    fun updateAvatarEmoji(emoji: String) {
        _avatarEmoji.value = emoji
        sharedPrefs.edit().putString("avatar_emoji", emoji).apply()
    }

    fun updateCustomProfileImageUrl(url: String) {
        _customProfileImageUrl.value = url
        sharedPrefs.edit().putString("custom_profile_image_url", url).apply()
    }

    fun updateProfile(name: String, bio: String, avatarType: String, avatarEmoji: String, customUrl: String) {
        _userName.value = name
        _userBio.value = bio
        _avatarType.value = avatarType
        _avatarEmoji.value = avatarEmoji
        _customProfileImageUrl.value = customUrl
        
        sharedPrefs.edit()
            .putString("user_name", name)
            .putString("user_bio", bio)
            .putString("avatar_type", avatarType)
            .putString("avatar_emoji", avatarEmoji)
            .putString("custom_profile_image_url", customUrl)
            .apply()
    }

    // Streak calculation helper
    private fun calculateStreak(tasks: List<Task>): Int {
        val completedDates = tasks.filter { it.isCompleted }
            .map { it.dueDate }
            .distinct()
            .sorted()
        if (completedDates.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        
        val today = Calendar.getInstance()
        try {
            today.time = sdf.parse(todayStr) ?: Date()
        } catch (e: Exception) {
            return 0
        }

        val yesterday = Calendar.getInstance().apply {
            time = today.time
            add(Calendar.DAY_OF_YEAR, -1)
        }
        
        val containsToday = completedDates.contains(todayStr)
        val yesterdayStr = sdf.format(yesterday.time)
        val containsYesterday = completedDates.contains(yesterdayStr)
        
        if (!containsToday && !containsYesterday) {
            return 0
        }
        
        var streak = 0
        val checkCal = Calendar.getInstance().apply {
            time = if (containsToday) today.time else yesterday.time
        }
        
        while (true) {
            val checkStr = sdf.format(checkCal.time)
            if (completedDates.contains(checkStr)) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    // --- Gemini AI Assistant States & Operations ---

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                sender = MessageSender.AI,
                text = com.example.util.Localization.getString("ai_welcome_text", sharedPrefs.getString("language", "id") ?: "id")
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _isHighThinking = MutableStateFlow(false)
    val isHighThinking: StateFlow<Boolean> = _isHighThinking.asStateFlow()

    private val _isAnalyzingImage = MutableStateFlow(false)
    val isAnalyzingImage: StateFlow<Boolean> = _isAnalyzingImage.asStateFlow()

    private val _isTranscribingAudio = MutableStateFlow(false)
    val isTranscribingAudio: StateFlow<Boolean> = _isTranscribingAudio.asStateFlow()

    fun toggleHighThinking() {
        _isHighThinking.value = !_isHighThinking.value
    }

    fun clearChat() {
        val lang = _language.value
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome",
                sender = MessageSender.AI,
                text = com.example.util.Localization.getString("ai_clear_message", lang)
            )
        )
    }

    fun addSystemMessage(text: String) {
        val newMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.SYSTEM,
            text = text
        )
        _chatMessages.value = _chatMessages.value + newMsg
    }

    fun sendMessageToAi(userText: String) {
        if (userText.trim().isEmpty()) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = MessageSender.USER,
            text = userText
        )
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _chatLoading.value = true
            
            // Build the conversation history in Gemini API format
            val apiContents = mutableListOf<com.example.data.api.GeminiContent>()

            // Inject the system instruction that defines the AI's role and displays the user's tasks
            val taskListContext = allTasks.value.joinToString("\n") {
                "- ${it.title} [Catatan: ${it.description}, Kategori: ${it.category}, Prioritas: ${it.priority}, Tenggat: ${it.dueDate} ${it.dueTime}, Selesai: ${it.isCompleted}]"
            }
            val baseSystemInstruction = """
                Anda adalah Asisten AI Sehari Hari Ku, asisten produktivitas pribadi premium yang dirancang dengan filosofi desain Apple: minimalis, ramah, dan sangat efisien.
                
                Tugas utama Anda:
                1. Membantu pengguna mengelola, menjadwalkan, membagi tugas rumit menjadi sub-tugas kecil, dan memotivasi mereka secara hangat dalam Bahasa Indonesia.
                2. Menjawab pertanyaan pengguna dengan gaya yang ringkas, elegan, dan penuh empati.
                3. Selalu sadar akan daftar tugas nyata pengguna saat ini (terlampir di bawah). Jika mereka menanyakan tentang tugas mereka, menganalisis beban kerja, atau meminta saran jadwal, gunakan data ini secara langsung!
                
                Daftar Tugas Pengguna Saat Ini:
                ${if (taskListContext.isEmpty()) "(Belum ada tugas dibuat)" else taskListContext}
                
                Berikan respon yang rapi dan terstruktur menggunakan markdown yang estetik jika perlu.
            """.trimIndent()

            _chatMessages.value.forEach { msg ->
                if (msg.id == "welcome") return@forEach // Skip initial welcome string to keep token count clean
                val roleName = when (msg.sender) {
                    MessageSender.USER -> "user"
                    else -> "model"
                }
                apiContents.add(
                    com.example.data.api.GeminiContent(
                        role = roleName,
                        parts = listOf(com.example.data.api.GeminiPart(text = msg.text))
                    )
                )
            }

            // Call API
            val aiResponse = com.example.data.api.GeminiClient.generateContent(
                contents = apiContents,
                useProModel = _isHighThinking.value, // If High Thinking is active, use the premium gemini-3.1-pro-preview model
                enableHighThinking = _isHighThinking.value,
                systemInstruction = baseSystemInstruction
            )

            val aiMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = MessageSender.AI,
                text = aiResponse
            )
            _chatMessages.value = _chatMessages.value + aiMsg
            _chatLoading.value = false
        }
    }

    fun analyzeTaskImage(base64Image: String, prompt: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _isAnalyzingImage.value = true
            
            val content = com.example.data.api.GeminiContent(
                parts = listOf(
                    com.example.data.api.GeminiPart(text = prompt),
                    com.example.data.api.GeminiPart(
                        inlineData = com.example.data.api.GeminiInlineData(
                            mimeType = "image/jpeg",
                            data = base64Image
                        )
                    )
                )
            )

            // Analysis uses gemini-3.1-pro-preview per the requirements
            val aiResponse = com.example.data.api.GeminiClient.generateContent(
                contents = listOf(content),
                useProModel = true,
                enableHighThinking = _isHighThinking.value,
                systemInstruction = "Anda adalah penganalisis gambar produktivitas Sehari Hari Ku. Bantu pengguna membaca catatan, papan tulis, buku, atau tugas secara akurat dalam Bahasa Indonesia."
            )

            _isAnalyzingImage.value = false
            onComplete(aiResponse)
        }
    }

    fun transcribeVoiceRecording(base64Audio: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _isTranscribingAudio.value = true

            val content = com.example.data.api.GeminiContent(
                parts = listOf(
                    com.example.data.api.GeminiPart(text = "Tolong transkripsikan rekaman suara ini secara akurat ke dalam Bahasa Indonesia yang bersih. Kembalikan HANYA hasil transkripsi, jangan menambahkan kalimat pendahuluan, tanda petik, atau penutup apapun."),
                    com.example.data.api.GeminiPart(
                        inlineData = com.example.data.api.GeminiInlineData(
                            mimeType = "audio/mp4",
                            data = base64Audio
                        )
                    )
                )
            )

            // Transcription uses gemini-3.5-flash as mandated for fast/accurate transcription
            val aiResponse = com.example.data.api.GeminiClient.generateContent(
                contents = listOf(content),
                useProModel = false,
                systemInstruction = "Anda adalah ahli transkripsi suara yang sangat akurat. Tulis ulang kata demi kata dengan ejaan bahasa Indonesia yang benar."
            )

            _isTranscribingAudio.value = false
            onComplete(aiResponse)
        }
    }
}

// Data Classes
data class TodayStats(
    val total: Int = 0,
    val completed: Int = 0,
    val remaining: Int = 0,
    val progress: Float = 0f
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean
)

// Gemini Chat Models
data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, AI, SYSTEM
}

