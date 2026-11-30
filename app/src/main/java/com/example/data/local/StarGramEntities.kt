package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_rooms")
data class ChatRoomEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isGroup: Boolean,
    val memberIdsCsv: String,
    val description: String,
    val accentHex: Long,
    val lastMessageText: String,
    val lastMessageSenderId: String,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0
) {
    fun memberIds(): List<String> =
        memberIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomId: String,
    val senderId: String,
    val text: String,
    val timestamp: Long
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorDisplayName: String,
    val authorHandle: String,
    val caption: String,
    val location: String,
    val imageKey: String?,
    val imageUri: String?,
    val visualTheme: String,
    val likesCount: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val timestamp: Long,
    val hashtags: String
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val text: String,
    val timestamp: Long
)

@Entity(tableName = "character_states")
data class CharacterStateEntity(
    @PrimaryKey val characterId: String,
    val isFollowing: Boolean,
    val hasViewedStory: Boolean
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "user",
    val displayName: String,
    val handle: String,
    val grade: String,
    val bio: String
)
