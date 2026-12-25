package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiChatMessage
import com.example.ai.AiResponseState
import com.example.ai.DlackAiViewModel
import com.example.ui.components.AnimatedMessageBubble
import com.example.ui.components.DlackMotion
import kotlinx.coroutines.launch
import com.example.ui.theme.DlackBackground
import com.example.ui.theme.DlackCyan
import com.example.ui.theme.DlackIndigo
import com.example.ui.theme.DlackIndigoSoft
import com.example.ui.theme.DlackOutline
import com.example.ui.theme.DlackOutlineSoft
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackRose
import com.example.ui.theme.DlackSurface
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.theme.DlackTextMuted
import com.example.ui.theme.DlackTextPrimary
import com.example.ui.theme.DlackTextSecondary
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackVoid

private val quickPromptsAr = listOf(
    "اكتب لي كابشن جذاب لريلز تصوير",
    "اقترح 5 أفكار محتوى يومي على Dlack",
    "صغ وصفاً احترافياً لمنتج في السوق",
    "كيف أرد بلباقة على تعليق سلبي؟",
)

private val quickPromptsEn = listOf(
    "Write a catchy caption for a photography reel",
    "Suggest 5 daily content ideas for Dlack",
    "Draft a professional marketplace listing",
    "How do I reply politely to a negative comment?",
)

@Composable
fun DlackAiScreen(
    aiViewModel: DlackAiViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val en = isEnglish
    val quickPrompts = if (en) quickPromptsEn else quickPromptsAr
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val responseState by aiViewModel.responseState.collectAsStateWithLifecycle()
    var draft by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val sendPop = remember { Animatable(1f) }
    val isBusy = responseState is AiResponseState.Loading || responseState is AiResponseState.Streaming
    val canSend = draft.isNotBlank() && !isBusy
    val sendBg by animateColorAsState(
        targetValue = if (canSend) DlackPlatinum else DlackOutline,
        animationSpec = spring(stiffness = 400f),
        label = "aiSendBg",
    )
    val sendTint by animateColorAsState(
        targetValue = if (canSend) DlackVoid else DlackTextMuted,
        animationSpec = spring(stiffness = 400f),
        label = "aiSendTint",
    )
    val sendScale by animateFloatAsState(
        targetValue = if (canSend) 1.04f else 0.92f,
        animationSpec = DlackMotion.BouncySpring,
        label = "aiSendScale",
    )
    val aiPulseTransition = rememberInfiniteTransition(label = "aiThinking")
    val aiPulse by aiPulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = DlackMotion.FluidEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aiPulse",
    )

    LaunchedEffect(messages.size, responseState) {
        val total = messages.size + if (responseState !is AiResponseState.Idle) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground)
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ai_chat_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr("رجوع", "Back"),
                    tint = DlackPlatinum,
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        val s = if (isBusy) aiPulse else 1f
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(DlackIndigo, DlackCyan))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dlack AI",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextPrimary,
                )
                Text(
                    text = if (isBusy) tr("يكتب الآن...", "Typing...") else tr("مساعدك الذكي الفوري", "Your instant smart assistant"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBusy) DlackIndigo else DlackTextMuted,
                )
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = { aiViewModel.clearChat() },
                    modifier = Modifier.testTag("ai_chat_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = tr("مسح المحادثة", "Clear chat"),
                        tint = DlackTextSecondary,
                    )
                }
            }
        }
        HorizontalDivider(color = DlackOutlineSoft)

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty() && responseState is AiResponseState.Idle) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(DlackIndigo, DlackCyan))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = tr("مرحباً بك في Dlack AI", "Welcome to Dlack AI"),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr(
                                "اسألني عن أي فكرة، وسأساعدك في كتابة المنشورات، أوصاف المنتجات، أفكار الريلز، أو الردود الاحترافية.",
                                "Ask me anything — I can help write posts, product descriptions, reel ideas, or thoughtful replies.",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DlackTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        quickPrompts.forEach { prompt ->
                            Surface(
                                color = DlackSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DlackOutlineSoft),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { aiViewModel.sendMessage(prompt) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = DlackIndigo,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DlackTextPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                AnimatedMessageBubble(
                    messageKey = msg.id,
                    isOutgoing = msg.isUser,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = tween(220, easing = DlackMotion.FluidEasing),
                            placementSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                        ),
                ) {
                    AiMessageBubble(message = msg)
                }
            }

            when (val state = responseState) {
                is AiResponseState.Loading -> {
                    item(key = "ai_loading") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            Surface(
                                color = DlackSurface,
                                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
                                border = BorderStroke(1.dp, DlackOutlineSoft),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = DlackIndigo,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = tr("جاري التفكير...", "Thinking..."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DlackTextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                is AiResponseState.Streaming -> {
                    item(key = "ai_streaming") {
                        AnimatedMessageBubble(
                            messageKey = "streaming",
                            isOutgoing = false,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AiMessageBubble(
                                message = AiChatMessage(
                                    id = "streaming",
                                    isUser = false,
                                    text = state.text,
                                )
                            )
                        }
                    }
                }

                is AiResponseState.Error -> {
                    item(key = "ai_error") {
                        Surface(
                            color = DlackRose.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DlackRose.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = DlackRose,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                                    ),
                                    color = DlackTextPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { aiViewModel.retryLastFailed() }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        tint = DlackRose,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr("إعادة المحاولة", "Retry"),
                                        color = DlackRose,
                                    )
                                }
                            }
                        }
                    }
                }

                is AiResponseState.Idle -> Unit
            }
        }

        // Quick horizontal chips once conversation has started
        AnimatedVisibility(visible = messages.isNotEmpty() && !isBusy) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(quickPrompts) { chip ->
                    Surface(
                        color = DlackSurfaceElevated,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, DlackOutlineSoft),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { aiViewModel.sendMessage(chip) },
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelMedium,
                            color = DlackTextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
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
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(
                        text = tr("اسأل Dlack AI أي شيء...", "Ask Dlack AI anything..."),
                        color = DlackTextMuted,
                    )
                },
                maxLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurfaceElevated,
                    focusedBorderColor = DlackIndigo,
                    unfocusedBorderColor = DlackOutlineSoft,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                    cursorColor = DlackPlatinum,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val prompt = draft.trim()
                    if (prompt.isNotEmpty() && !isBusy) {
                        scope.launch {
                            sendPop.snapTo(0.75f)
                            sendPop.animateTo(1f, DlackMotion.BouncySpring)
                        }
                        draft = ""
                        aiViewModel.sendMessage(prompt)
                    }
                },
                enabled = canSend,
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

@Composable
private fun AiMessageBubble(message: AiChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = if (message.isUser) DlackIndigoSoft else DlackSurface,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp,
            ),
            border = BorderStroke(
                1.dp,
                if (message.isUser) DlackIndigo.copy(alpha = 0.4f) else DlackOutlineSoft,
            ),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = DlackIndigo,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dlack AI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            color = DlackIndigo,
                        )
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = DlackTextPrimary,
                )
            }
        }
    }
}
