package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DlackSeedData
import com.example.data.Post
import com.example.data.PublicProfile
import com.example.data.Reel
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.SampleDrawableImage
import com.example.ui.theme.DlackBackground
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
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackVoid

@Composable
fun UserProfileScreen(
    profile: PublicProfile,
    userPosts: List<Post>,
    userReels: List<Reel>,
    isFollowing: Boolean,
    isBlocked: Boolean,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    onMessageClick: () -> Unit,
    onToggleBlock: () -> Unit,
    onPostClick: (Post) -> Unit,
    onReelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = posts, 1 = reels

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("user_profile_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("رجوع", "Back"),
                            tint = DlackPlatinum,
                        )
                    }
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DlackPlatinum,
                    )
                }
                IconButton(
                    onClick = onToggleBlock,
                    modifier = Modifier.testTag("user_profile_block_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Block,
                        contentDescription = if (isBlocked) tr("إلغاء الحظر", "Unblock")
                        else tr("حظر", "Block"),
                        tint = if (isBlocked) DlackRose else DlackTextSecondary,
                    )
                }
            }
            HorizontalDivider(color = DlackOutlineSoft)
        }

        // Identity
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DlackAvatarCircle(
                    initial = profile.avatarInitial,
                    avatarDataUrl = profile.avatarDataUrl,
                    size = 92.dp,
                    hasActiveRing = profile.dlackPlus,
                    isGoldRing = profile.dlackPlus,
                    showOnlineDot = profile.onlineVisible,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = DlackPlatinum,
                    )
                    if (profile.dlackPlus) {
                        Spacer(modifier = Modifier.width(6.dp))
                        DlackPlusVerifiedBadge()
                    }
                }
                Text(
                    text = "@${profile.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DlackTextMuted,
                )
                if (profile.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    UserStatItem(count = maxOf(profile.postsCount, userPosts.size.toLong()), label = tr("منشورات", "Posts"))
                    UserStatItem(count = profile.followersCount, label = tr("متابعون", "Followers"))
                    UserStatItem(count = profile.followingCount, label = tr("يتابع", "Following"))
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isBlocked) {
                    Surface(
                        color = DlackRose.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DlackRose.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(tr("لقد قمت بحظر هذا المستخدم", "You blocked this user"), color = DlackRose, style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(onClick = onToggleBlock, shape = RoundedCornerShape(10.dp)) {
                                Text(tr("إلغاء الحظر", "Unblock"), color = DlackPlatinum)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) DlackIndigoSoft else DlackPlatinum,
                                contentColor = if (isFollowing) DlackPlatinum else DlackVoid,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("user_profile_follow_button"),
                        ) {
                            Text(
                                text = if (isFollowing) tr("تتابع", "Following") else tr("إضافة صديق • متابعة", "Add Friend • Follow"),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onMessageClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DlackOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = DlackSurface,
                                contentColor = DlackPlatinum,
                            ),
                            modifier = Modifier
                                .weight(0.75f)
                                .height(48.dp)
                                .testTag("user_profile_message_button"),
                        ) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("رسالة", "Message"), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Tabs (Posts / Reels)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
            ) {
                ProfileTabButton(
                    icon = Icons.Outlined.GridOn,
                    label = tr("المنشورات", "Posts"),
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                )
                ProfileTabButton(
                    icon = Icons.Outlined.VideoLibrary,
                    label = tr("ريلز", "Reels"),
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (selectedTab == 0) {
            if (userPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tr("لا توجد منشورات بعد", "No posts yet"), color = DlackTextMuted)
                    }
                }
            } else {
                items(userPosts.chunked(3)) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        row.forEach { post ->
                            val seedRes = DlackSeedData.drawableFor(post.id)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clickable { onPostClick(post) },
                            ) {
                                when {
                                    !post.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                                        dataUrl = post.mediaDataUrl,
                                        contentDescription = post.caption,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    seedRes != null -> SampleDrawableImage(
                                        resId = seedRes,
                                        contentDescription = post.caption,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    else -> PaletteBackdrop(post.accentPalette, Modifier.fillMaxSize()) {
                                        Text(
                                            text = post.caption,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DlackTextPrimary,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(8.dp),
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            if (userReels.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tr("لا توجد مقاطع ريلز بعد", "No reels yet"), color = DlackTextMuted)
                    }
                }
            } else {
                items(userReels.chunked(3)) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        row.forEach { reel ->
                            val seedRes = DlackSeedData.drawableFor(reel.id)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.68f)
                                    .clickable { onReelClick() },
                            ) {
                                when {
                                    !reel.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                                        dataUrl = reel.mediaDataUrl,
                                        contentDescription = reel.caption,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    seedRes != null -> SampleDrawableImage(
                                        resId = seedRes,
                                        contentDescription = reel.caption,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    else -> PaletteBackdrop(reel.accentPalette, Modifier.fillMaxSize()) {
                                        Text(
                                            text = reel.caption,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DlackPlatinum,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp),
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserStatItem(count: Long, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = DlackPlatinum,
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = DlackTextSecondary)
    }
}

@Composable
private fun ProfileTabButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) DlackPlatinum else DlackTextMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) DlackPlatinum else DlackTextMuted,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (selected) 2.dp else 0.8.dp)
                .background(if (selected) DlackPlatinum else DlackOutlineSoft),
        )
    }
}
