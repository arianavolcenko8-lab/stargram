package com.example.data

import com.example.ai.GroupAiReply
import com.example.ai.StarGramAiService
import com.example.data.local.CharacterStateEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRoomEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.data.local.StarGramDao
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class StarGramRepository(
    private val dao: StarGramDao,
    private val aiService: StarGramAiService = StarGramAiService()
) {

    val posts: Flow<List<PostEntity>> = dao.observeAllPosts()
    val comments: Flow<List<CommentEntity>> = dao.observeAllComments()
    val characterStates: Flow<Map<String, CharacterStateEntity>> =
        dao.observeCharacterStates().map { list -> list.associateBy { it.characterId } }
    val userProfile: Flow<UserProfileEntity> = dao.observeUserProfile().map {
        it ?: defaultUserProfile()
    }
    val chatRooms: Flow<List<ChatRoomEntity>> = dao.observeChatRooms()

    fun observeRoom(roomId: String): Flow<ChatRoomEntity?> = dao.observeChatRoom(roomId)

    fun observeMessages(roomId: String): Flow<List<ChatMessageEntity>> =
        dao.observeMessagesForRoom(roomId)

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()

        if (dao.getUserProfileOnce() == null) {
            dao.upsertUserProfile(defaultUserProfile())
        }

        val initialStates = JjkUniverseData.characters.mapIndexed { idx, ch ->
            CharacterStateEntity(
                characterId = ch.id,
                isFollowing = idx < 4,
                hasViewedStory = false
            )
        }
        dao.insertCharacterStates(initialStates)

        if (dao.getPostsCount() == 0) {
            val postEntities = JjkUniverseData.seedPosts.map { seed ->
                val author = JjkUniverseData.getCharacter(seed.authorId)
                PostEntity(
                    id = seed.id,
                    authorId = seed.authorId,
                    authorDisplayName = author?.name ?: seed.authorId,
                    authorHandle = author?.handle ?: "@sorcerer",
                    caption = seed.caption,
                    location = seed.location,
                    imageKey = seed.imageKey,
                    imageUri = null,
                    visualTheme = seed.visualTheme,
                    likesCount = seed.likesCount,
                    isLiked = false,
                    isBookmarked = false,
                    timestamp = now - seed.minutesAgo * 60_000L,
                    hashtags = seed.hashtags
                )
            }
            dao.insertPosts(postEntities)

            val commentEntities = JjkUniverseData.seedComments.map { c ->
                val author = JjkUniverseData.getCharacter(c.authorId)
                CommentEntity(
                    id = c.id,
                    postId = c.postId,
                    authorId = c.authorId,
                    authorName = author?.name ?: c.authorId,
                    authorHandle = author?.handle ?: "@sorcerer",
                    text = c.text,
                    timestamp = now - c.minutesAgo * 60_000L
                )
            }
            dao.insertComments(commentEntities)
        }

        if (dao.getChatRoomsCount() == 0) {
            val rooms = mutableListOf<ChatRoomEntity>()
            val allMessages = mutableListOf<ChatMessageEntity>()

            JjkUniverseData.seedRooms.forEachIndexed { roomIdx, seed ->
                val baseTime = now - (roomIdx + 1) * 18 * 60_000L
                var lastText = ""
                var lastSender = ""
                var lastTs = baseTime

                seed.openingMessages.forEachIndexed { msgIdx, (senderId, text) ->
                    val ts = baseTime + msgIdx * 45_000L
                    allMessages.add(
                        ChatMessageEntity(
                            roomId = seed.id,
                            senderId = senderId,
                            text = text,
                            timestamp = ts
                        )
                    )
                    lastText = text
                    lastSender = senderId
                    lastTs = ts
                }

                rooms.add(
                    ChatRoomEntity(
                        id = seed.id,
                        title = seed.title,
                        isGroup = seed.isGroup,
                        memberIdsCsv = seed.memberIds.joinToString(","),
                        description = seed.description,
                        accentHex = seed.accentHex,
                        lastMessageText = lastText,
                        lastMessageSenderId = lastSender,
                        lastMessageTimestamp = lastTs,
                        unreadCount = if (roomIdx < 2) 1 else 0
                    )
                )
            }

            dao.insertChatRooms(rooms)
            dao.insertMessages(allMessages)
        }
    }

    suspend fun toggleLike(post: PostEntity) {
        val nextLiked = !post.isLiked
        val nextCount = if (nextLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        dao.updatePostLike(post.id, nextLiked, nextCount)
    }

    suspend fun toggleBookmark(post: PostEntity) {
        dao.updatePostBookmark(post.id, !post.isBookmarked)
    }

    suspend fun toggleFollow(characterId: String, current: CharacterStateEntity?) {
        val next = CharacterStateEntity(
            characterId = characterId,
            isFollowing = !(current?.isFollowing ?: false),
            hasViewedStory = current?.hasViewedStory ?: false
        )
        dao.upsertCharacterState(next)
    }

    suspend fun markStoryViewed(characterId: String, current: CharacterStateEntity?) {
        val next = CharacterStateEntity(
            characterId = characterId,
            isFollowing = current?.isFollowing ?: false,
            hasViewedStory = true
        )
        dao.upsertCharacterState(next)
    }

    suspend fun createUserPost(
        caption: String,
        location: String,
        hashtags: String,
        imageKey: String?,
        imageUri: String?
    ) {
        val user = dao.getUserProfileOnce() ?: defaultUserProfile()
        val entity = PostEntity(
            id = "post_user_${UUID.randomUUID()}",
            authorId = JjkUniverseData.USER_ID,
            authorDisplayName = user.displayName,
            authorHandle = user.handle,
            caption = caption.trim(),
            location = location.trim().ifEmpty { "Токийский магический техникум" },
            imageKey = imageKey,
            imageUri = imageUri,
            visualTheme = "user_post",
            likesCount = 1,
            isLiked = true,
            isBookmarked = false,
            timestamp = System.currentTimeMillis(),
            hashtags = hashtags.trim().ifEmpty { "#StarGram #МагияТокио" }
        )
        dao.insertPost(entity)
    }

    suspend fun addComment(post: PostEntity, text: String): CommentEntity {
        val user = dao.getUserProfileOnce() ?: defaultUserProfile()
        val comment = CommentEntity(
            id = "c_${UUID.randomUUID()}",
            postId = post.id,
            authorId = JjkUniverseData.USER_ID,
            authorName = user.displayName,
            authorHandle = user.handle,
            text = text.trim(),
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(comment)
        return comment
    }

    suspend fun requestAiCommentReply(post: PostEntity, userComment: String): CommentEntity? {
        val author = JjkUniverseData.getCharacter(post.authorId) ?: return null
        val user = dao.getUserProfileOnce() ?: defaultUserProfile()
        val replyText = aiService.generatePostCommentReply(
            author = author,
            postCaption = post.caption,
            userName = user.displayName,
            userComment = userComment
        )
        val replyComment = CommentEntity(
            id = "c_ai_${UUID.randomUUID()}",
            postId = post.id,
            authorId = author.id,
            authorName = author.name,
            authorHandle = author.handle,
            text = replyText,
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(replyComment)
        return replyComment
    }

    suspend fun updateUserProfile(displayName: String, handle: String, grade: String, bio: String) {
        val cleanHandle = handle.trim().let { if (it.startsWith("@")) it else "@$it" }
        dao.upsertUserProfile(
            UserProfileEntity(
                id = JjkUniverseData.USER_ID,
                displayName = displayName.trim().ifEmpty { "Новый Маг" },
                handle = cleanHandle.ifEmpty { "@tokyo_sorcerer" },
                grade = grade.trim().ifEmpty { "Маг 2-го ранга" },
                bio = bio.trim()
            )
        )
    }

    suspend fun getOrCreateDmRoomId(characterId: String): String {
        val dmId = "dm_$characterId"
        val existing = dao.getChatRoomOnce(dmId)
        if (existing != null) return dmId

        val ch = JjkUniverseData.getCharacter(characterId)
        val now = System.currentTimeMillis()
        dao.upsertChatRoom(
            ChatRoomEntity(
                id = dmId,
                title = ch?.name ?: characterId,
                isGroup = false,
                memberIdsCsv = characterId,
                description = "Личный чат · ${ch?.grade ?: "Маг"}",
                accentHex = ch?.accentHex ?: 0xFF38BDF8,
                lastMessageText = "Начните диалог с ${ch?.shortName ?: characterId}",
                lastMessageSenderId = characterId,
                lastMessageTimestamp = now,
                unreadCount = 0
            )
        )
        return dmId
    }

    suspend fun createGroupChat(title: String, memberIds: List<String>): String {
        val uniqueMembers = memberIds.distinct().filter { JjkUniverseData.characterMap.containsKey(it) }
        val roomId = "group_${UUID.randomUUID().toString().take(8)}"
        val names = uniqueMembers.mapNotNull { JjkUniverseData.getCharacter(it)?.shortName }
        val firstMember = uniqueMembers.firstOrNull()?.let { JjkUniverseData.getCharacter(it) }
        val now = System.currentTimeMillis()
        val introText = "Группа создана! Участники: ${names.joinToString(", ")}"

        dao.upsertChatRoom(
            ChatRoomEntity(
                id = roomId,
                title = title.trim().ifEmpty { names.take(3).joinToString(", ") },
                isGroup = true,
                memberIdsCsv = uniqueMembers.joinToString(","),
                description = names.joinToString(" · "),
                accentHex = firstMember?.accentHex ?: 0xFFA855F7,
                lastMessageText = introText,
                lastMessageSenderId = JjkUniverseData.USER_ID,
                lastMessageTimestamp = now,
                unreadCount = 0
            )
        )
        return roomId
    }

    suspend fun markRoomRead(roomId: String) {
        dao.markRoomRead(roomId)
    }

    suspend fun appendUserMessage(roomId: String, text: String): List<ChatMessageEntity> {
        val historyBefore = dao.getMessagesForRoomOnce(roomId)
        val now = System.currentTimeMillis()
        dao.insertMessage(
            ChatMessageEntity(
                roomId = roomId,
                senderId = JjkUniverseData.USER_ID,
                text = text,
                timestamp = now
            )
        )
        dao.updateRoomLastMessage(
            roomId = roomId,
            lastText = text,
            senderId = JjkUniverseData.USER_ID,
            timestamp = now,
            unreadCount = 0
        )
        return historyBefore
    }

    suspend fun appendCharacterMessage(roomId: String, characterId: String, text: String) {
        val now = System.currentTimeMillis()
        dao.insertMessage(
            ChatMessageEntity(
                roomId = roomId,
                senderId = characterId,
                text = text,
                timestamp = now
            )
        )
        dao.updateRoomLastMessage(
            roomId = roomId,
            lastText = text,
            senderId = characterId,
            timestamp = now,
            unreadCount = 0
        )
    }

    suspend fun clearChatHistory(roomId: String) {
        dao.clearMessagesForRoom(roomId)
        val room = dao.getChatRoomOnce(roomId) ?: return
        val now = System.currentTimeMillis()
        val resetNote = if (room.isGroup) {
            "История очищена. Напишите группе, чтобы начать заново!"
        } else {
            val ch = JjkUniverseData.getCharacter(room.memberIds().firstOrNull().orEmpty())
            "История очищена. Напишите ${ch?.shortName ?: "персонажу"}!"
        }
        dao.updateRoomLastMessage(
            roomId = roomId,
            lastText = resetNote,
            senderId = JjkUniverseData.USER_ID,
            timestamp = now,
            unreadCount = 0
        )
    }

    suspend fun getChatRoomOnce(roomId: String): ChatRoomEntity? = dao.getChatRoomOnce(roomId)

    suspend fun getMessagesOnce(roomId: String): List<ChatMessageEntity> =
        dao.getMessagesForRoomOnce(roomId)

    suspend fun getUserProfileOnce(): UserProfileEntity =
        dao.getUserProfileOnce() ?: defaultUserProfile()

    fun streamPrivateAiReply(
        character: JjkCharacter,
        userName: String,
        historyBeforeLatestUserMsg: List<ChatMessageEntity>,
        latestUserMessage: String
    ): Flow<String> = aiService.streamPrivateReply(
        character = character,
        userName = userName,
        historyBeforeLatestUserMsg = historyBeforeLatestUserMsg,
        latestUserMessage = latestUserMessage
    )

    suspend fun generateGroupAiReplies(
        groupTitle: String,
        members: List<JjkCharacter>,
        userName: String,
        history: List<ChatMessageEntity>,
        triggerInstruction: String? = null
    ): List<GroupAiReply> = aiService.generateGroupReplies(
        groupTitle = groupTitle,
        members = members,
        userName = userName,
        history = history,
        triggerInstruction = triggerInstruction
    )

    private fun defaultUserProfile() = UserProfileEntity(
        id = JjkUniverseData.USER_ID,
        displayName = "Маг Токио",
        handle = "@tokyo_sorcerer",
        grade = "Маг 2-го ранга",
        bio = "Новый ученик Токийского магического техникума ✨ Общаюсь с магами и делюсь моментами в StarGram."
    )
}
