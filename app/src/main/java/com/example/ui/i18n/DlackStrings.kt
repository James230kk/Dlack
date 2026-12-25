package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.example.ui.components.DlackTab

val LocalDlackLanguage = compositionLocalOf { "ar" }

val isEnglish: Boolean
    @Composable get() = LocalDlackLanguage.current == "en"

@Composable
fun tr(ar: String, en: String): String = if (isEnglish) en else ar

@Composable
fun DlackTab.localizedLabel(): String = when (this) {
    DlackTab.HOME -> tr("الرئيسية", "Home")
    DlackTab.DISCOVER -> tr("استكشاف", "Discover")
    DlackTab.REELS -> tr("ريلز", "Reels")
    DlackTab.MARKETPLACE -> tr("السوق", "Market")
    DlackTab.MESSAGES -> tr("الرسائل", "Chats")
    DlackTab.NOTIFICATIONS -> tr("التنبيهات", "Alerts")
    DlackTab.PROFILE -> tr("حسابي", "Profile")
}

@Composable
fun localizedCategory(category: String): String = if (!isEnglish) category else when (category) {
    "الكل" -> "All"
    "إلكترونيات" -> "Electronics"
    "أجهزة" -> "Devices"
    "ملابس" -> "Fashion"
    "أثاث" -> "Home"
    "سيارات" -> "Cars"
    "خدمات" -> "Services"
    "أخرى" -> "Other"
    else -> category
}

@Composable
fun localizedCondition(condition: String): String = if (!isEnglish) condition else when (condition) {
    "جديد" -> "New"
    "مستعمل - ممتاز" -> "Used - Mint"
    "مستعمل - جيد" -> "Used - Good"
    else -> condition
}
