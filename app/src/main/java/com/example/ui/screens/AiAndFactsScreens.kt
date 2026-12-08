package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.AiMode
import com.example.data.content.FactStatus
import com.example.data.content.FactsAndInitiativesRepository
import com.example.data.content.MultilingualRepository
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.TricolourAccentBar
import com.example.ui.components.ViksitTopBar
import com.example.utils.TtsManager
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AiUiState

@Composable
fun AiAssistantScreen(
    aiViewModel: AiAssistantViewModel,
    languageCode: String,
    ttsManager: TtsManager,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val selectedMode by aiViewModel.selectedMode.collectAsStateWithLifecycle()
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val uiState by aiViewModel.uiState.collectAsStateWithLifecycle()

    val currentLang = remember(languageCode) { MultilingualRepository.findLanguage(languageCode) }
    var promptInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                promptInput = spoken
            }
        }
    }

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    val starterPrompts = remember(selectedMode) {
        when (selectedMode) {
            AiMode.GENERAL_QA -> listOf(
                "Explain PM GatiShakti and how it lowers logistics costs by 2047",
                "How does India's Digital Public Infrastructure (DPI) empower rural citizens?"
            )
            AiMode.TOPIC_BRIEF -> listOf(
                "AI & Digital Transformation in rural healthcare",
                "Green Hydrogen Mission and India's 2070 Net-Zero journey"
            )
            AiMode.SPEECH_WRITER -> listOf(
                "2-minute speech on Youth Leadership in Viksit Bharat 2047",
                "3-minute speech on Women-Led Development and STEM leadership"
            )
            AiMode.DEBATE_BALANCE -> listOf(
                "Should India prioritize manufacturing exports over services for 2047?",
                "Rapid urbanization vs decentralized rural growth hubs"
            )
            AiMode.SIMULATED_GD -> listOf(
                "Let's practice a GD on: Bridging the employability gap through NEP 2020",
                "Opening point: India's space startups can become a global commercial hub"
            )
            AiMode.EVALUATE_RESPONSE -> listOf(
                "Evaluate my GD opening: To achieve Viksit Bharat 2047, we need manufacturing scale, clean energy, and universal digital skilling."
            )
            AiMode.TRANSLATE_SUMMARY -> listOf(
                "Summarize the 4 pillars of Viksit Bharat 2047 in ${currentLang.englishName}"
            )
            AiMode.IDEA_GENERATOR -> listOf(
                "District-level solar cold storage cooperative for smallholder farmers",
                "Multilingual AI citizen grievance and skill-matching kiosk"
            )
        }
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "AI Discussion Guide",
                    subtitle = "Responding in ${currentLang.englishName} (${currentLang.nativeName})",
                    onBack = onBack,
                    actions = {
                        IconButton(
                            onClick = { aiViewModel.clearConversation() },
                            modifier = Modifier.testTag("ai_clear_chat_btn")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear AI conversation")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Transparency & Online Notice
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConnectivityBadge(isOnlineFeature = true, label = "Internet Required • AI Guide")
                        Text("Neutral & Factual", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "AI-generated responses support educational dialogue and preparation. Verify policy metrics against official sources (NITI Aayog, PIB, MoSPI).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 8 AI Modes selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AiMode.entries) { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { aiViewModel.selectMode(mode) },
                        label = { Text(mode.title) },
                        modifier = Modifier.testTag("ai_mode_${mode.name}")
                    )
                }
            }

            // Chat messages
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(selectedMode.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Text(selectedMode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                HorizontalDivider()
                                Text("Try a quick prompt:", style = MaterialTheme.typography.labelLarge)
                                starterPrompts.forEachIndexed { idx, sample ->
                                    AssistChip(
                                        onClick = {
                                            aiViewModel.sendPrompt(sample, currentLang.englishName)
                                        },
                                        label = { Text(sample, maxLines = 2) },
                                        modifier = Modifier.testTag("ai_starter_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (msg.isUser) "You • ${msg.modeLabel}" else "AI-Generated • ${msg.modeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.secondary
                                    )
                                    if (!msg.isUser) {
                                        IconButton(
                                            onClick = { ttsManager.speak(msg.text, languageCode) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Read AI response aloud",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                when (val state = uiState) {
                    is AiUiState.Loading -> item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Preparing balanced 2047 analysis...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is AiUiState.Streaming -> item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "AI-Generated • Streaming...",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(state.partialText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is AiUiState.Error -> item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(
                                    state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                    is AiUiState.Idle -> Unit
                }
            }

            // Input bar with Voice & Send
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLang.ttsLocaleTag)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your Viksit Bharat 2047 question...")
                                }
                                voiceLauncher.launch(intent)
                            } catch (_: Exception) {
                                onShowMessage("Speech recognition is not available on this device.")
                            }
                        },
                        modifier = Modifier.testTag("ai_voice_input_btn")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice input")
                    }

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text("Ask about Viksit Bharat 2047...") },
                        maxLines = 3,
                        modifier = Modifier.weight(1f).testTag("ai_prompt_input")
                    )

                    IconButton(
                        onClick = {
                            val query = promptInput.trim()
                            if (query.isNotEmpty()) {
                                promptInput = ""
                                aiViewModel.sendPrompt(query, currentLang.englishName)
                            }
                        },
                        enabled = promptInput.isNotBlank() && uiState !is AiUiState.Loading && uiState !is AiUiState.Streaming,
                        modifier = Modifier.testTag("ai_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt")
                    }
                }
            }
        }
    }
}

@Composable
fun FactsAndInitiativesScreen(
    initialTab: Int,
    languageCode: String,
    ttsManager: TtsManager,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSector by remember { mutableStateOf("All") }
    var selectedStatus by remember { mutableStateOf<FactStatus?>(null) }

    val filteredFacts = remember(searchQuery, selectedSector, selectedStatus) {
        FactsAndInitiativesRepository.facts.filter { item ->
            val matchSector = selectedSector == "All" || item.sector == selectedSector
            val matchStatus = selectedStatus == null || item.status == selectedStatus
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.details.lowercase().contains(q) ||
                item.source.lowercase().contains(q) ||
                item.sector.lowercase().contains(q)
            matchSector && matchStatus && matchQuery
        }
    }

    val filteredInitiatives = remember(searchQuery, selectedSector) {
        FactsAndInitiativesRepository.initiatives.filter { item ->
            val matchSector = selectedSector == "All" || item.sector == selectedSector
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.objective.lowercase().contains(q) ||
                item.ministry.lowercase().contains(q) ||
                item.sector.lowercase().contains(q)
            matchSector && matchQuery
        }
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = if (selectedTab == 0) "Facts & Statistics" else "Government Initiatives",
                    subtitle = "Verified Sources • Status Tagged • Offline Reference",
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
                    text = { Text("Facts & Statistics (${FactsAndInitiativesRepository.facts.size})") },
                    modifier = Modifier.testTag("tab_facts")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Initiatives (${FactsAndInitiativesRepository.initiatives.size})") },
                    modifier = Modifier.testTag("tab_initiatives")
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ConnectivityBadge(isOnlineFeature = false, label = "Offline Curated Knowledge Library")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text("Filter by keyword, sector, or source...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("facts_search_input")
                    )
                }

                // Sector filter chips
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FactsAndInitiativesRepository.sectors.forEach { sector ->
                            FilterChip(
                                selected = selectedSector == sector,
                                onClick = { selectedSector = sector },
                                label = { Text(sector) }
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // Status filter chips
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedStatus == null,
                                onClick = { selectedStatus = null },
                                label = { Text("All Statuses") }
                            )
                            FactStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    label = { Text(status.label) }
                                )
                            }
                        }
                    }

                    items(filteredFacts, key = { it.id }) { fact ->
                        val badgeColor = when (fact.status) {
                            FactStatus.VERIFIED_ACHIEVEMENT -> MaterialTheme.colorScheme.tertiaryContainer
                            FactStatus.ANNOUNCED_TARGET -> MaterialTheme.colorScheme.primaryContainer
                            FactStatus.PROJECTION -> MaterialTheme.colorScheme.secondaryContainer
                            FactStatus.PROPOSED_IDEA -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = badgeColor, shape = RoundedCornerShape(50)) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(fact.status.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(
                                        onClick = { ttsManager.speak("${fact.title}. ${fact.metricHighlight}. ${fact.details}", languageCode) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to fact", modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(fact.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(fact.metricHighlight, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Text(fact.details, style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider()
                                Text(
                                    "Sector: ${fact.sector}\nSource: ${fact.source}\nPublished: ${fact.publicationDate} • Updated: ${fact.lastUpdatedDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredInitiatives, key = { it.id }) { init ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(init.sector, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                        Text(
                                            init.statusNote,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(init.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${init.ministry} • Launched: ${init.launchYear}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(init.objective, style = MaterialTheme.typography.bodyMedium)
                                init.keyFeatures.forEach { feat ->
                                    Text("• $feat", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    "Official Portal: ${init.officialPortal}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
