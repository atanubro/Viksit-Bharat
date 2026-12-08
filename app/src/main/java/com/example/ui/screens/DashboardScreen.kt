package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.DiscussionTopic
import com.example.data.content.LocalAppStrings
import com.example.data.content.MultilingualRepository
import com.example.data.content.TopicRepository
import com.example.ui.components.AshokaChakraWatermark
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.TricolourAccentBar
import com.example.ui.theme.ChakraNavy
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.SaffronPrimary
import com.example.viewmodel.AppScreen

private data class DashboardTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val isOnline: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    languageCode: String,
    bilingualEnabled: Boolean,
    secondaryLanguageCode: String,
    savedNotesCount: Int,
    savedIdeasCount: Int,
    onNavigate: (AppScreen) -> Unit,
    onOpenTopic: (DiscussionTopic) -> Unit,
    onOpenFactsTab: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val featuredTopic = remember { TopicRepository.allTopics.first() }
    val secondaryStrings = remember(secondaryLanguageCode) {
        MultilingualRepository.stringsFor(secondaryLanguageCode)
    }

    val tiles = remember(strings, savedNotesCount, savedIdeasCount) {
        listOf(
            DashboardTile(
                title = strings.secAbout,
                subtitle = "Vision, pillars & guide",
                icon = Icons.Default.Info,
                accent = ChakraNavy,
                testTag = "dash_about"
            ) { onNavigate(AppScreen.ABOUT) },
            DashboardTile(
                title = strings.secTopics,
                subtitle = "30 categories • 600 topics",
                icon = Icons.Default.Forum,
                accent = SaffronPrimary,
                testTag = "dash_topics"
            ) { onNavigate(AppScreen.CATEGORIES) },
            DashboardTile(
                title = strings.secSearch,
                subtitle = "Instant 19-section dossier",
                icon = Icons.Default.Search,
                accent = EmeraldGreen,
                testTag = "dash_search"
            ) { onNavigate(AppScreen.SEARCH) },
            DashboardTile(
                title = strings.secPrep,
                subtitle = "GD kits & soft skills",
                icon = Icons.Default.MenuBook,
                accent = ChakraNavy,
                testTag = "dash_prep"
            ) { onNavigate(AppScreen.PREP_SPEECH) },
            DashboardTile(
                title = strings.secLiveGd,
                subtitle = "Offline timer & online rooms",
                icon = Icons.Default.Groups,
                accent = SaffronPrimary,
                testTag = "dash_live_gd"
            ) { onNavigate(AppScreen.LIVE_GD) },
            DashboardTile(
                title = strings.secDebate,
                subtitle = "For vs against arena",
                icon = Icons.Default.Gavel,
                accent = EmeraldGreen,
                testTag = "dash_debate"
            ) { onNavigate(AppScreen.DEBATE_ARENA) },
            DashboardTile(
                title = strings.secIdeas,
                subtitle = "$savedIdeasCount proposals • PDF/DOCX",
                icon = Icons.Default.Lightbulb,
                accent = SaffronPrimary,
                testTag = "dash_ideas"
            ) { onNavigate(AppScreen.IDEAS) },
            DashboardTile(
                title = strings.secFacts,
                subtitle = "Verified official data",
                icon = Icons.Default.BarChart,
                accent = ChakraNavy,
                testTag = "dash_facts"
            ) { onOpenFactsTab(0) },
            DashboardTile(
                title = strings.secInitiatives,
                subtitle = "Flagship national schemes",
                icon = Icons.Default.Policy,
                accent = EmeraldGreen,
                testTag = "dash_initiatives"
            ) { onOpenFactsTab(1) },
            DashboardTile(
                title = strings.secQuiz,
                subtitle = "224 Qs • 56 per track",
                icon = Icons.Default.Quiz,
                accent = SaffronPrimary,
                testTag = "dash_quiz"
            ) { onNavigate(AppScreen.QUIZ) },
            DashboardTile(
                title = strings.secSpeech,
                subtitle = "1 to 10-min scripts + TTS",
                icon = Icons.Default.RecordVoiceOver,
                accent = ChakraNavy,
                testTag = "dash_speech"
            ) { onNavigate(AppScreen.PREP_SPEECH) },
            DashboardTile(
                title = strings.secCompetition,
                subtitle = "100-mark rubric & PDF/XLS",
                icon = Icons.Default.EmojiEvents,
                accent = EmeraldGreen,
                testTag = "dash_competition"
            ) { onNavigate(AppScreen.COMPETITION) },
            DashboardTile(
                title = strings.secNotes,
                subtitle = "$savedNotesCount saved • Cloud sync",
                icon = Icons.Default.Bookmark,
                accent = ChakraNavy,
                testTag = "dash_notes"
            ) { onNavigate(AppScreen.NOTES) },
            DashboardTile(
                title = strings.secLanguage,
                subtitle = "23 Indian languages + RTL",
                icon = Icons.Default.Translate,
                accent = SaffronPrimary,
                testTag = "dash_language"
            ) { onNavigate(AppScreen.LANGUAGE_SETTINGS) }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_viksit_bharat_1796728582068),
                    contentDescription = "Viksit Bharat 2047 editorial sunrise banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ChakraNavy.copy(alpha = 0.55f),
                                    ChakraNavy.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                AshokaChakraWatermark(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(110.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConnectivityBadge(isOnlineFeature = false, label = strings.offlineReady)
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable { onNavigate(AppScreen.LANGUAGE_SETTINGS) }
                                .testTag("hero_language_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.Default.Translate,
                                    contentDescription = "Change language",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = MultilingualRepository.findLanguage(languageCode).nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        if (bilingualEnabled && secondaryLanguageCode != languageCode) {
                            Text(
                                text = secondaryStrings.appTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFFFD8BA)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(Modifier.height(12.dp))
                        // Quick Search Pill
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(AppScreen.SEARCH) }
                                .testTag("dashboard_search_pill")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search topics",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = strings.searchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            TricolourAccentBar()
        }

        // AI Discussion Assistant Spotlight Banner
        item {
            ElevatedCard(
                onClick = { onNavigate(AppScreen.AI_ASSISTANT) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("dashboard_ai_spotlight"),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Discussion Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(8.dp))
                            ConnectivityBadge(isOnlineFeature = true, label = "Online AI")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Simulate live GDs, draft speeches, evaluate practice answers & translate into 23 languages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Featured Topic Quick-Start Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FEATURED DIALOGUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "600 Topics Ready Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = featuredTopic.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = featuredTopic.categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = { onOpenTopic(featuredTopic) },
                            modifier = Modifier.testTag("featured_open_dossier_btn")
                        ) {
                            Text("Open 19-Section Brief")
                        }
                        FilledTonalButton(
                            onClick = { onOpenTopic(TopicRepository.randomTopic()) },
                            modifier = Modifier.testTag("featured_random_topic_btn")
                        ) {
                            Text("Random Topic")
                        }
                    }
                }
            }
        }

        // All 14 Main Dashboard Sections in Adaptive Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Explore Viksit Bharat 2047",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(12.dp))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 840.dp -> 4
                        maxWidth >= 560.dp -> 3
                        else -> 2
                    }
                    val rows = tiles.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowTiles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowTiles.forEach { tile ->
                                    DashboardModuleCard(
                                        tile = tile,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowTiles.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Non-Affiliation Civic Transparency Footer
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigate(AppScreen.PRIVACY_GUIDE) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Disclaimer",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${strings.disclaimerShort} Tap for User Guide & Privacy Policy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardModuleCard(
    tile: DashboardTile,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = tile.onClick,
        modifier = modifier
            .height(122.dp)
            .testTag(tile.testTag),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tile.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.title,
                    tint = tile.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
