package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CallSession
import com.example.data.ChatMessage
import com.example.data.Comment
import com.example.data.Conversation
import com.example.data.DlackRepository
import com.example.data.DlackSeedData
import com.example.data.LiveChatMessage
import com.example.data.LiveStream
import com.example.data.MarketplaceItem
import com.example.data.MediaUtils
import com.example.data.NotificationItem
import com.example.data.Post
import com.example.data.PrivateSettings
import com.example.data.PublicProfile
import com.example.data.Reel
import com.example.data.Story
import com.example.data.UiState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DlackViewModel(
    private val repository: DlackRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String,
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _activeCommentTarget = MutableStateFlow<Pair<String, String>?>(null)
    val activeCommentTarget: StateFlow<Pair<String, String>?> = _activeCommentTarget.asStateFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _viewingProfileId = MutableStateFlow<String?>(null)
    val viewingProfileId: StateFlow<String?> = _viewingProfileId.asStateFlow()

    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
    val likedIds: StateFlow<Set<String>> = _likedIds.asStateFlow()

    private val _savedListingIds = MutableStateFlow<Set<String>>(setOf("seed_mkt_1"))
    val savedListingIds: StateFlow<Set<String>> = _savedListingIds.asStateFlow()

    // Local interactive deltas for seeded community items (merged cleanly with live Firestore state)
    private val _seedLikeDeltas = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _seedComments = MutableStateFlow<Map<String, List<Comment>>>(DlackSeedData.sampleComments)
    private val _seedFollowingIds = MutableStateFlow<Set<String>>(setOf("seed_khalid"))
    private val _seedConversations = MutableStateFlow<List<Conversation>>(
        DlackSeedData.sampleConversations(currentUserId, initialDisplayName.ifBlank { "تو يكس" })
    )
    private val _seedMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        DlackSeedData.sampleMessages(currentUserId)
    )
    private val _seedNotifications = MutableStateFlow<List<NotificationItem>>(
        DlackSeedData.sampleNotifications(currentUserId)
    )
    private val _localPlusActive = MutableStateFlow<Boolean?>(null)
    private val _localPlusPlan = MutableStateFlow<String?>(null)
    private val _localStealthMode = MutableStateFlow<Boolean?>(null)
    private val _localReadReceipts = MutableStateFlow<Boolean?>(null)
    private val _localOnlineStatus = MutableStateFlow<Boolean?>(null)
    private val _localBlockedIds = MutableStateFlow<List<String>?>(null)
    private val _localThemeMode = MutableStateFlow<String?>(null)
    private val _localLanguage = MutableStateFlow<String?>(null)
    private val _activeCall = MutableStateFlow<CallSession?>(null)
    val activeCall: StateFlow<CallSession?> = _activeCall.asStateFlow()
    private val _dismissedCallIds = MutableStateFlow<Set<String>>(emptySet())
    private val _activeLiveStream = MutableStateFlow<LiveStream?>(null)
    val activeLiveStream: StateFlow<LiveStream?> = _activeLiveStream.asStateFlow()
    private val _liveHeartPulse = MutableStateFlow(0L)
    val liveHeartPulse: StateFlow<Long> = _liveHeartPulse.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(
                userId = currentUserId,
                defaultDisplayName = initialDisplayName.ifBlank { "تو يكس" },
                email = initialEmail,
            )
        }
    }

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل البيانات"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val rawMyProfile: StateFlow<UiState<PublicProfile?>> =
        repository.observeMyProfile(currentUserId).asUiState("myProfile")

    private val rawAllProfiles: StateFlow<UiState<List<PublicProfile>>> =
        repository.observePublicProfiles(currentUserId).asUiState("allProfiles")

    private val rawSettings: StateFlow<UiState<PrivateSettings?>> =
        repository.observeSettings(currentUserId).asUiState("settings")

    private val rawPosts: StateFlow<UiState<List<Post>>> =
        repository.observePosts(currentUserId).asUiState("posts")

    private val rawStories: StateFlow<UiState<List<Story>>> =
        repository.observeStories(currentUserId).asUiState("stories")

    private val rawReels: StateFlow<UiState<List<Reel>>> =
        repository.observeReels(currentUserId).asUiState("reels")

    private val rawConversations: StateFlow<UiState<List<Conversation>>> =
        repository.observeConversations(currentUserId).asUiState("conversations")

    private val rawNotifications: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).asUiState("notifications")

    private val rawFollowingIds: StateFlow<UiState<Set<String>>> =
        repository.observeFollowingIds(currentUserId).asUiState("followingIds")

    private val rawMarketplaceItems: StateFlow<UiState<List<MarketplaceItem>>> =
        repository.observeMarketplaceItems(currentUserId).asUiState("marketplace")

    private val rawCalls: StateFlow<UiState<List<CallSession>>> =
        repository.observeCalls(currentUserId).asUiState("calls")

    private val rawLiveStreams: StateFlow<UiState<List<LiveStream>>> =
        repository.observeLiveStreams(currentUserId).asUiState("liveStreams")

    val liveStreams: StateFlow<List<LiveStream>> = rawLiveStreams.map { state ->
        (state as? UiState.Success)?.data ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeLiveMessages: StateFlow<List<LiveChatMessage>> = _activeLiveStream.flatMapLatest { stream ->
        if (stream == null || stream.id.startsWith("pending_live_")) {
            flowOf(emptyList())
        } else {
            repository.observeLiveMessages(currentUserId, stream.id)
                .catch { emit(emptyList()) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    init {
        viewModelScope.launch {
            rawCalls.collect { state ->
                val active = _activeCall.value ?: return@collect
                if (DlackSeedData.isSeedId(active.id) || active.id.startsWith("preview_call_")) return@collect
                val remoteList = (state as? UiState.Success)?.data ?: return@collect
                val updated = remoteList.firstOrNull { it.id == active.id } ?: return@collect
                if (updated.status in setOf("ended", "declined", "missed")) {
                    _activeCall.value = null
                    _feedbackMessage.value = when (updated.status) {
                        "declined" -> "تم رفض المكالمة"
                        "missed" -> "لم يتم الرد على المكالمة"
                        else -> "انتهت المكالمة"
                    }
                } else if (updated.status != active.status) {
                    _activeCall.value = updated
                }
            }
        }
        viewModelScope.launch {
            rawLiveStreams.collect { state ->
                val active = _activeLiveStream.value ?: return@collect
                if (active.id.startsWith("pending_live_")) return@collect
                val remoteList = (state as? UiState.Success)?.data ?: return@collect
                val updated = remoteList.firstOrNull { it.id == active.id }
                if (updated != null) {
                    _activeLiveStream.value = updated
                } else if (active.hostId != currentUserId) {
                    _activeLiveStream.value = null
                    _feedbackMessage.value = msg("انتهى البث المباشر", "Live stream ended")
                }
            }
        }
    }

    // --- Real-time incoming call (for signed-in users via Firestore /calls/{callId}) ---
    val incomingCall: StateFlow<CallSession?> = combine(
        rawCalls,
        _activeCall,
        _dismissedCallIds,
    ) { remoteState, currentActive, dismissed ->
        if (currentActive != null) return@combine null
        val list = (remoteState as? UiState.Success)?.data ?: return@combine null
        list.firstOrNull { call ->
            call.receiverId == currentUserId &&
                call.status == "ringing" &&
                !dismissed.contains(call.id)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    // --- Unified Settings (merges Firestore + immediate optimistic toggle) ---
    val settings: StateFlow<PrivateSettings> = combine(
        rawSettings,
        _localPlusActive,
        _localPlusPlan,
        combine(_localStealthMode, _localThemeMode, _localLanguage) { s, t, l -> Triple(s, t, l) },
        combine(_localReadReceipts, _localOnlineStatus, _localBlockedIds) { r, o, b -> Triple(r, o, b) },
    ) { remoteState, plusActive, plusPlan, appearance, toggles ->
        val remote = (remoteState as? UiState.Success)?.data ?: PrivateSettings(userId = currentUserId)
        remote.copy(
            dlackPlusActive = plusActive ?: remote.dlackPlusActive,
            dlackPlusPlan = plusPlan ?: remote.dlackPlusPlan,
            stealthMode = appearance.first ?: remote.stealthMode,
            themeMode = appearance.second ?: remote.themeMode.ifBlank { "dark" },
            language = appearance.third ?: remote.language.ifBlank { "ar" },
            readReceipts = toggles.first ?: remote.readReceipts,
            showOnlineStatus = toggles.second ?: remote.showOnlineStatus,
            blockedUserIds = toggles.third ?: remote.blockedUserIds,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PrivateSettings(userId = currentUserId),
    )

    // --- Unified Following IDs ---
    val followingIds: StateFlow<Set<String>> = combine(rawFollowingIds, _seedFollowingIds) { remoteState, seedSet ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptySet()
        remote + seedSet
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), setOf("seed_khalid"))

    // --- Unified Own Profile ---
    val myProfile: StateFlow<PublicProfile> = combine(
        rawMyProfile,
        settings,
        _seedFollowingIds,
    ) { remoteState, curSettings, seedFollows ->
        val base = (remoteState as? UiState.Success)?.data ?: PublicProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName.ifBlank { "تو يكس" },
            username = "dlack_${currentUserId.take(6).lowercase()}",
            bio = "صانع محتوى على Dlack",
            avatarInitial = MediaUtils.firstInitial(initialDisplayName.ifBlank { "تو يكس" }, "ت"),
        )
        base.copy(
            dlackPlus = base.dlackPlus || curSettings.dlackPlusActive,
            onlineVisible = curSettings.showOnlineStatus && !curSettings.stealthMode,
            followingCount = base.followingCount + seedFollows.size,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        PublicProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName.ifBlank { "تو يكس" },
            username = "dlack_${currentUserId.take(6).lowercase()}",
            avatarInitial = "ت",
        ),
    )

    // --- Unified All Profiles (Real Firestore + Arabic Seed Community) ---
    val allProfiles: StateFlow<List<PublicProfile>> = combine(
        rawAllProfiles,
        _seedFollowingIds,
        myProfile,
    ) { remoteState, seedFollows, me ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        val seeded = DlackSeedData.sampleProfiles.map { p ->
            val extra = if (seedFollows.contains(p.userId)) 1L else 0L
            p.copy(followersCount = p.followersCount + extra)
        }
        val merged = (listOf(me) + remote.filter { it.userId != currentUserId } + seeded)
            .distinctBy { it.userId }
        merged
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        DlackSeedData.sampleProfiles,
    )

    // --- Unified Posts ---
    val posts: StateFlow<List<Post>> = combine(
        rawPosts,
        _seedLikeDeltas,
        _seedComments,
    ) { remoteState, deltas, seedCommentsMap ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        val seeded = DlackSeedData.samplePosts.map { post ->
            val likeDelta = deltas["posts:${post.id}"] ?: 0L
            val commentsCount = seedCommentsMap[post.id]?.size?.toLong() ?: post.commentsCount
            post.copy(
                likesCount = (post.likesCount + likeDelta).coerceAtLeast(0L),
                commentsCount = commentsCount,
            )
        }
        (remote + seeded).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DlackSeedData.samplePosts)

    // --- Unified Stories ---
    val stories: StateFlow<List<Story>> = rawStories.map { remoteState ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        (remote + DlackSeedData.sampleStories).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DlackSeedData.sampleStories)

    // --- Unified Reels ---
    val reels: StateFlow<List<Reel>> = combine(
        rawReels,
        _seedLikeDeltas,
        _seedComments,
    ) { remoteState, deltas, seedCommentsMap ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        val seeded = DlackSeedData.sampleReels.map { reel ->
            val likeDelta = deltas["reels:${reel.id}"] ?: 0L
            val commentsCount = seedCommentsMap[reel.id]?.size?.toLong() ?: reel.commentsCount
            reel.copy(
                likesCount = (reel.likesCount + likeDelta).coerceAtLeast(0L),
                commentsCount = commentsCount,
            )
        }
        (remote + seeded).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DlackSeedData.sampleReels)

    // --- Unified Marketplace Items ---
    val marketplaceItems: StateFlow<List<MarketplaceItem>> = rawMarketplaceItems.map { remoteState ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        (remote + DlackSeedData.sampleMarketplaceItems).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        DlackSeedData.sampleMarketplaceItems,
    )

    // --- Unified Conversations ---
    val conversations: StateFlow<List<Conversation>> = combine(
        rawConversations,
        _seedConversations,
    ) { remoteState, seedConvs ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        (remote + seedConvs).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        DlackSeedData.sampleConversations(currentUserId, initialDisplayName.ifBlank { "تو يكس" }),
    )

    // --- Unified Notifications ---
    val notifications: StateFlow<List<NotificationItem>> = combine(
        rawNotifications,
        _seedNotifications,
    ) { remoteState, seedNotifs ->
        val remote = (remoteState as? UiState.Success)?.data ?: emptyList()
        (remote + seedNotifs).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        DlackSeedData.sampleNotifications(currentUserId),
    )

    // --- Active Comments (supports both real Firestore & seeded items) ---
    val activeComments: StateFlow<List<Comment>> = _activeCommentTarget.flatMapLatest { target ->
        if (target == null) flowOf(emptyList())
        else if (DlackSeedData.isSeedId(target.second)) {
            _seedComments.map { it[target.second] ?: emptyList() }
        } else {
            repository.observeComments(currentUserId, target.first, target.second)
                .catch { emit(emptyList()) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    // --- Active Messages (supports both real Firestore & seeded chats) ---
    val activeMessages: StateFlow<List<ChatMessage>> = _activeConversationId.flatMapLatest { convId ->
        if (convId == null) flowOf(emptyList())
        else if (DlackSeedData.isSeedId(convId)) {
            _seedMessages.map { it[convId] ?: emptyList() }
        } else {
            repository.observeMessages(currentUserId, convId)
                .catch { emit(emptyList()) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    fun currentProfileOrDefault(): PublicProfile = myProfile.value

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun postFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun openComments(collection: String, targetId: String) {
        _activeCommentTarget.value = collection to targetId
    }

    fun closeComments() {
        _activeCommentTarget.value = null
    }

    fun openConversation(conversationId: String) {
        _activeConversationId.value = conversationId
    }

    fun closeConversation() {
        _activeConversationId.value = null
    }

    fun openUserProfile(userId: String) {
        _viewingProfileId.value = userId
    }

    fun closeUserProfile() {
        _viewingProfileId.value = null
    }

    fun findProfileById(userId: String): PublicProfile? =
        allProfiles.value.firstOrNull { it.userId == userId }

    fun isUserDlackPlus(userId: String): Boolean =
        findProfileById(userId)?.dlackPlus == true

    fun checkLiked(collection: String, targetId: String) {
        if (targetId.isBlank() || DlackSeedData.isSeedId(targetId)) return
        if (_likedIds.value.contains("$collection:$targetId")) return
        viewModelScope.launch {
            if (repository.isLiked(collection, targetId)) {
                _likedIds.value = _likedIds.value + "$collection:$targetId"
            }
        }
    }

    fun createPost(caption: String, mediaDataUrl: String?, accentPalette: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createPost(currentProfileOrDefault(), caption, mediaDataUrl, accentPalette)
                .onSuccess {
                    _feedbackMessage.value = "تم نشر المنشور بنجاح"
                    onDone()
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "تعذر نشر المنشور"
                }
        }
    }

    fun deletePost(post: Post) {
        if (DlackSeedData.isSeedId(post.id)) return
        viewModelScope.launch {
            repository.deletePost(post, currentProfileOrDefault())
                .onSuccess { _feedbackMessage.value = "تم حذف المنشور" }
                .onFailure { _feedbackMessage.value = "تعذر حذف المنشور" }
        }
    }

    fun createStory(caption: String, mediaDataUrl: String?, accentPalette: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createStory(currentProfileOrDefault(), caption, mediaDataUrl, accentPalette)
                .onSuccess {
                    _feedbackMessage.value = "تمت إضافة الستوري بنجاح"
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "تعذرت إضافة الستوري" }
        }
    }

    fun createReel(
        caption: String,
        soundLabel: String,
        mediaDataUrl: String?,
        accentPalette: Long,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.createReel(currentProfileOrDefault(), caption, soundLabel, mediaDataUrl, accentPalette)
                .onSuccess {
                    _feedbackMessage.value = "تم نشر الريلز بنجاح"
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "تعذر نشر الريلز" }
        }
    }

    fun toggleLike(collection: String, targetId: String, authorId: String, currentCount: Long) {
        val key = "$collection:$targetId"
        if (DlackSeedData.isSeedId(targetId)) {
            val currentlyLiked = _likedIds.value.contains(key)
            _likedIds.value = if (currentlyLiked) _likedIds.value - key else _likedIds.value + key
            val curDelta = _seedLikeDeltas.value[key] ?: 0L
            _seedLikeDeltas.value = _seedLikeDeltas.value + (key to (curDelta + if (currentlyLiked) -1L else 1L))
            return
        }
        viewModelScope.launch {
            repository.toggleLike(collection, targetId, authorId, currentCount, currentProfileOrDefault())
                .onSuccess { liked ->
                    _likedIds.value = if (liked) _likedIds.value + key else _likedIds.value - key
                }
                .onFailure {
                    _feedbackMessage.value = "تعذر تحديث الإعجاب"
                }
        }
    }

    fun addComment(
        collection: String,
        targetId: String,
        authorId: String,
        currentCount: Long,
        text: String,
        parentCommentId: String = "",
        replyToAuthorName: String = "",
        replyToAuthorId: String = "",
        onDone: () -> Unit = {},
    ) {
        val me = currentProfileOrDefault()
        if (DlackSeedData.isSeedId(targetId)) {
            val newComment = Comment(
                id = "local_c_${System.currentTimeMillis()}",
                targetId = targetId,
                authorId = currentUserId,
                authorName = me.displayName,
                authorInitial = me.avatarInitial,
                text = text.trim(),
                parentCommentId = parentCommentId,
                replyToAuthorName = replyToAuthorName,
                createdAt = Timestamp.now(),
            )
            val existing = _seedComments.value[targetId] ?: emptyList()
            _seedComments.value = _seedComments.value + (targetId to (existing + newComment))
            onDone()
            return
        }
        viewModelScope.launch {
            repository.addComment(
                collection = collection,
                targetId = targetId,
                targetAuthorId = authorId,
                currentCommentsCount = currentCount,
                actor = me,
                text = text,
                parentCommentId = parentCommentId,
                replyToAuthorName = replyToAuthorName,
                replyToAuthorId = replyToAuthorId,
            )
                .onSuccess { onDone() }
                .onFailure { _feedbackMessage.value = "تعذر إضافة التعليق" }
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarDataUrl: String?,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.updateProfile(displayName, username, bio, avatarDataUrl)
                .onSuccess {
                    _feedbackMessage.value = "تم حفظ التعديلات"
                    onDone()
                }
                .onFailure { _feedbackMessage.value = "تعذر حفظ التعديلات" }
        }
    }

    fun activateDlackPlus(plan: String, onDone: () -> Unit = {}) {
        _localPlusActive.value = true
        _localPlusPlan.value = plan
        viewModelScope.launch {
            repository.updatePrivacySettings(
                plusInterest = true,
                dlackPlusActive = true,
                dlackPlusPlan = plan,
            )
            // Add celebratory notification locally
            val welcome = NotificationItem(
                id = "local_plus_${System.currentTimeMillis()}",
                recipientId = currentUserId,
                actorId = currentUserId,
                actorName = "+Dlack",
                actorInitial = "D",
                type = "reel",
                title = "مرحباً بك في +Dlack",
                body = "تم تفعيل شارتك الذهبية ومزايا الخصوصية والألوان الحصرية بنجاح.",
                read = false,
                createdAt = Timestamp.now(),
            )
            _seedNotifications.value = listOf(welcome) + _seedNotifications.value
            _feedbackMessage.value = "تم تفعيل عضوية +Dlack بنجاح!"
            onDone()
        }
    }

    fun cancelDlackPlus() {
        _localPlusActive.value = false
        _localPlusPlan.value = ""
        _localStealthMode.value = false
        viewModelScope.launch {
            repository.updatePrivacySettings(
                dlackPlusActive = false,
                dlackPlusPlan = "",
                stealthMode = false,
            )
            _feedbackMessage.value = "تم إلغاء عضوية +Dlack"
        }
    }

    fun updatePrivacy(
        readReceipts: Boolean? = null,
        showOnlineStatus: Boolean? = null,
        plusInterest: Boolean? = null,
        stealthMode: Boolean? = null,
        themeMode: String? = null,
        language: String? = null,
        blockedUserIds: List<String>? = null,
    ) {
        if (readReceipts != null) _localReadReceipts.value = readReceipts
        if (showOnlineStatus != null) _localOnlineStatus.value = showOnlineStatus
        if (stealthMode != null) _localStealthMode.value = stealthMode
        if (themeMode != null && (themeMode == "dark" || themeMode == "light")) {
            _localThemeMode.value = themeMode
        }
        if (language != null && (language == "ar" || language == "en")) {
            _localLanguage.value = language
        }
        if (blockedUserIds != null) _localBlockedIds.value = blockedUserIds
        viewModelScope.launch {
            repository.updatePrivacySettings(
                readReceipts = readReceipts,
                showOnlineStatus = showOnlineStatus,
                plusInterest = plusInterest,
                stealthMode = stealthMode,
                themeMode = themeMode,
                language = language,
                blockedUserIds = blockedUserIds,
            ).onFailure { _feedbackMessage.value = msg("تعذر حفظ الإعداد", "Could not save setting") }
        }
    }

    fun setThemeMode(darkMode: Boolean) {
        val mode = if (darkMode) "dark" else "light"
        updatePrivacy(themeMode = mode)
    }

    fun setLanguage(language: String) {
        val safe = if (language == "en") "en" else "ar"
        updatePrivacy(language = safe)
        _feedbackMessage.value = if (safe == "en") "Language switched to English" else "تم التبديل إلى اللغة العربية"
    }

    private fun isEnglishNow(): Boolean = (_localLanguage.value ?: settings.value.language) == "en"
    private fun msg(ar: String, en: String): String = if (isEnglishNow()) en else ar

    fun toggleBlockUser(targetUserId: String) {
        val current = settings.value.blockedUserIds
        val updated = if (current.contains(targetUserId)) current - targetUserId else current + targetUserId
        updatePrivacy(blockedUserIds = updated)
        _feedbackMessage.value = if (updated.contains(targetUserId)) "تم حظر المستخدم" else "تم إلغاء الحظر"
    }

    fun toggleFollow(target: PublicProfile) {
        if (target.userId == currentUserId) return
        val currentlyFollowing = followingIds.value.contains(target.userId)
        if (DlackSeedData.isSeedId(target.userId)) {
            _seedFollowingIds.value = if (currentlyFollowing) {
                _seedFollowingIds.value - target.userId
            } else {
                _seedFollowingIds.value + target.userId
            }
            _feedbackMessage.value = if (currentlyFollowing) {
                "تم إلغاء متابعة ${target.displayName}"
            } else {
                "أصبحت تتابع ${target.displayName}"
            }
            return
        }
        viewModelScope.launch {
            repository.toggleFollow(target, currentlyFollowing, currentProfileOrDefault())
                .onSuccess {
                    _feedbackMessage.value = if (currentlyFollowing) "تم إلغاء المتابعة" else "تمت المتابعة"
                }
                .onFailure { _feedbackMessage.value = "تعذر تحديث المتابعة" }
        }
    }

    fun openOrStartDirectChat(target: PublicProfile, onReady: () -> Unit = {}) {
        val existing = conversations.value.firstOrNull { conv ->
            !conv.groupChat && conv.memberUids.contains(target.userId) && conv.memberUids.contains(currentUserId)
        }
        if (existing != null) {
            _activeConversationId.value = existing.id
            onReady()
            return
        }
        startConversation(listOf(target), target.displayName, false) { onReady() }
    }

    fun startConversation(
        members: List<PublicProfile>,
        groupTitle: String,
        groupChat: Boolean,
        onCreated: (String) -> Unit,
    ) {
        val me = currentProfileOrDefault()
        val hasSeed = members.any { DlackSeedData.isSeedId(it.userId) }
        if (hasSeed) {
            val convId = "seed_conv_${System.currentTimeMillis()}"
            val unique = (listOf(me) + members).distinctBy { it.userId }
            val conv = Conversation(
                id = convId,
                creatorId = currentUserId,
                title = groupTitle.trim().ifBlank { if (groupChat) "مجموعة Dlack" else members.first().displayName },
                groupChat = groupChat,
                memberUids = unique.map { it.userId },
                memberNames = unique.associate { it.userId to it.displayName },
                lastMessageText = "",
                lastMessageSenderId = currentUserId,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
            )
            _seedConversations.value = listOf(conv) + _seedConversations.value
            _seedMessages.value = _seedMessages.value + (convId to emptyList())
            _activeConversationId.value = convId
            onCreated(convId)
            return
        }
        viewModelScope.launch {
            repository.createConversation(me, members, groupTitle, groupChat)
                .onSuccess { convId ->
                    _activeConversationId.value = convId
                    onCreated(convId)
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "تعذر إنشاء المحادثة" }
        }
    }

    fun sendMessage(conversation: Conversation, text: String, onDone: () -> Unit = {}) {
        val me = currentProfileOrDefault()
        if (DlackSeedData.isSeedId(conversation.id)) {
            val newMsg = ChatMessage(
                id = "seed_m_${System.currentTimeMillis()}",
                conversationId = conversation.id,
                senderId = currentUserId,
                senderName = me.displayName,
                text = text.trim(),
                memberUids = conversation.memberUids,
                readBy = listOf(currentUserId),
                createdAt = Timestamp.now(),
            )
            val prev = _seedMessages.value[conversation.id] ?: emptyList()
            _seedMessages.value = _seedMessages.value + (conversation.id to (prev + newMsg))
            _seedConversations.value = _seedConversations.value.map { c ->
                if (c.id == conversation.id) {
                    c.copy(lastMessageText = text.trim(), lastMessageSenderId = currentUserId, updatedAt = Timestamp.now())
                } else c
            }
            onDone()
            return
        }
        viewModelScope.launch {
            repository.sendMessage(conversation, me, text)
                .onSuccess { onDone() }
                .onFailure { _feedbackMessage.value = "تعذر إرسال الرسالة" }
        }
    }

    fun sendStoryReply(story: Story, replyText: String) {
        val target = findProfileById(story.authorId) ?: return
        openOrStartDirectChat(target) {
            val conv = conversations.value.firstOrNull { it.id == _activeConversationId.value }
            if (conv != null) {
                sendMessage(conv, "رد على الستوري: $replyText")
                _feedbackMessage.value = "تم إرسال الرد إلى ${target.displayName}"
            }
        }
    }

    fun markNotificationRead(notifId: String) {
        if (notifId.startsWith("seed_") || notifId.startsWith("local_")) {
            _seedNotifications.value = _seedNotifications.value.map {
                if (it.id == notifId) it.copy(read = true) else it
            }
            return
        }
        viewModelScope.launch { repository.markNotificationRead(notifId) }
    }

    fun markAllNotificationsRead() {
        _seedNotifications.value = _seedNotifications.value.map { it.copy(read = true) }
        notifications.value.filter { !it.read && !it.id.startsWith("seed_") && !it.id.startsWith("local_") }
            .forEach { n -> viewModelScope.launch { repository.markNotificationRead(n.id) } }
    }

    // --- Marketplace Actions ---
    fun toggleSaveListing(itemId: String) {
        val current = _savedListingIds.value
        val added = !current.contains(itemId)
        _savedListingIds.value = if (added) current + itemId else current - itemId
        _feedbackMessage.value = if (added) "تم حفظ المنتج في المفضلة" else "تمت إزالة المنتج من المفضلة"
    }

    fun createMarketplaceItem(
        title: String,
        description: String,
        price: Long,
        category: String,
        condition: String,
        location: String,
        mediaDataUrl: String?,
        accentPalette: Long,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.createMarketplaceItem(
                seller = currentProfileOrDefault(),
                title = title,
                description = description,
                price = price,
                category = category,
                condition = condition,
                location = location,
                mediaDataUrl = mediaDataUrl,
                accentPalette = accentPalette,
            ).onSuccess {
                _feedbackMessage.value = "تم نشر الإعلان في السوق بنجاح"
                onDone()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "تعذر نشر الإعلان"
            }
        }
    }

    fun deleteMarketplaceItem(item: MarketplaceItem, onDone: () -> Unit = {}) {
        if (DlackSeedData.isSeedId(item.id)) return
        viewModelScope.launch {
            repository.deleteMarketplaceItem(item)
                .onSuccess {
                    _feedbackMessage.value = "تم حذف الإعلان"
                    onDone()
                }
                .onFailure {
                    _feedbackMessage.value = "تعذر حذف الإعلان"
                }
        }
    }

    fun contactMarketplaceSeller(item: MarketplaceItem, onReady: () -> Unit = {}) {
        val seller = findProfileById(item.sellerId) ?: PublicProfile(
            id = item.sellerId,
            userId = item.sellerId,
            displayName = item.sellerName,
            username = item.sellerUsername,
            avatarInitial = item.sellerInitial,
            avatarDataUrl = item.sellerAvatarDataUrl,
            dlackPlus = item.sellerDlackPlus,
        )
        openOrStartDirectChat(seller) {
            val conv = conversations.value.firstOrNull { it.id == _activeConversationId.value }
            if (conv != null) {
                sendMessage(conv, "مرحباً، مهتم بإعلانك: ${item.title} (${item.price} ${item.currency})")
            }
            onReady()
        }
    }

    // --- Audio & Video Calls ---
    fun startCall(target: PublicProfile, callType: String) {
        val safeType = if (callType == "video") "video" else "audio"
        val me = currentProfileOrDefault()
        if (target.userId.isBlank() || target.userId == currentUserId) return

        // For seeded demo accounts, open a clear local preview call (no fake remote answer)
        if (DlackSeedData.isSeedId(target.userId)) {
            _activeCall.value = CallSession(
                id = "preview_call_${System.currentTimeMillis()}",
                callerId = currentUserId,
                callerName = me.displayName,
                callerInitial = me.avatarInitial,
                receiverId = target.userId,
                receiverName = target.displayName,
                receiverInitial = target.avatarInitial,
                participantUids = listOf(currentUserId, target.userId),
                callType = safeType,
                status = "preview",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
            )
            return
        }

        // Real Firestore call signaling for registered users
        val optimistic = CallSession(
            id = "pending_${System.currentTimeMillis()}",
            callerId = currentUserId,
            callerName = me.displayName,
            callerInitial = me.avatarInitial,
            receiverId = target.userId,
            receiverName = target.displayName,
            receiverInitial = target.avatarInitial,
            participantUids = listOf(currentUserId, target.userId),
            callType = safeType,
            status = "ringing",
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
        )
        _activeCall.value = optimistic
        viewModelScope.launch {
            repository.startCall(me, target, safeType)
                .onSuccess { created -> _activeCall.value = created }
                .onFailure {
                    _activeCall.value = null
                    _feedbackMessage.value = "تعذر بدء المكالمة"
                }
        }
    }

    fun acceptIncomingCall(call: CallSession) {
        _activeCall.value = call.copy(status = "active")
        viewModelScope.launch {
            repository.updateCallStatus(call.id, "active")
                .onFailure { _feedbackMessage.value = "تعذر الرد على المكالمة" }
        }
    }

    fun declineIncomingCall(call: CallSession) {
        _dismissedCallIds.value = _dismissedCallIds.value + call.id
        viewModelScope.launch {
            repository.updateCallStatus(call.id, "declined")
        }
    }

    fun endActiveCall(durationSeconds: Long) {
        val call = _activeCall.value ?: return
        _activeCall.value = null
        _dismissedCallIds.value = _dismissedCallIds.value + call.id

        val isPreview = call.id.startsWith("preview_call_")
        val isPending = call.id.startsWith("pending_")
        if (!isPreview && !isPending) {
            val nextStatus = if (call.status == "ringing" && call.callerId == currentUserId) "missed" else "ended"
            viewModelScope.launch {
                repository.updateCallStatus(call.id, nextStatus)
            }
        }

        // Log a clear summary inside the matching 1-to-1 chat thread if present
        val otherUid = if (call.callerId == currentUserId) call.receiverId else call.callerId
        val conv = conversations.value.firstOrNull {
            !it.groupChat && it.memberUids.contains(otherUid) && it.memberUids.contains(currentUserId)
        }
        if (conv != null) {
            val typeLabel = if (call.callType == "video") "مكالمة فيديو" else "مكالمة صوتية"
            val summary = when {
                isPreview -> "$typeLabel (معاينة)"
                durationSeconds > 0 -> {
                    val mins = durationSeconds / 60
                    val secs = durationSeconds % 60
                    "$typeLabel • ${String.format("%02d:%02d", mins, secs)}"
                }
                else -> "$typeLabel • لم يتم الرد"
            }
            sendMessage(conv, summary)
        }
    }

    // --- Live Streaming Actions ---
    fun startLiveStream(title: String, accentPalette: Long, onStarted: () -> Unit = {}) {
        val me = currentProfileOrDefault()
        val cleanTitle = title.trim().ifBlank { msg("بث مباشر", "Live Broadcast") }.take(100)
        val optimistic = LiveStream(
            id = "pending_live_${System.currentTimeMillis()}",
            hostId = currentUserId,
            hostName = me.displayName,
            hostInitial = me.avatarInitial,
            hostAvatarDataUrl = me.avatarDataUrl,
            hostDlackPlus = me.dlackPlus,
            title = cleanTitle,
            accentPalette = accentPalette.coerceIn(0L, 7L),
            status = "live",
            visibility = "public",
            viewersCount = 0L,
            likesCount = 0L,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
        )
        _activeLiveStream.value = optimistic
        onStarted()
        viewModelScope.launch {
            repository.startLiveStream(me, cleanTitle, accentPalette)
                .onSuccess { created ->
                    _activeLiveStream.value = created
                    _feedbackMessage.value = msg("أنت الآن في بث مباشر!", "You are now LIVE!")
                }
                .onFailure {
                    _activeLiveStream.value = null
                    _feedbackMessage.value = msg("تعذر بدء البث المباشر", "Could not start live stream")
                }
        }
    }

    fun joinLiveStream(stream: LiveStream) {
        _activeLiveStream.value = stream
        if (stream.hostId != currentUserId && !stream.id.startsWith("pending_live_")) {
            viewModelScope.launch {
                repository.adjustLiveViewers(stream.id, 1L, stream.viewersCount)
            }
        }
    }

    fun leaveActiveLiveStream() {
        val stream = _activeLiveStream.value ?: return
        _activeLiveStream.value = null
        if (stream.id.startsWith("pending_live_")) return
        viewModelScope.launch {
            if (stream.hostId == currentUserId) {
                repository.endLiveStream(stream.id)
                _feedbackMessage.value = msg("تم إنهاء البث المباشر", "Live stream ended")
            } else {
                repository.adjustLiveViewers(stream.id, -1L, stream.viewersCount)
            }
        }
    }

    fun sendLiveMessage(text: String, onDone: () -> Unit = {}) {
        val stream = _activeLiveStream.value ?: return
        if (stream.id.startsWith("pending_live_")) return
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.sendLiveMessage(stream.id, currentProfileOrDefault(), clean)
                .onSuccess { onDone() }
                .onFailure { _feedbackMessage.value = msg("تعذر إرسال التعليق", "Could not send message") }
        }
    }

    fun sendLiveHeart() {
        _liveHeartPulse.value = _liveHeartPulse.value + 1L
        val stream = _activeLiveStream.value ?: return
        if (stream.id.startsWith("pending_live_")) return
        _activeLiveStream.value = stream.copy(likesCount = stream.likesCount + 1L)
        viewModelScope.launch {
            repository.incrementLiveLikes(stream.id, stream.likesCount)
        }
    }

    private companion object {
        const val TAG = "DlackVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
