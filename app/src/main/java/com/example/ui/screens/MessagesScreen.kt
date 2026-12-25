package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.MediaUtils
import com.example.data.PublicProfile
import com.example.ui.components.AnimatedMessageBubble
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.pressScale
import kotlinx.coroutines.launch
import com.example.ui.theme.DlackBackground
import com.example.ui.theme.DlackCyan
import com.example.ui.theme.DlackIndigo
import com.example.ui.theme.DlackIndigoSoft
import com.example.ui.theme.DlackOutline
import com.example.ui.theme.DlackOutlineSoft
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackSurface
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.theme.DlackTextMuted
import com.example.ui.theme.DlackTextPrimary
import com.example.ui.theme.DlackTextSecondary
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackVoid

@Composable
fun MessagesScreen(
    currentUserId: String,
    profiles: List<PublicProfile>,
    conversations: List<Conversation>,
    activeConversation: Conversation?,
    messages: List<ChatMessage>,
    readReceiptsEnabled: Boolean,
    onNewChatClick: () -> Unit,
    onGroupOrContactsClick: () -> Unit,
    onAddFriendClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onSelectConversation: (Conversation) -> Unit,
    onCloseConversation: () -> Unit,
    onSendMessage: (Conversation, String, () -> Unit) -> Unit,
    onOpenAiChat: () -> Unit = {},
    onStartCall: (PublicProfile, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val en = isEnglish
    val chatFallbackLabel = tr("محادثة", "Chat")
    val newChatLabel = tr("محادثة جديدة", "New chat")
    val initialFallback = if (en) "D" else "م"

    AnimatedContent(
        targetState = activeConversation,
        transitionSpec = {
            val openingThread = targetState != null
            val slideSpec = spring<IntOffset>(dampingRatio = 0.84f, stiffness = 340f)
            val enter = slideInHorizontally(animationSpec = slideSpec) { w ->
                if (openingThread) -w / 3 else w / 4
            } + fadeIn(tween(220, easing = DlackMotion.FluidEasing))
            val exit = slideOutHorizontally(animationSpec = tween(190, easing = DlackMotion.FluidEasing)) { w ->
                if (openingThread) w / 4 else -w / 3
            } + fadeOut(tween(150))
            enter togetherWith exit
        },
        modifier = modifier,
        label = "messagesThreadSwitch",
    ) { targetConv ->
        if (targetConv != null) {
            BackHandler { onCloseConversation() }
            ChatThreadView(
                currentUserId = currentUserId,
                profiles = profiles,
                conversation = targetConv,
                messages = messages,
                readReceiptsEnabled = readReceiptsEnabled,
                onProfileClick = onProfileClick,
                onBack = onCloseConversation,
                onSend = { text, onDone -> onSendMessage(targetConv, text, onDone) },
                onStartCall = onStartCall,
            )
            return@AnimatedContent
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DlackBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = tr("الرسائل", "Messages"),
                style = MaterialTheme.typography.headlineMedium,
                color = DlackPlatinum,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenAiChat,
                    modifier = Modifier.testTag("messages_ai_chat_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Dlack AI",
                        tint = DlackIndigo,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = onAddFriendClick,
                    modifier = Modifier.testTag("messages_add_friend_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAddAlt1,
                        contentDescription = tr("إضافة صديق", "Add friend"),
                        tint = DlackTextPrimary,
                        modifier = Modifier.size(23.dp),
                    )
                }
                IconButton(
                    onClick = onGroupOrContactsClick,
                    modifier = Modifier.testTag("messages_group_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GroupAdd,
                        contentDescription = tr("محادثة جماعية", "Group chat"),
                        tint = DlackTextPrimary,
                        modifier = Modifier.size(23.dp),
                    )
                }
                IconButton(
                    onClick = onNewChatClick,
                    modifier = Modifier.testTag("messages_new_chat_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DlackSurfaceElevated)
                            .border(1.dp, DlackOutline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = tr("محادثة جديدة", "New chat"),
                            tint = DlackPlatinum,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = DlackOutlineSoft, thickness = 0.8.dp)

        // Prominent Dlack AI Assistant Entry Card
        Surface(
            color = DlackSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DlackIndigo.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenAiChat() }
                .testTag("messages_ai_entry_card"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(DlackIndigo, DlackCyan))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Dlack AI • المساعد الذكي", "Dlack AI • Smart Assistant"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DlackTextPrimary,
                    )
                    Text(
                        text = tr("اسألني أو اطلب أفكاراً للمنشورات والريلز والسوق", "Ask me or get ideas for posts, reels & market"),
                        style = MaterialTheme.typography.bodySmall,
                        color = DlackTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (conversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(DlackSurfaceElevated)
                            .border(1.dp, DlackOutlineSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = DlackTextMuted,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = tr("لا توجد محادثات بعد", "No conversations yet"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DlackTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onNewChatClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DlackPlatinum,
                            contentColor = DlackVoid,
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("start_conversation_button"),
                    ) {
                        Text(
                            text = tr("بدء محادثة", "Start a chat"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
            ) {
                items(conversations, key = { it.id }) { conv ->
                    val otherUid = remember(conv, currentUserId) {
                        if (conv.groupChat) null else conv.memberUids.firstOrNull { it != currentUserId }
                    }
                    val otherProfile = remember(profiles, otherUid) {
                        if (otherUid != null) profiles.firstOrNull { it.userId == otherUid } else null
                    }
                    val displayTitle = remember(conv, currentUserId, otherProfile, chatFallbackLabel) {
                        if (conv.groupChat && conv.title.isNotBlank()) conv.title
                        else otherProfile?.displayName
                            ?: (if (otherUid != null) conv.memberNames[otherUid] else null)
                            ?: conv.title.ifBlank { chatFallbackLabel }
                    }
                    val rowInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                                placementSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                            )
                            .pressScale(rowInteraction, pressedScale = 0.97f)
                            .clickable(interactionSource = rowInteraction, indication = androidx.compose.foundation.LocalIndication.current) {
                                onSelectConversation(conv)
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .testTag("conversation_row_${conv.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DlackAvatarCircle(
                            initial = otherProfile?.avatarInitial ?: MediaUtils.firstInitial(displayTitle, initialFallback),
                            avatarDataUrl = otherProfile?.avatarDataUrl,
                            size = 50.dp,
                            hasActiveRing = conv.groupChat,
                            isGoldRing = otherProfile?.dlackPlus == true,
                            showOnlineDot = otherProfile?.onlineVisible == true,
                            modifier = if (otherUid != null) {
                                Modifier.clickable { onProfileClick(otherUid) }
                            } else Modifier,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DlackTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (otherProfile?.dlackPlus == true) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    DlackPlusVerifiedBadge(size = 14.dp)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = conv.lastMessageText.ifBlank { newChatLabel },
                                style = MaterialTheme.typography.bodySmall,
                                color = DlackTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = MediaUtils.formatRelative(conv.updatedAt, en),
                            style = MaterialTheme.typography.labelSmall,
                            color = DlackTextMuted,
                        )
                    }
                    HorizontalDivider(
                        color = DlackOutlineSoft.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun ChatThreadView(
    currentUserId: String,
    profiles: List<PublicProfile>,
    conversation: Conversation,
    messages: List<ChatMessage>,
    readReceiptsEnabled: Boolean,
    onProfileClick: (String) -> Unit,
    onBack: () -> Unit,
    onSend: (String, () -> Unit) -> Unit,
    onStartCall: (PublicProfile, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val en = isEnglish
    val chatFallbackLabel = tr("محادثة", "Chat")
    val initialFallback = if (en) "D" else "م"
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val sendPop = remember { Animatable(1f) }
    val hasDraft = draft.isNotBlank()
    val sendBg by animateColorAsState(
        targetValue = if (hasDraft) DlackPlatinum else DlackOutline,
        animationSpec = spring(stiffness = 420f),
        label = "sendBgColor",
    )
    val sendTint by animateColorAsState(
        targetValue = if (hasDraft) DlackVoid else DlackTextMuted,
        animationSpec = spring(stiffness = 420f),
        label = "sendTintColor",
    )
    val sendScale by animateFloatAsState(
        targetValue = if (hasDraft) 1.04f else 0.92f,
        animationSpec = DlackMotion.BouncySpring,
        label = "sendReadyScale",
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val otherUid = remember(conversation, currentUserId) {
        if (conversation.groupChat) null else conversation.memberUids.firstOrNull { it != currentUserId }
    }
    val otherProfile = remember(profiles, otherUid) {
        if (otherUid != null) profiles.firstOrNull { it.userId == otherUid } else null
    }
    val title = remember(conversation, currentUserId, otherProfile, chatFallbackLabel) {
        if (conversation.groupChat && conversation.title.isNotBlank()) conversation.title
        else otherProfile?.displayName
            ?: (if (otherUid != null) conversation.memberNames[otherUid] else null)
            ?: conversation.title.ifBlank { chatFallbackLabel }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground)
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr("رجوع", "Back"),
                    tint = DlackPlatinum,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (otherUid != null) {
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onProfileClick(otherUid) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        } else Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ),
            ) {
                DlackAvatarCircle(
                    initial = otherProfile?.avatarInitial ?: MediaUtils.firstInitial(title, initialFallback),
                    avatarDataUrl = otherProfile?.avatarDataUrl,
                    size = 38.dp,
                    isGoldRing = otherProfile?.dlackPlus == true,
                    showOnlineDot = otherProfile?.onlineVisible == true,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackTextPrimary,
                        )
                        if (otherProfile?.dlackPlus == true) {
                            Spacer(modifier = Modifier.width(4.dp))
                            DlackPlusVerifiedBadge(size = 14.dp)
                        }
                    }
                    Text(
                        text = when {
                            conversation.groupChat -> tr(
                                "${conversation.memberUids.size} أعضاء",
                                "${conversation.memberUids.size} members",
                            )
                            otherProfile?.onlineVisible == true -> tr("متصل الآن", "Online now")
                            else -> tr("محادثة مباشرة", "Direct chat")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = DlackTextMuted,
                    )
                }
            }
            if (!conversation.groupChat && otherUid != null) {
                val targetProfile = otherProfile ?: PublicProfile(
                    id = otherUid,
                    userId = otherUid,
                    displayName = title,
                    avatarInitial = MediaUtils.firstInitial(title, initialFallback),
                )
                IconButton(
                    onClick = { onStartCall(targetProfile, "audio") },
                    modifier = Modifier.testTag("chat_audio_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Call,
                        contentDescription = tr("مكالمة صوتية", "Voice call"),
                        tint = DlackPlatinum,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { onStartCall(targetProfile, "video") },
                    modifier = Modifier.testTag("chat_video_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Videocam,
                        contentDescription = tr("مكالمة فيديو", "Video call"),
                        tint = DlackPlatinum,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = DlackOutlineSoft)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentUserId
                AnimatedMessageBubble(
                    messageKey = msg.id,
                    isOutgoing = isMine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = tween(220, easing = DlackMotion.FluidEasing),
                            placementSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
                        ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            color = if (isMine) DlackIndigoSoft else DlackSurface,
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp,
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isMine) DlackIndigo.copy(alpha = 0.4f) else DlackOutlineSoft,
                            ),
                            modifier = Modifier.widthIn(max = 280.dp),
                        ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            if (conversation.groupChat && !isMine) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DlackIndigo,
                                    modifier = Modifier.padding(bottom = 2.dp),
                                )
                            }
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DlackTextPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.align(Alignment.End),
                            ) {
                                Text(
                                    text = MediaUtils.formatRelative(msg.createdAt, en),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DlackTextMuted,
                                )
                                if (isMine && readReceiptsEnabled) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.DoneAll,
                                        contentDescription = null,
                                        tint = DlackTextSecondary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .background(DlackSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(
                        text = tr("اكتب رسالة...", "Write a message..."),
                        color = DlackTextMuted,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurfaceElevated,
                    focusedBorderColor = DlackOutline,
                    unfocusedBorderColor = DlackOutlineSoft,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                    cursorColor = DlackPlatinum,
                ),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        scope.launch {
                            sendPop.snapTo(0.76f)
                            sendPop.animateTo(1f, DlackMotion.BouncySpring)
                        }
                        onSend(text) { draft = "" }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        val s = sendScale * sendPop.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(sendBg),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = tr("إرسال", "Send"),
                    tint = sendTint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
