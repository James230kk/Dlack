package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val bio: String = "",
    val avatarInitial: String = "ت",
    val avatarDataUrl: String? = null,
    val publicProfile: Boolean = true,
    val onlineVisible: Boolean = true,
    val dlackPlus: Boolean = false,
    val postsCount: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrivateSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val darkModeLocked: Boolean = true,
    val readReceipts: Boolean = true,
    val showOnlineStatus: Boolean = true,
    val blockedUserIds: List<String> = emptyList(),
    val plusInterest: Boolean = false,
    val dlackPlusActive: Boolean = false,
    val dlackPlusPlan: String = "",
    val stealthMode: Boolean = false,
    val themeMode: String = "dark",
    val language: String = "ar",
    val deviceLabel: String = "هذا الجهاز",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Post(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitial: String = "",
    val authorAvatarDataUrl: String? = null,
    val caption: String = "",
    val mediaDataUrl: String? = null,
    val accentPalette: Long = 0L,
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Story(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitial: String = "",
    val authorAvatarDataUrl: String? = null,
    val caption: String = "",
    val mediaDataUrl: String? = null,
    val accentPalette: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Reel(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitial: String = "",
    val authorAvatarDataUrl: String? = null,
    val caption: String = "",
    val soundLabel: String = "صوت أصلي • Dlack",
    val mediaDataUrl: String? = null,
    val accentPalette: Long = 0L,
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Comment(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitial: String = "",
    val text: String = "",
    val parentCommentId: String = "",
    val replyToAuthorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val title: String = "",
    val groupChat: Boolean = false,
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val lastMessageText: String = "",
    val lastMessageSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    val readBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorInitial: String = "",
    val type: String = "like",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FollowEdge(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MarketplaceItem(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerUsername: String = "",
    val sellerInitial: String = "",
    val sellerAvatarDataUrl: String? = null,
    val sellerDlackPlus: Boolean = false,
    val title: String = "",
    val description: String = "",
    val price: Long = 0L,
    val currency: String = "ر.س",
    val category: String = "إلكترونيات",
    val condition: String = "جديد",
    val location: String = "الرياض",
    val mediaDataUrl: String? = null,
    val accentPalette: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CallSession(
    @DocumentId val id: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val callerInitial: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val receiverInitial: String = "",
    val participantUids: List<String> = emptyList(),
    val callType: String = "audio",
    val status: String = "ringing",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LiveStream(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostInitial: String = "",
    val hostAvatarDataUrl: String? = null,
    val hostDlackPlus: Boolean = false,
    val title: String = "",
    val accentPalette: Long = 0L,
    val status: String = "live",
    val visibility: String = "public",
    val viewersCount: Long = 0L,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LiveChatMessage(
    @DocumentId val id: String = "",
    val streamId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderInitial: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
