package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DlackSeedData
import com.example.data.PublicProfile
import com.example.data.Reel
import com.example.ui.components.BouncyIconScale
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.HeartBurstOverlay
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.RollingCounterText
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.pressScale
import com.example.ui.theme.DarkDlackPalette
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackRose
import com.example.ui.theme.DlackVoid
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalDlackColors
import kotlin.math.abs

@Composable
fun ReelsScreen(
    profiles: List<PublicProfile>,
    reels: List<Reel>,
    likedIds: Set<String>,
    onUploadReelClick: () -> Unit,
    onCreatorClick: (String) -> Unit,
    onLikeReel: (Reel) -> Unit,
    onCommentReel: (Reel) -> Unit,
    onCheckLiked: (String) -> Unit,
    hasFloatingBottomBar: Boolean = true,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalDlackColors provides DarkDlackPalette) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (reels.isEmpty()) {
            ReelCanvasContent(
                creatorName = tr("مستخدم Dlack", "Dlack Creator"),
                creatorInitial = if (isEnglish) "D" else "د",
                creatorAvatarDataUrl = null,
                isCreatorPlus = true,
                caption = "",
                soundLabel = tr("صوت أصلي", "Original sound"),
                likesCount = 0L,
                commentsCount = 0L,
                isLiked = false,
                hasFloatingBottomBar = hasFloatingBottomBar,
                onCreatorClick = {},
                onLikeClick = {},
                onCommentClick = {},
                onUploadReelClick = onUploadReelClick,
            )
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val reel = reels[page]
                val seedRes = DlackSeedData.drawableFor(reel.id)
                val creatorProfile = profiles.firstOrNull { it.userId == reel.authorId }
                val isLiked = likedIds.contains("reels:${reel.id}")
                var burstTrigger by remember(reel.id) { mutableIntStateOf(0) }
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .coerceIn(-1f, 1f)
                val absOffset = abs(pageOffset)
                LaunchedEffect(reel.id) { onCheckLiked(reel.id) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(reel.id, isLiked) {
                            detectTapGestures(
                                onDoubleTap = {
                                    burstTrigger += 1
                                    if (!isLiked) onLikeReel(reel)
                                },
                            )
                        }
                        .graphicsLayer {
                            val pageScale = 1f - (absOffset * 0.055f)
                            scaleX = pageScale
                            scaleY = pageScale
                            alpha = 1f - (absOffset * 0.25f)
                            clip = true
                        },
                ) {
                    val mediaModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Subtle vertical parallax drift as user swipes between reels
                            translationY = -pageOffset * 58f
                            val mediaScale = 1f + (absOffset * 0.06f)
                            scaleX = mediaScale
                            scaleY = mediaScale
                        }
                    when {
                        !reel.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                            dataUrl = reel.mediaDataUrl,
                            contentDescription = reel.caption,
                            modifier = mediaModifier,
                        )
                        seedRes != null -> SampleDrawableImage(
                            resId = seedRes,
                            contentDescription = reel.caption,
                            modifier = mediaModifier,
                        )
                        else -> PaletteBackdrop(
                            paletteIndex = reel.accentPalette,
                            modifier = mediaModifier,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black.copy(alpha = 0.25f),
                                        0.45f to Color.Transparent,
                                        0.72f to Color.Black.copy(alpha = 0.58f),
                                        1.0f to Color.Black.copy(alpha = 0.92f),
                                    )
                                )
                            )
                    )
                    HeartBurstOverlay(
                        trigger = burstTrigger,
                        heartSize = 104.dp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    ReelCanvasContent(
                        creatorName = reel.authorName,
                        creatorInitial = reel.authorInitial,
                        creatorAvatarDataUrl = reel.authorAvatarDataUrl,
                        isCreatorPlus = creatorProfile?.dlackPlus == true,
                        caption = reel.caption,
                        soundLabel = reel.soundLabel,
                        likesCount = reel.likesCount,
                        commentsCount = reel.commentsCount,
                        isLiked = isLiked,
                        hasFloatingBottomBar = hasFloatingBottomBar,
                        pageOffset = pageOffset,
                        onCreatorClick = { onCreatorClick(reel.authorId) },
                        onLikeClick = {
                            if (!isLiked) burstTrigger += 1
                            onLikeReel(reel)
                        },
                        onCommentClick = { onCommentReel(reel) },
                        onUploadReelClick = onUploadReelClick,
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun ReelCanvasContent(
    creatorName: String,
    creatorInitial: String,
    creatorAvatarDataUrl: String?,
    isCreatorPlus: Boolean,
    caption: String,
    soundLabel: String,
    likesCount: Long,
    commentsCount: Long,
    isLiked: Boolean,
    hasFloatingBottomBar: Boolean,
    pageOffset: Float = 0f,
    onCreatorClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onUploadReelClick: () -> Unit,
) {
    val likeTint by animateColorAsState(
        targetValue = if (isLiked) DlackRose else Color.White,
        animationSpec = spring(stiffness = 460f),
        label = "reelLikeTint",
    )
    val uploadInteraction = remember { MutableInteractionSource() }
    val pulseTransition = rememberInfiniteTransition(label = "reelUploadPulse")
    val uploadPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = DlackMotion.FluidEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "reelUploadScale",
    )
    val absOffset = abs(pageOffset)
    val en = isEnglish
    val likeLabel = tr("إعجاب", "Like")
    val commentLabel = tr("تعليق", "Comment")
    val addReelLabel = tr("إضافة ريلز", "Add reel")
    // Keep outer coordinates LTR so actions always sit on the physical right
    // and creator details/description/song sit on the physical left with zero overlap.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    start = 16.dp,
                    end = 12.dp,
                    bottom = if (hasFloatingBottomBar) 104.dp else 20.dp,
                ),
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Creator, Description, and Song Pill — each cleanly separated vertically
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (en) LayoutDirection.Ltr else LayoutDirection.Rtl
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 2.dp)
                            .graphicsLayer {
                                translationY = pageOffset * 36f
                                alpha = (1f - absOffset * 0.55f).coerceIn(0f, 1f)
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        // 1. Creator Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onCreatorClick() }
                                .padding(vertical = 2.dp, horizontal = 2.dp),
                        ) {
                            DlackAvatarCircle(
                                initial = creatorInitial,
                                avatarDataUrl = creatorAvatarDataUrl,
                                size = 36.dp,
                                isGoldRing = isCreatorPlus,
                                modifier = Modifier.border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.25f),
                                    CircleShape,
                                ),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = creatorName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp,
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isCreatorPlus) {
                                Spacer(modifier = Modifier.width(5.dp))
                                DlackPlusVerifiedBadge(size = 15.dp)
                            }
                        }

                        // 2. Description / Caption (separate block)
                        if (caption.isNotBlank()) {
                            Text(
                                text = caption,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 20.sp,
                                ),
                                color = DlackPlatinum.copy(alpha = 0.96f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        // 3. Dedicated Song / Audio Pill (separated from description & bottom nav)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.56f))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = soundLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Right-side stacked action rail (Like, Comment, Upload Reel +)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.graphicsLayer {
                        translationY = pageOffset * 28f
                        alpha = (1f - absOffset * 0.45f).coerceIn(0f, 1f)
                    },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onLikeClick,
                            modifier = Modifier.testTag("reel_like_button"),
                        ) {
                            BouncyIconScale(active = isLiked, activeScale = 1.32f) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = likeLabel,
                                    tint = likeTint,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        RollingCounterText(
                            count = likesCount,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onCommentClick,
                            modifier = Modifier.testTag("reel_comment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = commentLabel,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        RollingCounterText(
                            count = commentsCount,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = uploadPulse
                                scaleY = uploadPulse
                            }
                            .pressScale(uploadInteraction, pressedScale = 0.88f)
                            .shadow(10.dp, CircleShape)
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(interactionSource = uploadInteraction, indication = null) { onUploadReelClick() }
                            .testTag("reel_upload_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = addReelLabel,
                            tint = DlackVoid,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }
}
