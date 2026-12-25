package com.example.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.pressScale
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackBackground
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

@Composable
fun DiscoverScreen(
    currentUserId: String,
    profiles: List<PublicProfile>,
    followingIds: Set<String>,
    posts: List<Post>,
    reels: List<Reel>,
    onOpenReels: () -> Unit,
    onAddFriendClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onToggleFollow: (PublicProfile) -> Unit,
    onCommentPost: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0 = الكل, 1 = أشخاص, 2 = منشورات

    val cleanQuery = searchQuery.trim().removePrefix("@")

    val filteredUsers = remember(profiles, cleanQuery, currentUserId) {
        val others = profiles.filter { it.userId != currentUserId }
        if (cleanQuery.isEmpty()) others
        else others.filter {
            it.username.contains(cleanQuery, ignoreCase = true) ||
                it.displayName.contains(cleanQuery, ignoreCase = true)
        }
    }

    val filteredPosts = remember(posts, cleanQuery) {
        if (cleanQuery.isEmpty()) posts
        else posts.filter {
            it.caption.contains(cleanQuery, ignoreCase = true) ||
                it.authorName.contains(cleanQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Search Bar + Add Friend by @username button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = tr("ابحث عن منشورات أو @اسم_المستخدم...", "Search posts or @username..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DlackTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = DlackTextSecondary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = DlackTextSecondary,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DlackSurfaceElevated,
                        unfocusedContainerColor = DlackSurface,
                        focusedBorderColor = DlackOutline,
                        unfocusedBorderColor = DlackOutlineSoft,
                        focusedTextColor = DlackTextPrimary,
                        unfocusedTextColor = DlackTextPrimary,
                        cursorColor = DlackPlatinum,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("discover_search_input"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onAddFriendClick,
                    modifier = Modifier.testTag("discover_add_friend_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DlackSurfaceElevated)
                            .border(1.dp, DlackOutline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonAddAlt1,
                            contentDescription = tr("إضافة صديق باسم المستخدم", "Add friend by username"),
                            tint = DlackPlatinum,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(tr("الكل", "All"), tr("أشخاص", "People"), tr("منشورات", "Posts")).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DlackPlatinum,
                            selectedLabelColor = DlackVoid,
                            containerColor = DlackSurface,
                            labelColor = DlackTextSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filterMode == idx,
                            borderColor = DlackOutlineSoft,
                            selectedBorderColor = DlackPlatinum,
                        ),
                    )
                }
            }
        }

        // Suggested / Matching People
        if (filterMode != 2) {
            item {
                Text(
                    text = if (cleanQuery.isEmpty()) tr("أشخاص مقترحون", "Suggested People") else tr("الأشخاص (${filteredUsers.size})", "People (${filteredUsers.size})"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 6.dp),
                )
            }
            if (filteredUsers.isEmpty()) {
                item {
                    Text(
                        text = tr("لم يُعثر على مستخدم بهذا الاسم.", "No matching users found."),
                        color = DlackTextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 14.dp),
                    )
                }
            } else {
                if (filterMode == 0 && cleanQuery.isEmpty()) {
                    // Compact horizontal cards when browsing All
                    item {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filteredUsers, key = { it.userId }) { user ->
                                val isFollowing = followingIds.contains(user.userId)
                                val cardInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    color = DlackSurface,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, DlackOutlineSoft),
                                    modifier = Modifier
                                        .width(138.dp)
                                        .animateItem(
                                            fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                                            placementSpec = spring(dampingRatio = 0.8f, stiffness = 320f),
                                        )
                                        .pressScale(cardInteraction, 0.94f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable(interactionSource = cardInteraction, indication = null) { onProfileClick(user.userId) }
                                        .testTag("discover_user_card_${user.username}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        DlackAvatarCircle(
                                            initial = user.avatarInitial,
                                            avatarDataUrl = user.avatarDataUrl,
                                            size = 52.dp,
                                            isGoldRing = user.dlackPlus,
                                            showOnlineDot = user.onlineVisible,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = user.displayName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = DlackTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (user.dlackPlus) {
                                                Spacer(modifier = Modifier.width(3.dp))
                                                DlackPlusVerifiedBadge(size = 13.dp)
                                            }
                                        }
                                        Text(
                                            text = "@${user.username}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DlackTextMuted,
                                            maxLines = 1,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { onToggleFollow(user) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isFollowing) DlackIndigoSoft else DlackPlatinum,
                                                contentColor = if (isFollowing) DlackPlatinum else DlackVoid,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp),
                                        ) {
                                            Text(
                                                text = if (isFollowing) tr("تتابعه", "Following")
                                                else tr("متابعة", "Follow"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredUsers, key = { it.userId }) { user ->
                        val isFollowing = followingIds.contains(user.userId)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .clickable { onProfileClick(user.userId) }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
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
                                    Text(user.displayName, color = DlackTextPrimary, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    if (user.dlackPlus) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        DlackPlusVerifiedBadge(size = 14.dp)
                                    }
                                }
                                Text("@${user.username}", color = DlackTextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { onToggleFollow(user) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFollowing) DlackIndigoSoft else DlackPlatinum,
                                    contentColor = if (isFollowing) DlackPlatinum else DlackVoid,
                                ),
                                modifier = Modifier.height(38.dp),
                            ) {
                                Text(
                                    if (isFollowing) tr("تتابعه", "Following")
                                    else tr("متابعة", "Follow"),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trending Reels section
        if (filterMode != 1) {
            item {
                Text(
                    text = tr("ريلز رائجة", "Trending Reels"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(reels, key = { it.id }) { reel ->
                        val seedRes = DlackSeedData.drawableFor(reel.id)
                        val reelInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .width(134.dp)
                                .height(206.dp)
                                .animateItem(
                                    fadeInSpec = tween(260, easing = DlackMotion.FluidEasing),
                                    placementSpec = spring(dampingRatio = 0.8f, stiffness = 320f),
                                )
                                .pressScale(reelInteraction, 0.94f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, DlackOutline, RoundedCornerShape(18.dp))
                                .clickable(interactionSource = reelInteraction, indication = null) { onOpenReels() },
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
                                else -> PaletteBackdrop(reel.accentPalette, Modifier.fillMaxSize())
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, DlackVoid.copy(alpha = 0.88f))
                                        )
                                    )
                            )
                            Text(
                                text = reel.caption,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DlackPlatinum,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp),
                            )
                        }
                    }
                }
            }

            // Explore Grid Header
            item {
                Text(
                    text = tr("استكشف", "Explore"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
                )
            }

            if (filteredPosts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Outlined.SearchOff, contentDescription = null, tint = DlackTextMuted, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(tr("لا توجد نتائج مطابقة", "No matching results"), style = MaterialTheme.typography.titleMedium, color = DlackTextPrimary)
                    }
                }
            } else {
                items(filteredPosts.chunked(3)) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowItems.forEach { post ->
                            val seedRes = DlackSeedData.drawableFor(post.id)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(0.6.dp, DlackOutlineSoft, RoundedCornerShape(10.dp))
                                    .clickable { onCommentPost(post) },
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
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(8.dp),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
