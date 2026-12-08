package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "viksit_bharat_prefs")

@Database(
    entities = [
        NoteEntity::class,
        IdeaProposalEntity::class,
        LiveGdSessionEntity::class,
        CompetitionEntity::class,
        QuizAttemptEntity::class,
        LanguagePackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun ideaDao(): IdeaDao
    abstract fun liveGdSessionDao(): LiveGdSessionDao
    abstract fun competitionDao(): CompetitionDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun languagePackDao(): LanguagePackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "viksit_bharat_2047.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

data class UserPreferences(
    val languageCode: String = "en",
    val secondaryLanguageCode: String = "hi",
    val bilingualEnabled: Boolean = false,
    val darkThemeMode: Int = 0, // 0 System, 1 Light, 2 Dark
    val fontScale: Float = 1.0f,
    val distractionFreeReading: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANG = stringPreferencesKey("language_code")
        val SECOND_LANG = stringPreferencesKey("secondary_language_code")
        val BILINGUAL = booleanPreferencesKey("bilingual_enabled")
        val THEME = intPreferencesKey("dark_theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DISTRACTION_FREE = booleanPreferencesKey("distraction_free_reading")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            languageCode = prefs[Keys.LANG] ?: "en",
            secondaryLanguageCode = prefs[Keys.SECOND_LANG] ?: "hi",
            bilingualEnabled = prefs[Keys.BILINGUAL] ?: false,
            darkThemeMode = prefs[Keys.THEME] ?: 0,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            distractionFreeReading = prefs[Keys.DISTRACTION_FREE] ?: false
        )
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANG] = code }
    }

    suspend fun setSecondaryLanguage(code: String) {
        context.dataStore.edit { it[Keys.SECOND_LANG] = code }
    }

    suspend fun setBilingualEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BILINGUAL] = enabled }
    }

    suspend fun setDarkThemeMode(mode: Int) {
        context.dataStore.edit { it[Keys.THEME] = mode }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun setDistractionFreeReading(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DISTRACTION_FREE] = enabled }
    }
}

class LocalRepository(private val db: AppDatabase) {
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val ideas: Flow<List<IdeaProposalEntity>> = db.ideaDao().observeAll()
    val gdSessions: Flow<List<LiveGdSessionEntity>> = db.liveGdSessionDao().observeAll()
    val competitions: Flow<List<CompetitionEntity>> = db.competitionDao().observeAll()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = db.quizAttemptDao().observeAll()
    val languagePacks: Flow<List<LanguagePackEntity>> = db.languagePackDao().observeAll()

    suspend fun saveNote(note: NoteEntity) = db.noteDao().upsert(note)
    suspend fun deleteNote(id: String) = db.noteDao().deleteById(id)

    suspend fun saveIdea(idea: IdeaProposalEntity) = db.ideaDao().upsert(idea)
    suspend fun deleteIdea(id: String) = db.ideaDao().deleteById(id)

    suspend fun saveGdSession(session: LiveGdSessionEntity) = db.liveGdSessionDao().upsert(session)
    suspend fun deleteGdSession(id: String) = db.liveGdSessionDao().deleteById(id)

    suspend fun saveCompetition(comp: CompetitionEntity) = db.competitionDao().upsert(comp)
    suspend fun deleteCompetition(id: String) = db.competitionDao().deleteById(id)

    suspend fun recordQuizAttempt(attempt: QuizAttemptEntity) = db.quizAttemptDao().insert(attempt)

    suspend fun setLanguagePackDownloaded(code: String, downloaded: Boolean, sizeKb: Int) {
        if (downloaded) {
            db.languagePackDao().upsert(LanguagePackEntity(code, true, sizeKb))
        } else {
            db.languagePackDao().delete(code)
        }
    }

    suspend fun clearAllUserData() {
        db.noteDao().clearAll()
        db.ideaDao().clearAll()
        db.liveGdSessionDao().clearAll()
        db.competitionDao().clearAll()
        db.quizAttemptDao().clearAll()
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "Viksit Bharat 2047 - Vision & Dialogue")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val notesArr = JSONArray()
        db.noteDao().getAllOnce().forEach { n ->
            notesArr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("content", n.content)
                put("topicId", n.topicId)
                put("categoryName", n.categoryName)
                put("bookmarked", n.bookmarked)
                put("createdAtMillis", n.createdAtMillis)
                put("updatedAtMillis", n.updatedAtMillis)
            })
        }
        root.put("notes", notesArr)

        val ideasArr = JSONArray()
        db.ideaDao().getAllOnce().forEach { i ->
            ideasArr.put(JSONObject().apply {
                put("id", i.id)
                put("title", i.title)
                put("sector", i.sector)
                put("problem", i.problem)
                put("solution", i.solution)
                put("methodology", i.methodology)
                put("estimatedCost", i.estimatedCost)
                put("expectedBenefits", i.expectedBenefits)
                put("socialEnvImpact", i.socialEnvImpact)
                put("timeline", i.timeline)
                put("visionContribution", i.visionContribution)
                put("createdAtMillis", i.createdAtMillis)
                put("updatedAtMillis", i.updatedAtMillis)
            })
        }
        root.put("ideas", ideasArr)

        val compArr = JSONArray()
        db.competitionDao().getAllOnce().forEach { c ->
            compArr.put(JSONObject().apply {
                put("id", c.id)
                put("eventTitle", c.eventTitle)
                put("topicTitle", c.topicTitle)
                put("moderatorName", c.moderatorName)
                put("judgeNamesCsv", c.judgeNamesCsv)
                put("criteriaJson", c.criteriaJson)
                put("scoresJson", c.scoresJson)
                put("winnerName", c.winnerName)
                put("createdAtMillis", c.createdAtMillis)
            })
        }
        root.put("competitions", compArr)

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Int {
        val root = JSONObject(jsonText)
        var imported = 0
        val notesArr = root.optJSONArray("notes")
        if (notesArr != null) {
            for (i in 0 until notesArr.length()) {
                val o = notesArr.getJSONObject(i)
                db.noteDao().upsert(
                    NoteEntity(
                        id = o.optString("id", "n_${System.currentTimeMillis()}_$i"),
                        title = o.optString("title", "Restored Note"),
                        content = o.optString("content", ""),
                        topicId = o.optString("topicId", ""),
                        categoryName = o.optString("categoryName", ""),
                        bookmarked = o.optBoolean("bookmarked", false),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                        updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                )
                imported++
            }
        }
        val ideasArr = root.optJSONArray("ideas")
        if (ideasArr != null) {
            for (i in 0 until ideasArr.length()) {
                val o = ideasArr.getJSONObject(i)
                db.ideaDao().upsert(
                    IdeaProposalEntity(
                        id = o.optString("id", "i_${System.currentTimeMillis()}_$i"),
                        title = o.optString("title", "Restored Proposal"),
                        sector = o.optString("sector", "General"),
                        problem = o.optString("problem", ""),
                        solution = o.optString("solution", ""),
                        methodology = o.optString("methodology", ""),
                        estimatedCost = o.optString("estimatedCost", ""),
                        expectedBenefits = o.optString("expectedBenefits", ""),
                        socialEnvImpact = o.optString("socialEnvImpact", ""),
                        timeline = o.optString("timeline", ""),
                        visionContribution = o.optString("visionContribution", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                        updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                    )
                )
                imported++
            }
        }
        val compArr = root.optJSONArray("competitions")
        if (compArr != null) {
            for (i in 0 until compArr.length()) {
                val o = compArr.getJSONObject(i)
                db.competitionDao().upsert(
                    CompetitionEntity(
                        id = o.optString("id", "c_${System.currentTimeMillis()}_$i"),
                        eventTitle = o.optString("eventTitle", "Competition"),
                        topicTitle = o.optString("topicTitle", ""),
                        moderatorName = o.optString("moderatorName", ""),
                        judgeNamesCsv = o.optString("judgeNamesCsv", ""),
                        criteriaJson = o.optString("criteriaJson", "[]"),
                        scoresJson = o.optString("scoresJson", "[]"),
                        winnerName = o.optString("winnerName", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
                imported++
            }
        }
        return imported
    }
}
