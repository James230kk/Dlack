package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DlackSeedData
import com.example.data.MarketplaceItem
import com.example.data.MediaUtils
import com.example.ui.components.BouncyIconScale
import com.example.ui.components.DecodedMediaImage
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.pressScale
import com.example.ui.theme.DlackBackground
import com.example.ui.theme.DlackCardPalettes
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackGoldSoft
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
import com.example.ui.i18n.localizedCategory
import com.example.ui.i18n.localizedCondition
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackVoid

@Composable
fun MarketplaceScreen(
    currentUserId: String,
    items: List<MarketplaceItem>,
    savedIds: Set<String>,
    onSellClick: () -> Unit,
    onItemClick: (MarketplaceItem) -> Unit,
    onToggleSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("الكل") }
    var showSavedOnly by rememberSaveable { mutableStateOf(false) }
    val en = isEnglish

    val filtered = remember(items, searchQuery, selectedCategory, showSavedOnly, savedIds) {
        val q = searchQuery.trim()
        items.filter { item ->
            val matchesCat = selectedCategory == "الكل" || item.category == selectedCategory
            val matchesSaved = !showSavedOnly || savedIds.contains(item.id)
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.description.contains(q, ignoreCase = true) ||
                item.sellerName.contains(q, ignoreCase = true) ||
                item.location.contains(q, ignoreCase = true)
            matchesCat && matchesSaved && matchesQuery
        }
    }

    val featured = remember(items) {
        items.firstOrNull { it.sellerDlackPlus } ?: items.firstOrNull()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DlackBackground),
        contentPadding = PaddingValues(bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(DlackGoldSoft, DlackIndigoSoft))
                            )
                            .border(1.dp, DlackGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = DlackGold,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tr("سوق Dlack", "Dlack Market"),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackPlatinum,
                        )
                        Text(
                            text = tr("${items.size} إعلان نشط", "${items.size} active listings"),
                            style = MaterialTheme.typography.labelSmall,
                            color = DlackTextMuted,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showSavedOnly = !showSavedOnly },
                        modifier = Modifier.testTag("marketplace_saved_filter"),
                    ) {
                        Icon(
                            imageVector = if (showSavedOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = tr("المحفوظات", "Saved"),
                            tint = if (showSavedOnly) DlackGold else DlackTextSecondary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Button(
                        onClick = onSellClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DlackPlatinum,
                            contentColor = DlackVoid,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("marketplace_sell_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("بيع", "Sell"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = DlackTextMuted)
                },
                placeholder = {
                    Text(tr("ابحث عن منتج، خدمة، أو مدينة...", "Search items, services, or city..."), color = DlackTextMuted)
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurface,
                    focusedBorderColor = DlackIndigo,
                    unfocusedBorderColor = DlackOutlineSoft,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                    cursorColor = DlackPlatinum,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp)
                    .testTag("marketplace_search_input"),
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Category Filter Chips
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DlackSeedData.marketplaceCategories) { category ->
                    val selected = category == selectedCategory
                    val bg by animateColorAsState(
                        targetValue = if (selected) DlackPlatinum else DlackSurface,
                        animationSpec = spring(),
                        label = "catBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) DlackVoid else DlackTextSecondary,
                        animationSpec = spring(),
                        label = "catFg",
                    )
                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (selected) DlackPlatinum else DlackOutlineSoft),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCategory = category }
                            .testTag("marketplace_cat_$category"),
                    ) {
                        Text(
                            text = localizedCategory(category),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = fg,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Featured +Dlack Seller Spotlight
        item {
            AnimatedVisibility(visible = featured != null && searchQuery.isBlank() && selectedCategory == "الكل" && !showSavedOnly) {
                if (featured != null) {
                    val featRes = DlackSeedData.drawableFor(featured.id)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 20.dp)
                            .height(148.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, DlackGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .clickable { onItemClick(featured) }
                            .testTag("marketplace_featured_card"),
                    ) {
                        when {
                            !featured.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                                dataUrl = featured.mediaDataUrl,
                                contentDescription = featured.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            featRes != null -> SampleDrawableImage(
                                resId = featRes,
                                contentDescription = featured.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            else -> PaletteBackdrop(featured.accentPalette, Modifier.fillMaxSize())
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(DlackVoid.copy(alpha = 0.90f), DlackVoid.copy(alpha = 0.35f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                color = DlackGoldSoft,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.8.dp, DlackGold.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Outlined.Verified, contentDescription = null, tint = DlackGold, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr("إعلان مميز • +Dlack", "Featured • +Dlack"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DlackGold,
                                    )
                                }
                            }
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DlackPlatinum,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${formatPrice(featured.price)} ${featured.currency} • ${featured.location}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DlackGold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }

        // Grid Section Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (showSavedOnly) tr("المنتجات المحفوظة", "Saved Items") else tr("أحدث العروض", "Latest Listings"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DlackPlatinum,
                )
                Text(
                    text = tr("${filtered.size} نتيجة", "${filtered.size} results"),
                    style = MaterialTheme.typography.labelMedium,
                    color = DlackTextMuted,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(DlackSurfaceElevated)
                            .border(1.dp, DlackOutlineSoft, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = DlackTextMuted,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (showSavedOnly) tr("لا توجد منتجات محفوظة بعد", "No saved items yet") else tr("لا توجد عروض مطابقة حالياً", "No matching listings right now"),
                        style = MaterialTheme.typography.titleSmall,
                        color = DlackTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tr("جرّب تغيير التصنيف أو أضف إعلانك الأول في السوق.", "Try another category or post your first listing."),
                        style = MaterialTheme.typography.bodySmall,
                        color = DlackTextMuted,
                    )
                }
            }
        } else {
            val rows = filtered.chunked(2)
            items(rows, key = { row -> row.joinToString("_") { it.id } }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .animateItem(
                            fadeInSpec = tween(250, easing = DlackMotion.FluidEasing),
                            placementSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { listing ->
                        MarketplaceCard(
                            item = listing,
                            isSaved = savedIds.contains(listing.id),
                            isOwnListing = listing.sellerId == currentUserId,
                            onClick = { onItemClick(listing) },
                            onSaveClick = { onToggleSave(listing.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketplaceCard(
    item: MarketplaceItem,
    isSaved: Boolean,
    isOwnListing: Boolean,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seedRes = remember(item.id) { DlackSeedData.drawableFor(item.id) }
    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        color = DlackSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.sellerDlackPlus) DlackGold.copy(alpha = 0.35f) else DlackOutlineSoft,
        ),
        modifier = modifier
            .pressScale(cardInteraction, pressedScale = 0.96f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = cardInteraction, indication = LocalIndication.current) { onClick() }
            .testTag("marketplace_item_${item.id}"),
    ) {
        Column {
            // Media Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f),
            ) {
                when {
                    !item.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                        dataUrl = item.mediaDataUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    seedRes != null -> SampleDrawableImage(
                        resId = seedRes,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> PaletteBackdrop(item.accentPalette, Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = DlackPlatinum.copy(alpha = 0.35f),
                            modifier = Modifier
                                .size(38.dp)
                                .align(Alignment.Center),
                        )
                    }
                }

                // Bottom gradient for price pill clarity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Transparent, DlackVoid.copy(alpha = 0.72f))
                            )
                        )
                )

                // Save Button (top corner, 48dp accessible hit area)
                IconButton(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("marketplace_save_${item.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(DlackVoid.copy(alpha = 0.62f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        BouncyIconScale(active = isSaved) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = tr("حفظ", "Save"),
                                tint = if (isSaved) DlackGold else Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Condition badge
                if (isOwnListing) {
                    Surface(
                        color = DlackIndigoSoft.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = tr("إعلانك", "Your listing"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackPlatinum,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                } else {
                    Surface(
                        color = DlackVoid.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = localizedCondition(item.condition),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = DlackPlatinum,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                // Price pill
                Surface(
                    color = DlackPlatinum.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = "${formatPrice(item.price)} ${item.currency}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DlackVoid,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            // Text info
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DlackTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.sellerName,
                        style = MaterialTheme.typography.labelSmall,
                        color = DlackTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.sellerDlackPlus) {
                        DlackPlusVerifiedBadge(size = 12.dp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = DlackTextMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = item.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = DlackTextMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceDetailSheet(
    item: MarketplaceItem,
    isSaved: Boolean,
    isOwnListing: Boolean,
    onDismiss: () -> Unit,
    onToggleSave: () -> Unit,
    onSellerClick: (String) -> Unit,
    onMessageSeller: () -> Unit,
    onDeleteListing: () -> Unit,
) {
    val seedRes = remember(item.id) { DlackSeedData.drawableFor(item.id) }
    val en = isEnglish
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, DlackOutlineSoft, RoundedCornerShape(20.dp)),
            ) {
                when {
                    !item.mediaDataUrl.isNullOrBlank() -> DecodedMediaImage(
                        dataUrl = item.mediaDataUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    seedRes != null -> SampleDrawableImage(
                        resId = seedRes,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> PaletteBackdrop(item.accentPalette, Modifier.fillMaxSize())
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(DlackVoid.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = tr("حفظ", "Save"),
                            tint = if (isSaved) DlackGold else Color.White,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${formatPrice(item.price)} ${item.currency}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DlackGold,
                )
                Surface(
                    color = DlackSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DlackOutlineSoft),
                ) {
                    Text(
                        text = "${localizedCategory(item.category)} • ${localizedCondition(item.condition)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DlackTextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = DlackTextMuted, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${item.location} • ${MediaUtils.formatRelative(item.createdAt, en)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DlackTextMuted,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = DlackTextSecondary,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = DlackOutlineSoft)
            Spacer(modifier = Modifier.height(12.dp))

            // Seller Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DlackSurfaceElevated)
                    .clickable {
                        onDismiss()
                        onSellerClick(item.sellerId)
                    }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DlackAvatarCircle(
                    initial = item.sellerInitial,
                    avatarDataUrl = item.sellerAvatarDataUrl,
                    size = 44.dp,
                    isGoldRing = item.sellerDlackPlus,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.sellerName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DlackTextPrimary,
                        )
                        if (item.sellerDlackPlus) {
                            Spacer(modifier = Modifier.width(4.dp))
                            DlackPlusVerifiedBadge(size = 14.dp)
                        }
                    }
                    Text(
                        text = tr("عرض الملف الشخصي للبائع", "View seller profile"),
                        style = MaterialTheme.typography.labelSmall,
                        color = DlackTextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            if (isOwnListing) {
                OutlinedButton(
                    onClick = onDeleteListing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DlackRose.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DlackRose),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("حذف الإعلان", "Delete listing"), fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = {
                        onDismiss()
                        onMessageSeller()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DlackPlatinum, contentColor = DlackVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("marketplace_contact_seller_button"),
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("تواصل مع البائع", "Message seller"), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingSheet(
    isDlackPlus: Boolean,
    onRequirePlus: () -> Unit,
    onDismiss: () -> Unit,
    onPublish: (
        title: String,
        description: String,
        price: Long,
        category: String,
        condition: String,
        location: String,
        mediaDataUrl: String?,
        palette: Long,
    ) -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("الرياض") }
    var selectedCategory by remember { mutableStateOf("إلكترونيات") }
    var selectedCondition by remember { mutableStateOf("جديد") }
    var selectedPalette by remember { mutableLongStateOf(0L) }
    var mediaDataUrl by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaDataUrl = MediaUtils.encodeUriToDataUrl(context, uri)
        }
    }

    val categories = DlackSeedData.marketplaceCategories.filter { it != "الكل" }
    val conditions = listOf("جديد", "مستعمل - ممتاز", "خدمة جديدة")
    val canPublish = title.isNotBlank() && description.isNotBlank() && (priceText.toLongOrNull() ?: -1L) >= 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DlackSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = tr("إضافة إعلان في السوق", "Create a listing"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = DlackPlatinum,
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Image or Palette preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, DlackOutline, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (mediaDataUrl != null) {
                    DecodedMediaImage(mediaDataUrl, null, Modifier.fillMaxSize())
                } else {
                    PaletteBackdrop(selectedPalette, Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Outlined.Storefront, contentDescription = null, tint = DlackPlatinum.copy(alpha = 0.7f), modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = title.ifBlank { tr("معاينة المنتج", "Item preview") },
                                color = DlackPlatinum,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DlackOutline),
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = DlackPlatinum, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("إضافة صورة", "Add photo"), color = DlackPlatinum)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DlackCardPalettes.indices.toList()) { idx ->
                        val isPlusPalette = idx >= 6
                        val locked = isPlusPalette && !isDlackPlus
                        val selected = selectedPalette == idx.toLong() && mediaDataUrl == null
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(DlackCardPalettes[idx]))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) DlackPlatinum else if (isPlusPalette) DlackGold else DlackOutline,
                                    shape = CircleShape,
                                )
                                .clickable {
                                    if (locked) onRequirePlus()
                                    else {
                                        mediaDataUrl = null
                                        selectedPalette = idx.toLong()
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (locked) {
                                Icon(Icons.Filled.Lock, contentDescription = "+Dlack", tint = DlackGold, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(tr("اسم المنتج أو الخدمة", "Item or service name")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_title_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() } },
                    label = { Text(tr("السعر (ر.س)", "Price (SAR)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("listing_price_input"),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(tr("المدينة", "City")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(tr("التصنيف", "Category"), style = MaterialTheme.typography.labelLarge, color = DlackTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        color = if (selected) DlackPlatinum else DlackSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) DlackPlatinum else DlackOutlineSoft),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCategory = cat },
                    ) {
                        Text(
                            text = localizedCategory(cat),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) DlackVoid else DlackTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(tr("الحالة", "Condition"), style = MaterialTheme.typography.labelLarge, color = DlackTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                conditions.forEach { cond ->
                    val selected = cond == selectedCondition
                    Surface(
                        color = if (selected) DlackIndigoSoft else DlackSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) DlackIndigo else DlackOutlineSoft),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCondition = cond },
                    ) {
                        Text(
                            text = localizedCondition(cond),
                            style = MaterialTheme.typography.labelMedium,
                            color = DlackPlatinum,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(tr("وصف تفصيلي", "Detailed description")) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_desc_input"),
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (canPublish) {
                        onPublish(
                            title.trim(),
                            description.trim(),
                            priceText.toLongOrNull() ?: 0L,
                            selectedCategory,
                            selectedCondition,
                            location.trim().ifBlank { "الرياض" },
                            mediaDataUrl,
                            selectedPalette,
                        )
                    }
                },
                enabled = canPublish,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DlackPlatinum, contentColor = DlackVoid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("publish_listing_button"),
            ) {
                Text(tr("نشر في السوق", "Post to Market"), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun formatPrice(price: Long): String {
    return "%,d".format(price)
}
