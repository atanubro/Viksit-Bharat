package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cloud.CloudSyncRepository
import com.example.data.cloud.DiscussionRoom
import com.example.data.cloud.GoogleSignInButton
import com.example.data.cloud.signOutGoogle
import com.example.data.content.DiscussionTopic
import com.example.data.content.TopicRepository
import com.example.data.local.LiveGdSessionEntity
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.TricolourAccentBar
import com.example.ui.components.ViksitTopBar
import com.example.utils.ConsentAudioRecorder
import com.example.viewmodel.CloudRoomViewModel
import com.example.viewmodel.CloudUiState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun LiveGdScreen(
    initialTopic: DiscussionTopic?,
    savedSessions: List<LiveGdSessionEntity>,
    currentUser: FirebaseUser?,
    audioRecorder: ConsentAudioRecorder,
    onSaveSession: (LiveGdSessionEntity) -> Unit,
    onDeleteSession: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "Live Group Discussion",
                    subtitle = "Offline Local Moderator & Online Rooms",
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Offline Local GD") },
                    modifier = Modifier.testTag("tab_live_gd_offline")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Online Rooms") },
                    modifier = Modifier.testTag("tab_live_gd_online")
                )
            }

            if (selectedTab == 0) {
                OfflineLocalGdPane(
                    initialTopic = initialTopic,
                    savedSessions = savedSessions,
                    audioRecorder = audioRecorder,
                    onSaveSession = onSaveSession,
                    onDeleteSession = onDeleteSession,
                    onShowMessage = onShowMessage
                )
            } else {
                OnlineRoomsPane(
                    initialTopic = initialTopic,
                    currentUser = currentUser,
                    onShowMessage = onShowMessage
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfflineLocalGdPane(
    initialTopic: DiscussionTopic?,
    savedSessions: List<LiveGdSessionEntity>,
    audioRecorder: ConsentAudioRecorder,
    onSaveSession: (LiveGdSessionEntity) -> Unit,
    onDeleteSession: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var topicTitle by remember { mutableStateOf(initialTopic?.title ?: TopicRepository.allTopics.first().title) }
    var categoryName by remember {
        mutableStateOf(
            initialTopic?.categoryName ?: TopicRepository.allCategories.first().name
        )
    }
    var moderatorName by remember { mutableStateOf("Session Moderator") }
    var participationMode by remember { mutableStateOf("Individual") }
    val participants = remember { mutableStateListOf("Aarav", "Meera", "Kabir", "Ananya") }
    var newParticipant by remember { mutableStateOf("") }

    var durationMinutes by remember { mutableIntStateOf(15) }
    var turnSeconds by remember { mutableIntStateOf(90) }

    // Active session timer state
    var sessionActive by remember { mutableStateOf(false) }
    var sessionPaused by remember { mutableStateOf(false) }
    var sessionEnded by remember { mutableStateOf(false) }
    var totalRemainingSec by remember { mutableIntStateOf(durationMinutes * 60) }
    var turnRemainingSec by remember { mutableIntStateOf(turnSeconds) }
    var currentSpeakerIdx by remember { mutableIntStateOf(0) }

    // Notes & summary
    var moderatorNotes by remember { mutableStateOf("") }
    var discussionSummary by remember { mutableStateOf("") }
    var finalRecommendations by remember { mutableStateOf("") }
    var participantFeedback by remember { mutableStateOf("") }

    // Consent-gated audio recording state
    var showConsentDialog by remember { mutableStateOf(false) }
    var consentGranted by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordedAudioPath by remember { mutableStateOf("") }
    var playingPath by remember { mutableStateOf<String?>(null) }

    val startAudioAction = {
        val result = audioRecorder.startRecording()
        result.onSuccess { path ->
            isRecording = true
            recordedAudioPath = path
            onShowMessage("Audio recording started with participant consent.")
        }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: "Could not start recording on this device.")
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startAudioAction()
        } else {
            onShowMessage("Microphone permission is required to record audio.")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) audioRecorder.stopRecording()
            audioRecorder.stopPlayback()
        }
    }

    LaunchedEffect(sessionActive, sessionPaused) {
        while (sessionActive && !sessionPaused) {
            delay(1000L)
            if (totalRemainingSec > 0) {
                totalRemainingSec -= 1
            } else {
                sessionActive = false
                sessionEnded = true
                if (isRecording) {
                    recordedAudioPath = audioRecorder.stopRecording() ?: recordedAudioPath
                    isRecording = false
                }
                break
            }
            if (turnRemainingSec > 0) {
                turnRemainingSec -= 1
            } else if (participants.isNotEmpty()) {
                currentSpeakerIdx = (currentSpeakerIdx + 1) % participants.size
                turnRemainingSec = turnSeconds
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text("Participant Recording Consent") },
            text = {
                Text(
                    "Confirm that every participant in this group discussion has given explicit consent to record audio. " +
                        "Recordings are stored strictly offline on this device and can be deleted anytime."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConsentDialog = false
                        consentGranted = true
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            startAudioAction()
                        } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("confirm_recording_consent_btn")
                ) {
                    Text("All Consented — Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ConnectivityBadge(isOnlineFeature = false, label = "Offline Local Session")
                OutlinedButton(
                    onClick = {
                        val random = TopicRepository.randomTopic()
                        topicTitle = random.title
                        categoryName = random.categoryName
                    },
                    modifier = Modifier.testTag("live_gd_random_topic_btn")
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Random Topic")
                }
            }
        }

        // Session Setup Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Session Setup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = topicTitle,
                        onValueChange = { topicTitle = it },
                        label = { Text("Discussion Topic") },
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_topic_input")
                    )
                    OutlinedTextField(
                        value = moderatorName,
                        onValueChange = { moderatorName = it },
                        label = { Text("Moderator Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_moderator_input")
                    )

                    Text("Participation Format", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Individual", "Team").forEach { mode ->
                            FilterChip(
                                selected = participationMode == mode,
                                onClick = { participationMode = mode },
                                label = { Text(mode) },
                                modifier = Modifier.testTag("live_gd_mode_$mode")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newParticipant,
                            onValueChange = { newParticipant = it },
                            label = { Text(if (participationMode == "Team") "Add Team Name" else "Add Participant") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("live_gd_participant_input")
                        )
                        Button(
                            onClick = {
                                val cleaned = newParticipant.trim()
                                if (cleaned.isNotEmpty() && cleaned !in participants) {
                                    participants.add(cleaned)
                                    newParticipant = ""
                                }
                            },
                            modifier = Modifier.testTag("live_gd_add_participant_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add participant")
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        participants.forEachIndexed { idx, name ->
                            InputChip(
                                selected = sessionActive && idx == currentSpeakerIdx,
                                onClick = {
                                    currentSpeakerIdx = idx
                                    turnRemainingSec = turnSeconds
                                },
                                label = { Text(name) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            if (participants.size > 1) {
                                                participants.removeAt(idx)
                                                if (currentSpeakerIdx >= participants.size) currentSpeakerIdx = 0
                                            }
                                        },
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove $name", modifier = Modifier.size(14.dp))
                                    }
                                }
                            )
                        }
                    }

                    Text("Total Duration (Minutes)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 15, 20, 30, 45).forEach { mins ->
                            FilterChip(
                                selected = durationMinutes == mins,
                                onClick = {
                                    durationMinutes = mins
                                    if (!sessionActive) totalRemainingSec = mins * 60
                                },
                                label = { Text("${mins}m") }
                            )
                        }
                    }

                    Text("Individual Speaking Turn", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120, 180).forEach { sec ->
                            FilterChip(
                                selected = turnSeconds == sec,
                                onClick = {
                                    turnSeconds = sec
                                    if (!sessionActive) turnRemainingSec = sec
                                },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                }
            }
        }

        // Live Timer & Turn Console
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Live Moderator Console", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        if (sessionEnded) {
                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    "Ended",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Session Clock", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    formatTimer(totalRemainingSec),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Speaker Turn", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    formatTimer(turnRemainingSec),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    val activeSpeaker = participants.getOrNull(currentSpeakerIdx) ?: "Open Floor"
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Current Speaker ($participationMode)", style = MaterialTheme.typography.labelSmall)
                                Text(activeSpeaker, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (participants.isNotEmpty()) {
                                        currentSpeakerIdx = (currentSpeakerIdx + 1) % participants.size
                                        turnRemainingSec = turnSeconds
                                    }
                                },
                                modifier = Modifier.testTag("live_gd_next_speaker_btn")
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Next Turn")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!sessionActive) {
                            Button(
                                onClick = {
                                    totalRemainingSec = durationMinutes * 60
                                    turnRemainingSec = turnSeconds
                                    sessionActive = true
                                    sessionPaused = false
                                    sessionEnded = false
                                },
                                modifier = Modifier.weight(1f).testTag("live_gd_start_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (sessionEnded) "Restart" else "Start GD")
                            }
                        } else {
                            Button(
                                onClick = { sessionPaused = !sessionPaused },
                                modifier = Modifier.weight(1f).testTag("live_gd_pause_resume_btn")
                            ) {
                                Icon(if (sessionPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (sessionPaused) "Resume" else "Pause")
                            }
                            OutlinedButton(
                                onClick = {
                                    sessionActive = false
                                    sessionPaused = false
                                    sessionEnded = true
                                    if (isRecording) {
                                        recordedAudioPath = audioRecorder.stopRecording() ?: recordedAudioPath
                                        isRecording = false
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("live_gd_end_btn")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("End Session")
                            }
                        }
                    }

                    // Audio recording with consent
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Consent-Based Audio Recording", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (isRecording) "Recording locally on device..."
                                else if (recordedAudioPath.isNotBlank()) "Saved locally • Tap to play or delete"
                                else "Requires explicit participant consent",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isRecording) {
                            OutlinedButton(
                                onClick = { showConsentDialog = true },
                                modifier = Modifier.testTag("live_gd_record_audio_btn")
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Record")
                            }
                        } else {
                            Button(
                                onClick = {
                                    recordedAudioPath = audioRecorder.stopRecording() ?: recordedAudioPath
                                    isRecording = false
                                    onShowMessage("Audio recording stopped and saved locally.")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.testTag("live_gd_stop_audio_btn")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Stop")
                            }
                        }
                    }

                    if (recordedAudioPath.isNotBlank() && !isRecording && File(recordedAudioPath).exists()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (playingPath == recordedAudioPath) {
                                        audioRecorder.stopPlayback()
                                        playingPath = null
                                    } else {
                                        playingPath = recordedAudioPath
                                        audioRecorder.playRecording(recordedAudioPath) {
                                            playingPath = null
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    if (playingPath == recordedAudioPath) Icons.Default.Stop else Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (playingPath == recordedAudioPath) "Stop Audio" else "Play Recording")
                            }
                            TextButton(
                                onClick = {
                                    audioRecorder.deleteRecording(recordedAudioPath)
                                    recordedAudioPath = ""
                                    consentGranted = false
                                    onShowMessage("Audio recording deleted permanently.")
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete recording", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete Audio")
                            }
                        }
                    }
                }
            }
        }

        // Moderator Notes, Summary, Recommendations & Feedback
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Moderator Notes & Outcomes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = moderatorNotes,
                        onValueChange = { moderatorNotes = it },
                        label = { Text("Moderator Notes (Key points raised)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_notes_input")
                    )
                    OutlinedTextField(
                        value = discussionSummary,
                        onValueChange = { discussionSummary = it },
                        label = { Text("Discussion Summary") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_summary_input")
                    )
                    OutlinedTextField(
                        value = finalRecommendations,
                        onValueChange = { finalRecommendations = it },
                        label = { Text("Final Recommendations for 2047") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_recommendations_input")
                    )
                    OutlinedTextField(
                        value = participantFeedback,
                        onValueChange = { participantFeedback = it },
                        label = { Text("Participant Feedback") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_feedback_input")
                    )
                    Button(
                        onClick = {
                            onSaveSession(
                                LiveGdSessionEntity(
                                    id = "gd_${System.currentTimeMillis()}",
                                    topicTitle = topicTitle.trim().ifEmpty { "Viksit Bharat 2047 Group Discussion" },
                                    categoryName = categoryName,
                                    moderatorName = moderatorName.trim().ifEmpty { "Moderator" },
                                    mode = participationMode,
                                    participantsCsv = participants.joinToString(", "),
                                    durationMinutes = durationMinutes,
                                    turnSeconds = turnSeconds,
                                    moderatorNotes = moderatorNotes.trim(),
                                    summary = discussionSummary.trim(),
                                    recommendations = finalRecommendations.trim(),
                                    participantFeedback = participantFeedback.trim(),
                                    audioFilePath = recordedAudioPath,
                                    consentObtained = consentGranted
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("live_gd_save_session_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save GD Session Offline")
                    }
                }
            }
        }

        // Saved Sessions History
        if (savedSessions.isNotEmpty()) {
            item {
                Text(
                    "Saved Local GD Sessions (${savedSessions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(savedSessions, key = { it.id }) { session ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.topicTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${session.mode} • Moderator: ${session.moderatorName} • ${session.durationMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (session.audioFilePath.isNotBlank()) {
                                        audioRecorder.deleteRecording(session.audioFilePath)
                                    }
                                    onDeleteSession(session.id)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete session")
                            }
                        }
                        if (session.participantsCsv.isNotBlank()) {
                            Text("Participants: ${session.participantsCsv}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (session.summary.isNotBlank()) {
                            Text("Summary: ${session.summary}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (session.recommendations.isNotBlank()) {
                            Text("Recommendations: ${session.recommendations}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (session.audioFilePath.isNotBlank() && File(session.audioFilePath).exists()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = {
                                        if (playingPath == session.audioFilePath) {
                                            audioRecorder.stopPlayback()
                                            playingPath = null
                                        } else {
                                            playingPath = session.audioFilePath
                                            audioRecorder.playRecording(session.audioFilePath) {
                                                playingPath = null
                                            }
                                        }
                                    },
                                    label = { Text(if (playingPath == session.audioFilePath) "Stop Audio" else "Play Audio") },
                                    leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun OnlineRoomsPane(
    initialTopic: DiscussionTopic?,
    currentUser: FirebaseUser?,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    if (currentUser == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConnectivityBadge(isOnlineFeature = true, label = "Internet Required • Real-Time Rooms")
            Spacer(Modifier.height(16.dp))
            Icon(
                Icons.Default.Groups,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Online Group Discussion Rooms",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Host or join moderated real-time discussion rooms with a shareable room code. Sign in with Google to participate online — all offline features remain available without sign-in.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            GoogleSignInButton(
                label = "Sign in with Google for Online Rooms",
                onAuthSuccess = { onShowMessage("Signed in! You can now create or join online rooms.") },
                onAuthError = { msg -> onShowMessage(msg) }
            )
        }
        return
    }

    // Authenticated subtree strictly keyed by uid so Firestore listeners are cleanly scoped
    key(currentUser.uid) {
        val cloudVm: CloudRoomViewModel = viewModel(
            key = "cloud_rooms_${currentUser.uid}",
            factory = viewModelFactory {
                initializer { CloudRoomViewModel(CloudSyncRepository(context)) }
            }
        )
        val roomsState by cloudVm.roomsState.collectAsStateWithLifecycle()
        val activeRoomId by cloudVm.activeRoomId.collectAsStateWithLifecycle()
        val messagesState by cloudVm.activeRoomMessages.collectAsStateWithLifecycle()
        val feedback by cloudVm.statusFeedback.collectAsStateWithLifecycle()

        LaunchedEffect(feedback) {
            feedback?.let {
                onShowMessage(it)
                cloudVm.clearFeedback()
            }
        }

        var topicInput by remember { mutableStateOf(initialTopic?.title ?: TopicRepository.allTopics.first().title) }
        var moderatorInput by remember { mutableStateOf(currentUser.displayName ?: "Moderator") }
        var joinCodeInput by remember { mutableStateOf("") }
        var messageInput by remember { mutableStateOf("") }
        var selectedStance by remember { mutableStateOf("neutral") }
        var endSummaryInput by remember { mutableStateOf("") }

        val roomsList = (roomsState as? CloudUiState.Success)?.data ?: emptyList()
        val activeRoom = roomsList.firstOrNull { it.id == activeRoomId || it.roomCode == activeRoomId }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            ConnectivityBadge(isOnlineFeature = true, label = "Online Sync Active")
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Signed in as ${currentUser.displayName ?: currentUser.email ?: "Participant"}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = {
                                signOutGoogle(credentialManager, scope) {
                                    onShowMessage("Signed out of Google account.")
                                }
                            },
                            modifier = Modifier.testTag("online_rooms_sign_out_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sign Out")
                        }
                    }
                }
            }

            if (activeRoom != null) {
                item {
                    OnlineActiveRoomCard(
                        room = activeRoom,
                        currentUser = currentUser,
                        messagesState = messagesState,
                        messageInput = messageInput,
                        onMessageInputChange = { messageInput = it },
                        selectedStance = selectedStance,
                        onStanceChange = { selectedStance = it },
                        endSummaryInput = endSummaryInput,
                        onEndSummaryChange = { endSummaryInput = it },
                        onSend = {
                            cloudVm.postMessage(
                                room = activeRoom,
                                authorName = currentUser.displayName ?: "Participant",
                                stance = selectedStance,
                                body = messageInput
                            )
                            messageInput = ""
                        },
                        onEndRoom = {
                            cloudVm.endRoom(
                                activeRoom.id,
                                endSummaryInput.ifBlank { "Discussion completed respectfully by participants." }
                            )
                            endSummaryInput = ""
                        },
                        onBackToLobby = { cloudVm.selectRoom(null) }
                    )
                }
            } else {
                // Join by code card
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Join an Existing Room", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = joinCodeInput,
                                    onValueChange = { joinCodeInput = it.uppercase() },
                                    label = { Text("Room Code (e.g. VB7K4P9)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("online_room_join_code_input")
                                )
                                Button(
                                    onClick = {
                                        if (joinCodeInput.isNotBlank()) {
                                            cloudVm.joinRoom(joinCodeInput)
                                            joinCodeInput = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("online_room_join_btn")
                                ) {
                                    Text("Join")
                                }
                            }
                        }
                    }
                }

                // Create online room card
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Host a New Online Room", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = { Text("Room Topic") },
                                modifier = Modifier.fillMaxWidth().testTag("online_room_topic_input")
                            )
                            OutlinedTextField(
                                value = moderatorInput,
                                onValueChange = { moderatorInput = it },
                                label = { Text("Moderator Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    cloudVm.createRoom(
                                        topicTitle = topicInput,
                                        categoryName = "Viksit Bharat 2047",
                                        moderatorName = moderatorInput,
                                        durationMinutes = 30
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("online_room_create_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Create Online Discussion Room")
                            }
                        }
                    }
                }

                // My Rooms list
                item {
                    Text("My Online Rooms", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                when (val state = roomsState) {
                    is CloudUiState.Loading -> item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Loading your online rooms...")
                        }
                    }
                    is CloudUiState.Error -> item {
                        Text(state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    is CloudUiState.Success -> {
                        if (state.data.isEmpty()) {
                            item {
                                Text(
                                    "You haven't joined or created an online room yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(state.data, key = { it.id }) { room ->
                                Card(
                                    onClick = { cloudVm.selectRoom(room.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Code: ${room.roomCode}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(
                                                room.status.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (room.status == "active") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(room.topicTitle, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Moderator: ${room.moderatorName} • ${room.memberUids.size} participant(s)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun OnlineActiveRoomCard(
    room: DiscussionRoom,
    currentUser: FirebaseUser,
    messagesState: CloudUiState<List<com.example.data.cloud.RoomMessage>>,
    messageInput: String,
    onMessageInputChange: (String) -> Unit,
    selectedStance: String,
    onStanceChange: (String) -> Unit,
    endSummaryInput: String,
    onEndSummaryChange: (String) -> Unit,
    onSend: () -> Unit,
    onEndRoom: () -> Unit,
    onBackToLobby: () -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Room Code: ${room.roomCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = onBackToLobby) { Text("All Rooms") }
            }
            Text(room.topicTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                "Moderator: ${room.moderatorName} • Status: ${room.status.uppercase()} • ${room.memberUids.size} members",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider()

            when (messagesState) {
                is CloudUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                is CloudUiState.Error -> Text(messagesState.message, color = MaterialTheme.colorScheme.error)
                is CloudUiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Text(
                            "No dialogue contributions yet. Share your opening point below!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            messagesState.data.forEach { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(msg.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                msg.stance.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (room.status == "active") {
                HorizontalDivider()
                Text("Contribution Stance", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("for", "against", "neutral", "moderator").forEach { stance ->
                        FilterChip(
                            selected = selectedStance == stance,
                            onClick = { onStanceChange(stance) },
                            label = { Text(stance.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = onMessageInputChange,
                        label = { Text("Share constructive point...") },
                        modifier = Modifier.weight(1f).testTag("online_room_message_input")
                    )
                    IconButton(
                        onClick = onSend,
                        enabled = messageInput.isNotBlank(),
                        modifier = Modifier.testTag("online_room_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send contribution")
                    }
                }

                if (room.creatorId == currentUser.uid) {
                    HorizontalDivider()
                    OutlinedTextField(
                        value = endSummaryInput,
                        onValueChange = onEndSummaryChange,
                        label = { Text("Moderator Closing Summary") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = onEndRoom,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth().testTag("online_room_end_btn")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("End Room & Lock Summary")
                    }
                }
            } else if (room.summary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Final Room Summary", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(room.summary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%02d:%02d".format(m, s)
}
