package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.AiMode
import com.example.data.ai.configureAppCheck
import com.example.data.content.LocalAppStrings
import com.example.data.content.MultilingualRepository
import com.example.data.content.TopicRepository
import com.example.ui.screens.AboutAndPrivacyScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CategoriesTopicsScreen
import com.example.ui.screens.CompetitionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DebateArenaScreen
import com.example.ui.screens.DiscussionPrepAndSpeechScreen
import com.example.ui.screens.FactsAndInitiativesScreen
import com.example.ui.screens.IdeasScreen
import com.example.ui.screens.IntelligentSearchScreen
import com.example.ui.screens.LanguageSettingsScreen
import com.example.ui.screens.LiveGdScreen
import com.example.ui.screens.NotesBookmarksScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.theme.ViksitBharatTheme
import com.example.utils.ConsentAudioRecorder
import com.example.utils.TtsManager
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // CRITICAL: Initialize Firebase App Check first before any Firebase or ViewModel call
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            ViksitBharatApp()
        }
    }
}

private data class NavDestination(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun ViksitBharatApp(
    appViewModel: AppViewModel = viewModel(),
    aiViewModel: AiAssistantViewModel = viewModel()
) {
    val context = LocalContext.current
    val ttsManager = remember(context) { TtsManager(context.applicationContext) }
    val audioRecorder = remember(context) { ConsentAudioRecorder(context.applicationContext) }

    DisposableEffect(Unit) {
        onDispose {
            ttsManager.shutdown()
            audioRecorder.stopPlayback()
            audioRecorder.stopRecording()
        }
    }

    // Observe optional Google Sign-In state without blocking offline usage
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
    DisposableEffect(Unit) {
        val auth = try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
        currentUser = auth?.currentUser
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    val preferences by appViewModel.preferences.collectAsStateWithLifecycle()
    val currentScreen by appViewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedCategoryId by appViewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val selectedTopic by appViewModel.selectedTopic.collectAsStateWithLifecycle()
    val customTopicQuery by appViewModel.customTopicQuery.collectAsStateWithLifecycle()
    val initialFactsTab by appViewModel.initialFactsTab.collectAsStateWithLifecycle()
    val snackbarMessage by appViewModel.snackbarMessage.collectAsStateWithLifecycle()

    val notes by appViewModel.notes.collectAsStateWithLifecycle()
    val ideas by appViewModel.ideas.collectAsStateWithLifecycle()
    val gdSessions by appViewModel.gdSessions.collectAsStateWithLifecycle()
    val competitions by appViewModel.competitions.collectAsStateWithLifecycle()
    val quizAttempts by appViewModel.quizAttempts.collectAsStateWithLifecycle()
    val languagePacks by appViewModel.languagePacks.collectAsStateWithLifecycle()

    val currentLanguage = remember(preferences.languageCode) {
        MultilingualRepository.findLanguage(preferences.languageCode)
    }
    val appStrings = remember(preferences.languageCode) {
        MultilingualRepository.stringsFor(preferences.languageCode)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            appViewModel.clearMessage()
        }
    }

    val navItems = remember(appStrings) {
        listOf(
            NavDestination(AppScreen.DASHBOARD, appStrings.navHome, Icons.Default.Home, "nav_home"),
            NavDestination(AppScreen.CATEGORIES, appStrings.navTopics, Icons.Default.Forum, "nav_topics"),
            NavDestination(AppScreen.LIVE_GD, appStrings.navDiscuss, Icons.Default.Groups, "nav_discuss"),
            NavDestination(AppScreen.AI_ASSISTANT, appStrings.navAi, Icons.Default.AutoAwesome, "nav_ai"),
            NavDestination(AppScreen.LANGUAGE_SETTINGS, appStrings.navMore, Icons.Default.Tune, "nav_settings")
        )
    }

    val showPrimaryNav = currentScreen in setOf(
        AppScreen.DASHBOARD,
        AppScreen.CATEGORIES,
        AppScreen.LIVE_GD,
        AppScreen.AI_ASSISTANT,
        AppScreen.LANGUAGE_SETTINGS
    )

    ViksitBharatTheme(
        darkThemeMode = preferences.darkThemeMode,
        fontScale = preferences.fontScale,
        isRtl = currentLanguage.isRtl
    ) {
        CompositionLocalProvider(LocalAppStrings provides appStrings) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                val screenContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    Box(modifier = contentModifier.fillMaxSize()) {
                        when (currentScreen) {
                            AppScreen.DASHBOARD -> DashboardScreen(
                                languageCode = preferences.languageCode,
                                bilingualEnabled = preferences.bilingualEnabled,
                                secondaryLanguageCode = preferences.secondaryLanguageCode,
                                savedNotesCount = notes.size,
                                savedIdeasCount = ideas.size,
                                onNavigate = { appViewModel.navigateTo(it) },
                                onOpenTopic = { appViewModel.openTopic(it) },
                                onOpenFactsTab = { appViewModel.openFactsOrInitiatives(it) }
                            )

                            AppScreen.CATEGORIES -> CategoriesTopicsScreen(
                                initialCategoryId = selectedCategoryId,
                                onBack = { appViewModel.navigateBack() },
                                onSelectTopic = { appViewModel.openTopic(it) },
                                onOpenSearch = { appViewModel.navigateTo(AppScreen.SEARCH) }
                            )

                            AppScreen.SEARCH -> IntelligentSearchScreen(
                                onBack = { appViewModel.navigateBack() },
                                onSelectTopic = { appViewModel.openTopic(it) },
                                onOpenCustomTopic = { appViewModel.openCustomTopic(it) }
                            )

                            AppScreen.TOPIC_DETAIL -> {
                                val dossier = remember(selectedTopic, customTopicQuery) {
                                    when {
                                        !customTopicQuery.isNullOrBlank() ->
                                            TopicRepository.buildCustomDossier(customTopicQuery!!)
                                        selectedTopic != null ->
                                            TopicRepository.buildDossier(selectedTopic!!)
                                        else ->
                                            TopicRepository.buildDossier(TopicRepository.allTopics.first())
                                    }
                                }
                                val isBookmarked = remember(notes, dossier.topicId) {
                                    notes.any { it.topicId == dossier.topicId && it.bookmarked }
                                }
                                TopicDetailScreen(
                                    dossier = dossier,
                                    isBookmarked = isBookmarked,
                                    distractionFree = preferences.distractionFreeReading,
                                    languageCode = preferences.languageCode,
                                    onToggleDistractionFree = {
                                        appViewModel.setDistractionFree(!preferences.distractionFreeReading)
                                    },
                                    onToggleBookmark = {
                                        appViewModel.toggleBookmarkTopic(
                                            title = dossier.title,
                                            topicId = dossier.topicId,
                                            categoryName = dossier.categoryName
                                        )
                                    },
                                    onSaveNote = { appViewModel.saveNote(it) },
                                    onSpeakText = { text -> ttsManager.speak(text, preferences.languageCode) },
                                    onOpenSpeechPrep = { appViewModel.openPrepForTopic(selectedTopic) },
                                    onAskAi = {
                                        aiViewModel.selectMode(AiMode.TOPIC_BRIEF)
                                        appViewModel.navigateTo(AppScreen.AI_ASSISTANT)
                                    },
                                    onBack = {
                                        ttsManager.stop()
                                        appViewModel.navigateBack()
                                    }
                                )
                            }

                            AppScreen.PREP_SPEECH -> DiscussionPrepAndSpeechScreen(
                                initialTopic = selectedTopic,
                                onSpeakText = { text -> ttsManager.speak(text, preferences.languageCode) },
                                onStopTts = { ttsManager.stop() },
                                onBack = {
                                    ttsManager.stop()
                                    appViewModel.navigateBack()
                                }
                            )

                            AppScreen.DEBATE_ARENA -> DebateArenaScreen(
                                initialTopic = selectedTopic,
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.LIVE_GD -> LiveGdScreen(
                                initialTopic = selectedTopic,
                                savedSessions = gdSessions,
                                currentUser = currentUser,
                                audioRecorder = audioRecorder,
                                onSaveSession = { appViewModel.saveGdSession(it) },
                                onDeleteSession = { appViewModel.deleteGdSession(it) },
                                onShowMessage = { appViewModel.showMessage(it) },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.COMPETITION -> CompetitionScreen(
                                savedCompetitions = competitions,
                                onSaveCompetition = { appViewModel.saveCompetition(it) },
                                onDeleteCompetition = { appViewModel.deleteCompetition(it) },
                                onShowMessage = { appViewModel.showMessage(it) },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.AI_ASSISTANT -> AiAssistantScreen(
                                aiViewModel = aiViewModel,
                                languageCode = preferences.languageCode,
                                ttsManager = ttsManager,
                                onShowMessage = { appViewModel.showMessage(it) },
                                onBack = {
                                    ttsManager.stop()
                                    appViewModel.navigateBack()
                                }
                            )

                            AppScreen.FACTS_INITIATIVES -> FactsAndInitiativesScreen(
                                initialTab = initialFactsTab,
                                languageCode = preferences.languageCode,
                                ttsManager = ttsManager,
                                onBack = {
                                    ttsManager.stop()
                                    appViewModel.navigateBack()
                                }
                            )

                            AppScreen.QUIZ -> QuizScreen(
                                quizAttempts = quizAttempts,
                                onRecordAttempt = { appViewModel.recordQuizAttempt(it) },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.IDEAS -> IdeasScreen(
                                savedIdeas = ideas,
                                onSaveIdea = { appViewModel.saveIdea(it) },
                                onDeleteIdea = { appViewModel.deleteIdea(it) },
                                onOpenAiForIdea = {
                                    aiViewModel.selectMode(AiMode.IDEA_GENERATOR)
                                    appViewModel.navigateTo(AppScreen.AI_ASSISTANT)
                                },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.NOTES -> NotesBookmarksScreen(
                                notes = notes,
                                ideas = ideas,
                                currentUser = currentUser,
                                onSaveNote = { appViewModel.saveNote(it) },
                                onDeleteNote = { appViewModel.deleteNote(it) },
                                onShowMessage = { appViewModel.showMessage(it) },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.LANGUAGE_SETTINGS -> LanguageSettingsScreen(
                                preferences = preferences,
                                languagePacks = languagePacks,
                                localRepo = appViewModel.localRepo,
                                audioRecorder = audioRecorder,
                                onSetLanguage = { appViewModel.setLanguage(it) },
                                onSetSecondaryLanguage = { appViewModel.setSecondaryLanguage(it) },
                                onSetBilingual = { appViewModel.setBilingual(it) },
                                onSetThemeMode = { appViewModel.setThemeMode(it) },
                                onSetFontScale = { appViewModel.setFontScale(it) },
                                onSetDistractionFree = { appViewModel.setDistractionFree(it) },
                                onToggleLanguagePack = { code, dl, kb ->
                                    appViewModel.toggleLanguagePack(code, dl, kb)
                                },
                                onClearAllLocalData = { appViewModel.clearAllLocalData() },
                                onShowMessage = { appViewModel.showMessage(it) },
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.ABOUT -> AboutAndPrivacyScreen(
                                initialTab = 0,
                                onBack = { appViewModel.navigateBack() }
                            )

                            AppScreen.PRIVACY_GUIDE -> AboutAndPrivacyScreen(
                                initialTab = 2,
                                onBack = { appViewModel.navigateBack() }
                            )
                        }
                    }
                }

                if (isWideScreen && showPrimaryNav) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                navItems.forEach { dest ->
                                    NavigationRailItem(
                                        selected = currentScreen == dest.screen,
                                        onClick = { appViewModel.navigateTo(dest.screen) },
                                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                            screenContent(Modifier.weight(1f))
                        }
                    }
                } else {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (showPrimaryNav) {
                                NavigationBar {
                                    navItems.forEach { dest ->
                                        NavigationBarItem(
                                            selected = currentScreen == dest.screen,
                                            onClick = { appViewModel.navigateTo(dest.screen) },
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label) },
                                            modifier = Modifier.testTag(dest.tag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        screenContent(Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
