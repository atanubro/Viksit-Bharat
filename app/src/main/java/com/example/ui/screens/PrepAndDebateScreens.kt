package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import com.example.data.content.DiscussionTopic
import com.example.data.content.TopicDossier
import com.example.data.content.TopicRepository
import com.example.ui.components.ViksitTopBar
import kotlinx.coroutines.delay

@Composable
fun DiscussionPrepAndSpeechScreen(
    initialTopic: DiscussionTopic?,
    onSpeakText: (String) -> Unit,
    onStopTts: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var activeTopic by remember { mutableStateOf(initialTopic ?: TopicRepository.allTopics.first()) }
    val dossier = remember(activeTopic) { TopicRepository.buildDossier(activeTopic) }
    val kit = remember(dossier) { TopicRepository.buildSpeechPrepKit(dossier) }

    val tabs = listOf(
        "1-Min Intro",
        "2-Min Speech",
        "3-Min Speech",
        "5-Min Speech",
        "10-Min Deck",
        "GD Arsenal",
        "Soft Skills"
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    // Practice Rehearsal Timer synced to selected speech length
    val targetSeconds = when (selectedTab) {
        0 -> 60
        1 -> 120
        2 -> 180
        3 -> 300
        4 -> 600
        else -> 120
    }
    var remainingSec by remember(selectedTab) { mutableIntStateOf(targetSeconds) }
    var running by remember(selectedTab) { mutableStateOf(false) }

    LaunchedEffect(running, remainingSec) {
        if (running && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        } else if (remainingSec == 0) {
            running = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ViksitTopBar(
            title = "Discussion & Speech Prep",
            subtitle = activeTopic.title,
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { activeTopic = TopicRepository.randomTopic() },
                    modifier = Modifier.testTag("prep_random_topic_btn")
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Random preparation topic")
                }
                IconButton(
                    onClick = onStopTts,
                    modifier = Modifier.testTag("prep_stop_tts_btn")
                ) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop reading aloud")
                }
            }
        )

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rehearsal Timer Card for timed speech tabs
            if (selectedTab in 0..4) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "PRACTICE TIMER",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "%02d:%02d".format(remainingSec / 60, remainingSec % 60),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { running = !running },
                                    modifier = Modifier.testTag("speech_timer_toggle")
                                ) {
                                    Icon(
                                        if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Start or pause timer",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (running) "Pause" else "Practice")
                                }
                                IconButton(
                                    onClick = {
                                        running = false
                                        remainingSec = targetSeconds
                                    }
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> item { SpeechScriptCard("1-Minute Crisp Introduction", kit.oneMinIntro, onSpeakText) }
                1 -> item { SpeechScriptCard("2-Minute Structured Speech", kit.twoMinSpeech, onSpeakText) }
                2 -> item { SpeechScriptCard("3-Minute Balanced GD Speech", kit.threeMinSpeech, onSpeakText) }
                3 -> item { SpeechScriptCard("5-Minute Comprehensive Speech", kit.fiveMinSpeech, onSpeakText) }
                4 -> {
                    item {
                        Text(
                            text = "10-Minute Detailed Presentation Deck",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(kit.tenMinPresentationOutline) { (slideTitle, slideNotes) ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(slideTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(4.dp))
                                Text(slideNotes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                5 -> {
                    item { PrepListCard("Opening Statements", kit.openingStatements) }
                    item { PrepListCard("Supporting Arguments", kit.supportingArguments) }
                    item { PrepListCard("Counterarguments & Nuance", kit.counterarguments) }
                    item { PrepListCard("Important Verified Facts", kit.importantFacts) }
                    item { PrepListCard("Questions to Ask Other Participants", kit.questionsForParticipants) }
                    item { PrepListCard("Concluding Statements", kit.concludingStatements) }
                }
                6 -> {
                    items(TopicRepository.gdSoftSkillsGuides) { guide ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = guide.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(guide.summary, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                guide.practicalTips.forEach { tip ->
                                    Text("• $tip", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp))
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Respectful Phrases:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                                guide.samplePhrases.forEach { phrase ->
                                    Text(phrase, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeechScriptCard(title: String, script: String, onSpeak: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                OutlinedButton(
                    onClick = { onSpeak(script) },
                    modifier = Modifier.testTag("speech_listen_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Listen")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(script, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun PrepListCard(title: String, items: List<String>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            items.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

@Composable
fun DebateArenaScreen(
    initialTopic: DiscussionTopic?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var activeTopic by remember { mutableStateOf(initialTopic ?: TopicRepository.allTopics.first()) }
    val dossier: TopicDossier = remember(activeTopic) { TopicRepository.buildDossier(activeTopic) }
    var userRebuttal by remember { mutableStateOf("") }
    var savedRebuttals by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var stance by remember { mutableStateOf("For") }

    Column(modifier = Modifier.fillMaxSize()) {
        ViksitTopBar(
            title = "Debate & Argument Arena",
            subtitle = "Structured balanced argumentation",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { activeTopic = TopicRepository.randomTopic() },
                    modifier = Modifier.testTag("debate_shuffle_topic")
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Switch debate motion")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "DEBATE MOTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(activeTopic.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Practice defending both sides respectfully with evidence — never personalizing disagreement.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Arguments IN FAVOUR (Proposition)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.height(8.dp))
                        dossier.argumentsInFavour.forEach {
                            Text("✓ $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Counterarguments & Trade-Offs (Opposition)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(8.dp))
                        dossier.counterarguments.forEach {
                            Text("↔ $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Build Your Rebuttal Card", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("For", "Against", "Synthesis")) { s ->
                                FilterChip(
                                    selected = stance == s,
                                    onClick = { stance = s },
                                    label = { Text(s) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = userRebuttal,
                            onValueChange = { userRebuttal = it },
                            label = { Text("Draft an evidence-backed point or rebuttal") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("debate_rebuttal_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (userRebuttal.isNotBlank()) {
                                    savedRebuttals = savedRebuttals + (stance to userRebuttal.trim())
                                    userRebuttal = ""
                                }
                            },
                            modifier = Modifier.testTag("debate_add_rebuttal_btn")
                        ) {
                            Text("Add to Rebuttal Deck")
                        }
                    }
                }
            }

            items(savedRebuttals) { (s, body) ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("[$s] Your Rebuttal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
