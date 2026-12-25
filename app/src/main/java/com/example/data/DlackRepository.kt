package com.example.data

import android.content.Context
import android.os.Build
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.dataObjects
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DlackRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
    }

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Bootstrap user profile & private settings on first login ---
    suspend fun ensureUserInitialized(
        userId: String,
        defaultDisplayName: String,
        email: String,
    ): Result<Unit> {
        val profileRef = db.collection("profiles").document(userId)
        val settingsRef = db.collection("users").document(userId)
            .collection("private").document("settings")
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Mismatching authenticated user." }
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val cleanName = defaultDisplayName.trim().ifEmpty { "تو يكس" }.take(60)
                val initial = MediaUtils.firstInitial(cleanName, "ت")
                val handle = "dlack_${userId.take(6).lowercase()}"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "username" to handle,
                    "bio" to "",
                    "avatarInitial" to initial,
                    "publicProfile" to true,
                    "onlineVisible" to true,
                    "dlackPlus" to false,
                    "postsCount" to 0L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                profileRef.set(payload).await()
            }

            val settingsSnap = settingsRef.get().await()
            if (!settingsSnap.exists()) {
                val model = listOfNotNull(Build.MANUFACTURER, Build.MODEL)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { "Android" }
                val deviceLabel = "هذا الجهاز • $model".take(100)
                val settingsMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "darkModeLocked" to true,
                    "readReceipts" to true,
                    "showOnlineStatus" to true,
                    "blockedUserIds" to emptyList<String>(),
                    "plusInterest" to false,
                    "dlackPlusActive" to false,
                    "dlackPlusPlan" to "",
                    "stealthMode" to false,
                    "themeMode" to "dark",
                    "language" to "ar",
                    "deviceLabel" to deviceLabel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (email.isNotBlank()) settingsMap["email"] = email.take(200)
                settingsRef.set(settingsMap.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            Result.failure(e)
        }
    }

    // --- Real-time Streams ---
    fun observeMyProfile(userId: String): Flow<PublicProfile?> = flow {
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snap ->
                    snap.toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.GET, path, userId)
        )
    }

    fun observePublicProfiles(userId: String): Flow<List<PublicProfile>> = flow {
        val path = "profiles"
        emitAll(
            db.collection("profiles")
                .whereEqualTo("publicProfile", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeSettings(userId: String): Flow<PrivateSettings?> = flow {
        val path = "users/$userId/private/settings"
        emitAll(
            db.collection("users").document(userId).collection("private").document("settings")
                .snapshots()
                .map { snap ->
                    snap.toObject(PrivateSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.GET, path, userId)
        )
    }

    fun observePosts(userId: String): Flow<List<Post>> = flow {
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Post::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeStories(userId: String): Flow<List<Story>> = flow {
        val path = "stories"
        emitAll(
            db.collection("stories")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Story::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeReels(userId: String): Flow<List<Reel>> = flow {
        val path = "reels"
        emitAll(
            db.collection("reels")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Reel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> = flow {
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId).collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeFollowingIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/following"
        emitAll(
            db.collection("users").document(userId).collection("following")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeComments(userId: String, collection: String, targetId: String): Flow<List<Comment>> = flow {
        val path = "$collection/$targetId/comments"
        emitAll(
            db.collection(collection).document(targetId).collection("comments")
                .whereEqualTo("targetId", targetId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Comment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    // --- Profile & Settings Mutations ---
    suspend fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarDataUrl: String?,
    ): Result<Unit> {
        var docPath = "profiles"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().ifBlank { "تو يكس" }.take(60)
            val cleanHandle = username.trim().replace(" ", "_").ifBlank { "dlack_${uid.take(6).lowercase()}" }.take(40)
            val cleanBio = bio.trim().take(240)
            val ref = db.collection("profiles").document(uid)
            docPath = ref.path
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "username" to cleanHandle,
                "bio" to cleanBio,
                "avatarInitial" to MediaUtils.firstInitial(cleanName, "ت"),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (avatarDataUrl != null) {
                updates["avatarDataUrl"] = avatarDataUrl
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        readReceipts: Boolean? = null,
        showOnlineStatus: Boolean? = null,
        plusInterest: Boolean? = null,
        dlackPlusActive: Boolean? = null,
        dlackPlusPlan: String? = null,
        stealthMode: Boolean? = null,
        themeMode: String? = null,
        language: String? = null,
        blockedUserIds: List<String>? = null,
    ): Result<Unit> {
        var docPath = "users/settings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("private").document("settings")
            docPath = ref.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (readReceipts != null) updates["readReceipts"] = readReceipts
            if (showOnlineStatus != null) {
                updates["showOnlineStatus"] = showOnlineStatus
                db.collection("profiles").document(uid).update(
                    mapOf("onlineVisible" to showOnlineStatus, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            if (plusInterest != null) updates["plusInterest"] = plusInterest
            if (dlackPlusActive != null) {
                updates["dlackPlusActive"] = dlackPlusActive
                db.collection("profiles").document(uid).update(
                    mapOf("dlackPlus" to dlackPlusActive, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            if (dlackPlusPlan != null) updates["dlackPlusPlan"] = dlackPlusPlan.take(30)
            if (stealthMode != null) updates["stealthMode"] = stealthMode
            if (themeMode != null && (themeMode == "dark" || themeMode == "light")) {
                updates["themeMode"] = themeMode
            }
            if (language != null && (language == "ar" || language == "en")) {
                updates["language"] = language
            }
            if (blockedUserIds != null) updates["blockedUserIds"] = blockedUserIds.take(100)
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Follow / Unfollow ---
    suspend fun toggleFollow(
        targetProfile: PublicProfile,
        currentlyFollowing: Boolean,
        myProfile: PublicProfile,
    ): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            if (targetProfile.userId.isBlank() || targetProfile.userId == uid) {
                return Result.success(Unit)
            }
            val followingRef = db.collection("users").document(uid)
                .collection("following").document(targetProfile.userId)
            val followerRef = db.collection("users").document(targetProfile.userId)
                .collection("followers").document(uid)
            val myRef = db.collection("profiles").document(uid)
            val targetRef = db.collection("profiles").document(targetProfile.userId)
            docPath = targetRef.path

            val batch = db.batch()
            if (currentlyFollowing) {
                batch.delete(followingRef)
                batch.delete(followerRef)
                batch.update(
                    myRef,
                    mapOf(
                        "followingCount" to (myProfile.followingCount - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    targetRef,
                    mapOf(
                        "followersCount" to (targetProfile.followersCount - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                val edgeMe = mapOf(
                    "userId" to uid,
                    "targetId" to targetProfile.userId,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                batch.set(followingRef, edgeMe)
                batch.set(followerRef, edgeMe)
                batch.update(
                    myRef,
                    mapOf(
                        "followingCount" to myProfile.followingCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    targetRef,
                    mapOf(
                        "followersCount" to targetProfile.followersCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()

            if (!currentlyFollowing) {
                sendNotification(
                    recipientId = targetProfile.userId,
                    actor = myProfile,
                    type = "follow",
                    title = "متابع جديد",
                    body = "بدأ ${myProfile.displayName} بمتابعتك",
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Content Creation ---
    suspend fun createPost(
        author: PublicProfile,
        caption: String,
        mediaDataUrl: String?,
        accentPalette: Long,
    ): Result<Unit> {
        val docRef = db.collection("posts").document()
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim()
            require(cleanCaption.isNotEmpty()) { "يرجى كتابة محتوى المنشور." }
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to author.displayName.ifBlank { "تو يكس" }.take(60),
                "authorInitial" to author.avatarInitial.ifBlank { "ت" }.take(4),
                "authorAvatarDataUrl" to author.avatarDataUrl,
                "caption" to cleanCaption.take(1000),
                "mediaDataUrl" to mediaDataUrl,
                "accentPalette" to accentPalette.coerceIn(0L, 7L),
                "visibility" to "public",
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            val batch = db.batch()
            batch.set(docRef, payload)
            batch.update(
                db.collection("profiles").document(uid),
                mapOf(
                    "postsCount" to author.postsCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(post: Post, myProfile: PublicProfile): Result<Unit> {
        val docRef = db.collection("posts").document(post.id)
        return try {
            val uid = requireUserId()
            check(post.authorId == uid)
            val batch = db.batch()
            batch.delete(docRef)
            batch.update(
                db.collection("profiles").document(uid),
                mapOf(
                    "postsCount" to (myProfile.postsCount - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createStory(
        author: PublicProfile,
        caption: String,
        mediaDataUrl: String?,
        accentPalette: Long,
    ): Result<Unit> {
        val docRef = db.collection("stories").document()
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim()
            require(cleanCaption.isNotEmpty()) { "يرجى إضافة نص للستوري." }
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to author.displayName.ifBlank { "تو يكس" }.take(60),
                "authorInitial" to author.avatarInitial.ifBlank { "ت" }.take(4),
                "authorAvatarDataUrl" to author.avatarDataUrl,
                "caption" to cleanCaption.take(300),
                "mediaDataUrl" to mediaDataUrl,
                "accentPalette" to accentPalette.coerceIn(0L, 7L),
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createReel(
        author: PublicProfile,
        caption: String,
        soundLabel: String,
        mediaDataUrl: String?,
        accentPalette: Long,
    ): Result<Unit> {
        val docRef = db.collection("reels").document()
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim()
            require(cleanCaption.isNotEmpty()) { "يرجى إضافة وصف للريلز." }
            val cleanSound = soundLabel.trim().ifBlank { "صوت أصلي • Dlack" }.take(100)
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to author.displayName.ifBlank { "تو يكس" }.take(60),
                "authorInitial" to author.avatarInitial.ifBlank { "ت" }.take(4),
                "authorAvatarDataUrl" to author.avatarDataUrl,
                "caption" to cleanCaption.take(500),
                "soundLabel" to cleanSound,
                "mediaDataUrl" to mediaDataUrl,
                "accentPalette" to accentPalette.coerceIn(0L, 7L),
                "visibility" to "public",
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Likes & Comments ---
    suspend fun isLiked(collection: String, targetId: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            db.collection(collection).document(targetId)
                .collection("likes").document(uid).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun toggleLike(
        collection: String,
        targetId: String,
        authorId: String,
        currentLikesCount: Long,
        actor: PublicProfile,
    ): Result<Boolean> {
        val targetRef = db.collection(collection).document(targetId)
        return try {
            val uid = requireUserId()
            val likeRef = targetRef.collection("likes").document(uid)
            val alreadyLiked = likeRef.get().await().exists()
            val batch = db.batch()
            if (alreadyLiked) {
                batch.delete(likeRef)
                batch.update(
                    targetRef,
                    mapOf(
                        "likesCount" to (currentLikesCount - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "targetId" to targetId,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    targetRef,
                    mapOf(
                        "likesCount" to currentLikesCount + 1L,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()

            if (!alreadyLiked && authorId != uid && authorId.isNotBlank()) {
                val noun = if (collection == "reels") "بالريلز الخاص بك" else "بمنشورك"
                sendNotification(
                    recipientId = authorId,
                    actor = actor,
                    type = "like",
                    title = "إعجاب جديد",
                    body = "أعجب ${actor.displayName} $noun",
                )
            }
            Result.success(!alreadyLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, targetRef.path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        collection: String,
        targetId: String,
        targetAuthorId: String,
        currentCommentsCount: Long,
        actor: PublicProfile,
        text: String,
        parentCommentId: String = "",
        replyToAuthorName: String = "",
        replyToAuthorId: String = "",
    ): Result<Unit> {
        val targetRef = db.collection(collection).document(targetId)
        val commentRef = targetRef.collection("comments").document()
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.isNotEmpty()) { "يرجى كتابة تعليق." }
            val commentPayload = mutableMapOf<String, Any>(
                "targetId" to targetId,
                "authorId" to uid,
                "authorName" to actor.displayName.ifBlank { "تو يكس" }.take(60),
                "authorInitial" to actor.avatarInitial.ifBlank { "ت" }.take(4),
                "text" to cleanText.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (parentCommentId.isNotBlank()) {
                commentPayload["parentCommentId"] = parentCommentId.take(128)
            }
            if (replyToAuthorName.isNotBlank()) {
                commentPayload["replyToAuthorName"] = replyToAuthorName.take(60)
            }
            val batch = db.batch()
            batch.set(commentRef, commentPayload)
            batch.update(
                targetRef,
                mapOf(
                    "commentsCount" to currentCommentsCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()

            val isReply = parentCommentId.isNotBlank() && replyToAuthorId.isNotBlank() && replyToAuthorId != uid
            if (isReply) {
                sendNotification(
                    recipientId = replyToAuthorId,
                    actor = actor,
                    type = "comment",
                    title = "رد على تعليقك",
                    body = "${actor.displayName}: ${cleanText.take(80)}",
                )
            } else if (targetAuthorId != uid && targetAuthorId.isNotBlank()) {
                sendNotification(
                    recipientId = targetAuthorId,
                    actor = actor,
                    type = "comment",
                    title = "تعليق جديد",
                    body = "${actor.displayName}: ${cleanText.take(80)}",
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, commentRef.path)
            Result.failure(e)
        }
    }

    // --- Conversations & Direct Messaging ---
    suspend fun createConversation(
        me: PublicProfile,
        members: List<PublicProfile>,
        groupTitle: String,
        groupChat: Boolean,
    ): Result<String> {
        val convRef = db.collection("conversations").document()
        return try {
            val uid = requireUserId()
            val uniqueMembers = (listOf(me) + members).distinctBy { it.userId }.take(20)
            require(uniqueMembers.size >= 2) { "اختر مستخدماً واحداً على الأقل لبدء المحادثة." }
            val memberUids = uniqueMembers.map { it.userId }
            val memberNames = uniqueMembers.associate { it.userId to it.displayName.ifBlank { "مستخدم" }.take(60) }
            val title = groupTitle.trim().ifBlank {
                if (groupChat) "مجموعة Dlack" else members.first().displayName
            }.take(80)
            val payload = mapOf(
                "creatorId" to uid,
                "title" to title,
                "groupChat" to groupChat,
                "memberUids" to memberUids,
                "memberNames" to memberNames,
                "lastMessageText" to "",
                "lastMessageSenderId" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            convRef.set(payload).await()
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        conversation: Conversation,
        sender: PublicProfile,
        text: String,
    ): Result<Unit> {
        val convRef = db.collection("conversations").document(conversation.id)
        val msgRef = convRef.collection("messages").document()
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.isNotEmpty())
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "conversationId" to conversation.id,
                    "senderId" to uid,
                    "senderName" to sender.displayName.ifBlank { "تو يكس" }.take(60),
                    "text" to cleanText.take(1000),
                    "memberUids" to conversation.memberUids,
                    "readBy" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                convRef,
                mapOf(
                    "lastMessageText" to cleanText.take(500),
                    "lastMessageSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()

            conversation.memberUids.filter { it != uid }.forEach { recipientId ->
                sendNotification(
                    recipientId = recipientId,
                    actor = sender,
                    type = "message",
                    title = "رسالة جديدة",
                    body = "${sender.displayName}: ${cleanText.take(80)}",
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- Notifications ---
    private suspend fun sendNotification(
        recipientId: String,
        actor: PublicProfile,
        type: String,
        title: String,
        body: String,
    ) {
        if (recipientId.isBlank() || recipientId == actor.userId) return
        val notifRef = db.collection("users").document(recipientId)
            .collection("notifications").document()
        try {
            notifRef.set(
                mapOf(
                    "recipientId" to recipientId,
                    "actorId" to actor.userId,
                    "actorName" to actor.displayName.ifBlank { "مستخدم" }.take(60),
                    "actorInitial" to actor.avatarInitial.ifBlank { "ت" }.take(4),
                    "type" to type,
                    "title" to title.take(100),
                    "body" to body.take(240),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, notifRef.path)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        var docPath = "users/notifications/$notifId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notifId)
            docPath = ref.path
            ref.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Marketplace ---
    fun observeMarketplaceItems(userId: String): Flow<List<MarketplaceItem>> = flow {
        val path = "marketplace"
        emitAll(
            db.collection("marketplace")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketplaceItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    suspend fun createMarketplaceItem(
        seller: PublicProfile,
        title: String,
        description: String,
        price: Long,
        category: String,
        condition: String,
        location: String,
        mediaDataUrl: String?,
        accentPalette: Long,
    ): Result<Unit> {
        val docRef = db.collection("marketplace").document()
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanTitle.isNotEmpty()) { "يرجى إدخال عنوان المنتج." }
            require(cleanDesc.isNotEmpty()) { "يرجى إدخال وصف المنتج." }
            val payload = mutableMapOf<String, Any?>(
                "sellerId" to uid,
                "sellerName" to seller.displayName.ifBlank { "تو يكس" }.take(60),
                "sellerUsername" to seller.username.take(40),
                "sellerInitial" to seller.avatarInitial.ifBlank { "ت" }.take(4),
                "sellerAvatarDataUrl" to seller.avatarDataUrl,
                "sellerDlackPlus" to seller.dlackPlus,
                "title" to cleanTitle.take(100),
                "description" to cleanDesc.take(1000),
                "price" to price.coerceIn(0L, 100_000_000L),
                "currency" to "ر.س",
                "category" to category.trim().ifBlank { "إلكترونيات" }.take(40),
                "condition" to condition.trim().ifBlank { "جديد" }.take(40),
                "location" to location.trim().ifBlank { "الرياض" }.take(60),
                "mediaDataUrl" to mediaDataUrl,
                "accentPalette" to accentPalette.coerceIn(0L, 7L),
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMarketplaceItem(item: MarketplaceItem): Result<Unit> {
        val docRef = db.collection("marketplace").document(item.id)
        return try {
            val uid = requireUserId()
            check(item.sellerId == uid)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Real-time Audio & Video Calls Signaling ---
    fun observeCalls(userId: String): Flow<List<CallSession>> = flow {
        val path = "calls"
        emitAll(
            db.collection("calls")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    suspend fun startCall(
        caller: PublicProfile,
        receiver: PublicProfile,
        callType: String,
    ): Result<CallSession> {
        val callRef = db.collection("calls").document()
        return try {
            val uid = requireUserId()
            val safeType = if (callType == "video") "video" else "audio"
            val payload = mapOf(
                "callerId" to uid,
                "callerName" to caller.displayName.ifBlank { "تو يكس" }.take(60),
                "callerInitial" to caller.avatarInitial.ifBlank { "ت" }.take(4),
                "receiverId" to receiver.userId,
                "receiverName" to receiver.displayName.ifBlank { "مستخدم" }.take(60),
                "receiverInitial" to receiver.avatarInitial.ifBlank { "م" }.take(4),
                "participantUids" to listOf(uid, receiver.userId),
                "callType" to safeType,
                "status" to "ringing",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            callRef.set(payload).await()

            val callLabel = if (safeType == "video") "مكالمة فيديو واردة" else "مكالمة صوتية واردة"
            sendNotification(
                recipientId = receiver.userId,
                actor = caller,
                type = "call",
                title = callLabel,
                body = "${caller.displayName} يتصل بك الآن",
            )

            Result.success(
                CallSession(
                    id = callRef.id,
                    callerId = uid,
                    callerName = caller.displayName.ifBlank { "تو يكس" },
                    callerInitial = caller.avatarInitial.ifBlank { "ت" },
                    receiverId = receiver.userId,
                    receiverName = receiver.displayName.ifBlank { "مستخدم" },
                    receiverInitial = receiver.avatarInitial.ifBlank { "م" },
                    participantUids = listOf(uid, receiver.userId),
                    callType = safeType,
                    status = "ringing",
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, callRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> {
        val callRef = db.collection("calls").document(callId)
        return try {
            requireUserId()
            require(status in setOf("ringing", "active", "ended", "declined", "missed"))
            callRef.update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, callRef.path)
            Result.failure(e)
        }
    }

    // --- Live Streaming & Live Chat ---
    fun observeLiveStreams(userId: String): Flow<List<LiveStream>> = flow {
        val path = "live_streams"
        emitAll(
            db.collection("live_streams")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveStream::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "live" }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observeLiveMessages(userId: String, streamId: String): Flow<List<LiveChatMessage>> = flow {
        val path = "live_streams/$streamId/messages"
        emitAll(
            db.collection("live_streams").document(streamId).collection("messages")
                .whereEqualTo("streamId", streamId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    suspend fun startLiveStream(
        host: PublicProfile,
        title: String,
        accentPalette: Long,
    ): Result<LiveStream> {
        val streamRef = db.collection("live_streams").document()
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "بث مباشر" }.take(100)
            val palette = accentPalette.coerceIn(0L, 7L)
            val payload = mutableMapOf<String, Any?>(
                "hostId" to uid,
                "hostName" to host.displayName.ifBlank { "تو يكس" }.take(60),
                "hostInitial" to host.avatarInitial.ifBlank { "ت" }.take(4),
                "hostAvatarDataUrl" to host.avatarDataUrl,
                "hostDlackPlus" to host.dlackPlus,
                "title" to cleanTitle,
                "accentPalette" to palette,
                "status" to "live",
                "visibility" to "public",
                "viewersCount" to 0L,
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            streamRef.set(payload).await()
            Result.success(
                LiveStream(
                    id = streamRef.id,
                    hostId = uid,
                    hostName = host.displayName.ifBlank { "تو يكس" },
                    hostInitial = host.avatarInitial.ifBlank { "ت" },
                    hostAvatarDataUrl = host.avatarDataUrl,
                    hostDlackPlus = host.dlackPlus,
                    title = cleanTitle,
                    accentPalette = palette,
                    status = "live",
                    visibility = "public",
                    viewersCount = 0L,
                    likesCount = 0L,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun endLiveStream(streamId: String): Result<Unit> {
        val streamRef = db.collection("live_streams").document(streamId)
        return try {
            requireUserId()
            streamRef.update(
                mapOf(
                    "status" to "ended",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, streamRef.path)
            Result.failure(e)
        }
    }

    suspend fun adjustLiveViewers(streamId: String, delta: Long, currentCount: Long): Result<Unit> {
        val streamRef = db.collection("live_streams").document(streamId)
        return try {
            requireUserId()
            val safeDelta = if (delta >= 0L) 1L else -1L
            val next = (currentCount + safeDelta).coerceAtLeast(0L)
            if (next == currentCount) return Result.success(Unit)
            streamRef.update(
                mapOf(
                    "viewersCount" to next,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun incrementLiveLikes(streamId: String, currentLikes: Long): Result<Unit> {
        val streamRef = db.collection("live_streams").document(streamId)
        return try {
            requireUserId()
            streamRef.update(
                mapOf(
                    "likesCount" to (currentLikes + 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendLiveMessage(
        streamId: String,
        sender: PublicProfile,
        text: String,
    ): Result<Unit> {
        val msgRef = db.collection("live_streams").document(streamId).collection("messages").document()
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.isNotEmpty())
            msgRef.set(
                mapOf(
                    "streamId" to streamId,
                    "senderId" to uid,
                    "senderName" to sender.displayName.ifBlank { "تو يكس" }.take(60),
                    "senderInitial" to sender.avatarInitial.ifBlank { "ت" }.take(4),
                    "text" to cleanText.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }
}
