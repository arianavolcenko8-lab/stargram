package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StarGramDao {

    // Posts
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun observeAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun getPostsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Query("UPDATE posts SET isLiked = :isLiked, likesCount = :likesCount WHERE id = :postId")
    suspend fun updatePostLike(postId: String, isLiked: Boolean, likesCount: Int)

    @Query("UPDATE posts SET isBookmarked = :isBookmarked WHERE id = :postId")
    suspend fun updatePostBookmark(postId: String, isBookmarked: Boolean)

    // Comments
    @Query("SELECT * FROM comments ORDER BY timestamp ASC")
    fun observeAllComments(): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    // Character states (following & story viewed)
    @Query("SELECT * FROM character_states")
    fun observeCharacterStates(): Flow<List<CharacterStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacterState(state: CharacterStateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCharacterStates(states: List<CharacterStateEntity>)

    // User profile
    @Query("SELECT * FROM user_profile WHERE id = 'user' LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'user' LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // Chat rooms
    @Query("SELECT * FROM chat_rooms ORDER BY lastMessageTimestamp DESC")
    fun observeChatRooms(): Flow<List<ChatRoomEntity>>

    @Query("SELECT * FROM chat_rooms WHERE id = :roomId LIMIT 1")
    fun observeChatRoom(roomId: String): Flow<ChatRoomEntity?>

    @Query("SELECT * FROM chat_rooms WHERE id = :roomId LIMIT 1")
    suspend fun getChatRoomOnce(roomId: String): ChatRoomEntity?

    @Query("SELECT COUNT(*) FROM chat_rooms")
    suspend fun getChatRoomsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatRooms(rooms: List<ChatRoomEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatRoom(room: ChatRoomEntity)

    @Query(
        """
        UPDATE chat_rooms
        SET lastMessageText = :lastText,
            lastMessageSenderId = :senderId,
            lastMessageTimestamp = :timestamp,
            unreadCount = :unreadCount
        WHERE id = :roomId
        """
    )
    suspend fun updateRoomLastMessage(
        roomId: String,
        lastText: String,
        senderId: String,
        timestamp: Long,
        unreadCount: Int
    )

    @Query("UPDATE chat_rooms SET unreadCount = 0 WHERE id = :roomId")
    suspend fun markRoomRead(roomId: String)

    // Chat messages
    @Query("SELECT * FROM chat_messages WHERE roomId = :roomId ORDER BY timestamp ASC, id ASC")
    fun observeMessagesForRoom(roomId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE roomId = :roomId ORDER BY timestamp ASC, id ASC")
    suspend fun getMessagesForRoomOnce(roomId: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Query("DELETE FROM chat_messages WHERE roomId = :roomId")
    suspend fun clearMessagesForRoom(roomId: String)
}
