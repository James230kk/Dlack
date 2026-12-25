package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Post
import com.example.data.PrivateSettings
import com.example.data.PublicProfile
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.RollingCounterText
import com.example.ui.components.pressScale
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackBackground
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackGoldSoft
import com.example.ui.theme.DlackIndigo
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
fun ProfileScreen(
    profile: PublicProfile,
    userPosts: List<Post>,
    onOpenSettings: () -> Unit,
    onEditProfileClick: () -> Unit,
    onAddFriendClick: () -> Unit,
    onChangeAvatarClick: () -> Unit,
    onPostClick: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Bar with Gear icon in top-left corner (Alignment.End in RTL = visual left)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = tr("حسابي", "Profile"),
                    style = MaterialTheme.typography.titleLarge,
                    color = DlackPlatinum,
                    modifier = Modifier.align(Alignment.Center),
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("profile_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = tr("الإعدادات", "Settings"),
                        tint = DlackPlatinum,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
        }

        // Identity & Avatar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DlackAvatarCircle(
                    initial = profile.avatarInitial.ifBlank { stringResource(R.string.profile_default_initial) },
                    avatarDataUrl = profile.avatarDataUrl,
                    size = 94.dp,
                    hasActiveRing = profile.dlackPlus,
                    isGoldRing = profile.dlackPlus,
                    showOnlineDot = profile.onlineVisible,
                    showCameraBadge = true,
                    onBadgeClick = onChangeAvatarClick,
                    modifier = Modifier
                        .clickable { onChangeAvatarClick() }
                        .testTag("profile_avatar"),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.displayName.ifBlank { stringResource(R.string.profile_default_name) },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = DlackPlatinum,
                    )
                    if (profile.dlackPlus) {
                        Spacer(modifier = Modifier.width(6.dp))
                        DlackPlusVerifiedBadge(size = 20.dp)
                    }
                }
                if (profile.username.isNotBlank()) {
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DlackTextMuted,
                    )
                }
                if (profile.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Stats Row: posts / followers / following
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ProfileStat(count = maxOf(profile.postsCount, userPosts.size.toLong()), label = tr("منشورات", "Posts"))
                    ProfileStat(count = profile.followersCount, label = tr("متابعون", "Followers"))
                    ProfileStat(count = profile.followingCount, label = tr("يتابع", "Following"))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Edit Profile + Add Friend buttons
                val editInteraction = remember { MutableInteractionSource() }
                val addFriendInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onEditProfileClick,
                        interactionSource = editInteraction,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DlackOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DlackSurface,
                            contentColor = DlackPlatinum,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressScale(editInteraction, 0.96f)
                            .testTag("edit_profile_button"),
                    ) {
                        Text(
                            text = tr("تعديل الملف", "Edit Profile"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    OutlinedButton(
                        onClick = onAddFriendClick,
                        interactionSource = addFriendInteraction,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DlackOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DlackSurfaceElevated,
                            contentColor = DlackPlatinum,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .pressScale(addFriendInteraction, 0.94f)
                            .testTag("profile_add_friend_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonAddAlt1,
                            contentDescription = tr("إضافة صديق", "Add friend"),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Grid Tab Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GridOn,
                        contentDescription = null,
                        tint = DlackPlatinum,
                        modifier = Modifier.size(23.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(DlackPlatinum),
                )
            }
        }

        if (userPosts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(DlackSurfaceElevated)
                            .border(1.dp, DlackOutlineSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridOn,
                            contentDescription = null,
                            tint = DlackTextMuted,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = tr("لا توجد منشورات بعد", "No posts yet"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DlackTextMuted,
                    )
                }
            }
        } else {
            val rows = userPosts.chunked(3)
            items(rows) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    row.forEach { post ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable { onPostClick(post) },
                        ) {
                            if (!post.mediaDataUrl.isNullOrBlank()) {
                                DecodedMediaImage(
                                    dataUrl = post.mediaDataUrl,
                                    contentDescription = post.caption,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                PaletteBackdrop(
                                    paletteIndex = post.accentPalette,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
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
    }
}

@Composable
private fun ProfileStat(count: Long, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        RollingCounterText(
            count = count,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = DlackPlatinum,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = DlackTextSecondary,
        )
    }
}

@Composable
fun SettingsScreen(
    settings: PrivateSettings?,
    onBack: () -> Unit,
    onToggleThemeMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleReadReceipts: (Boolean) -> Unit,
    onToggleOnlineStatus: (Boolean) -> Unit,
    onToggleStealthMode: (Boolean) -> Unit,
    onOpenBlockedUsers: () -> Unit,
    onOpenDlackPlus: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val isDarkMode = (settings?.themeMode ?: "dark") != "light"
    val currentLang = (settings?.language ?: "ar").let { if (it == "en") "en" else "ar" }
    val readReceipts = settings?.readReceipts ?: true
    val showOnline = settings?.showOnlineStatus ?: true
    val stealthMode = settings?.stealthMode ?: false
    val blockedCount = settings?.blockedUserIds?.size ?: 0
    val plusActive = settings?.dlackPlusActive ?: false
    val plusPlanLabel = when (settings?.dlackPlusPlan) {
        "yearly" -> tr("الخطة السنوية", "Yearly plan")
        "monthly" -> tr("الخطة الشهرية", "Monthly plan")
        else -> ""
    }
    val deviceLabel = settings?.deviceLabel?.ifBlank { tr("هذا الجهاز", "This device") }
        ?: tr("هذا الجهاز", "This device")

    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dlack_plus_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 36.dp),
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
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr("رجوع", "Back"),
                        tint = DlackPlatinum,
                    )
                }
                Text(
                    text = tr("الإعدادات", "Settings"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = DlackPlatinum,
                )
            }
            HorizontalDivider(color = DlackOutlineSoft)
        }

        // Appearance & Language (المظهر واللغة)
        item {
            SettingsSectionHeader(tr("المظهر واللغة", "Appearance & Language"))
            SettingsCard {
                SettingsToggleRow(
                    icon = if (isDarkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    title = if (isDarkMode) tr("الوضع الداكن", "Dark Mode") else tr("الوضع الفاتح", "Light Mode"),
                    subtitle = if (isDarkMode) tr("مظهر داكن مريح للعين", "Sleek dark aesthetic") else tr("مظهر فاتح نقي وواضح", "Clean bright aesthetic"),
                    checked = isDarkMode,
                    enabled = true,
                    onCheckedChange = onToggleThemeMode,
                    testTag = "settings_dark_theme_toggle",
                )
                HorizontalDivider(color = DlackOutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsLanguageRow(
                    selectedLanguage = currentLang,
                    onSelectLanguage = onSelectLanguage,
                )
            }
        }

        // Privacy (الخصوصية)
        item {
            SettingsSectionHeader(tr("الخصوصية", "Privacy"))
            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Outlined.DoneAll,
                    title = tr("مؤشرات القراءة", "Read Receipts"),
                    subtitle = null,
                    checked = readReceipts,
                    enabled = true,
                    onCheckedChange = onToggleReadReceipts,
                    testTag = "settings_read_receipts_toggle",
                )
                HorizontalDivider(color = DlackOutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsToggleRow(
                    icon = Icons.Outlined.RadioButtonChecked,
                    title = tr("حالة الاتصال", "Online Status"),
                    subtitle = null,
                    checked = showOnline,
                    enabled = true,
                    onCheckedChange = onToggleOnlineStatus,
                    testTag = "settings_online_status_toggle",
                )
                HorizontalDivider(color = DlackOutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))
                Box(
                    modifier = if (!plusActive) {
                        Modifier.clickable { onOpenDlackPlus() }
                    } else Modifier,
                ) {
                    SettingsToggleRow(
                        icon = Icons.Outlined.VisibilityOff,
                        title = tr("وضع التخفي (+Dlack)", "Stealth Mode (+Dlack)"),
                        subtitle = if (plusActive) {
                            tr("إخفاء ظهورك تماماً عند تصفح القصص والملفات", "Browse stories & profiles invisibly")
                        } else {
                            tr("يتطلب تفعيل عضوية +Dlack الذهبية", "Requires +Dlack Gold membership")
                        },
                        checked = plusActive && stealthMode,
                        enabled = plusActive,
                        onCheckedChange = { onToggleStealthMode(it) },
                        testTag = "settings_stealth_mode_toggle",
                    )
                }
                HorizontalDivider(color = DlackOutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsNavRow(
                    icon = Icons.Outlined.Block,
                    title = tr("المستخدمون المحظورون", "Blocked Users"),
                    value = if (blockedCount == 0) tr("لا يوجد", "None") else blockedCount.toString(),
                    onClick = onOpenBlockedUsers,
                    testTag = "settings_blocked_users_row",
                )
            }
        }

        // Membership (العضوية) — Dlack+ Banner
        item {
            SettingsSectionHeader(tr("العضوية", "Membership"))
            val bannerInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp)
                    .pressScale(bannerInteraction, 0.97f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, DlackGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .clickable(interactionSource = bannerInteraction, indication = null) { onOpenDlackPlus() }
                    .testTag("settings_dlack_plus_banner"),
            ) {
                AsyncImage(
                    model = R.drawable.img_dlack_plus_banner,
                    contentDescription = null,
                    placeholder = bannerPreview,
                    error = bannerPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE0050507), Color(0x59050507))
                            )
                        )
                )
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF332610))
                                .border(1.dp, Color(0xFFF5C86B).copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFF5C86B),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "+Dlack",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = Color(0xFFF5C86B),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (plusActive) {
                            tr(
                                "عضوية +Dlack مفعّلة${if (plusPlanLabel.isNotBlank()) " • $plusPlanLabel" else ""}",
                                "+Dlack membership active${if (plusPlanLabel.isNotBlank()) " • $plusPlanLabel" else ""}",
                            )
                        } else {
                            tr(
                                "شارة ذهبية حصرية ومزايا خصوصية وألوان متقدمة.",
                                "Exclusive gold badge, privacy controls & custom themes.",
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF0F2FF),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenDlackPlus,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF5C86B),
                            contentColor = Color(0xFF050507),
                        ),
                        modifier = Modifier.testTag("settings_subscribe_button"),
                    ) {
                        Text(
                            text = if (plusActive) tr("إدارة العضوية", "Manage Plan")
                            else tr("اشترك الآن", "Upgrade Now"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }

        // Account (الحساب)
        item {
            SettingsSectionHeader(tr("الحساب", "Account"))
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Devices,
                        contentDescription = null,
                        tint = DlackTextSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("الأجهزة المتصلة", "Connected Devices"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = DlackTextPrimary,
                        )
                        Text(
                            text = deviceLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = DlackTextMuted,
                        )
                    }
                }
                HorizontalDivider(color = DlackOutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSignOut() }
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .testTag("settings_sign_out_button"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = DlackRose,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = tr("تسجيل الخروج", "Sign Out"),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = DlackRose,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsLanguageRow(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Language,
            contentDescription = null,
            tint = DlackTextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tr("لغة التطبيق", "App Language"),
                style = MaterialTheme.typography.bodyLarge,
                color = DlackTextPrimary,
            )
            Text(
                text = if (selectedLanguage == "en") "English (LTR)" else "العربية (RTL)",
                style = MaterialTheme.typography.bodySmall,
                color = DlackTextMuted,
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(DlackSurfaceElevated)
                .border(1.dp, DlackOutlineSoft, RoundedCornerShape(50))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            listOf("ar" to "عربي", "en" to "EN").forEach { (code, label) ->
                val selected = selectedLanguage == code
                val bg by animateColorAsState(
                    targetValue = if (selected) DlackPlatinum else Color.Transparent,
                    animationSpec = tween(220, easing = DlackMotion.FluidEasing),
                    label = "langChipBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) DlackVoid else DlackTextSecondary,
                    animationSpec = tween(220, easing = DlackMotion.FluidEasing),
                    label = "langChipFg",
                )
                val chipInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .pressScale(chipInteraction, 0.92f)
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable(interactionSource = chipInteraction, indication = null) {
                            if (!selected) onSelectLanguage(code)
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("settings_lang_$code"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = fg,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = DlackTextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        color = DlackSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, DlackOutlineSoft),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .padding(horizontal = 16.dp),
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DlackTextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = DlackTextPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DlackTextMuted,
                )
            }
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DlackVoid,
                checkedTrackColor = DlackPlatinum,
                disabledCheckedThumbColor = DlackVoid,
                disabledCheckedTrackColor = DlackIndigo.copy(alpha = 0.7f),
                uncheckedThumbColor = DlackTextSecondary,
                uncheckedTrackColor = DlackSurfaceElevated,
                uncheckedBorderColor = DlackOutline,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DlackTextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = DlackTextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = DlackTextMuted,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Outlined.ChevronLeft,
            contentDescription = null,
            tint = DlackTextMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}
