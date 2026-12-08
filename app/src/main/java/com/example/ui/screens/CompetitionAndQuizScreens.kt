package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.QuizDifficulty
import com.example.data.content.QuizQuestion
import com.example.data.content.QuizRepository
import com.example.data.content.TopicRepository
import com.example.data.local.CompetitionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.ui.components.ConnectivityBadge
import com.example.ui.components.TricolourAccentBar
import com.example.ui.components.ViksitTopBar
import com.example.utils.ExportAndShareUtil
import com.example.utils.ParticipantScoreRecord
import com.example.utils.ScoringCriterion
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

private fun defaultCriteria(): List<ScoringCriterion> = listOf(
    ScoringCriterion("Subject knowledge", 20),
    ScoringCriterion("Relevance of discussion", 15),
    ScoringCriterion("Communication skills", 15),
    ScoringCriterion("Logical reasoning", 15),
    ScoringCriterion("Innovation and creativity", 10),
    ScoringCriterion("Leadership quality", 10),
    ScoringCriterion("Teamwork and listening skills", 10),
    ScoringCriterion("Conclusion and recommendations", 5)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompetitionScreen(
    savedCompetitions: List<CompetitionEntity>,
    onSaveCompetition: (CompetitionEntity) -> Unit,
    onDeleteCompetition: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var eventTitle by remember { mutableStateOf("Viksit Bharat 2047 Inter-Collegiate GD") }
    var topicTitle by remember { mutableStateOf(TopicRepository.allTopics.first().title) }
    var moderatorName by remember { mutableStateOf("Dr. R. Sharma") }
    var judgesInput by remember { mutableStateOf("Prof. A. Nair, Ms. P. Kulkarni") }

    val criteria = remember { mutableStateListOf<ScoringCriterion>().apply { addAll(defaultCriteria()) } }
    var newCriterionName by remember { mutableStateOf("") }
    var newCriterionMarks by remember { mutableStateOf("10") }

    val entries = remember {
        mutableStateListOf(
            ParticipantScoreRecord("Team Sankalp", "Team", mapOf(
                "Subject knowledge" to 17, "Relevance of discussion" to 13, "Communication skills" to 13,
                "Logical reasoning" to 13, "Innovation and creativity" to 8, "Leadership quality" to 8,
                "Teamwork and listening skills" to 9, "Conclusion and recommendations" to 4
            ), "Strong evidence & teamwork"),
            ParticipantScoreRecord("Priya Deshmukh", "Individual", mapOf(
                "Subject knowledge" to 18, "Relevance of discussion" to 14, "Communication skills" to 14,
                "Logical reasoning" to 13, "Innovation and creativity" to 9, "Leadership quality" to 9,
                "Teamwork and listening skills" to 8, "Conclusion and recommendations" to 5
            ), "Clear structure & synthesis"),
            ParticipantScoreRecord("Arjun Verma", "Individual", mapOf(
                "Subject knowledge" to 16, "Relevance of discussion" to 12, "Communication skills" to 12,
                "Logical reasoning" to 12, "Innovation and creativity" to 8, "Leadership quality" to 8,
                "Teamwork and listening skills" to 8, "Conclusion and recommendations" to 4
            ), "Balanced counterarguments")
        )
    }

    var newEntryName by remember { mutableStateOf("") }
    var newEntryType by remember { mutableStateOf("Individual") }
    var selectedEntryIndex by remember { mutableIntStateOf(0) }

    // Certificate customization dialog state
    var showCertDialog by remember { mutableStateOf(false) }
    var certRecipient by remember { mutableStateOf("") }
    var certAwardTitle by remember { mutableStateOf("Winner") }
    var certOrganizer by remember { mutableStateOf("Viksit Bharat Dialogue Forum") }

    val ranked = entries.sortedByDescending { it.totalScore() }
    val totalMaxMarks = criteria.sumOf { it.maxMarks }.coerceAtLeast(1)

    if (showCertDialog) {
        AlertDialog(
            onDismissRequest = { showCertDialog = false },
            title = { Text("Generate Certificate PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = certRecipient,
                        onValueChange = { certRecipient = it },
                        label = { Text("Participant / Team Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Award Type", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Winner", "Runner-Up", "Best Speaker", "Participation").forEach { award ->
                            FilterChip(
                                selected = certAwardTitle == award,
                                onClick = { certAwardTitle = award },
                                label = { Text(award) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = certOrganizer,
                        onValueChange = { certOrganizer = it },
                        label = { Text("Organizer / Signatory Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val file = ExportAndShareUtil.exportCertificatePdf(
                            context = context,
                            participantName = certRecipient.trim().ifEmpty { ranked.firstOrNull()?.name ?: "Participant" },
                            awardTitle = certAwardTitle,
                            eventTitle = eventTitle,
                            topicTitle = topicTitle,
                            organizerName = certOrganizer
                        )
                        showCertDialog = false
                        ExportAndShareUtil.shareFile(context, file, "application/pdf", "Share Certificate PDF")
                    },
                    modifier = Modifier.testTag("confirm_generate_certificate_btn")
                ) {
                    Text("Generate & Share PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCertDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "GD Competition Manager",
                    subtitle = "100-Mark Rubric, Leaderboard & Certificates",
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
                    ConnectivityBadge(isOnlineFeature = false, label = "Offline Scoring & Exports")
                    OutlinedButton(
                        onClick = { topicTitle = TopicRepository.randomTopic().title },
                        modifier = Modifier.testTag("comp_random_topic_btn")
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Random Topic")
                    }
                }
            }

            // Event & Panel Details
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Event & Judge Panel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = eventTitle,
                            onValueChange = { eventTitle = it },
                            label = { Text("Competition Event Title") },
                            modifier = Modifier.fillMaxWidth().testTag("comp_event_title_input")
                        )
                        OutlinedTextField(
                            value = topicTitle,
                            onValueChange = { topicTitle = it },
                            label = { Text("Competition Topic") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = moderatorName,
                                onValueChange = { moderatorName = it },
                                label = { Text("Moderator") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = judgesInput,
                                onValueChange = { judgesInput = it },
                                label = { Text("Judges Panel") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Configurable Evaluation Criteria
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Evaluation Criteria (Total: $totalMaxMarks)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = {
                                criteria.clear()
                                criteria.addAll(defaultCriteria())
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset 100")
                            }
                        }

                        criteria.forEachIndexed { idx, crit ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(crit.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = {
                                        if (crit.maxMarks > 5) criteria[idx] = crit.copy(maxMarks = crit.maxMarks - 5)
                                    }) { Text("-5") }
                                    Text("${crit.maxMarks}", fontWeight = FontWeight.Bold)
                                    TextButton(onClick = {
                                        if (crit.maxMarks < 50) criteria[idx] = crit.copy(maxMarks = crit.maxMarks + 5)
                                    }) { Text("+5") }
                                    if (criteria.size > 1) {
                                        IconButton(onClick = { criteria.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove criterion", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newCriterionName,
                                onValueChange = { newCriterionName = it },
                                label = { Text("Custom Criterion") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newCriterionMarks,
                                onValueChange = { newCriterionMarks = it.filter { c -> c.isDigit() } },
                                label = { Text("Max") },
                                singleLine = true,
                                modifier = Modifier.width(72.dp)
                            )
                            Button(
                                onClick = {
                                    val name = newCriterionName.trim()
                                    val marks = newCriterionMarks.toIntOrNull()?.coerceIn(5, 50) ?: 10
                                    if (name.isNotEmpty() && criteria.none { it.name.equals(name, true) }) {
                                        criteria.add(ScoringCriterion(name, marks))
                                        newCriterionName = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add criterion")
                            }
                        }
                    }
                }
            }

            // Participant / Team Registration & Scoring Panel
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Participant & Team Scoring", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Individual", "Team").forEach { mode ->
                                FilterChip(
                                    selected = newEntryType == mode,
                                    onClick = { newEntryType = mode },
                                    label = { Text(mode) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newEntryName,
                                onValueChange = { newEntryName = it },
                                label = { Text("Register $newEntryType Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("comp_register_input")
                            )
                            Button(
                                onClick = {
                                    val n = newEntryName.trim()
                                    if (n.isNotEmpty()) {
                                        entries.add(ParticipantScoreRecord(n, newEntryType, emptyMap(), ""))
                                        selectedEntryIndex = entries.lastIndex
                                        newEntryName = ""
                                    }
                                },
                                modifier = Modifier.testTag("comp_register_btn")
                            ) {
                                Text("Add")
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            entries.forEachIndexed { idx, rec ->
                                FilterChip(
                                    selected = idx == selectedEntryIndex,
                                    onClick = { selectedEntryIndex = idx },
                                    label = { Text("${rec.name} (${rec.totalScore()})") }
                                )
                            }
                        }

                        val activeEntry = entries.getOrNull(selectedEntryIndex)
                        if (activeEntry != null) {
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Scoring: ${activeEntry.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${activeEntry.type} • Auto Total: ${activeEntry.totalScore()} / $totalMaxMarks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                if (entries.size > 1) {
                                    IconButton(onClick = {
                                        entries.removeAt(selectedEntryIndex)
                                        selectedEntryIndex = 0
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove participant")
                                    }
                                }
                            }

                            criteria.forEach { crit ->
                                val currentVal = (activeEntry.marksByCriterion[crit.name] ?: 0).coerceIn(0, crit.maxMarks)
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(crit.name, style = MaterialTheme.typography.bodySmall)
                                        Text("$currentVal / ${crit.maxMarks}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Slider(
                                        value = currentVal.toFloat(),
                                        onValueChange = { v ->
                                            val updatedMap = activeEntry.marksByCriterion.toMutableMap()
                                            updatedMap[crit.name] = v.roundToInt()
                                            entries[selectedEntryIndex] = activeEntry.copy(marksByCriterion = updatedMap)
                                        },
                                        valueRange = 0f..crit.maxMarks.toFloat(),
                                        steps = (crit.maxMarks - 1).coerceAtLeast(0)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = activeEntry.remarks,
                                onValueChange = { txt ->
                                    entries[selectedEntryIndex] = activeEntry.copy(remarks = txt)
                                },
                                label = { Text("Judge Remarks") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Winner Declaration, Leaderboard & Performance Analysis
            item {
                val winner = ranked.firstOrNull()
                val avgScore = if (ranked.isEmpty()) 0.0 else ranked.map { it.totalScore() }.average()
                val avgByCrit = criteria.map { c ->
                    val pct = if (ranked.isEmpty() || c.maxMarks == 0) 0.0
                    else ranked.map { (it.marksByCriterion[c.name] ?: 0).toDouble() / c.maxMarks * 100.0 }.average()
                    c.name to pct
                }
                val topStrength = avgByCrit.maxByOrNull { it.second }
                val growthArea = avgByCrit.minByOrNull { it.second }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Leaderboard & Winner Declaration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        if (winner != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("DECLARED WINNER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        Text(winner.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text("${winner.totalScore()} / $totalMaxMarks marks (${(winner.totalScore() * 100 / totalMaxMarks)}%)", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = {
                                            certRecipient = winner.name
                                            certAwardTitle = "Winner"
                                            showCertDialog = true
                                        },
                                        modifier = Modifier.testTag("comp_winner_certificate_btn")
                                    ) {
                                        Icon(Icons.Default.CardMembership, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Certificate")
                                    }
                                }
                            }
                        }

                        ranked.forEachIndexed { idx, rec ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("#${idx + 1}  ${rec.name} (${rec.type})", fontWeight = FontWeight.Bold)
                                        if (rec.remarks.isNotBlank()) {
                                            Text(rec.remarks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text(
                                        "${rec.totalScore()}/$totalMaxMarks",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Performance Analysis
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Performance Analysis", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Group Average: ${"%.1f".format(avgScore)} / $totalMaxMarks", style = MaterialTheme.typography.bodySmall)
                                topStrength?.let {
                                    Text("Strongest Criterion: ${it.first} (${it.second.roundToInt()}% avg)", style = MaterialTheme.typography.bodySmall)
                                }
                                growthArea?.let {
                                    Text("Area to Strengthen: ${it.first} (${it.second.roundToInt()}% avg)", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        // Action buttons: Save, PDF, Excel, CSV, Custom Certificate
                        Button(
                            onClick = {
                                val critJson = JSONArray().apply {
                                    criteria.forEach { c ->
                                        put(JSONObject().apply { put("name", c.name); put("maxMarks", c.maxMarks) })
                                    }
                                }.toString()
                                val scoresJson = JSONArray().apply {
                                    ranked.forEach { r ->
                                        put(JSONObject().apply {
                                            put("name", r.name)
                                            put("type", r.type)
                                            put("total", r.totalScore())
                                            put("remarks", r.remarks)
                                        })
                                    }
                                }.toString()
                                onSaveCompetition(
                                    CompetitionEntity(
                                        id = "comp_${System.currentTimeMillis()}",
                                        eventTitle = eventTitle.trim().ifEmpty { "GD Competition" },
                                        topicTitle = topicTitle.trim(),
                                        moderatorName = moderatorName.trim(),
                                        judgeNamesCsv = judgesInput.trim(),
                                        criteriaJson = critJson,
                                        scoresJson = scoresJson,
                                        winnerName = ranked.firstOrNull()?.name ?: "TBD"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("comp_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Competition Scorecard")
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val file = ExportAndShareUtil.exportCompetitionResultPdf(
                                        context, eventTitle, topicTitle, moderatorName, judgesInput, criteria.toList(), ranked
                                    )
                                    ExportAndShareUtil.shareFile(context, file, "application/pdf", "Share Printable Result Sheet")
                                },
                                modifier = Modifier.testTag("comp_export_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Result PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    val file = ExportAndShareUtil.exportCompetitionExcel(
                                        context, eventTitle, topicTitle, criteria.toList(), ranked
                                    )
                                    ExportAndShareUtil.shareFile(context, file, "application/vnd.ms-excel", "Share Excel Sheet")
                                },
                                modifier = Modifier.testTag("comp_export_excel_btn")
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Excel (.xls)")
                            }
                            OutlinedButton(
                                onClick = {
                                    val file = ExportAndShareUtil.exportCompetitionCsv(
                                        context, eventTitle, topicTitle, criteria.toList(), ranked
                                    )
                                    ExportAndShareUtil.shareFile(context, file, "text/csv", "Share CSV Results")
                                },
                                modifier = Modifier.testTag("comp_export_csv_btn")
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CSV")
                            }
                            OutlinedButton(
                                onClick = {
                                    certRecipient = entries.getOrNull(selectedEntryIndex)?.name ?: "Participant"
                                    certAwardTitle = "Participation"
                                    showCertDialog = true
                                },
                                modifier = Modifier.testTag("comp_custom_cert_btn")
                            ) {
                                Icon(Icons.Default.CardMembership, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Custom Certificate")
                            }
                        }
                    }
                }
            }

            if (savedCompetitions.isNotEmpty()) {
                item {
                    Text(
                        "Saved Competitions (${savedCompetitions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(savedCompetitions, key = { it.id }) { comp ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comp.eventTitle, fontWeight = FontWeight.Bold)
                                Text("Topic: ${comp.topicTitle}", style = MaterialTheme.typography.bodySmall)
                                Text("Winner: ${comp.winnerName} • Moderator: ${comp.moderatorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteCompetition(comp.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete competition")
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
fun QuizScreen(
    quizAttempts: List<QuizAttemptEntity>,
    onRecordAttempt: (QuizAttemptEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val tracks = remember { QuizRepository.allTracks }
    var selectedTrackId by remember { mutableStateOf(tracks.first().id) }
    var selectedDifficulty by remember { mutableStateOf<QuizDifficulty?>(null) } // null = All Mixed
    var questionCount by remember { mutableIntStateOf(10) }
    var timerMode by remember { mutableStateOf(false) }

    // Active quiz state
    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var questionTimerSec by remember { mutableIntStateOf(30) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var quizCompleted by remember { mutableStateOf(false) }
    val wrongReviews = remember { mutableStateListOf<Pair<QuizQuestion, Int>>() }

    val activeTrack = tracks.firstOrNull { it.id == selectedTrackId } ?: tracks.first()

    // Timer countdown when timerMode is ON and question not yet answered
    LaunchedEffect(activeQuestions, currentIndex, selectedOption, timerMode, quizCompleted) {
        if (activeQuestions.isNotEmpty() && !quizCompleted && selectedOption == null) {
            if (timerMode) questionTimerSec = 30
            while (selectedOption == null && !quizCompleted) {
                delay(1000L)
                elapsedSec += 1
                if (timerMode) {
                    if (questionTimerSec > 1) {
                        questionTimerSec -= 1
                    } else {
                        questionTimerSec = 0
                        selectedOption = -1 // Timed out
                        wrongReviews.add(activeQuestions[currentIndex] to -1)
                        break
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TricolourAccentBar()
                ViksitTopBar(
                    title = "Quiz & Knowledge Test",
                    subtitle = "4 Tracks • 224 Unique Questions (56 per Track)",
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
            if (activeQuestions.isEmpty()) {
                item {
                    ConnectivityBadge(isOnlineFeature = false, label = "Offline Quiz Engine • Non-Repeating")
                }

                item {
                    Text("Select Assessment Track", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(tracks, key = { it.id }) { track ->
                    val selected = track.id == selectedTrackId
                    Card(
                        onClick = { selectedTrackId = track.id },
                        shape = RoundedCornerShape(16.dp),
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("quiz_track_${track.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(track.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Difficulty Level", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedDifficulty == null,
                                    onClick = { selectedDifficulty = null },
                                    label = { Text("Mixed") }
                                )
                                QuizDifficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = selectedDifficulty == diff,
                                        onClick = { selectedDifficulty = diff },
                                        label = { Text(diff.label) }
                                    )
                                }
                            }

                            Text("Session Length", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10, 20, 56).forEach { cnt ->
                                    FilterChip(
                                        selected = questionCount == cnt,
                                        onClick = { questionCount = cnt },
                                        label = { Text(if (cnt == 56) "Full 56" else "$cnt Qs") }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Timer Competition Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("30 seconds countdown per question", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = timerMode,
                                    onCheckedChange = { timerMode = it },
                                    modifier = Modifier.testTag("quiz_timer_mode_switch")
                                )
                            }

                            Button(
                                onClick = {
                                    val session = QuizRepository.getRandomizedSession(
                                        trackId = selectedTrackId,
                                        difficultyFilter = selectedDifficulty,
                                        count = questionCount
                                    )
                                    activeQuestions = session
                                    currentIndex = 0
                                    selectedOption = null
                                    score = 0
                                    elapsedSec = 0
                                    quizCompleted = false
                                    wrongReviews.clear()
                                },
                                modifier = Modifier.fillMaxWidth().testTag("quiz_start_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Start Randomized Quiz")
                            }
                        }
                    }
                }

                if (quizAttempts.isNotEmpty()) {
                    item {
                        Text("Recent Quiz Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(quizAttempts.take(8), key = { it.id }) { attempt ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(attempt.quizTrackTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${attempt.difficulty} • ${attempt.durationSeconds}s" + if (attempt.timedMode) " • Timed" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${attempt.score}/${attempt.totalQuestions}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else if (!quizCompleted) {
                val q = activeQuestions[currentIndex]
                item {
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / activeQuestions.size.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Question ${currentIndex + 1} / ${activeQuestions.size} • ${q.difficulty.label}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (timerMode) {
                                Surface(
                                    color = if (questionTimerSec <= 8) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${questionTimerSec}s", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text("Score: $score", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            q.options.forEachIndexed { optIdx, optText ->
                                val answered = selectedOption != null
                                val isCorrect = optIdx == q.correctIndex
                                val isPicked = optIdx == selectedOption
                                val containerColor = when {
                                    !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isPicked -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                }
                                Surface(
                                    onClick = {
                                        if (selectedOption == null) {
                                            selectedOption = optIdx
                                            if (optIdx == q.correctIndex) {
                                                score += 1
                                            } else {
                                                wrongReviews.add(q to optIdx)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = containerColor,
                                    border = if (answered && isCorrect) BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary) else null,
                                    modifier = Modifier.fillMaxWidth().testTag("quiz_option_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${'A' + optIdx}.  $optText",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (answered && isCorrect) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            if (selectedOption != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            when (selectedOption) {
                                                q.correctIndex -> "Correct Answer!"
                                                -1 -> "Time Expired — Correct: ${'A' + q.correctIndex}"
                                                else -> "Incorrect — Correct: ${'A' + q.correctIndex}"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (currentIndex < activeQuestions.lastIndex) {
                                            currentIndex += 1
                                            selectedOption = null
                                        } else {
                                            quizCompleted = true
                                            onRecordAttempt(
                                                QuizAttemptEntity(
                                                    quizTrackId = activeTrack.id,
                                                    quizTrackTitle = activeTrack.title,
                                                    difficulty = selectedDifficulty?.label ?: "Mixed",
                                                    score = score,
                                                    totalQuestions = activeQuestions.size,
                                                    durationSeconds = elapsedSec,
                                                    timedMode = timerMode
                                                )
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("quiz_next_btn")
                                ) {
                                    Text(if (currentIndex < activeQuestions.lastIndex) "Next Question" else "Finish & Analyze Score")
                                }
                            }
                        }
                    }
                }
            } else {
                // Result & Incorrect Answers Review
                val pct = if (activeQuestions.isEmpty()) 0 else (score * 100) / activeQuestions.size
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(48.dp))
                            Text("Assessment Complete", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("$score / ${activeQuestions.size}  ($pct%)", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Time Taken: ${elapsedSec}s • ${activeTrack.title}", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { activeQuestions = emptyList(); quizCompleted = false },
                                    modifier = Modifier.testTag("quiz_done_btn")
                                ) {
                                    Text("Choose Track")
                                }
                                OutlinedButton(
                                    onClick = {
                                        activeQuestions = QuizRepository.getRandomizedSession(selectedTrackId, selectedDifficulty, questionCount)
                                        currentIndex = 0
                                        selectedOption = null
                                        score = 0
                                        elapsedSec = 0
                                        quizCompleted = false
                                        wrongReviews.clear()
                                    }
                                ) {
                                    Text("New Random Set")
                                }
                            }
                        }
                    }
                }

                if (wrongReviews.isEmpty()) {
                    item {
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Text(
                                "Outstanding! You answered every question correctly in this session.",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            "Review Incorrect Answers (${wrongReviews.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(wrongReviews, key = { it.first.id }) { (q, pickedIdx) ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(q.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Your answer: ${if (pickedIdx in q.options.indices) q.options[pickedIdx] else "Timed Out"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "Correct answer: ${q.options[q.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
