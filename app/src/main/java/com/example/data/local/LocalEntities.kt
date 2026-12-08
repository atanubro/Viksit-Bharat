package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val topicId: String = "",
    val categoryName: String = "",
    val bookmarked: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ideas")
data class IdeaProposalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val sector: String,
    val problem: String,
    val solution: String,
    val methodology: String,
    val estimatedCost: String,
    val expectedBenefits: String,
    val socialEnvImpact: String,
    val timeline: String,
    val visionContribution: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "live_gd_sessions")
data class LiveGdSessionEntity(
    @PrimaryKey val id: String,
    val topicTitle: String,
    val categoryName: String,
    val moderatorName: String,
    val mode: String, // "Individual" or "Team"
    val participantsCsv: String,
    val durationMinutes: Int,
    val turnSeconds: Int,
    val moderatorNotes: String,
    val summary: String,
    val recommendations: String,
    val participantFeedback: String,
    val audioFilePath: String = "",
    val consentObtained: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "competitions")
data class CompetitionEntity(
    @PrimaryKey val id: String,
    val eventTitle: String,
    val topicTitle: String,
    val moderatorName: String,
    val judgeNamesCsv: String,
    val criteriaJson: String, // JSON array of {name, maxMarks}
    val scoresJson: String,   // JSON array of participant/team score records
    val winnerName: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizTrackId: String,
    val quizTrackTitle: String,
    val difficulty: String,
    val score: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val timedMode: Boolean,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "language_packs")
data class LanguagePackEntity(
    @PrimaryKey val languageCode: String,
    val downloaded: Boolean,
    val sizeKb: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
