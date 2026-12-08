package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes")
    suspend fun getAllOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM notes")
    suspend fun clearAll()
}

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<IdeaProposalEntity>>

    @Query("SELECT * FROM ideas")
    suspend fun getAllOnce(): List<IdeaProposalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(idea: IdeaProposalEntity)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM ideas")
    suspend fun clearAll()
}

@Dao
interface LiveGdSessionDao {
    @Query("SELECT * FROM live_gd_sessions ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<LiveGdSessionEntity>>

    @Query("SELECT * FROM live_gd_sessions")
    suspend fun getAllOnce(): List<LiveGdSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: LiveGdSessionEntity)

    @Query("DELETE FROM live_gd_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM live_gd_sessions")
    suspend fun clearAll()
}

@Dao
interface CompetitionDao {
    @Query("SELECT * FROM competitions ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CompetitionEntity>>

    @Query("SELECT * FROM competitions")
    suspend fun getAllOnce(): List<CompetitionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(comp: CompetitionEntity)

    @Query("DELETE FROM competitions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM competitions")
    suspend fun clearAll()
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAll()
}

@Dao
interface LanguagePackDao {
    @Query("SELECT * FROM language_packs")
    fun observeAll(): Flow<List<LanguagePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pack: LanguagePackEntity)

    @Query("DELETE FROM language_packs WHERE languageCode = :code")
    suspend fun delete(code: String)
}
