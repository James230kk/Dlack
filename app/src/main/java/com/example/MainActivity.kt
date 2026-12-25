package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.DlackAiViewModel
import com.example.ai.configureAppCheck
import com.example.auth.signOutUser
import com.example.data.DlackRepository
import com.example.data.MarketplaceItem
import com.example.data.MediaUtils
import com.example.data.Post
import com.example.data.PublicProfile
import com.example.data.Reel
import com.example.data.Story
import com.example.ui.DlackViewModel
import com.example.ui.components.DlackBottomBar
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackNavigationRail
import com.example.ui.components.DlackTab
import com.example.ui.theme.DlackEmerald
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.screens.AddFriendByUsernameSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockedUsersSheet
import com.example.ui.screens.CallOverlayScreen
import com.example.ui.screens.CommentsSheet
import com.example.ui.screens.CreateContentSheet
import com.example.ui.screens.CreateListingSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.DlackAiScreen
import com.example.ui.screens.DlackPlusSheet
import com.example.ui.screens.EditProfileSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomingCallBanner
import com.example.ui.screens.LiveStreamScreen
import com.example.ui.screens.MarketplaceDetailSheet
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NewChatSheet
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartLiveSheet
import com.example.ui.screens.StoryViewerDialog
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.DlackBackground
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            DlackAppRoot()
        }
    }
}

@Composable
private fun DlackAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        DlackTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        key(user.uid) {
            val viewModel: DlackViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        DlackViewModel(
                            repository = DlackRepository(db),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: "تو يكس",
                            initialEmail = user.email ?: "",
                        )
                    }
                },
            )
            val aiViewModel: DlackAiViewModel = viewModel(key = "ai_${user.uid}")
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isDarkTheme = settings.themeMode != "light"
            val isEnglish = settings.language == "en"
            val view = LocalView.current
            DisposableEffect(view, isDarkTheme) {
                val window = (view.context as? ComponentActivity)?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDarkTheme
                    controller.isAppearanceLightNavigationBars = !isDarkTheme
                }
                onDispose {}
            }
            DlackTheme(darkTheme = isDarkTheme, isEnglish = isEnglish) {
                AnimatedContent(
                    targetState = isEnglish,
                    transitionSpec = {
                        fadeIn(tween(220, easing = DlackMotion.FluidEasing)) togetherWith
                            fadeOut(tween(150))
                    },
                    label = "languageCrossfade",
                ) { _ ->
                    DlackMainShell(viewModel = viewModel, aiViewModel = aiViewModel)
                }
            }
        }
    }
}

@Composable
private fun DlackMainShell(
    viewModel: DlackViewModel,
    aiViewModel: DlackAiViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profile by viewModel.myProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val marketplaceItems by viewModel.marketplaceItems.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val followingIds by viewModel.followingIds.collectAsStateWithLifecycle()
    val comments by viewModel.activeComments.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val activeConvId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val viewingProfileId by viewModel.viewingProfileId.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val incomingCall by viewModel.incomingCall.collectAsStateWithLifecycle()
    val liveStreams by viewModel.liveStreams.collectAsStateWithLifecycle()
    val activeLiveStream by viewModel.activeLiveStream.collectAsStateWithLifecycle()
    val activeLiveMessages by viewModel.activeLiveMessages.collectAsStateWithLifecycle()
    val liveHeartPulse by viewModel.liveHeartPulse.collectAsStateWithLifecycle()

    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val activeConversation = remember(conversations, activeConvId) {
        conversations.firstOrNull { it.id == activeConvId }
    }
    val viewingProfile = remember(allProfiles, viewingProfileId) {
        if (viewingProfileId != null) allProfiles.firstOrNull { it.userId == viewingProfileId } else null
    }

    var selectedTab by rememberSaveable { mutableStateOf(DlackTab.HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAiChat by rememberSaveable { mutableStateOf(false) }

    // Modal states
    var showCreatePost by remember { mutableStateOf(false) }
    var showCreateStory by remember { mutableStateOf(false) }
    var showCreateReel by remember { mutableStateOf(false) }
    var showCreateListing by remember { mutableStateOf(false) }
    var showStartLive by remember { mutableStateOf(false) }
    var viewingListing by remember { mutableStateOf<MarketplaceItem?>(null) }
    var viewingStory by remember { mutableStateOf<Story?>(null) }
    var commentTargetMeta by remember { mutableStateOf<Triple<String, String, Pair<String, Long>>?>(null) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showNewChat by remember { mutableStateOf(false) }
    var groupChatMode by remember { mutableStateOf(false) }
    var showAddFriend by remember { mutableStateOf(false) }
    var showDlackPlus by remember { mutableStateOf(false) }
    var showBlockedUsers by remember { mutableStateOf(false) }

    val openProfile: (String) -> Unit = { targetUid ->
        if (targetUid == viewModel.currentUserId) {
            viewModel.closeUserProfile()
            showSettings = false
            selectedTab = DlackTab.PROFILE
        } else if (targetUid.isNotBlank()) {
            showSettings = false
            viewModel.openUserProfile(targetUid)
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.encodeUriToDataUrl(context, uri)
            if (encoded != null) {
                viewModel.updateProfile(profile.displayName, profile.username, profile.bio, encoded)
            } else {
                viewModel.postFeedback("تعذر تحميل الصورة، جرّب صورة أصغر.")
            }
        }
    }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(DlackBackground)) {
        val useRail = maxWidth >= 600.dp
        val showLiquidBottomBar = !useRail && !showSettings && !showAiChat && viewingProfile == null &&
            activeCall == null && activeLiveStream == null &&
            !(selectedTab == DlackTab.MESSAGES && activeConversation != null)

        Scaffold(
            containerColor = DlackBackground,
            snackbarHost = {
                Box(
                    modifier = Modifier.padding(
                        start = 18.dp,
                        end = 18.dp,
                        bottom = if (showLiquidBottomBar) 94.dp else 16.dp,
                    ),
                ) {
                    SnackbarHost(snackbarHostState) { data ->
                        Surface(
                            color = DlackSurfaceElevated.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, DlackEmerald.copy(alpha = 0.45f)),
                            shadowElevation = 14.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = DlackEmerald,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = DlackPlatinum,
                                )
                            }
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars),
                ) {
                    if (useRail) {
                        DlackNavigationRail(
                            selectedTab = selectedTab,
                            unreadNotifications = unreadCount,
                            onSelectTab = { tab ->
                                viewModel.closeUserProfile()
                                showSettings = false
                                selectedTab = tab
                            },
                        )
                    }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val shellKey = when {
                        showAiChat -> "ai_chat"
                        showSettings -> "settings"
                        viewingProfile != null -> "profile_${viewingProfile.userId}"
                        else -> "tabs"
                    }
                    AnimatedContent(
                        targetState = shellKey,
                        transitionSpec = {
                            val enterOffset = spring<IntOffset>(dampingRatio = 0.84f, stiffness = 320f)
                            val exitOffset = tween<IntOffset>(durationMillis = 200, easing = DlackMotion.FluidEasing)
                            val isEnteringSub = targetState != "tabs"
                            val enter = slideInHorizontally(animationSpec = enterOffset) { w ->
                                if (isEnteringSub) w / 4 else -w / 5
                            } + fadeIn(tween(240, easing = DlackMotion.FluidEasing)) +
                                scaleIn(initialScale = if (isEnteringSub) 0.96f else 0.985f, animationSpec = tween(240))
                            val exit = slideOutHorizontally(animationSpec = exitOffset) { w ->
                                if (isEnteringSub) -w / 6 else w / 4
                            } + fadeOut(tween(180)) +
                                scaleOut(targetScale = 0.97f, animationSpec = tween(180))
                            enter togetherWith exit
                        },
                        label = "shellTransition",
                    ) { activeKey ->
                        when {
                            activeKey == "ai_chat" -> DlackAiScreen(
                                aiViewModel = aiViewModel,
                                onBack = { showAiChat = false },
                            )

                            activeKey == "settings" -> SettingsScreen(
                                settings = settings,
                                onBack = { showSettings = false },
                                onToggleThemeMode = { viewModel.setThemeMode(it) },
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onToggleReadReceipts = { viewModel.updatePrivacy(readReceipts = it) },
                                onToggleOnlineStatus = { viewModel.updatePrivacy(showOnlineStatus = it) },
                                onToggleStealthMode = { viewModel.updatePrivacy(stealthMode = it) },
                                onOpenBlockedUsers = { showBlockedUsers = true },
                                onOpenDlackPlus = { showDlackPlus = true },
                                onSignOut = { signOutUser(credentialManager, scope) },
                            )

                            activeKey.startsWith("profile_") && viewingProfile != null -> {
                                val target = viewingProfile
                                UserProfileScreen(
                                    profile = target,
                                    userPosts = remember(posts, target.userId) {
                                        posts.filter { it.authorId == target.userId }
                                    },
                                    userReels = remember(reels, target.userId) {
                                        reels.filter { it.authorId == target.userId }
                                    },
                                    isFollowing = followingIds.contains(target.userId),
                                    isBlocked = settings.blockedUserIds.contains(target.userId),
                                    onBack = { viewModel.closeUserProfile() },
                                    onToggleFollow = { viewModel.toggleFollow(target) },
                                    onMessageClick = {
                                        viewModel.openOrStartDirectChat(target) {
                                            viewModel.closeUserProfile()
                                            showSettings = false
                                            selectedTab = DlackTab.MESSAGES
                                        }
                                    },
                                    onToggleBlock = { viewModel.toggleBlockUser(target.userId) },
                                    onPostClick = { post ->
                                        commentTargetMeta = Triple("posts", post.id, post.authorId to post.commentsCount)
                                        viewModel.openComments("posts", post.id)
                                    },
                                    onReelClick = {
                                        viewModel.closeUserProfile()
                                        selectedTab = DlackTab.REELS
                                    },
                                )
                            }

                            else -> AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    val fromIdx = DlackTab.entries.indexOf(initialState)
                                    val toIdx = DlackTab.entries.indexOf(targetState)
                                    val forward = toIdx >= fromIdx
                                    val slideSpec = tween<IntOffset>(durationMillis = 270, easing = DlackMotion.FluidEasing)
                                    val enter = slideInHorizontally(animationSpec = slideSpec) { w ->
                                        if (forward) -w / 8 else w / 8
                                    } + fadeIn(tween(240, easing = DlackMotion.FluidEasing)) +
                                        scaleIn(initialScale = 0.975f, animationSpec = tween(260, easing = DlackMotion.FluidEasing))
                                    val exit = slideOutHorizontally(animationSpec = slideSpec) { w ->
                                        if (forward) w / 10 else -w / 10
                                    } + fadeOut(tween(170))
                                    enter togetherWith exit
                                },
                                label = "tabSlideTransition",
                            ) { tab ->
                                when (tab) {
                                DlackTab.HOME -> HomeScreen(
                                    currentUserId = viewModel.currentUserId,
                                    profiles = allProfiles,
                                    stories = stories,
                                    liveStreams = liveStreams,
                                    posts = posts,
                                    likedIds = likedIds,
                                    onAddStoryClick = { showCreateStory = true },
                                    onStartLiveClick = { showStartLive = true },
                                    onJoinLiveStream = { viewModel.joinLiveStream(it) },
                                    onStoryClick = { viewingStory = it },
                                    onCreatePostClick = { showCreatePost = true },
                                    onAddFriendClick = { showAddFriend = true },
                                    onProfileClick = openProfile,
                                    onLikePost = { post: Post ->
                                        viewModel.toggleLike("posts", post.id, post.authorId, post.likesCount)
                                    },
                                    onCommentPost = { post: Post ->
                                        commentTargetMeta = Triple("posts", post.id, post.authorId to post.commentsCount)
                                        viewModel.openComments("posts", post.id)
                                    },
                                    onDeletePost = { viewModel.deletePost(it) },
                                    onCheckLiked = { viewModel.checkLiked("posts", it) },
                                )

                                DlackTab.DISCOVER -> DiscoverScreen(
                                    currentUserId = viewModel.currentUserId,
                                    profiles = allProfiles,
                                    followingIds = followingIds,
                                    posts = posts,
                                    reels = reels,
                                    onOpenReels = { selectedTab = DlackTab.REELS },
                                    onAddFriendClick = { showAddFriend = true },
                                    onProfileClick = openProfile,
                                    onToggleFollow = { viewModel.toggleFollow(it) },
                                    onCommentPost = { post: Post ->
                                        commentTargetMeta = Triple("posts", post.id, post.authorId to post.commentsCount)
                                        viewModel.openComments("posts", post.id)
                                    },
                                )

                                DlackTab.REELS -> ReelsScreen(
                                    profiles = allProfiles,
                                    reels = reels,
                                    likedIds = likedIds,
                                    onUploadReelClick = { showCreateReel = true },
                                    onCreatorClick = openProfile,
                                    onLikeReel = { reel: Reel ->
                                        viewModel.toggleLike("reels", reel.id, reel.authorId, reel.likesCount)
                                    },
                                    onCommentReel = { reel: Reel ->
                                        commentTargetMeta = Triple("reels", reel.id, reel.authorId to reel.commentsCount)
                                        viewModel.openComments("reels", reel.id)
                                    },
                                    onCheckLiked = { viewModel.checkLiked("reels", it) },
                                    hasFloatingBottomBar = showLiquidBottomBar,
                                )

                                DlackTab.MARKETPLACE -> MarketplaceScreen(
                                    currentUserId = viewModel.currentUserId,
                                    items = marketplaceItems,
                                    savedIds = savedListingIds,
                                    onSellClick = { showCreateListing = true },
                                    onItemClick = { viewingListing = it },
                                    onToggleSave = { viewModel.toggleSaveListing(it) },
                                )

                                DlackTab.MESSAGES -> MessagesScreen(
                                    currentUserId = viewModel.currentUserId,
                                    profiles = allProfiles,
                                    conversations = conversations,
                                    activeConversation = activeConversation,
                                    messages = messages,
                                    readReceiptsEnabled = settings.readReceipts,
                                    onNewChatClick = {
                                        groupChatMode = false
                                        showNewChat = true
                                    },
                                    onGroupOrContactsClick = {
                                        groupChatMode = true
                                        showNewChat = true
                                    },
                                    onAddFriendClick = { showAddFriend = true },
                                    onProfileClick = openProfile,
                                    onSelectConversation = { viewModel.openConversation(it.id) },
                                    onCloseConversation = { viewModel.closeConversation() },
                                    onSendMessage = { conv, text, onDone ->
                                        viewModel.sendMessage(conv, text, onDone)
                                    },
                                    onOpenAiChat = { showAiChat = true },
                                    onStartCall = { target, callType ->
                                        viewModel.startCall(target, callType)
                                    },
                                )

                                DlackTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    userPosts = remember(posts, viewModel.currentUserId) {
                                        posts.filter { it.authorId == viewModel.currentUserId }
                                    },
                                    onOpenSettings = { showSettings = true },
                                    onEditProfileClick = { showEditProfile = true },
                                    onAddFriendClick = { showAddFriend = true },
                                    onChangeAvatarClick = {
                                        avatarPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onPostClick = { post ->
                                        commentTargetMeta = Triple("posts", post.id, post.authorId to post.commentsCount)
                                        viewModel.openComments("posts", post.id)
                                    },
                                )

                                DlackTab.NOTIFICATIONS -> NotificationsScreen(
                                    notifications = notifications,
                                    onNotificationClick = { notif ->
                                        if (!notif.read) viewModel.markNotificationRead(notif.id)
                                        if (notif.actorId.isNotBlank() && notif.actorId != viewModel.currentUserId) {
                                            openProfile(notif.actorId)
                                        }
                                    },
                                    onProfileClick = openProfile,
                                    onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showLiquidBottomBar,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
                ) { it } + fadeIn(tween(220, easing = DlackMotion.FluidEasing)),
                exit = slideOutVertically(
                    animationSpec = tween(190, easing = DlackMotion.FluidEasing),
                ) { it } + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    DlackBackground.copy(alpha = 0.72f),
                                )
                            )
                        ),
                ) {
                    DlackBottomBar(
                        selectedTab = selectedTab,
                        unreadNotifications = unreadCount,
                        onSelectTab = { tab ->
                            viewModel.closeUserProfile()
                            showSettings = false
                            selectedTab = tab
                        },
                    )
                }
            }
            AnimatedVisibility(
                visible = incomingCall != null,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 320f),
                ) { -it } + fadeIn(tween(220)),
                exit = slideOutVertically(
                    animationSpec = tween(200, easing = DlackMotion.FluidEasing),
                ) { -it } + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                incomingCall?.let { call ->
                    IncomingCallBanner(
                        call = call,
                        onAccept = { viewModel.acceptIncomingCall(call) },
                        onDecline = { viewModel.declineIncomingCall(call) },
                    )
                }
            }
        }
        }

        AnimatedVisibility(
            visible = activeCall != null,
            enter = scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 300f),
            ) + fadeIn(tween(250, easing = DlackMotion.FluidEasing)),
            exit = scaleOut(
                targetScale = 0.94f,
                animationSpec = tween(200, easing = DlackMotion.FluidEasing),
            ) + fadeOut(tween(180)),
        ) {
            activeCall?.let { call ->
                CallOverlayScreen(
                    call = call,
                    currentUserId = viewModel.currentUserId,
                    profiles = allProfiles,
                    onEndCall = { duration -> viewModel.endActiveCall(duration) },
                )
            }
        }

        AnimatedVisibility(
            visible = activeLiveStream != null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 300f),
            ) { it / 6 } + fadeIn(tween(240, easing = DlackMotion.FluidEasing)),
            exit = slideOutVertically(
                animationSpec = tween(200, easing = DlackMotion.FluidEasing),
            ) { it / 5 } + fadeOut(tween(170)),
        ) {
            activeLiveStream?.let { stream ->
                LiveStreamScreen(
                    stream = stream,
                    currentUserId = viewModel.currentUserId,
                    messages = activeLiveMessages,
                    heartPulse = liveHeartPulse,
                    onSendMessage = { text, onDone -> viewModel.sendLiveMessage(text, onDone) },
                    onSendHeart = { viewModel.sendLiveHeart() },
                    onLeave = { viewModel.leaveActiveLiveStream() },
                )
            }
        }
    }

    // --- Modals & Sheets ---
    if (showStartLive) {
        StartLiveSheet(
            onDismiss = { showStartLive = false },
            onGoLive = { title, palette ->
                viewModel.startLiveStream(title, palette) { showStartLive = false }
            },
        )
    }
    if (showCreatePost) {
        CreateContentSheet(
            title = tr("منشور جديد", "New post"),
            isDlackPlus = settings.dlackPlusActive,
            onRequirePlus = { showDlackPlus = true },
            onDismiss = { showCreatePost = false },
            onPublish = { caption, _, media, palette ->
                viewModel.createPost(caption, media, palette) { showCreatePost = false }
            },
        )
    }

    if (showCreateStory) {
        CreateContentSheet(
            title = tr("قصة جديدة", "New story"),
            isDlackPlus = settings.dlackPlusActive,
            onRequirePlus = { showDlackPlus = true },
            onDismiss = { showCreateStory = false },
            onPublish = { caption, _, media, palette ->
                viewModel.createStory(caption, media, palette) { showCreateStory = false }
            },
        )
    }

    if (showCreateReel) {
        CreateContentSheet(
            title = tr("ريلز جديد", "New reel"),
            includeSoundField = true,
            isDlackPlus = settings.dlackPlusActive,
            onRequirePlus = { showDlackPlus = true },
            onDismiss = { showCreateReel = false },
            onPublish = { caption, sound, media, palette ->
                viewModel.createReel(caption, sound, media, palette) { showCreateReel = false }
            },
        )
    }

    if (showCreateListing) {
        CreateListingSheet(
            isDlackPlus = settings.dlackPlusActive,
            onRequirePlus = { showDlackPlus = true },
            onDismiss = { showCreateListing = false },
            onPublish = { title, desc, price, cat, cond, loc, media, palette ->
                viewModel.createMarketplaceItem(title, desc, price, cat, cond, loc, media, palette) {
                    showCreateListing = false
                }
            },
        )
    }

    viewingListing?.let { listing ->
        MarketplaceDetailSheet(
            item = listing,
            isSaved = savedListingIds.contains(listing.id),
            isOwnListing = listing.sellerId == viewModel.currentUserId,
            onDismiss = { viewingListing = null },
            onToggleSave = { viewModel.toggleSaveListing(listing.id) },
            onSellerClick = openProfile,
            onMessageSeller = {
                viewModel.contactMarketplaceSeller(listing) {
                    showSettings = false
                    viewModel.closeUserProfile()
                    selectedTab = DlackTab.MESSAGES
                }
            },
            onDeleteListing = {
                viewModel.deleteMarketplaceItem(listing) { viewingListing = null }
            },
        )
    }

    viewingStory?.let { story ->
        StoryViewerDialog(
            story = story,
            isOwnStory = story.authorId == viewModel.currentUserId,
            isAuthorDlackPlus = viewModel.isUserDlackPlus(story.authorId),
            onAuthorClick = openProfile,
            onReply = { targetStory, reply ->
                viewModel.sendStoryReply(targetStory, reply)
            },
            onDismiss = { viewingStory = null },
        )
    }

    commentTargetMeta?.let { meta ->
        CommentsSheet(
            comments = comments,
            profiles = allProfiles,
            onProfileClick = openProfile,
            onDismiss = {
                commentTargetMeta = null
                viewModel.closeComments()
            },
            onAddComment = { text, parentId, replyToName, replyToAuthorId, onDone ->
                viewModel.addComment(
                    collection = meta.first,
                    targetId = meta.second,
                    authorId = meta.third.first,
                    currentCount = meta.third.second,
                    text = text,
                    parentCommentId = parentId,
                    replyToAuthorName = replyToName,
                    replyToAuthorId = replyToAuthorId,
                    onDone = onDone,
                )
            },
        )
    }

    if (showEditProfile) {
        EditProfileSheet(
            profile = profile,
            onDismiss = { showEditProfile = false },
            onSave = { name, username, bio, avatar ->
                viewModel.updateProfile(name, username, bio, avatar) { showEditProfile = false }
            },
        )
    }

    if (showNewChat) {
        NewChatSheet(
            currentUserId = viewModel.currentUserId,
            profiles = allProfiles,
            followingIds = followingIds,
            groupMode = groupChatMode,
            onDismiss = { showNewChat = false },
            onFollowToggle = { target: PublicProfile -> viewModel.toggleFollow(target) },
            onCreateConversation = { members, title, isGroup ->
                viewModel.startConversation(members, title, isGroup) {
                    showNewChat = false
                }
            },
        )
    }

    if (showAddFriend) {
        AddFriendByUsernameSheet(
            currentUserId = viewModel.currentUserId,
            profiles = allProfiles,
            followingIds = followingIds,
            onToggleFollow = { viewModel.toggleFollow(it) },
            onViewProfile = openProfile,
            onMessageUser = { target ->
                viewModel.openOrStartDirectChat(target) {
                    showSettings = false
                    viewModel.closeUserProfile()
                    selectedTab = DlackTab.MESSAGES
                }
            },
            onDismiss = { showAddFriend = false },
        )
    }

    if (showDlackPlus) {
        DlackPlusSheet(
            isActive = settings.dlackPlusActive,
            currentPlan = settings.dlackPlusPlan,
            onDismiss = { showDlackPlus = false },
            onActivate = { plan ->
                viewModel.activateDlackPlus(plan) { showDlackPlus = false }
            },
            onCancel = {
                viewModel.cancelDlackPlus()
                showDlackPlus = false
            },
        )
    }

    if (showBlockedUsers) {
        BlockedUsersSheet(
            blockedIds = settings.blockedUserIds,
            allProfiles = allProfiles,
            onUnblock = { viewModel.toggleBlockUser(it) },
            onDismiss = { showBlockedUsers = false },
        )
    }
}
