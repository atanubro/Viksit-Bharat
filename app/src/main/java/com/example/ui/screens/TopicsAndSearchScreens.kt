package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.DiscussionTopic
import com.example.data.content.TopicDossier
import com.example.data.content.TopicRepository
import com.example.data.local.NoteEntity
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.ViksitTopBar

@Composable
fun CategoriesTopicsScreen(
    initialCategoryId: Int,
    onBack: () -> Unit,
    onSelectTopic: (DiscussionTopic) -> Unit,
    onOpenSearch: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedCatId by remember(initialCategoryId) { mutableIntStateOf(initialCategoryId) }
    var filterQuery by remember { mutableStateOf("") }
    val categories = TopicRepository.allCategories
    val currentCategory = categories.firstOrNull { it.id == selectedCatId } ?: categories.first()
    val topics = remember(selectedCatId, filterQuery) {
        val list = TopicRepository.topicsForCategory(selectedCatId)
        if (filterQuery.isBlank()) list
        else list.filter { it.title.contains(filterQuery.trim(), ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ViksitTopBar(
            title = "600 Discussion Topics",
            subtitle = "30 Categories × 20 Curated Topics",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { onSelectTopic(TopicRepository.randomTopic()) },
                    modifier = Modifier.testTag("random_topic_button")
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Pick random topic")
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("topics_open_search_btn")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search all topics")
                }
            }
        )

        OutlinedTextField(
            value = filterQuery,
            onValueChange = { filterQuery = it },
            placeholder = { Text("Filter within ${currentCategory.name}...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("category_filter_input")
        )

        // Category selector chips (1..30)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = cat.id == selectedCatId,
                    onClick = { selectedCatId = cat.id },
                    label = {
                        Text(
                            text = "${cat.id}. ${cat.name}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("category_chip_${cat.id}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Category ${currentCategory.id} of 30",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            ConnectivityBadge(isOnlineFeature = false)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentCategory.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentCategory.shortSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            items(topics, key = { it.id }) { topic ->
                ElevatedCard(
                    onClick = { onSelectTopic(topic) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_card_${topic.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "#${topic.indexInCategory}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "19 sections • 26 points • 16 questions • Speech kit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IntelligentSearchScreen(
    onBack: () -> Unit,
    onSelectTopic: (DiscussionTopic) -> Unit,
    onOpenCustomTopic: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val matches = remember(query) {
        TopicRepository.searchTopics(query).take(40)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ViksitTopBar(
            title = "Search Any Topic",
            subtitle = "600+ preloaded or enter any custom 2047 topic",
            onBack = onBack
        )

        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Enter any Viksit Bharat 2047 topic or keyword") },
                placeholder = { Text("e.g., Green Hydrogen, Rural AI, Women in STEM...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("intelligent_search_input")
            )
            if (query.trim().length >= 3) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onOpenCustomTopic(query.trim()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_custom_dossier_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Complete 19-Section Brief for \"${query.trim().take(28)}\"")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = if (query.isBlank()) "Popular Topics (${TopicRepository.allTopics.size} Available Offline)"
                    else "Matching Curated Topics (${matches.size} shown)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(matches, key = { it.id }) { topic ->
                ElevatedCard(
                    onClick = { onSelectTopic(topic) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = topic.title, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${topic.categoryId}. ${topic.categoryName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopicDetailScreen(
    dossier: TopicDossier,
    isBookmarked: Boolean,
    distractionFree: Boolean,
    languageCode: String,
    onToggleDistractionFree: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveNote: (NoteEntity) -> Unit,
    onSpeakText: (String) -> Unit,
    onOpenSpeechPrep: () -> Unit,
    onAskAi: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteDraft by remember { mutableStateOf("") }
    var expandPoints by remember { mutableStateOf(true) }
    var expandQuestions by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        ViksitTopBar(
            title = if (distractionFree) "Reading Mode" else "Topic Dossier",
            subtitle = dossier.categoryName,
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        onSpeakText("${dossier.title}. ${dossier.introduction} ${dossier.vision2047}")
                    },
                    modifier = Modifier.testTag("topic_tts_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read aloud")
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("topic_bookmark_button")
                ) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark topic",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onToggleDistractionFree,
                    modifier = Modifier.testTag("distraction_free_toggle")
                ) {
                    Icon(
                        if (distractionFree) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Toggle distraction-free reading"
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ConnectivityBadge(isOnlineFeature = false, label = "Offline Complete")
                            Text(
                                text = "19 Sections • 26 Points • 16 Qs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dossier.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (!distractionFree) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onOpenSpeechPrep,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("topic_open_speech_prep")
                                ) {
                                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Speech Kit")
                                }
                                OutlinedButton(
                                    onClick = { showNoteDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("topic_add_note_btn")
                                ) {
                                    Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Note")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onAskAi,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("topic_ask_ai_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Deep-Dive or Translate with AI Assistant (Online)")
                            }
                        }
                    }
                }
            }

            // All 19 Required Structured Sections
            item { DossierParagraphCard("1. Introduction & Background", dossier.introduction) }
            item { DossierParagraphCard("2. Meaning & Importance", dossier.meaningAndImportance) }
            item { DossierParagraphCard("3. Present Situation in India", dossier.presentSituation) }
            item { DossierParagraphCard("4. Vision for 2047", dossier.vision2047) }
            item { DossierBulletCard("5. Relevant Facts & Statistics", dossier.factsAndStats) }
            item { DossierBulletCard("6. Government Policies & Initiatives", dossier.governmentInitiatives) }
            item { DossierBulletCard("7. Major Challenges", dossier.majorChallenges) }
            item { DossierBulletCard("8. Opportunities", dossier.opportunities) }
            item {
                DossierBulletCard(
                    "9. Advantages & Disadvantages",
                    dossier.advantages.map { "Advantage: $it" } + dossier.disadvantages.map { "Trade-off: $it" }
                )
            }
            item { DossierBulletCard("10. Arguments in Favour", dossier.argumentsInFavour) }
            item { DossierBulletCard("11. Counterarguments & Alternative Perspectives", dossier.counterarguments) }
            item { DossierBulletCard("12. Practical Solutions", dossier.practicalSolutions) }
            item { DossierBulletCard("13. Role of Citizens", dossier.roleOfCitizens) }
            item { DossierBulletCard("14. Role of Government", dossier.roleOfGovernment) }
            item { DossierBulletCard("15. Role of Youth", dossier.roleOfYouth) }
            item {
                DossierBulletCard(
                    "16. Short-Term & Long-Term Recommendations",
                    dossier.shortTermRecommendations.map { "Short-Term (2026–30): $it" } +
                        dossier.longTermRecommendations.map { "Long-Term (2031–47): $it" }
                )
            }
            item { DossierBulletCard("17. Expected Outcomes by 2047", dossier.expectedOutcomes2047) }
            item { DossierParagraphCard("18. Conclusion", dossier.conclusion) }
            item { DossierBulletCard("19. Official References & Information Sources", dossier.references) }

            // 25+ Structured Discussion Points
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandPoints = !expandPoints },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Key Discussion Points (${dossier.discussionPoints.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                if (expandPoints) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle discussion points"
                            )
                        }
                        AnimatedVisibility(visible = expandPoints) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                dossier.discussionPoints.forEach { pt ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier
                                                .padding(top = 3.dp)
                                                .size(15.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(text = pt, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 15+ Analytical Questions
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandQuestions = !expandQuestions },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Relevant GD & Debate Questions (${dossier.discussionQuestions.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Icon(
                                if (expandQuestions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle questions"
                            )
                        }
                        AnimatedVisibility(visible = expandQuestions) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                dossier.discussionQuestions.forEach { q ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = q,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Save Discussion Note") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Your key points for ${dossier.title.take(30)}...") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (noteDraft.isNotBlank()) {
                        onSaveNote(
                            NoteEntity(
                                id = "note_${System.currentTimeMillis()}",
                                title = dossier.title,
                                content = noteDraft.trim(),
                                topicId = dossier.topicId,
                                categoryName = dossier.categoryName,
                                bookmarked = false
                            )
                        )
                        noteDraft = ""
                        showNoteDialog = false
                    }
                }) { Text("Save Offline") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DossierParagraphCard(heading: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DossierBulletCard(heading: String, items: List<String>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            items.forEach { line ->
                Row(
                    modifier = Modifier.padding(bottom = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("• ", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    Text(text = line, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
