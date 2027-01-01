package com.example.data.repository

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.annotation.Keep
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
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

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Keep
@IgnoreExtraProperties
data class WatchRoomModel(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val roomName: String = "",
    val mediaId: String = "",
    val mediaTitle: String = "",
    val streamUrl: String = "",
    val status: String = "active",
    val playbackActive: Boolean = false,
    val positionMs: Long = 0L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessageModel(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val message: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityReviewModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val mediaId: String = "",
    val mediaTitle: String = "",
    val rating: Double = 8.0,
    val content: String = "",
    val containsSpoilers: Boolean = false,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLibraryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val title: String = "",
    val mediaType: String = "MOVIE",
    val posterUrl: String? = null,
    val rating: Double = 0.0,
    val listStatus: String = "WATCHLIST",
    val personalRating: Double? = null,
    val journalNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudProgressItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mediaId: String = "",
    val title: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val season: Int = 1,
    val episode: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class FirebaseSyncRepository(context: Context) {
    private val appContext = context.applicationContext
    private val isFirebaseInitialized: Boolean
        get() = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private val dbOrNull: FirebaseFirestore?
        get() = if (!isFirebaseInitialized) null else runCatching {
            val dbIdRes = appContext.resources.getIdentifier("firestore_database_id", "string", appContext.packageName)
            if (dbIdRes != 0) {
                FirebaseFirestore.getInstance(appContext.getString(dbIdRes))
            } else {
                FirebaseFirestore.getInstance()
            }
        }.getOrNull()

    private val authOrNull: FirebaseAuth?
        get() = if (!isFirebaseInitialized) null else runCatching { Firebase.auth }.getOrNull()

    private fun requireDb(): FirebaseFirestore =
        dbOrNull ?: throw IllegalStateException("Firebase is not configured. Add app/google-services.json to enable cloud sync.")

    val currentUser: FirebaseUser? get() = authOrNull?.currentUser

    private fun requireUserId(): String =
        currentUser?.uid ?: throw IllegalStateException("Please sign in with Google to use cloud sync and social features.")

    suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> {
        val auth = authOrNull
            ?: return Result.failure(IllegalStateException("Firebase is not configured. Add app/google-services.json to enable Google Sign-In."))
        val activity = context.findActivity()
            ?: return Result.failure(IllegalStateException("Unable to launch Google Sign-In without an Activity context."))
        val clientId = try {
            val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            if (resId == 0) {
                return Result.failure(IllegalStateException("Google Sign-In configuration missing (add app/google-services.json)."))
            }
            context.getString(resId)
        } catch (_: Exception) {
            return Result.failure(IllegalStateException("Google Sign-In configuration missing."))
        }
        if (clientId.isBlank()) {
            return Result.failure(IllegalStateException("Google Sign-In configuration missing."))
        }
        val credentialManager = CredentialManager.create(context)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
        return try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val user = authResult.user ?: return Result.failure(IllegalStateException("Sign-in succeeded without user record."))
                ensureUserProfile(user)
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("Unexpected credential type."))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    suspend fun signOut(context: Context) {
        val credentialManager = CredentialManager.create(context)
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                authOrNull?.signOut()
            }
        }
    }

    private suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = requireDb().collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(60) ?: "CINAR Member"),
                    "bio" to "Cinema lover on CINAR",
                    "avatarUrl" to user.photoUrl?.toString(),
                    "cinemaTheme" to "VIOLET_CYAN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncThemePreference(compactThemeToken: String): Result<Unit> {
        val user = currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google to sync preferences."))
        val path = "users/${user.uid}"
        return try {
            ensureUserProfile(user)
            requireDb().collection("users").document(user.uid).update(
                mapOf(
                    "cinemaTheme" to compactThemeToken.trim().take(40),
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

    suspend fun pullThemePreference(): Result<String?> {
        val user = currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google to pull preferences."))
        val path = "users/${user.uid}"
        return try {
            val snap = requireDb().collection("users").document(user.uid).get().await()
            Result.success(snap.getString("cinemaTheme"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun syncLibraryItem(
        mediaId: String,
        title: String,
        mediaType: String,
        posterUrl: String?,
        rating: Double,
        listStatus: String,
        personalRating: Double?,
        journalNote: String
    ): Result<Unit> {
        var path = "users/unauthenticated/library/$mediaId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(mediaId)
            path = "users/$uid/library/$safeId"
            val docRef = requireDb().collection("users").document(uid).collection("library").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "title" to title.take(200),
                    "mediaType" to mediaType,
                    "posterUrl" to posterUrl?.take(1000),
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "listStatus" to listStatus,
                    "personalRating" to personalRating?.coerceIn(0.0, 10.0),
                    "journalNote" to journalNote.take(1500),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "mediaId" to safeId,
                    "title" to title.take(200),
                    "mediaType" to mediaType,
                    "posterUrl" to posterUrl?.take(1000),
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "listStatus" to listStatus,
                    "personalRating" to personalRating?.coerceIn(0.0, 10.0),
                    "journalNote" to journalNote.take(1500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLibraryItem(mediaId: String): Result<Unit> {
        var path = "users/unauthenticated/library/$mediaId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(mediaId)
            path = "users/$uid/library/$safeId"
            requireDb().collection("users").document(uid).collection("library").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun pullLibrary(): Result<List<CloudLibraryItem>> {
        var path = "users/unauthenticated/library"
        return try {
            val uid = requireUserId()
            path = "users/$uid/library"
            val snap = requireDb().collection("users").document(uid).collection("library").get().await()
            val items = snap.toObjects(CloudLibraryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun syncProgress(
        mediaId: String,
        title: String,
        positionMs: Long,
        durationMs: Long,
        season: Int,
        episode: Int
    ): Result<Unit> {
        var path = "users/unauthenticated/progress/$mediaId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(mediaId)
            path = "users/$uid/progress/$safeId"
            val docRef = requireDb().collection("users").document(uid).collection("progress").document(safeId)
            val existing = docRef.get().await()
            val clampedPos = positionMs.coerceAtLeast(0L)
            val clampedDur = durationMs.coerceAtLeast(0L)
            val clampedSeason = season.coerceIn(0, 500)
            val clampedEpisode = episode.coerceIn(0, 5000)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to title.take(200),
                        "positionMs" to clampedPos,
                        "durationMs" to clampedDur,
                        "season" to clampedSeason,
                        "episode" to clampedEpisode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "mediaId" to safeId,
                        "title" to title.take(200),
                        "positionMs" to clampedPos,
                        "durationMs" to clampedDur,
                        "season" to clampedSeason,
                        "episode" to clampedEpisode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun pullProgress(): Result<List<CloudProgressItem>> {
        var path = "users/unauthenticated/progress"
        return try {
            val uid = requireUserId()
            path = "users/$uid/progress"
            val snap = requireDb().collection("users").document(uid).collection("progress").get().await()
            val items = snap.toObjects(CloudProgressItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeMyWatchRooms(): Flow<List<WatchRoomModel>> = flow {
        val db = dbOrNull
        val uid = currentUser?.uid
        if (db == null || uid == null) {
            emit(emptyList())
            return@flow
        }
        val path = "watchRooms"
        emitAll(
            db.collection("watchRooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap -> snap.toObjects(WatchRoomModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWatchRoom(roomId: String): Flow<WatchRoomModel?> = flow {
        val db = dbOrNull
        val uid = currentUser?.uid
        if (db == null || uid == null) {
            emit(null)
            return@flow
        }
        val clean = sanitizeId(roomId)
        val path = "watchRooms/$clean"
        emitAll(
            db.collection("watchRooms").document(clean)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(WatchRoomModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessageModel>> = flow {
        val db = dbOrNull
        val uid = currentUser?.uid
        if (db == null || uid == null) {
            emit(emptyList())
            return@flow
        }
        val clean = sanitizeId(roomId)
        val path = "watchRooms/$clean/messages"
        emitAll(
            db.collection("watchRooms").document(clean).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessageModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createWatchRoom(
        roomName: String,
        mediaId: String,
        mediaTitle: String,
        streamUrl: String
    ): Result<String> {
        var path = "watchRooms"
        return try {
            val uid = requireUserId()
            val code = "RM" + (1000..9999).random() + System.currentTimeMillis().toString().takeLast(3)
            path = "watchRooms/$code"
            val payload = mapOf(
                "hostId" to uid,
                "roomName" to roomName.trim().take(100).ifBlank { "CINAR Watch Party" },
                "mediaId" to sanitizeId(mediaId),
                "mediaTitle" to mediaTitle.take(200),
                "streamUrl" to streamUrl.take(1500),
                "status" to "active",
                "playbackActive" to false,
                "positionMs" to 0L,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            requireDb().collection("watchRooms").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinWatchRoom(roomCode: String): Result<Unit> {
        val clean = sanitizeId(roomCode.trim())
        val path = "watchRooms/$clean"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection("watchRooms").document(clean)
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.failure(IllegalArgumentException("Room not found."))
            val members = (snap.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            if (uid in members) return Result.success(Unit)
            docRef.update(
                mapOf(
                    "memberUids" to members + uid,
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

    suspend fun updateRoomPlayback(
        roomId: String,
        playbackActive: Boolean,
        positionMs: Long
    ): Result<Unit> {
        val clean = sanitizeId(roomId)
        val path = "watchRooms/$clean"
        return try {
            requireUserId()
            requireDb().collection("watchRooms").document(clean).update(
                mapOf(
                    "playbackActive" to playbackActive,
                    "positionMs" to positionMs.coerceAtLeast(0L),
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

    suspend fun endWatchRoom(roomId: String): Result<Unit> {
        val clean = sanitizeId(roomId)
        val path = "watchRooms/$clean"
        return try {
            requireUserId()
            requireDb().collection("watchRooms").document(clean).update(
                mapOf(
                    "status" to "ended",
                    "playbackActive" to false,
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

    suspend fun sendRoomMessage(roomId: String, memberUids: List<String>, message: String): Result<Unit> {
        val clean = sanitizeId(roomId)
        val path = "watchRooms/$clean/messages"
        return try {
            val uid = requireUserId()
            val senderName = (currentUser?.displayName ?: "Viewer").take(60)
            val safeMembers = if (uid in memberUids) memberUids else (memberUids + uid)
            val payload = mapOf(
                "senderId" to uid,
                "senderName" to senderName,
                "message" to message.trim().take(500),
                "memberUids" to safeMembers.distinct().take(20),
                "createdAt" to FieldValue.serverTimestamp()
            )
            requireDb().collection("watchRooms").document(clean).collection("messages").add(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observePublicReviews(): Flow<List<CommunityReviewModel>> = flow {
        val db = dbOrNull
        val uid = currentUser?.uid
        if (db == null || uid == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("reviews")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityReviewModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "reviews")
                    }
                    throw error
                }
        )
    }

    suspend fun postReview(
        mediaId: String,
        mediaTitle: String,
        rating: Double,
        content: String,
        containsSpoilers: Boolean
    ): Result<Unit> {
        val path = "reviews"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "userId" to uid,
                "authorName" to (currentUser?.displayName ?: "CINAR Member").take(60),
                "mediaId" to sanitizeId(mediaId),
                "mediaTitle" to mediaTitle.take(200),
                "rating" to rating.coerceIn(0.0, 10.0),
                "content" to content.trim().take(2000),
                "containsSpoilers" to containsSpoilers,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            requireDb().collection("reviews").add(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReview(
        reviewId: String,
        rating: Double,
        content: String,
        containsSpoilers: Boolean
    ): Result<Unit> {
        val clean = sanitizeId(reviewId)
        val path = "reviews/$clean"
        return try {
            requireUserId()
            requireDb().collection("reviews").document(clean).update(
                mapOf(
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "content" to content.trim().take(2000),
                    "containsSpoilers" to containsSpoilers,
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

    suspend fun deleteReview(reviewId: String): Result<Unit> {
        val clean = sanitizeId(reviewId)
        val path = "reviews/$clean"
        return try {
            requireUserId()
            requireDb().collection("reviews").document(clean).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item_0" }
}
