package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cloud.CloudSyncRepository
import com.example.data.cloud.GoogleSignInButton
import com.example.data.cloud.signOutGoogle
import com.example.data.content.MultilingualRepository
import com.example.data.local.IdeaProposalEntity
import com.example.data.local.LanguagePackEntity
import com.example.data.local.LocalRepository
import com.example.data.local.NoteEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.TricolourAccentBar
import com.example.ui.components.ViksitTopBar
import com.example.utils.ConsentAudioRecorder
import com.example.utils.ExportAndShareUtil
import com.example.viewmodel.CloudRoomViewModel
import com.example.viewmodel.CloudUiState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdeasScreen(
    savedIdeas: List<IdeaProposalEntity>,
    onSaveIdea: (IdeaProposalEntity) -> Unit,
    onDeleteIdea: (String) -> Unit,
    onOpenAiForIdea: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val sectors = listOf(
        "Education & Skills", "Healthcare", "Agriculture & Rural", "Renewable Energy",
        "AI & Digital India", "Infrastructure", "Water & Climate", "Women & Youth Empowerment",
        "Manufacturing & MSMEs", "Good Governance"
    )

    var title by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf(sectors.first()) }
    var problem by remember { mutableStateOf("") }
    var solution by remember { mutableStateOf("") }
    var methodology by remember { mutableStateOf("") }
    var estimatedCost by remember { mutableStateOf("") }
    var expectedBenefits by remember { mutableStateOf("") }
    var socialEnvImpact by remember { mutableStateOf("") }
    var timeline by remember { mutableStateOf("") }
    var visionContribution by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "Ideas & Innovations",
                    subtitle = "10-Section Proposal Builder • Export PDF & DOCX",
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ConnectivityBadge(isOnlineFeature = false, label = "Offline Proposal Studio")
                    TextButton(onClick = onOpenAiForIdea) { Text("Brainstorm with AI") }
                }
            }

            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Create New 2047 Proposal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("1. Title of the Idea *") },
                            modifier = Modifier.fillMaxWidth().testTag("idea_title_input")
                        )
                        Text("2. Development Sector", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            sectors.forEach { s ->
                                FilterChip(selected = sector == s, onClick = { sector = s }, label = { Text(s) })
                            }
                        }
                        OutlinedTextField(
                            value = problem,
                            onValueChange = { problem = it },
                            label = { Text("3. Existing Problem *") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("idea_problem_input")
                        )
                        OutlinedTextField(
                            value = solution,
                            onValueChange = { solution = it },
                            label = { Text("4. Proposed Innovative Solution *") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("idea_solution_input")
                        )
                        OutlinedTextField(
                            value = methodology,
                            onValueChange = { methodology = it },
                            label = { Text("5. Implementation Methodology") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = estimatedCost,
                            onValueChange = { estimatedCost = it },
                            label = { Text("6. Estimated Resources & Cost") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = expectedBenefits,
                            onValueChange = { expectedBenefits = it },
                            label = { Text("7. Expected Measurable Benefits") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = socialEnvImpact,
                            onValueChange = { socialEnvImpact = it },
                            label = { Text("8. Social & Environmental Impact") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = timeline,
                            onValueChange = { timeline = it },
                            label = { Text("9. Implementation Timeline (Short / Medium / Long)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = visionContribution,
                            onValueChange = { visionContribution = it },
                            label = { Text("10. Contribution Towards Viksit Bharat 2047") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (title.isNotBlank() && solution.isNotBlank()) {
                                    onSaveIdea(
                                        IdeaProposalEntity(
                                            id = "idea_${System.currentTimeMillis()}",
                                            title = title.trim(),
                                            sector = sector,
                                            problem = problem.trim().ifEmpty { "Community development gap" },
                                            solution = solution.trim(),
                                            methodology = methodology.trim(),
                                            estimatedCost = estimatedCost.trim(),
                                            expectedBenefits = expectedBenefits.trim(),
                                            socialEnvImpact = socialEnvImpact.trim(),
                                            timeline = timeline.trim(),
                                            visionContribution = visionContribution.trim()
                                        )
                                    )
                                    title = ""
                                    problem = ""
                                    solution = ""
                                    methodology = ""
                                    estimatedCost = ""
                                    expectedBenefits = ""
                                    socialEnvImpact = ""
                                    timeline = ""
                                    visionContribution = ""
                                }
                            },
                            enabled = title.isNotBlank() && solution.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("idea_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Proposal Offline")
                        }
                    }
                }
            }

            if (savedIdeas.isNotEmpty()) {
                item {
                    Text(
                        "Saved Proposals (${savedIdeas.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(savedIdeas, key = { it.id }) { idea ->
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(idea.sector, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Text(idea.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onDeleteIdea(idea.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete proposal")
                                }
                            }
                            Text("Problem: ${idea.problem}", style = MaterialTheme.typography.bodySmall)
                            Text("Solution: ${idea.solution}", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val file = ExportAndShareUtil.exportIdeaPdf(context, idea)
                                        ExportAndShareUtil.shareFile(context, file, "application/pdf", "Share Proposal PDF")
                                    },
                                    modifier = Modifier.testTag("idea_export_pdf_${idea.id}")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Export PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val file = ExportAndShareUtil.exportIdeaDocx(context, idea)
                                        ExportAndShareUtil.shareFile(
                                            context,
                                            file,
                                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                            "Share Proposal DOCX"
                                        )
                                    },
                                    modifier = Modifier.testTag("idea_export_docx_${idea.id}")
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Export DOCX")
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
fun NotesBookmarksScreen(
    notes: List<NoteEntity>,
    ideas: List<IdeaProposalEntity>,
    currentUser: FirebaseUser?,
    onSaveNote: (NoteEntity) -> Unit,
    onDeleteNote: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var filterMode by remember { mutableIntStateOf(0) } // 0 All, 1 Bookmarks, 2 Notes
    var noteTitle by remember { mutableStateOf("") }
    var noteCategory by remember { mutableStateOf("Viksit Bharat 2047") }
    var noteBody by remember { mutableStateOf("") }

    val visibleNotes = remember(notes, filterMode) {
        when (filterMode) {
            1 -> notes.filter { it.bookmarked }
            2 -> notes.filter { !it.bookmarked }
            else -> notes
        }
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "Saved Notes & Bookmarks",
                    subtitle = "Offline Storage + Optional Cloud Sync",
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Optional Cloud Sync Card (Auth-Gated)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ConnectivityBadge(isOnlineFeature = true, label = "Optional Cloud Backup (Firestore)")
                        if (currentUser == null) {
                            Text(
                                "All notes and bookmarks work offline automatically. Sign in with Google if you want to back them up securely to your personal cloud.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            GoogleSignInButton(
                                label = "Sign in to Sync Notes & Ideas",
                                onAuthSuccess = { onShowMessage("Signed in for cloud backup!") },
                                onAuthError = { onShowMessage(it) }
                            )
                        } else {
                            key(currentUser.uid) {
                                val cloudVm: CloudRoomViewModel = viewModel(
                                    key = "cloud_sync_${currentUser.uid}",
                                    factory = viewModelFactory {
                                        initializer { CloudRoomViewModel(CloudSyncRepository(context)) }
                                    }
                                )
                                val cloudNotesState by cloudVm.cloudNotesState.collectAsStateWithLifecycle()
                                val feedback by cloudVm.statusFeedback.collectAsStateWithLifecycle()
                                LaunchedEffect(feedback) {
                                    feedback?.let {
                                        onShowMessage(it)
                                        cloudVm.clearFeedback()
                                    }
                                }
                                val cloudCount = (cloudNotesState as? CloudUiState.Success)?.data?.size ?: 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Connected: ${currentUser.email ?: currentUser.displayName ?: "Google Account"}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("Cloud Notes Backed Up: $cloudCount", style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = {
                                        signOutGoogle(credentialManager, scope) { onShowMessage("Signed out.") }
                                    }) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Sign Out")
                                    }
                                }
                                Button(
                                    onClick = { cloudVm.syncNotesAndIdeas(notes, ideas) },
                                    modifier = Modifier.fillMaxWidth().testTag("cloud_sync_now_btn")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sync ${notes.size} Notes & ${ideas.size} Ideas to Cloud")
                                }
                            }
                        }
                    }
                }
            }

            // Create New Personal Note
            item {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Add Personal Study Note", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Note Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                        )
                        OutlinedTextField(
                            value = noteCategory,
                            onValueChange = { noteCategory = it },
                            label = { Text("Category / Tag") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = noteBody,
                            onValueChange = { noteBody = it },
                            label = { Text("Key points, data, or speech outline") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("note_body_input")
                        )
                        Button(
                            onClick = {
                                if (noteTitle.isNotBlank() && noteBody.isNotBlank()) {
                                    onSaveNote(
                                        NoteEntity(
                                            id = "note_${System.currentTimeMillis()}",
                                            title = noteTitle.trim(),
                                            content = noteBody.trim(),
                                            categoryName = noteCategory.trim(),
                                            bookmarked = false
                                        )
                                    )
                                    noteTitle = ""
                                    noteBody = ""
                                }
                            },
                            enabled = noteTitle.isNotBlank() && noteBody.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("note_save_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Save Note Offline")
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All (${notes.size})", "Bookmarks", "Notes").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = { filterMode = idx },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (visibleNotes.isEmpty()) {
                item {
                    Text(
                        "No saved items in this filter yet. Bookmark any of the 600 topics or add your own notes above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(visibleNotes, key = { it.id }) { item ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    if (item.bookmarked) {
                                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onDeleteNote(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete note")
                                }
                            }
                            if (item.categoryName.isNotBlank()) {
                                Text(item.categoryName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(item.content, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun LanguageSettingsScreen(
    preferences: UserPreferences,
    languagePacks: List<LanguagePackEntity>,
    localRepo: LocalRepository,
    audioRecorder: ConsentAudioRecorder,
    onSetLanguage: (String) -> Unit,
    onSetSecondaryLanguage: (String) -> Unit,
    onSetBilingual: (Boolean) -> Unit,
    onSetThemeMode: (Int) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetDistractionFree: (Boolean) -> Unit,
    onToggleLanguagePack: (String, Boolean, Int) -> Unit,
    onClearAllLocalData: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }

    val downloadedCodes = remember(languagePacks) {
        languagePacks.filter { it.downloaded }.map { it.languageCode }.toSet()
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = localRepo.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    onShowMessage("Local JSON backup exported successfully.")
                } catch (e: Exception) {
                    onShowMessage(e.localizedMessage ?: "Failed to export backup.")
                }
            }
        }
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    val count = localRepo.importBackupJson(text)
                    onShowMessage("Restored $count items from backup.")
                } catch (e: Exception) {
                    onShowMessage(e.localizedMessage ?: "Invalid backup JSON file.")
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Delete All Local Personal Data?") },
            text = { Text("This will permanently remove all saved notes, bookmarks, ideas, local GD sessions, competition records, and quiz history from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        audioRecorder.deleteAllRecordings()
                        onClearAllLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "Languages & Settings",
                    subtitle = "23 Indian Languages • Theme • Backup & Privacy",
                    onBack = onBack
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Appearance & Accessibility
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Theme & Reading Comfort", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "System", 1 to "Light", 2 to "Dark").forEach { (mode, label) ->
                                FilterChip(
                                    selected = preferences.darkThemeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("theme_mode_$label")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Text Size Scale", style = MaterialTheme.typography.bodyMedium)
                            Text("${(preferences.fontScale * 100).toInt()}%", fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = preferences.fontScale,
                            onValueChange = { onSetFontScale(it) },
                            valueRange = 0.85f..1.30f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Distraction-Free Reading", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Cleaner spacing for long dossiers and speeches", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = preferences.distractionFreeReading,
                                onCheckedChange = onSetDistractionFree
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bilingual Discussion Mode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Display secondary reference language alongside primary", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = preferences.bilingualEnabled,
                                onCheckedChange = onSetBilingual,
                                modifier = Modifier.testTag("bilingual_mode_switch")
                            )
                        }
                        if (preferences.bilingualEnabled) {
                            val secLang = MultilingualRepository.findLanguage(preferences.secondaryLanguageCode)
                            Text("Secondary Language: ${secLang.nativeName} (${secLang.englishName})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("en", "hi", "ta", "bn", "mr", "ur").forEach { code ->
                                    val l = MultilingualRepository.findLanguage(code)
                                    FilterChip(
                                        selected = preferences.secondaryLanguageCode == code,
                                        onClick = { onSetSecondaryLanguage(code) },
                                        label = { Text(l.nativeName) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Backup, Restore & Privacy Controls
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Local Backup & Privacy Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { backupExportLauncher.launch("viksit_bharat_2047_backup.json") },
                                modifier = Modifier.weight(1f).testTag("export_backup_json_btn")
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export JSON")
                            }
                            OutlinedButton(
                                onClick = { backupImportLauncher.launch(arrayOf("application/json")) },
                                modifier = Modifier.weight(1f).testTag("import_backup_json_btn")
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore JSON")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val deleted = audioRecorder.deleteAllRecordings()
                                    onShowMessage("Deleted $deleted local audio recording(s).")
                                },
                                modifier = Modifier.weight(1f).testTag("delete_all_recordings_btn")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete Audio")
                            }
                            OutlinedButton(
                                onClick = { showClearDialog = true },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f).testTag("clear_all_local_data_btn")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(4.dp))
                                Text("Clear Data", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // 23 Languages Instant Selector + Offline Packs
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "23 Languages (English + 22 Eighth Schedule)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "Instant switching without restarting. Urdu, Kashmiri & Sindhi automatically enable RTL layout.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(MultilingualRepository.allLanguages, key = { it.code }) { lang ->
                val isSelected = preferences.languageCode == lang.code
                val isPackReady = lang.preinstalled || lang.code in downloadedCodes
                Card(
                    onClick = { onSetLanguage(lang.code) },
                    shape = RoundedCornerShape(14.dp),
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("lang_item_${lang.code}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${lang.nativeName}  •  ${lang.englishName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Script: ${lang.script}" + (if (lang.isRtl) " • RTL" else "") + " • Pack ${lang.packSizeKb} KB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (lang.preinstalled) {
                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    "Built-in",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { onToggleLanguagePack(lang.code, !isPackReady, lang.packSizeKb) }
                            ) {
                                Icon(
                                    imageVector = if (isPackReady) Icons.Default.DownloadDone else Icons.Default.Download,
                                    contentDescription = if (isPackReady) "Offline pack ready" else "Enable offline language pack",
                                    tint = if (isPackReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                )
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
fun AboutAndPrivacyScreen(
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "About, Guide & Privacy",
                    subtitle = "Viksit Bharat 2047 – Vision & Dialogue",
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
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("About 2047") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("User Guide") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Privacy & Terms") })
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Viksit Bharat 2047 – Vision & Dialogue", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("Think Together • Discuss Together • Develop Together", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Viksit Bharat 2047 represents India's collective aspiration to become a prosperous, inclusive, innovative, and environmentally sustainable developed nation by the 100th anniversary of independence on August 15, 2047.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Four Pillars of Inclusive Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("• Yuva (Youth): Skills, NEP 2020, research, startups, and civic leadership.", style = MaterialTheme.typography.bodyMedium)
                                    Text("• Garib (Inclusive Welfare): Healthcare, housing, clean water, and financial dignity.", style = MaterialTheme.typography.bodyMedium)
                                    Text("• Mahila (Women-Led Development): STEM participation, SHG enterprises, and safety.", style = MaterialTheme.typography.bodyMedium)
                                    Text("• Annadata (Farmers): Climate-smart farming, FPOs, food processing, and rural infrastructure.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Independent Educational Disclaimer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        "This application is an independent, non-partisan educational dialogue platform created for students, educators, moderators, and citizens. It is NOT affiliated with, operated by, or endorsed by the Government of India or any political party. All facts cite publicly verifiable national and international institutions (NITI Aayog, PIB, MoSPI, Economic Survey, RBI, UN, World Bank).",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Quick User Guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("1. Explore 600+ Topics: Open Group Discussion Topics to browse 30 national sectors (20 curated topics each) or search/enter any custom topic to open a full 19-section dossier with 26 discussion points and 16 questions.", style = MaterialTheme.typography.bodySmall)
                                    Text("2. Speech & GD Preparation: Practice 1, 2, 3, 5, and 10-minute speeches with built-in countdown timers, Text-to-Speech narration, and respectful communication guidance.", style = MaterialTheme.typography.bodySmall)
                                    Text("3. Live Group Discussions: Conduct offline sessions with individual/team turns, moderator notes, and consent-based local audio recording, or sign in with Google to host real-time Online Rooms via shareable room codes.", style = MaterialTheme.typography.bodySmall)
                                    Text("4. Competitions & Certificates: Score individuals or teams on the customizable 100-mark rubric, view live rankings and performance analysis, and export printable Result PDFs, Excel (.xls), CSV, and customized Winner/Participation Certificates.", style = MaterialTheme.typography.bodySmall)
                                    Text("5. Quiz & Ideas: Test your readiness across 4 tracks (224 unique questions) with optional Timer Mode, and export structured 10-section innovation proposals to PDF or Word (.docx).", style = MaterialTheme.typography.bodySmall)
                                    Text("6. AI Discussion Guide: Requires internet. Use 8 specialized modes (including Simulated GD and Practice Evaluation) via text or voice in your selected Indian language.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    2 -> {
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Privacy Policy & Data Rights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("• Offline-First Privacy: Notes, bookmarks, proposals, quiz scores, local GD sessions, and competition scorecards are stored locally on your device using Room SQLite.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Zero Advertisements & Zero Tracking: This educational app contains no third-party advertising networks or behavioral tracking.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Explicit Recording Consent: Microphone access (RECORD_AUDIO) is requested only after you explicitly confirm participant consent. Recordings stay strictly local and can be deleted individually or all at once in Settings.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Optional Google Sign-In: Sign-in is strictly optional and used only for optional Online Discussion Rooms and personal Cloud Sync via Firebase Firestore.", style = MaterialTheme.typography.bodySmall)
                                    Text("• AI Data Handling: Prompts sent to the AI Discussion Guide are transmitted securely over HTTPS via Firebase AI Logic and App Check. Do not enter sensitive personal identifiers into AI chat prompts.", style = MaterialTheme.typography.bodySmall)
                                    HorizontalDivider()
                                    Text("Terms of Use & Dialogue Charter", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Users agree to maintain respectful, evidence-based, politically neutral, and constructive dialogue in all local and online discussion rooms. Content generated by the AI Guide is clearly marked as AI-generated and provided for educational preparation.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
