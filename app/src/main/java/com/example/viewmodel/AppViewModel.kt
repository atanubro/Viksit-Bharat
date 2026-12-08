package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudNote
import com.example.data.cloud.CloudSyncRepository
import com.example.data.cloud.DiscussionRoom
import com.example.data.cloud.RoomMessage
import com.example.data.content.DiscussionTopic
import com.example.data.content.TopicRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CompetitionEntity
import com.example.data.local.IdeaProposalEntity
import com.example.data.local.LanguagePackEntity
import com.example.data.local.LiveGdSessionEntity
import com.example.data.local.LocalRepository
import com.example.data.local.NoteEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.UserPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    DASHBOARD,
    ABOUT,
    CATEGORIES,
    TOPIC_DETAIL,
    SEARCH,
    PREP_SPEECH,
    DEBATE_ARENA,
    LIVE_GD,
    COMPETITION,
    AI_ASSISTANT,
    FACTS_INITIATIVES,
    QUIZ,
    IDEAS,
    NOTES,
    LANGUAGE_SETTINGS,
    PRIVACY_GUIDE
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val localRepo = LocalRepository(db)
    val prefsManager = PreferencesManager(application)

    val preferences: StateFlow<UserPreferences> = prefsManager.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val notes: StateFlow<List<NoteEntity>> = localRepo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ideas: StateFlow<List<IdeaProposalEntity>> = localRepo.ideas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gdSessions: StateFlow<List<LiveGdSessionEntity>> = localRepo.gdSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val competitions: StateFlow<List<CompetitionEntity>> = localRepo.competitions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = localRepo.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val languagePacks: StateFlow<List<LanguagePackEntity>> = localRepo.languagePacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _screenStack = MutableStateFlow(listOf(AppScreen.DASHBOARD))
    val currentScreen: StateFlow<AppScreen> = _screenStack
        .map { it.lastOrNull() ?: AppScreen.DASHBOARD }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppScreen.DASHBOARD)

    private val _selectedCategoryId = MutableStateFlow(1)
    val selectedCategoryId: StateFlow<Int> = _selectedCategoryId.asStateFlow()

    private val _selectedTopic = MutableStateFlow<DiscussionTopic?>(TopicRepository.allTopics.first())
    val selectedTopic: StateFlow<DiscussionTopic?> = _selectedTopic.asStateFlow()

    private val _customTopicQuery = MutableStateFlow<String?>(null)
    val customTopicQuery: StateFlow<String?> = _customTopicQuery.asStateFlow()

    private val _initialFactsTab = MutableStateFlow(0) // 0 = Facts, 1 = Initiatives
    val initialFactsTab: StateFlow<Int> = _initialFactsTab.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        val current = _screenStack.value
        if (current.lastOrNull() == screen) return
        _screenStack.value = if (screen == AppScreen.DASHBOARD) listOf(AppScreen.DASHBOARD) else current + screen
    }

    fun navigateBack(): Boolean {
        val current = _screenStack.value
        return if (current.size > 1) {
            _screenStack.value = current.dropLast(1)
            true
        } else {
            false
        }
    }

    fun openCategory(categoryId: Int) {
        _selectedCategoryId.value = categoryId
        navigateTo(AppScreen.CATEGORIES)
    }

    fun openTopic(topic: DiscussionTopic) {
        _selectedTopic.value = topic
        _customTopicQuery.value = null
        navigateTo(AppScreen.TOPIC_DETAIL)
    }

    fun openCustomTopic(customTitle: String) {
        _selectedTopic.value = null
        _customTopicQuery.value = customTitle.trim()
        navigateTo(AppScreen.TOPIC_DETAIL)
    }

    fun openPrepForTopic(topic: DiscussionTopic?) {
        if (topic != null) {
            _selectedTopic.value = topic
            _customTopicQuery.value = null
        }
        navigateTo(AppScreen.PREP_SPEECH)
    }

    fun openFactsOrInitiatives(tabIndex: Int) {
        _initialFactsTab.value = tabIndex
        navigateTo(AppScreen.FACTS_INITIATIVES)
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    // Preferences actions
    fun setLanguage(code: String) = viewModelScope.launch { prefsManager.setLanguage(code) }
    fun setSecondaryLanguage(code: String) = viewModelScope.launch { prefsManager.setSecondaryLanguage(code) }
    fun setBilingual(enabled: Boolean) = viewModelScope.launch { prefsManager.setBilingualEnabled(enabled) }
    fun setThemeMode(mode: Int) = viewModelScope.launch { prefsManager.setDarkThemeMode(mode) }
    fun setFontScale(scale: Float) = viewModelScope.launch { prefsManager.setFontScale(scale) }
    fun setDistractionFree(enabled: Boolean) = viewModelScope.launch { prefsManager.setDistractionFreeReading(enabled) }

    // Local Room persistence actions
    fun saveNote(note: NoteEntity) = viewModelScope.launch {
        localRepo.saveNote(note)
        showMessage("Note saved offline.")
    }

    fun toggleBookmarkTopic(title: String, topicId: String, categoryName: String) = viewModelScope.launch {
        val existing = notes.value.firstOrNull { it.topicId == topicId && it.bookmarked }
        if (existing != null) {
            localRepo.deleteNote(existing.id)
            showMessage("Removed bookmark.")
        } else {
            localRepo.saveNote(
                NoteEntity(
                    id = "bm_${topicId}_${System.currentTimeMillis()}",
                    title = title,
                    content = "Bookmarked topic under $categoryName for Viksit Bharat 2047 preparation.",
                    topicId = topicId,
                    categoryName = categoryName,
                    bookmarked = true
                )
            )
            showMessage("Topic bookmarked offline.")
        }
    }

    fun deleteNote(id: String) = viewModelScope.launch { localRepo.deleteNote(id) }

    fun saveIdea(idea: IdeaProposalEntity) = viewModelScope.launch {
        localRepo.saveIdea(idea)
        showMessage("Innovation proposal saved offline.")
    }

    fun deleteIdea(id: String) = viewModelScope.launch { localRepo.deleteIdea(id) }

    fun saveGdSession(session: LiveGdSessionEntity) = viewModelScope.launch {
        localRepo.saveGdSession(session)
        showMessage("Live GD session saved.")
    }

    fun deleteGdSession(id: String) = viewModelScope.launch { localRepo.deleteGdSession(id) }

    fun saveCompetition(comp: CompetitionEntity) = viewModelScope.launch {
        localRepo.saveCompetition(comp)
        showMessage("Competition scorecard saved.")
    }

    fun deleteCompetition(id: String) = viewModelScope.launch { localRepo.deleteCompetition(id) }

    fun recordQuizAttempt(attempt: QuizAttemptEntity) = viewModelScope.launch {
        localRepo.recordQuizAttempt(attempt)
    }

    fun toggleLanguagePack(code: String, downloaded: Boolean, sizeKb: Int) = viewModelScope.launch {
        localRepo.setLanguagePackDownloaded(code, downloaded, sizeKb)
        showMessage(if (downloaded) "Offline language pack enabled." else "Language pack removed.")
    }

    fun clearAllLocalData() = viewModelScope.launch {
        localRepo.clearAllUserData()
        showMessage("All local notes, ideas, sessions, and quiz records deleted.")
    }
}

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudRoomViewModel(
    private val cloudRepo: CloudSyncRepository
) : ViewModel() {

    val roomsState: StateFlow<CloudUiState<List<DiscussionRoom>>> = cloudRepo.observeMyRooms()
        .map<List<DiscussionRoom>, CloudUiState<List<DiscussionRoom>>> { CloudUiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            emit(CloudUiState.Error(root.message ?: "Unable to load online rooms"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val cloudNotesState: StateFlow<CloudUiState<List<CloudNote>>> = cloudRepo.observeCloudNotes()
        .map<List<CloudNote>, CloudUiState<List<CloudNote>>> { CloudUiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            emit(CloudUiState.Error(root.message ?: "Unable to observe cloud notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomMessages: StateFlow<CloudUiState<List<RoomMessage>>> = _activeRoomId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) {
                flowOf(CloudUiState.Success(emptyList()))
            } else {
                cloudRepo.observeRoomMessages(roomId)
                    .map<List<RoomMessage>, CloudUiState<List<RoomMessage>>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val fsErr = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        emit(CloudUiState.Error(root.message ?: "Unable to load room messages"))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Success(emptyList()))

    private val _statusFeedback = MutableStateFlow<String?>(null)
    val statusFeedback: StateFlow<String?> = _statusFeedback.asStateFlow()

    fun selectRoom(roomId: String?) {
        _activeRoomId.value = roomId
    }

    fun clearFeedback() {
        _statusFeedback.value = null
    }

    fun createRoom(topicTitle: String, categoryName: String, moderatorName: String, durationMinutes: Int) {
        viewModelScope.launch {
            val res = cloudRepo.createOnlineRoom(topicTitle, categoryName, moderatorName, durationMinutes)
            res.onSuccess { code ->
                _activeRoomId.value = code
                _statusFeedback.value = "Online room created! Share code: $code"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Failed to create room."
            }
        }
    }

    fun joinRoom(code: String) {
        viewModelScope.launch {
            val res = cloudRepo.joinOnlineRoom(code)
            res.onSuccess { room ->
                _activeRoomId.value = room.id
                _statusFeedback.value = "Joined room ${room.roomCode}"
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Could not join room."
            }
        }
    }

    fun postMessage(room: DiscussionRoom, authorName: String, stance: String, body: String) {
        viewModelScope.launch {
            val res = cloudRepo.postRoomMessage(room, authorName, stance, body)
            res.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Failed to send message."
            }
        }
    }

    fun endRoom(roomId: String, summary: String) {
        viewModelScope.launch {
            val res = cloudRepo.endOnlineRoom(roomId, summary)
            res.onSuccess {
                _statusFeedback.value = "Room ended and summary locked."
            }.onFailure { err ->
                _statusFeedback.value = err.localizedMessage ?: "Could not end room."
            }
        }
    }

    fun syncNotesAndIdeas(notes: List<NoteEntity>, ideas: List<IdeaProposalEntity>) {
        viewModelScope.launch {
            var synced = 0
            var failures = 0
            notes.forEach { n ->
                if (cloudRepo.syncNoteToCloud(n).isSuccess) synced++ else failures++
            }
            ideas.forEach { i ->
                if (cloudRepo.syncIdeaToCloud(i).isSuccess) synced++ else failures++
            }
            _statusFeedback.value = if (failures == 0) {
                "Cloud sync complete ($synced items backed up)."
            } else {
                "Synced $synced items; $failures failed."
            }
        }
    }
}
