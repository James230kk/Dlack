package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaUtils
import com.example.ui.i18n.localizedLabel
import com.example.ui.theme.DarkDlackPalette
import com.example.ui.theme.DlackCardPalettes
import com.example.ui.theme.DlackEmerald
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackIndigo
import com.example.ui.theme.DlackIndigoSoft
import com.example.ui.theme.DlackOutline
import com.example.ui.theme.DlackOutlineSoft
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackRingBrushColors
import com.example.ui.theme.DlackRose
import com.example.ui.theme.DlackSurface
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.theme.DlackTextMuted
import com.example.ui.theme.DlackTextPrimary
import com.example.ui.theme.DlackVoid
import com.example.ui.theme.LocalDlackColors
import com.example.ui.theme.LocalDlackDarkTheme

enum class DlackTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    DISCOVER("discover", R.string.nav_discover, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    REELS("reels", R.string.nav_reels, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_reels"),
    MARKETPLACE("marketplace", R.string.nav_marketplace, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_marketplace"),
    MESSAGES("messages", R.string.nav_messages, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    NOTIFICATIONS("notifications", R.string.nav_notifications, Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_notifications"),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.PersonOutline, "nav_profile"),
}

@Composable
fun DlackEmblemImage(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dlack_emblem)
    } else {
        null
    }
    AsyncImage(
        model = R.drawable.img_dlack_emblem,
        contentDescription = stringResource(R.string.cd_dlack_logo),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, DlackOutline.copy(alpha = 0.7f), CircleShape),
    )
}

@Composable
fun DecodedMediaImage(
    dataUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val bitmap = remember(dataUrl) { MediaUtils.decodeDataUrl(dataUrl) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}

@Composable
fun PaletteBackdrop(
    paletteIndex: Long,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val idx = ((paletteIndex % DlackCardPalettes.size) + DlackCardPalettes.size).toInt() % DlackCardPalettes.size
    val colors = DlackCardPalettes[idx]
    Box(
        modifier = modifier.background(
            Brush.linearGradient(colors = colors)
        )
    ) {
        CompositionLocalProvider(LocalDlackColors provides DarkDlackPalette) {
            content()
        }
    }
}

@Composable
fun SampleDrawableImage(
    resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun DlackPlusVerifiedBadge(
    size: Dp = 16.dp,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "+Dlack",
        tint = com.example.ui.theme.DlackGold,
        modifier = modifier.size(size),
    )
}

@Composable
fun DlackAvatarCircle(
    initial: String,
    avatarDataUrl: String? = null,
    size: Dp = 44.dp,
    hasActiveRing: Boolean = false,
    isGoldRing: Boolean = false,
    isPlaceholderRing: Boolean = false,
    showOnlineDot: Boolean = false,
    showCameraBadge: Boolean = false,
    onBadgeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val outerSize = if (hasActiveRing || isPlaceholderRing || isGoldRing) size + 6.dp else size
    val goldBrushColors = listOf(
        com.example.ui.theme.DlackGold,
        Color(0xFFFFE6A3),
        Color(0xFFB78428),
        com.example.ui.theme.DlackGold,
    )
    Box(
        modifier = modifier.size(outerSize),
        contentAlignment = Alignment.Center,
    ) {
        val ringModifier = when {
            isGoldRing -> Modifier.border(
                width = 2.2.dp,
                brush = Brush.sweepGradient(goldBrushColors),
                shape = CircleShape,
            )
            hasActiveRing -> Modifier.border(
                width = 2.dp,
                brush = Brush.sweepGradient(DlackRingBrushColors),
                shape = CircleShape,
            )
            isPlaceholderRing -> Modifier.border(
                width = 1.5.dp,
                color = DlackOutline,
                shape = CircleShape,
            )
            else -> Modifier.border(
                width = 1.dp,
                color = DlackOutline.copy(alpha = 0.8f),
                shape = CircleShape,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .then(ringModifier)
                .padding(if (hasActiveRing || isPlaceholderRing || isGoldRing) 3.dp else 0.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(DlackIndigoSoft, DlackSurfaceElevated)
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val bitmap = remember(avatarDataUrl) { MediaUtils.decodeDataUrl(avatarDataUrl) }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = initial.ifBlank { "ت" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = (size.value * 0.42f).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = DlackPlatinum,
                    )
                }
            }
        }

        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(DlackVoid)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(DlackEmerald),
            )
        }

        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(DlackPlatinum)
                    .border(2.dp, DlackVoid, CircleShape)
                    .then(if (onBadgeClick != null) Modifier.clickable { onBadgeClick() } else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = stringResource(R.string.cd_change_avatar),
                    tint = DlackVoid,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun DlackBottomBar(
    selectedTab: DlackTab,
    unreadNotifications: Int,
    onSelectTab: (DlackTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = DlackTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0).toFloat()
    val layoutDirection = LocalLayoutDirection.current
    val haptic = LocalHapticFeedback.current

    // Dual-spring liquid physics: lead edge moves fast, trailing edge lags to stretch & morph like liquid glass
    val leadProgress by animateFloatAsState(
        targetValue = selectedIndex,
        animationSpec = DlackMotion.LiquidLeadSpring,
        label = "liquidLead",
    )
    val trailProgress by animateFloatAsState(
        targetValue = selectedIndex,
        animationSpec = DlackMotion.LiquidTrailSpring,
        label = "liquidTrail",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "badgePulse")
    val badgePulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = DlackMotion.FluidEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "badgePulseScale",
    )

    val isDark = LocalDlackDarkTheme.current
    val indigoColor = DlackIndigo
    val indigoSoftColor = DlackIndigoSoft
    val goldColor = DlackGold
    val capsuleShape = RoundedCornerShape(30.dp)
    val capsuleGradient = if (isDark) {
        listOf(Color(0xE01A1D29), Color(0xEB0E1017))
    } else {
        listOf(Color(0xF2FFFFFF), Color(0xEBEDF1FA))
    }
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.28f),
                indigoColor.copy(alpha = 0.35f),
                goldColor.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.12f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.9f),
                indigoColor.copy(alpha = 0.26f),
                goldColor.copy(alpha = 0.18f),
                Color(0xFFBAC3D8).copy(alpha = 0.5f),
            )
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = if (isDark) 18.dp else 14.dp,
                    shape = capsuleShape,
                    ambientColor = indigoColor.copy(alpha = if (isDark) 0.35f else 0.18f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.8f else 0.22f),
                )
                .clip(capsuleShape)
                .background(Brush.verticalGradient(colors = capsuleGradient))
                .border(width = 1.dp, brush = borderBrush, shape = capsuleShape),
        ) {
            // Subtle top glass specular highlight & morphing liquid droplet indicator
            Canvas(modifier = Modifier.fillMaxSize()) {
                val count = tabs.size
                val horizontalInset = 6.dp.toPx()
                val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
                val slotWidth = usableWidth / count

                fun visualLeft(progress: Float): Float {
                    return if (layoutDirection == LayoutDirection.Rtl) {
                        horizontalInset + (count - 1 - progress) * slotWidth
                    } else {
                        horizontalInset + progress * slotWidth
                    }
                }

                val leadX = visualLeft(leadProgress)
                val trailX = visualLeft(trailProgress)
                val minX = minOf(leadX, trailX)
                val maxX = maxOf(leadX, trailX)
                val stretch = kotlin.math.abs(leadProgress - trailProgress)

                // Soft liquid trail glow connecting old & new tab while morphing
                val pillTop = 7.dp.toPx()
                val pillHeight = size.height - 14.dp.toPx()
                val blobLeft = minX + 2.dp.toPx()
                val blobWidth = ((maxX - minX) + slotWidth - 4.dp.toPx()).coerceAtLeast(slotWidth * 0.72f)
                val corner = CornerRadius(pillHeight / 2f, pillHeight / 2f)

                // Ambient glow halo behind the liquid blob
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            indigoColor.copy(alpha = if (isDark) 0.38f else 0.22f),
                            goldColor.copy(alpha = if (isDark) 0.08f else 0.05f),
                            Color.Transparent,
                        ),
                        center = Offset(blobLeft + blobWidth / 2f, size.height / 2f),
                        radius = (blobWidth * 0.85f).coerceAtLeast(24f),
                    ),
                    topLeft = Offset((blobLeft - 10.dp.toPx()).coerceAtLeast(0f), 0f),
                    size = Size((blobWidth + 20.dp.toPx()).coerceAtMost(size.width), size.height),
                    cornerRadius = corner,
                )

                // Core liquid glass capsule that narrows slightly vertically as it stretches horizontally
                val verticalSquish = (stretch * 3.5f).coerceAtMost(5f).dp.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color.White.copy(alpha = 0.20f),
                                indigoSoftColor.copy(alpha = 0.78f),
                                indigoColor.copy(alpha = 0.28f),
                            )
                        } else {
                            listOf(
                                indigoColor.copy(alpha = 0.16f),
                                indigoSoftColor.copy(alpha = 0.96f),
                                indigoColor.copy(alpha = 0.20f),
                            )
                        }
                    ),
                    topLeft = Offset(blobLeft, pillTop + verticalSquish),
                    size = Size(blobWidth, (pillHeight - verticalSquish * 2f).coerceAtLeast(24f)),
                    cornerRadius = corner,
                )

                // Specular liquid shine line on top edge of blob (brightens subtly while stretching)
                val shineBoost = (stretch * 0.25f).coerceAtMost(0.28f)
                drawRoundRect(
                    color = Color.White.copy(alpha = ((if (isDark) 0.24f else 0.65f) + shineBoost).coerceAtMost(0.95f)),
                    topLeft = Offset(blobLeft + 8.dp.toPx(), pillTop + verticalSquish + 1.5.dp.toPx()),
                    size = Size((blobWidth - 16.dp.toPx()).coerceAtLeast(6f), 2.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )

                // Global top glass rim reflection
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.20f else 0.75f),
                            Color.Transparent,
                        )
                    ),
                    start = Offset(24.dp.toPx(), 1.dp.toPx()),
                    end = Offset(size.width - 24.dp.toPx(), 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val tint by animateColorAsState(
                        targetValue = if (selected) DlackPlatinum else DlackTextMuted.copy(alpha = 0.9f),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "liquidTabTint",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = 0.45f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "liquidIconScale",
                    )
                    val tabInteraction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .pressScale(tabInteraction, pressedScale = 0.88f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            val tabLabel = tab.localizedLabel()
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tabLabel,
                                tint = tint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .scale(iconScale),
                            )
                            if (tab == DlackTab.NOTIFICATIONS && unreadNotifications > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .graphicsLayer {
                                            scaleX = badgePulse
                                            scaleY = badgePulse
                                        }
                                        .clip(CircleShape)
                                        .background(DlackRose)
                                        .border(1.dp, DlackVoid, CircleShape)
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = selected,
                            enter = fadeIn(spring()) + expandVertically(),
                            exit = fadeOut(spring()) + shrinkVertically(),
                        ) {
                            Text(
                                text = tab.localizedLabel(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                ),
                                color = tint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 1.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DlackNavigationRail(
    selectedTab: DlackTab,
    unreadNotifications: Int,
    onSelectTab: (DlackTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        containerColor = DlackVoid,
        contentColor = DlackTextPrimary,
        header = {
            Spacer(modifier = Modifier.height(12.dp))
            DlackEmblemImage(size = 40.dp)
            Spacer(modifier = Modifier.height(12.dp))
        },
        modifier = modifier.width(84.dp),
    ) {
        DlackTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.localizedLabel(),
                        )
                        if (tab == DlackTab.NOTIFICATIONS && unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DlackRose)
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = tab.localizedLabel(),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = DlackPlatinum,
                    selectedTextColor = DlackPlatinum,
                    indicatorColor = DlackIndigoSoft,
                    unselectedIconColor = DlackTextMuted,
                    unselectedTextColor = DlackTextMuted,
                ),
                modifier = Modifier.testTag(tab.testTag),
            )
        }
    }
}

@Composable
fun DlackAccentDot(color: Color = DlackIndigo) {
    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(color)
    )
}
