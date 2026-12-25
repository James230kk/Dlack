package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Comment
import com.example.data.DlackSeedData
import com.example.data.MediaUtils
import com.example.data.PublicProfile
import com.example.data.Story
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.pressScale
import kotlinx.coroutines.launch
import com.example.ui.theme.DlackCardPalettes
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackGoldSoft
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
import com.example.ui.theme.DlackVoid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateContentSheet(
    title: String,
    includeSoundField: Boolean = false,
    isDlackPlus: Boolean = false,
    onRequirePlus: () -> Unit = {},
    onDismiss: () -> Unit,
    onPublish: (caption: String, soundLabel: String, mediaDataUrl: String?, palette: Long) -> Unit,
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var sound by remember { mutableStateOf("") }
    var selectedPalette by remember { mutableLongStateOf(0L) }
    var mediaDataUrl by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaDataUrl = MediaUtils.encodeUriToDataUrl(context, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
        contentColor = DlackTextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Animated preview card (crossfade + subtle zoom when switching media or palette)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, DlackOutline, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = mediaDataUrl to selectedPalette,
                    transitionSpec = {
                        (fadeIn(tween(240, easing = DlackMotion.FluidEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                            fadeOut(tween(160))
                    },
                    label = "createPreviewCrossfade",
                ) { (media, palette) ->
                    if (media != null) {
                        DecodedMediaImage(
                            dataUrl = media,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        PaletteBackdrop(
                            paletteIndex = palette,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Text(
                                text = caption.ifBlank { stringResource(R.string.caption_hint) },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (caption.isBlank()) DlackTextMuted else DlackPlatinum,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DlackOutline),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = DlackPlatinum,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_pick_photo),
                        color = DlackPlatinum,
                    )
                }

                // Palette swatches (indices 6 & 7 are exclusive +Dlack gold/royal palettes)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DlackCardPalettes.indices.toList()) { idx ->
                        val isPlusPalette = idx >= 6
                        val locked = isPlusPalette && !isDlackPlus
                        val selected = selectedPalette == idx.toLong() && mediaDataUrl == null
                        val swatchScale by animateFloatAsState(
                            targetValue = if (selected) 1.14f else 1f,
                            animationSpec = DlackMotion.BouncySpring,
                            label = "swatchScale",
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    scaleX = swatchScale
                                    scaleY = swatchScale
                                }
                                .clip(CircleShape)
                                .background(Brush.linearGradient(DlackCardPalettes[idx]))
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = when {
                                        selected -> DlackPlatinum
                                        isPlusPalette -> DlackGold.copy(alpha = 0.85f)
                                        else -> DlackOutline
                                    },
                                    shape = CircleShape,
                                )
                                .clickable {
                                    if (locked) {
                                        onRequirePlus()
                                    } else {
                                        mediaDataUrl = null
                                        selectedPalette = idx.toLong()
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (locked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "+Dlack",
                                    tint = DlackGold,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text(stringResource(R.string.caption_hint), color = DlackTextMuted) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurfaceElevated,
                    focusedBorderColor = DlackIndigo,
                    unfocusedBorderColor = DlackOutlineSoft,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_caption_input"),
            )

            if (includeSoundField) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = sound,
                    onValueChange = { sound = it },
                    placeholder = { Text(stringResource(R.string.sound_hint), color = DlackTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DlackSurfaceElevated,
                        unfocusedContainerColor = DlackSurfaceElevated,
                        focusedBorderColor = DlackIndigo,
                        unfocusedBorderColor = DlackOutlineSoft,
                        focusedTextColor = DlackTextPrimary,
                        unfocusedTextColor = DlackTextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val publishInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    if (caption.trim().isNotEmpty()) {
                        onPublish(caption.trim(), sound.trim(), mediaDataUrl, selectedPalette)
                    }
                },
                enabled = caption.trim().isNotEmpty(),
                interactionSource = publishInteraction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DlackPlatinum,
                    contentColor = DlackVoid,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .pressScale(publishInteraction, pressedScale = 0.96f)
                    .testTag("publish_content_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_publish),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
fun StoryViewerDialog(
    story: Story,
    isOwnStory: Boolean,
    isAuthorDlackPlus: Boolean,
    onAuthorClick: (String) -> Unit,
    onReply: (Story, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var replyText by remember { mutableStateOf("") }
    val seedRes = remember(story.id) { DlackSeedData.drawableFor(story.id) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            when {
                !story.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                    dataUrl = story.mediaDataUrl,
                    contentDescription = story.caption,
                    modifier = Modifier.fillMaxSize(),
                )
                seedRes != null -> SampleDrawableImage(
                    resId = seedRes,
                    contentDescription = story.caption,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> PaletteBackdrop(
                    paletteIndex = story.accentPalette,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
            )
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onAuthorClick(story.authorId)
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    DlackAvatarCircle(
                        initial = story.authorInitial,
                        avatarDataUrl = story.authorAvatarDataUrl,
                        size = 40.dp,
                        isGoldRing = isAuthorDlackPlus,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(story.authorName, color = Color.White, style = MaterialTheme.typography.titleSmall)
                            if (isAuthorDlackPlus) {
                                Spacer(modifier = Modifier.width(4.dp))
                                DlackPlusVerifiedBadge(size = 14.dp)
                            }
                        }
                        Text(
                            MediaUtils.formatRelativeArabic(story.createdAt),
                            color = DlackTextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close), tint = Color.White)
                }
            }

            Text(
                text = story.caption,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
            )

            if (!isOwnStory) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("رد على الستوري...", color = DlackTextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(alpha = 0.55f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.45f),
                            focusedBorderColor = DlackPlatinum,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val trimmed = replyText.trim()
                            if (trimmed.isNotEmpty()) {
                                onReply(story, trimmed)
                                replyText = ""
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DlackPlatinum),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.action_send),
                            tint = DlackVoid,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
    comments: List<Comment>,
    profiles: List<PublicProfile>,
    onProfileClick: (String) -> Unit,
    onDismiss: () -> Unit,
    onAddComment: (
        text: String,
        parentCommentId: String,
        replyToAuthorName: String,
        replyToAuthorId: String,
        onDone: () -> Unit,
    ) -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }
    var collapsedParents by remember { mutableStateOf<Set<String>>(emptySet()) }
    val scope = rememberCoroutineScope()
    val sendPop = remember { Animatable(1f) }
    val hasDraft = draft.isNotBlank()
    val sendBg by animateColorAsState(
        targetValue = if (hasDraft) DlackPlatinum else DlackOutline,
        animationSpec = spring(stiffness = 420f),
        label = "commentSendBg",
    )
    val sendTint by animateColorAsState(
        targetValue = if (hasDraft) DlackVoid else DlackTextMuted,
        animationSpec = spring(stiffness = 420f),
        label = "commentSendTint",
    )

    val commentIds = remember(comments) { comments.map { it.id }.toSet() }
    val topLevelComments = remember(comments, commentIds) {
        comments.filter { it.parentCommentId.isBlank() || !commentIds.contains(it.parentCommentId) }
    }
    val repliesByParent = remember(comments) {
        comments.filter { it.parentCommentId.isNotBlank() }
            .groupBy { it.parentCommentId }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 18.dp),
        ) {
            Text(
                text = stringResource(R.string.comments_title),
                style = MaterialTheme.typography.titleLarge,
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DlackOutlineSoft)

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.comments_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextMuted,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(topLevelComments, key = { it.id }) { comment ->
                        val authorProfile = remember(profiles, comment.authorId) {
                            profiles.firstOrNull { it.userId == comment.authorId }
                        }
                        val replies = repliesByParent[comment.id].orEmpty()
                        val isCollapsed = collapsedParents.contains(comment.id)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(
                                    fadeInSpec = tween(220, easing = DlackMotion.FluidEasing),
                                    placementSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                                ),
                        ) {
                            CommentRowItem(
                                comment = comment,
                                authorProfile = authorProfile,
                                isReply = false,
                                onProfileClick = { uid ->
                                    onDismiss()
                                    onProfileClick(uid)
                                },
                                onReplyClick = { replyingTo = comment },
                            )

                            if (replies.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .padding(start = 16.dp, top = 4.dp),
                                ) {
                                    // Vertical thread line
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .fillMaxHeight()
                                            .padding(vertical = 4.dp)
                                            .background(DlackOutline.copy(alpha = 0.7f)),
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        AnimatedVisibility(
                                            visible = !isCollapsed,
                                            enter = expandVertically(
                                                animationSpec = spring(dampingRatio = 0.82f, stiffness = 340f),
                                            ) + fadeIn(tween(200)),
                                            exit = shrinkVertically(
                                                animationSpec = tween(180, easing = DlackMotion.FluidEasing),
                                            ) + fadeOut(tween(140)),
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                replies.forEach { reply ->
                                                    val replyAuthor = remember(profiles, reply.authorId) {
                                                        profiles.firstOrNull { it.userId == reply.authorId }
                                                    }
                                                    CommentRowItem(
                                                        comment = reply,
                                                        authorProfile = replyAuthor,
                                                        isReply = true,
                                                        onProfileClick = { uid ->
                                                            onDismiss()
                                                            onProfileClick(uid)
                                                        },
                                                        onReplyClick = {
                                                            // Keep threaded replies grouped under the same parent comment
                                                            replyingTo = comment.copy(
                                                                authorId = reply.authorId,
                                                                authorName = reply.authorName,
                                                            )
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = if (isCollapsed) {
                                                "عرض الردود (${replies.size})"
                                            } else {
                                                "إخفاء الردود"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DlackIndigo,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    collapsedParents = if (isCollapsed) {
                                                        collapsedParents - comment.id
                                                    } else {
                                                        collapsedParents + comment.id
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                }
            }

            // Dismissible "Replying to" banner above input (smooth vertical slide)
            AnimatedVisibility(
                visible = replyingTo != null,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 360f),
                ) + fadeIn(tween(180)),
                exit = shrinkVertically(
                    animationSpec = tween(160, easing = DlackMotion.FluidEasing),
                ) + fadeOut(tween(130)),
            ) {
                replyingTo?.let { target ->
                    Surface(
                        color = DlackIndigoSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Reply,
                                contentDescription = null,
                                tint = DlackIndigo,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "جاري الرد على ${target.authorName}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = DlackTextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { replyingTo = null },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إلغاء الرد",
                                    tint = DlackTextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            text = if (replyingTo != null) "اكتب ردك..." else stringResource(R.string.comments_hint),
                            color = DlackTextMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DlackSurfaceElevated,
                        unfocusedContainerColor = DlackSurfaceElevated,
                        focusedBorderColor = DlackOutline,
                        unfocusedBorderColor = DlackOutlineSoft,
                        focusedTextColor = DlackTextPrimary,
                        unfocusedTextColor = DlackTextPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val t = draft.trim()
                        if (t.isNotEmpty()) {
                            scope.launch {
                                sendPop.snapTo(0.75f)
                                sendPop.animateTo(1f, DlackMotion.BouncySpring)
                            }
                            val target = replyingTo
                            val parentId = target?.id.orEmpty()
                            val replyName = target?.authorName.orEmpty()
                            val replyAuthorId = target?.authorId.orEmpty()
                            onAddComment(t, parentId, replyName, replyAuthorId) {
                                draft = ""
                                replyingTo = null
                            }
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            scaleX = sendPop.value
                            scaleY = sendPop.value
                        }
                        .clip(CircleShape)
                        .background(sendBg)
                        .testTag("send_comment_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.action_send),
                        tint = sendTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CommentRowItem(
    comment: Comment,
    authorProfile: PublicProfile?,
    isReply: Boolean,
    onProfileClick: (String) -> Unit,
    onReplyClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        DlackAvatarCircle(
            initial = comment.authorInitial,
            avatarDataUrl = authorProfile?.avatarDataUrl,
            size = if (isReply) 28.dp else 34.dp,
            isGoldRing = authorProfile?.dlackPlus == true,
            modifier = Modifier.clickable { onProfileClick(comment.authorId) },
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.labelLarge,
                    color = DlackTextPrimary,
                    modifier = Modifier.clickable { onProfileClick(comment.authorId) },
                )
                if (authorProfile?.dlackPlus == true) {
                    Spacer(modifier = Modifier.width(4.dp))
                    DlackPlusVerifiedBadge(size = 13.dp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = MediaUtils.formatRelativeArabic(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = DlackTextMuted,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isReply && comment.replyToAuthorName.isNotBlank()) {
                    "@${comment.replyToAuthorName} ${comment.text}"
                } else {
                    comment.text
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DlackTextSecondary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onReplyClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Reply,
                    contentDescription = "رد",
                    tint = DlackTextMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "رد",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextMuted,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    profile: PublicProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, username: String, bio: String, avatarDataUrl: String?) -> Unit,
) {
    val context = LocalContext.current
    var displayName by remember { mutableStateOf(profile.displayName) }
    var username by remember { mutableStateOf(profile.username) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatarDataUrl by remember { mutableStateOf(profile.avatarDataUrl) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarDataUrl = MediaUtils.encodeUriToDataUrl(context, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.profile_edit),
                style = MaterialTheme.typography.titleLarge,
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(16.dp))
            DlackAvatarCircle(
                initial = MediaUtils.firstInitial(displayName, "ت"),
                avatarDataUrl = avatarDataUrl,
                size = 84.dp,
                showCameraBadge = true,
                onBadgeClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("الاسم") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("اسم المستخدم") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("النبذة التعريفية") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSave(displayName, username, bio, avatarDataUrl) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DlackPlatinum, contentColor = DlackVoid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text(stringResource(R.string.action_save), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatSheet(
    currentUserId: String,
    profiles: List<PublicProfile>,
    followingIds: Set<String>,
    groupMode: Boolean,
    onDismiss: () -> Unit,
    onFollowToggle: (PublicProfile) -> Unit,
    onCreateConversation: (List<PublicProfile>, String, Boolean) -> Unit,
) {
    val others = remember(profiles, currentUserId) {
        profiles.filter { it.userId != currentUserId }
    }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var groupTitle by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = if (groupMode) stringResource(R.string.messages_group_chat)
                else stringResource(R.string.messages_new_chat),
                style = MaterialTheme.typography.titleLarge,
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (groupMode) {
                OutlinedTextField(
                    value = groupTitle,
                    onValueChange = { groupTitle = it },
                    placeholder = { Text("اسم المجموعة...", color = DlackTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (others.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.messages_no_users),
                        color = DlackTextMuted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                ) {
                    items(others, key = { it.userId }) { user ->
                        val isSelected = selectedIds.contains(user.userId)
                        val isFollowing = followingIds.contains(user.userId)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (groupMode) {
                                        selectedIds = if (isSelected) selectedIds - user.userId
                                        else selectedIds + user.userId
                                    } else {
                                        onCreateConversation(listOf(user), user.displayName, false)
                                    }
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (groupMode) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        selectedIds = if (it) selectedIds + user.userId
                                        else selectedIds - user.userId
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = DlackPlatinum,
                                        checkmarkColor = DlackVoid,
                                    ),
                                )
                            }
                            DlackAvatarCircle(
                                initial = user.avatarInitial,
                                avatarDataUrl = user.avatarDataUrl,
                                size = 42.dp,
                                isGoldRing = user.dlackPlus,
                                showOnlineDot = user.onlineVisible,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user.displayName, color = DlackTextPrimary, style = MaterialTheme.typography.titleSmall)
                                    if (user.dlackPlus) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        DlackPlusVerifiedBadge(size = 14.dp)
                                    }
                                }
                                Text("@${user.username}", color = DlackTextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { onFollowToggle(user) }) {
                                Text(
                                    text = if (isFollowing) stringResource(R.string.action_following)
                                    else stringResource(R.string.action_follow),
                                    color = if (isFollowing) DlackTextMuted else DlackIndigo,
                                )
                            }
                        }
                    }
                }
            }

            if (groupMode && others.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val chosen = others.filter { selectedIds.contains(it.userId) }
                        if (chosen.isNotEmpty()) {
                            onCreateConversation(chosen, groupTitle.ifBlank { "مجموعة Dlack" }, chosen.size > 1 || groupTitle.isNotBlank())
                        }
                    },
                    enabled = selectedIds.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DlackPlatinum, contentColor = DlackVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(stringResource(R.string.messages_start_button), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DlackPlusSheet(
    isActive: Boolean,
    currentPlan: String,
    onDismiss: () -> Unit,
    onActivate: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var selectedPlan by remember { mutableStateOf(currentPlan.ifBlank { "yearly" }) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(DlackGoldSoft)
                    .border(1.dp, DlackGold.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = DlackGold,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.settings_dlack_plus),
                style = MaterialTheme.typography.headlineMedium,
                color = DlackGold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isActive) {
                    "عضويتك مفعّلة حالياً (${if (currentPlan == "yearly") "الخطة السنوية" else "الخطة الشهرية"})"
                } else {
                    "اختر خطتك وفعّل مزايا +Dlack الحصرية فوراً."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DlackTextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))

            listOf(
                "شارة توثيق +Dlack الذهبية وإطار ذهبي لملفك الشخصي",
                "وضع التخفي الكامل لإخفاء ظهورك أثناء التصفح",
                "ألوان وخلفيات ملكية ذهبية حصرية للمنشورات والريلز والستوري",
            ).forEach { perk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = DlackGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(perk, style = MaterialTheme.typography.bodyMedium, color = DlackTextPrimary)
                }
            }

            if (!isActive) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlanOptionCard(
                        title = "شهري",
                        price = "19 ر.س / شهر",
                        badge = null,
                        selected = selectedPlan == "monthly",
                        onClick = { selectedPlan = "monthly" },
                        modifier = Modifier.weight(1f),
                    )
                    PlanOptionCard(
                        title = "سنوي",
                        price = "149 ر.س / سنة",
                        badge = "وفّر 35%",
                        selected = selectedPlan == "yearly",
                        onClick = { selectedPlan = "yearly" },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            if (isActive) {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DlackGold, contentColor = DlackVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("عضوية +Dlack مفعّلة", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("cancel_dlack_plus_button"),
                ) {
                    Text("إلغاء العضوية", color = DlackTextMuted)
                }
            } else {
                Button(
                    onClick = { onActivate(selectedPlan) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DlackGold, contentColor = DlackVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("activate_dlack_plus_button"),
                ) {
                    Text("تفعيل +Dlack الآن", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) DlackGoldSoft else DlackSurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) DlackGold else DlackOutlineSoft,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (badge != null) {
                Surface(
                    color = DlackGold,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = DlackVoid,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DlackPlatinum)
            Spacer(modifier = Modifier.height(2.dp))
            Text(price, style = MaterialTheme.typography.bodySmall, color = if (selected) DlackGold else DlackTextSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendByUsernameSheet(
    currentUserId: String,
    profiles: List<PublicProfile>,
    followingIds: Set<String>,
    onToggleFollow: (PublicProfile) -> Unit,
    onViewProfile: (String) -> Unit,
    onMessageUser: (PublicProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val cleanQuery = query.trim().removePrefix("@")
    val others = remember(profiles, currentUserId) {
        profiles.filter { it.userId != currentUserId }
    }
    val matches = remember(others, cleanQuery) {
        if (cleanQuery.isBlank()) others
        else others.filter {
            it.username.contains(cleanQuery, ignoreCase = true) ||
                it.displayName.contains(cleanQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.PersonAddAlt1, contentDescription = null, tint = DlackPlatinum, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إضافة صديق باسم المستخدم",
                    style = MaterialTheme.typography.titleLarge,
                    color = DlackPlatinum,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = DlackTextMuted) },
                placeholder = { Text("ابحث بـ @username مثل khalid", color = DlackTextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurfaceElevated,
                    focusedBorderColor = DlackIndigo,
                    unfocusedBorderColor = DlackOutlineSoft,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_friend_username_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Quick suggested username chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val suggestions = listOf("khalid", "sara_art", "noura_k", "omar_d", "reem_v", "mokiller")
                items(suggestions) { handle ->
                    Surface(
                        color = DlackSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DlackOutlineSoft),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { query = "@$handle" },
                    ) {
                        Text(
                            text = "@$handle",
                            style = MaterialTheme.typography.labelMedium,
                            color = DlackTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DlackOutlineSoft)

            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "لم يتم العثور على مستخدم بهذا الاسم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextMuted,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                ) {
                    items(matches, key = { it.userId }) { user ->
                        val isFollowing = followingIds.contains(user.userId)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onViewProfile(user.userId)
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DlackAvatarCircle(
                                initial = user.avatarInitial,
                                avatarDataUrl = user.avatarDataUrl,
                                size = 46.dp,
                                isGoldRing = user.dlackPlus,
                                showOnlineDot = user.onlineVisible,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = user.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DlackTextPrimary,
                                    )
                                    if (user.dlackPlus) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        DlackPlusVerifiedBadge(size = 14.dp)
                                    }
                                }
                                Text(
                                    text = "@${user.username}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DlackTextMuted,
                                )
                            }
                            TextButton(onClick = {
                                onDismiss()
                                onMessageUser(user)
                            }) {
                                Text("رسالة", color = DlackTextSecondary)
                            }
                            Button(
                                onClick = { onToggleFollow(user) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFollowing) DlackIndigoSoft else DlackPlatinum,
                                    contentColor = if (isFollowing) DlackPlatinum else DlackVoid,
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = if (isFollowing) "يتابع" else "إضافة",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                        HorizontalDivider(color = DlackOutlineSoft.copy(alpha = 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedUsersSheet(
    blockedIds: List<String>,
    allProfiles: List<PublicProfile>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_blocked_users),
                style = MaterialTheme.typography.titleLarge,
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (blockedIds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.settings_blocked_none), color = DlackTextMuted)
                }
            } else {
                blockedIds.forEach { uid ->
                    val user = allProfiles.firstOrNull { it.userId == uid }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(user?.displayName ?: uid.take(8), color = DlackTextPrimary)
                        TextButton(onClick = { onUnblock(uid) }) {
                            Text(stringResource(R.string.action_unblock), color = DlackIndigo)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
