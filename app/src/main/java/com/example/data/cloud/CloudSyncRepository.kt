package com.example.data.cloud

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.IdeaProposalEntity
import com.example.data.local.NoteEntity
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val topicId: String = "",
    val categoryName: String = "",
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudIdea(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val sector: String = "",
    val problem: String = "",
    val solution: String = "",
    val methodology: String = "",
    val estimatedCost: String = "",
    val expectedBenefits: String = "",
    val socialEnvImpact: String = "",
    val timeline: String = "",
    val visionContribution: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiscussionRoom(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val roomCode: String = "",
    val topicTitle: String = "",
    val categoryName: String = "",
    val moderatorName: String = "",
    val status: String = "active",
    val memberUids: List<String> = emptyList(),
    val durationMinutes: Int = 30,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val stance: String = "neutral",
    val body: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

class CloudSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before using cloud sync or online rooms.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(100).ifEmpty { "doc_${System.currentTimeMillis()}" }
    }

    // --- 1. CLOUD NOTES SYNC ---

    fun observeCloudNotes(): Flow<List<CloudNote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snap -> snap.toObjects(CloudNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncNoteToCloud(note: NoteEntity): Result<Unit> {
        val docId = sanitizeId(note.id)
        var path = "users/unauthenticated/notes/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notes").document(docId)
            path = ref.path
            val existingSnap = ref.get().await()
            val cleanTitle = note.title.trim().take(200).ifEmpty { "Untitled Note" }
            val cleanContent = note.content.take(10000)
            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "bookmarked" to note.bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (note.topicId.isNotBlank()) updates["topicId"] = note.topicId.take(128)
                if (note.categoryName.isNotBlank()) updates["categoryName"] = note.categoryName.take(120)
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "bookmarked" to note.bookmarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (note.topicId.isNotBlank()) payload["topicId"] = note.topicId.take(128)
                if (note.categoryName.isNotBlank()) payload["categoryName"] = note.categoryName.take(120)
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 2. CLOUD IDEAS SYNC ---

    fun observeCloudIdeas(): Flow<List<CloudIdea>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/ideas"
        emitAll(
            db.collection("users").document(uid).collection("ideas")
                .snapshots()
                .map { snap -> snap.toObjects(CloudIdea::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncIdeaToCloud(idea: IdeaProposalEntity): Result<Unit> {
        val docId = sanitizeId(idea.id)
        var path = "users/unauthenticated/ideas/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("ideas").document(docId)
            path = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf(
                "title" to idea.title.trim().take(200).ifEmpty { "Viksit Bharat Proposal" },
                "sector" to idea.sector.trim().take(120).ifEmpty { "General" },
                "problem" to idea.problem.trim().take(3000).ifEmpty { "Development challenge" },
                "solution" to idea.solution.trim().take(4000).ifEmpty { "Proposed solution" },
                "methodology" to idea.methodology.take(3000),
                "estimatedCost" to idea.estimatedCost.take(500),
                "expectedBenefits" to idea.expectedBenefits.take(3000),
                "socialEnvImpact" to idea.socialEnvImpact.take(3000),
                "timeline" to idea.timeline.take(500),
                "visionContribution" to idea.visionContribution.take(3000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                val createMap = common.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 3. LIVE ONLINE DISCUSSION ROOMS ---

    fun observeMyRooms(): Flow<List<DiscussionRoom>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiscussionRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createOnlineRoom(
        topicTitle: String,
        categoryName: String,
        moderatorName: String,
        durationMinutes: Int
    ): Result<String> {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = "VB" + (1..5).map { chars.random() }.joinToString("")
        val path = "rooms/$code"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "creatorId" to uid,
                "roomCode" to code,
                "topicTitle" to topicTitle.trim().take(240).ifEmpty { "Viksit Bharat 2047 Dialogue" },
                "categoryName" to categoryName.trim().take(120).ifEmpty { "Vision 2047" },
                "moderatorName" to moderatorName.trim().take(80).ifEmpty { "Moderator" },
                "status" to "active",
                "memberUids" to listOf(uid),
                "durationMinutes" to durationMinutes.coerceIn(5, 180),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinOnlineRoom(roomCodeInput: String): Result<DiscussionRoom> {
        val code = roomCodeInput.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (code.length < 4 || code.length > 16) {
            return Result.failure(IllegalArgumentException("Enter a valid room code (4–16 alphanumeric characters)."))
        }
        val path = "rooms/$code"
        return try {
            val uid = requireUserId()
            val ref = db.collection("rooms").document(code)
            val snap = ref.get().await()
            val room = snap.toObject(DiscussionRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("Discussion room $code was not found."))
            if (room.status == "ended") {
                return Result.failure(IllegalStateException("Discussion room $code has already ended."))
            }
            if (uid !in room.memberUids) {
                if (room.memberUids.size >= 25) {
                    return Result.failure(IllegalStateException("Discussion room has reached its 25-participant limit."))
                }
                ref.update(
                    mapOf(
                        "memberUids" to (room.memberUids + uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(room.copy(memberUids = if (uid in room.memberUids) room.memberUids else room.memberUids + uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/messages"
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun postRoomMessage(
        room: DiscussionRoom,
        authorName: String,
        stance: String,
        body: String
    ): Result<Unit> {
        val cleanBody = body.trim().take(2000)
        if (cleanBody.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        // Basic client-side civility guard to discourage abusive room entries
        val blockedWords = listOf("hate speech", "slur", "abuse")
        if (blockedWords.any { cleanBody.lowercase().contains(it) }) {
            return Result.failure(IllegalArgumentException("Please keep contributions constructive and respectful."))
        }
        val path = "rooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("rooms").document(room.id).get().await()
            val latestRoom = roomSnap.toObject(DiscussionRoom::class.java)
                ?: return Result.failure(IllegalStateException("Room no longer exists."))
            if (latestRoom.status != "active") {
                return Result.failure(IllegalStateException("Room is closed for new messages."))
            }
            val validStance = if (stance in listOf("for", "against", "neutral", "moderator")) stance else "neutral"
            val docRef = db.collection("rooms").document(room.id).collection("messages").document()
            val payload = mapOf(
                "roomId" to room.id,
                "authorId" to uid,
                "authorName" to authorName.trim().take(80).ifEmpty { "Participant" },
                "stance" to validStance,
                "body" to cleanBody,
                "memberUids" to latestRoom.memberUids,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endOnlineRoom(roomId: String, summary: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "status" to "ended",
                    "summary" to summary.trim().take(5000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
