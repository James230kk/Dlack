package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DlackSeedData
import com.example.data.LiveStream
import com.example.data.MediaUtils
import com.example.data.Post
import com.example.data.PublicProfile
import com.example.data.Story
import com.example.ui.components.AnimatedEntranceItem
import com.example.ui.components.BouncyIconScale
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackEmblemImage
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.HeartBurstOverlay
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.pressScale
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackBackground
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackOutline
import com.example.ui.theme.DlackOutlineSoft
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackRose
import com.example.ui.theme.DlackSurface
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.theme.DlackTextMuted
import com.example.ui.theme.DlackTextPrimary
import com.example.ui.theme.DlackTextSecondary
import com.example.ui.theme.DlackVoid

@Composable
fun HomeScreen(
    currentUserId: String,
    profiles: List<PublicProfile>,
    stories: List<Story>,
    liveStreams: List<LiveStream>,
    posts: List<Post>,
    likedIds: Set<String>,
    onAddStoryClick: () -> Unit,
    onStartLiveClick: () -> Unit,
    onJoinLiveStream: (LiveStream) -> Unit,
    onStoryClick: (Story) -> Unit,
    onCreatePostClick: () -> Unit,
    onAddFriendClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onCheckLiked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val livePulseTransition = rememberInfiniteTransition(label = "homeLivePulse")
    val livePulseAlpha by livePulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "homeLivePulseAlpha",
    )
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DlackEmblemImage(size = 38.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = DlackPlatinum,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    // Go Live pill button
                    val liveBtnInteraction = remember { MutableInteractionSource() }
                    Surface(
                        color = DlackRose.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, DlackRose.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .height(36.dp)
                            .pressScale(liveBtnInteraction, 0.92f)
                            .clip(RoundedCornerShape(50))
                            .clickable(interactionSource = liveBtnInteraction, indication = null) {
                                onStartLiveClick()
                            }
                            .testTag("home_go_live_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(DlackRose.copy(alpha = livePulseAlpha)),
                            )
                            Text(
                                text = tr("مباشر", "LIVE"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DlackRose,
                            )
                        }
                    }
                    IconButton(
                        onClick = onAddFriendClick,
                        modifier = Modifier.testTag("home_add_friend_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonAddAlt1,
                            contentDescription = tr("إضافة صديق", "Add friend"),
                            tint = DlackPlatinum,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onCreatePostClick,
                        modifier = Modifier.testTag("home_header_add_post"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DlackSurfaceElevated)
                                .border(1.dp, DlackOutline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = tr("إضافة منشور", "Add post"),
                                tint = DlackPlatinum,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Stories Bar
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    val addStoryInteraction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .pressScale(addStoryInteraction, pressedScale = 0.90f)
                            .clickable(interactionSource = addStoryInteraction, indication = null) { onAddStoryClick() }
                            .testTag("add_story_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(DlackSurfaceElevated)
                                .border(1.5.dp, DlackOutline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_add_story),
                                tint = DlackPlatinum,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr("ستوري", "Story"),
                            style = MaterialTheme.typography.bodySmall,
                            color = DlackTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Active live stream rooms pinned right beside Add Story
                items(liveStreams, key = { "live_${it.id}" }) { stream ->
                    val liveItemInteraction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .animateItem(
                                fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                                placementSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
                            )
                            .pressScale(liveItemInteraction, pressedScale = 0.90f)
                            .clickable(interactionSource = liveItemInteraction, indication = null) {
                                onJoinLiveStream(stream)
                            }
                            .testTag("live_stream_pill_${stream.id}"),
                    ) {
                        Box(contentAlignment = Alignment.BottomCenter) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, DlackRose, CircleShape)
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                DlackAvatarCircle(
                                    initial = stream.hostInitial,
                                    avatarDataUrl = stream.hostAvatarDataUrl,
                                    size = 54.dp,
                                )
                            }
                            Surface(
                                color = DlackRose,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.5.dp, DlackBackground),
                            ) {
                                Text(
                                    text = tr("مباشر", "LIVE"),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stream.hostName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackRose,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                items(stories, key = { it.id }) { story ->
                    val authorProfile = profiles.firstOrNull { it.userId == story.authorId }
                    val isGold = authorProfile?.dlackPlus == true
                    val storyInteraction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .animateItem(
                                fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                                placementSpec = spring(dampingRatio = 0.78f, stiffness = 320f),
                            )
                            .pressScale(storyInteraction, pressedScale = 0.90f)
                            .clickable(interactionSource = storyInteraction, indication = null) { onStoryClick(story) }
                            .testTag("story_item_${story.id}"),
                    ) {
                        DlackAvatarCircle(
                            initial = story.authorInitial,
                            avatarDataUrl = story.mediaDataUrl ?: story.authorAvatarDataUrl,
                            size = 58.dp,
                            hasActiveRing = true,
                            isGoldRing = isGold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = story.authorName,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isGold) DlackGold else DlackTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                color = DlackOutlineSoft,
                thickness = 0.8.dp,
                modifier = Modifier.widthIn(max = 640.dp),
            )
        }

        // Quick Post Composer Bar
        item {
            val composerInteraction = remember { MutableInteractionSource() }
            Surface(
                color = DlackSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, DlackOutlineSoft),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .pressScale(composerInteraction, pressedScale = 0.97f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(interactionSource = composerInteraction, indication = LocalIndication.current) {
                        onCreatePostClick()
                    }
                    .testTag("home_composer_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = tr("بماذا تفكر؟ شارك لحظتك...", "What's on your mind? Share a moment..."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextMuted,
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DlackPlatinum),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_add_post),
                            tint = DlackVoid,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (posts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(horizontal = 32.dp, vertical = 72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DlackEmblemImage(size = 84.dp)
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = tr("لا توجد منشورات بعد — كن أول من ينشر!", "No posts yet — be the first to share!"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DlackTextPrimary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(posts, key = { it.id }) { post ->
                LaunchedEffect(post.id) { onCheckLiked(post.id) }
                val authorProfile = profiles.firstOrNull { it.userId == post.authorId }
                AnimatedEntranceItem(
                    itemKey = post.id,
                    offsetY = 16.dp,
                    initialScale = 0.975f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .animateItem(
                            fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                            placementSpec = spring(dampingRatio = 0.80f, stiffness = 310f),
                            fadeOutSpec = tween(180),
                        ),
                ) {
                    PostFeedCard(
                        post = post,
                        isVerifiedPlus = authorProfile?.dlackPlus == true,
                        isOnline = authorProfile?.onlineVisible == true,
                        isLiked = likedIds.contains("posts:${post.id}"),
                        isOwner = post.authorId == currentUserId && !DlackSeedData.isSeedId(post.id),
                        onAuthorClick = { onProfileClick(post.authorId) },
                        onLikeClick = { onLikePost(post) },
                        onCommentClick = { onCommentPost(post) },
                        onDeleteClick = { onDeletePost(post) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PostFeedCard(
    post: Post,
    isVerifiedPlus: Boolean,
    isOnline: Boolean,
    isLiked: Boolean,
    isOwner: Boolean,
    onAuthorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seedDrawable = DlackSeedData.drawableFor(post.id)
    var burstTrigger by remember { mutableIntStateOf(0) }
    val likeTint by animateColorAsState(
        targetValue = if (isLiked) DlackRose else DlackTextSecondary,
        animationSpec = spring(stiffness = 460f),
        label = "postLikeTint",
    )
    Surface(
        color = DlackSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            1.dp,
            if (isVerifiedPlus) DlackGold.copy(alpha = 0.25f) else DlackOutlineSoft,
        ),
        modifier = modifier.testTag("post_card_${post.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Author row (clickable -> opens profile!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAuthorClick() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DlackAvatarCircle(
                        initial = post.authorInitial,
                        avatarDataUrl = post.authorAvatarDataUrl,
                        size = 42.dp,
                        isGoldRing = isVerifiedPlus,
                        showOnlineDot = isOnline,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DlackTextPrimary,
                            )
                            if (isVerifiedPlus) {
                                Spacer(modifier = Modifier.width(5.dp))
                                DlackPlusVerifiedBadge(size = 15.dp)
                            }
                        }
                        Text(
                            text = MediaUtils.formatRelative(post.createdAt, isEnglish),
                            style = MaterialTheme.typography.bodySmall,
                            color = DlackTextMuted,
                        )
                    }
                }
                if (isOwner) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = DlackTextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Visual body (double-tap to like with spring heart burst)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(isLiked) {
                        detectTapGestures(
                            onDoubleTap = {
                                burstTrigger += 1
                                if (!isLiked) onLikeClick()
                            },
                        )
                    },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    when {
                        !post.mediaDataUrl.isNullOrBlank() -> {
                            DecodedMediaImage(
                                dataUrl = post.mediaDataUrl,
                                contentDescription = post.caption,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .padding(horizontal = 12.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = post.caption,
                                style = MaterialTheme.typography.bodyLarge,
                                color = DlackTextPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        seedDrawable != null -> {
                            SampleDrawableImage(
                                resId = seedDrawable,
                                contentDescription = post.caption,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .padding(horizontal = 12.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = post.caption,
                                style = MaterialTheme.typography.bodyLarge,
                                color = DlackTextPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        else -> {
                            PaletteBackdrop(
                                paletteIndex = post.accentPalette,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, DlackOutline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            ) {
                                Text(
                                    text = post.caption,
                                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 26.sp),
                                    color = DlackPlatinum,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp),
                                )
                            }
                        }
                    }
                }
                HeartBurstOverlay(
                    trigger = burstTrigger,
                    heartSize = 76.dp,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            // Interactions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (!isLiked) burstTrigger += 1
                        onLikeClick()
                    },
                    modifier = Modifier.testTag("like_post_${post.id}"),
                ) {
                    BouncyIconScale(active = isLiked) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = likeTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                RollingCounterText(
                    count = post.likesCount,
                    style = MaterialTheme.typography.labelMedium,
                    color = likeTint,
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = onCommentClick,
                    modifier = Modifier.testTag("comment_post_${post.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.cd_comment),
                        tint = DlackTextSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                RollingCounterText(
                    count = post.commentsCount,
                    style = MaterialTheme.typography.labelMedium,
                    color = DlackTextSecondary,
                )
            }
        }
    }
}
