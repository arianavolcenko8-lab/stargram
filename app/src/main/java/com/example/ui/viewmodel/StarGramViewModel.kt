package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JjkUniverseData
import com.example.data.StarGramRepository
import com.example.data.local.CharacterStateEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRoomEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.data.local.StarGramDatabase
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "StarGramViewModel"

sealed interface ChatAiStatus {
    data object Idle : ChatAiStatus
    data class Thinking(val label: String) : ChatAiStatus
    data class Streaming(val senderId: String, val text: String) : ChatAiStatus
    data class Error(val message: String, val failedPrompt: String? = null) : ChatAiStatus
}

data class ActiveStoryState(
    val characterId: String,
    val slideIndex: Int = 0
)

class StarGramViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StarGramRepository = StarGramRepository(
        dao = StarGramDatabase.getInstance(application).dao()
    )

    val posts: StateFlow<List<PostEntity>> = repository.posts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val commentsByPost: StateFlow<Map<String, List<CommentEntity>>> = repository.comments
        .map { list -> list.groupBy { it.postId } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val characterStates: StateFlow<Map<String, CharacterStateEntity>> = repository.characterStates
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val userProfile: StateFlow<UserProfileEntity> = repository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfileEntity(
            displayName = "Маг Токио",
            handle = "@tokyo_sorcerer",
            grade = "Маг 2-го ранга",
            bio = "Новый ученик Токийского магического техникума ✨"
        )
    )

    val chatRooms: StateFlow<List<ChatRoomEntity>> = repository.chatRooms.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalUnreadChats: StateFlow<Int> = chatRooms
        .map { rooms -> rooms.sumOf { it.unreadCount } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _chatStatusByRoom = MutableStateFlow<Map<String, ChatAiStatus>>(emptyMap())
    val chatStatusByRoom: StateFlow<Map<String, ChatAiStatus>> = _chatStatusByRoom.asStateFlow()

    private val _activeStory = MutableStateFlow<ActiveStoryState?>(null)
    val activeStory: StateFlow<ActiveStoryState?> = _activeStory.asStateFlow()

    private val _commentAiLoadingPostId = MutableStateFlow<String?>(null)
    val commentAiLoadingPostId: StateFlow<String?> = _commentAiLoadingPostId.asStateFlow()

    private val _commentAiError = MutableStateFlow<String?>(null)
    val commentAiError: StateFlow<String?> = _commentAiError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeRoom(roomId: String): Flow<ChatRoomEntity?> = repository.observeRoom(roomId)

    fun observeMessages(roomId: String): Flow<List<ChatMessageEntity>> =
        repository.observeMessages(roomId)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearCommentError() {
        _commentAiError.value = null
    }

    fun toggleLike(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleLike(post)
        }
    }

    fun toggleBookmark(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(post)
            val msg = if (!post.isBookmarked) "Сохранено в закладки" else "Удалено из закладок"
            _snackbarMessage.value = msg
        }
    }

    fun toggleFollow(characterId: String) {
        viewModelScope.launch {
            val current = characterStates.value[characterId]
            repository.toggleFollow(characterId, current)
        }
    }

    fun openStory(characterId: String) {
        _activeStory.value = ActiveStoryState(characterId = characterId, slideIndex = 0)
        viewModelScope.launch {
            val current = characterStates.value[characterId]
            repository.markStoryViewed(characterId, current)
        }
    }

    fun closeStory() {
        _activeStory.value = null
    }

    fun advanceStorySlide() {
        val current = _activeStory.value ?: return
        val stories = JjkUniverseData.stories
        val currentStoryIdx = stories.indexOfFirst { it.characterId == current.characterId }
        if (currentStoryIdx < 0) {
            _activeStory.value = null
            return
        }
        val currentStory = stories[currentStoryIdx]
        if (current.slideIndex + 1 < currentStory.slides.size) {
            _activeStory.value = current.copy(slideIndex = current.slideIndex + 1)
        } else if (currentStoryIdx + 1 < stories.size) {
            val nextCharacterId = stories[currentStoryIdx + 1].characterId
            openStory(nextCharacterId)
        } else {
            _activeStory.value = null
        }
    }

    fun previousStorySlide() {
        val current = _activeStory.value ?: return
        val stories = JjkUniverseData.stories
        val currentStoryIdx = stories.indexOfFirst { it.characterId == current.characterId }
        if (currentStoryIdx < 0) {
            _activeStory.value = null
            return
        }
        if (current.slideIndex > 0) {
            _activeStory.value = current.copy(slideIndex = current.slideIndex - 1)
        } else if (currentStoryIdx > 0) {
            val prevStory = stories[currentStoryIdx - 1]
            _activeStory.value = ActiveStoryState(
                characterId = prevStory.characterId,
                slideIndex = (prevStory.slides.size - 1).coerceAtLeast(0)
            )
        }
    }

    fun replyToStory(
        characterId: String,
        storyCaption: String,
        replyText: String,
        onRoomReady: (String) -> Unit
    ) {
        val clean = replyText.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val roomId = repository.getOrCreateDmRoomId(characterId)
            _activeStory.value = null
            val composed = "Ответ на сторис («${storyCaption.take(48)}…»): $clean"
            onRoomReady(roomId)
            sendMessage(roomId, composed)
        }
    }

    fun createPost(
        caption: String,
        location: String,
        hashtags: String,
        imageKey: String?,
        imageUri: String?
    ) {
        if (caption.isBlank() && imageKey == null && imageUri == null) return
        viewModelScope.launch {
            repository.createUserPost(
                caption = caption,
                location = location,
                hashtags = hashtags,
                imageKey = imageKey,
                imageUri = imageUri
            )
            _snackbarMessage.value = "Публикация добавлена в ленту ✨"
        }
    }

    fun addComment(post: PostEntity, text: String, askAuthorReply: Boolean = true) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.addComment(post, clean)
            if (askAuthorReply && post.authorId != JjkUniverseData.USER_ID) {
                _commentAiLoadingPostId.value = post.id
                _commentAiError.value = null
                try {
                    repository.requestAiCommentReply(post, clean)
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Comment AI reply timed out", e)
                    _commentAiError.value = "Автор не успел ответить на комментарий (тайм-аут)."
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Comment AI reply failed", e)
                    _commentAiError.value = e.localizedMessage ?: "Не удалось получить ответ автора."
                } finally {
                    if (_commentAiLoadingPostId.value == post.id) {
                        _commentAiLoadingPostId.value = null
                    }
                }
            }
        }
    }

    fun updateUserProfile(displayName: String, handle: String, grade: String, bio: String) {
        viewModelScope.launch {
            repository.updateUserProfile(displayName, handle, grade, bio)
            _snackbarMessage.value = "Профиль обновлён"
        }
    }

    fun openDmWithCharacter(characterId: String, onReady: (String) -> Unit) {
        viewModelScope.launch {
            val roomId = repository.getOrCreateDmRoomId(characterId)
            onReady(roomId)
        }
    }

    fun createGroupChat(title: String, memberIds: List<String>, onCreated: (String) -> Unit) {
        if (memberIds.size < 2) return
        viewModelScope.launch {
            val roomId = repository.createGroupChat(title, memberIds)
            onCreated(roomId)
        }
    }

    fun markRoomRead(roomId: String) {
        viewModelScope.launch {
            repository.markRoomRead(roomId)
        }
    }

    fun clearChatHistory(roomId: String) {
        viewModelScope.launch {
            repository.clearChatHistory(roomId)
            setRoomStatus(roomId, ChatAiStatus.Idle)
            _snackbarMessage.value = "История переписки очищена"
        }
    }

    fun dismissRoomError(roomId: String) {
        setRoomStatus(roomId, ChatAiStatus.Idle)
    }

    fun sendMessage(roomId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            val room = repository.getChatRoomOnce(roomId) ?: return@launch
            val user = repository.getUserProfileOnce()
            val historyBefore = repository.appendUserMessage(roomId, text)

            if (room.isGroup) {
                triggerGroupAiReplies(
                    room = room,
                    userName = user.displayName,
                    failedPromptForRetry = text,
                    triggerInstruction = null
                )
            } else {
                val characterId = room.memberIds().firstOrNull() ?: return@launch
                val character = JjkUniverseData.getCharacter(characterId) ?: return@launch
                setRoomStatus(roomId, ChatAiStatus.Thinking("${character.shortName} печатает…"))

                try {
                    var finalReply = ""
                    repository.streamPrivateAiReply(
                        character = character,
                        userName = user.displayName,
                        historyBeforeLatestUserMsg = historyBefore,
                        latestUserMessage = text
                    ).collect { partial ->
                        finalReply = partial
                        setRoomStatus(roomId, ChatAiStatus.Streaming(character.id, partial))
                    }

                    if (finalReply.isNotBlank()) {
                        repository.appendCharacterMessage(roomId, character.id, finalReply.trim())
                        setRoomStatus(roomId, ChatAiStatus.Idle)
                    } else {
                        setRoomStatus(
                            roomId,
                            ChatAiStatus.Error("Персонаж не прислал ответ.", text)
                        )
                    }
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Private AI reply timed out for room=$roomId", e)
                    setRoomStatus(
                        roomId,
                        ChatAiStatus.Error("Превышено время ожидания (60 сек). Попробуйте снова.", text)
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Private AI reply failed for room=$roomId", e)
                    setRoomStatus(
                        roomId,
                        ChatAiStatus.Error(
                            e.localizedMessage ?: "Ошибка подключения к Gemini AI.",
                            text
                        )
                    )
                }
            }
        }
    }

    fun continueGroupBanter(roomId: String) {
        viewModelScope.launch {
            val room = repository.getChatRoomOnce(roomId) ?: return@launch
            if (!room.isGroup) return@launch
            val user = repository.getUserProfileOnce()
            triggerGroupAiReplies(
                room = room,
                userName = user.displayName,
                failedPromptForRetry = null,
                triggerInstruction = "Продолжи живое общение между участниками группы на текущую тему (1-2 реплики), реагируя на последние сообщения."
            )
        }
    }

    fun retryLastError(roomId: String) {
        val status = _chatStatusByRoom.value[roomId] as? ChatAiStatus.Error ?: return
        viewModelScope.launch {
            val room = repository.getChatRoomOnce(roomId) ?: return@launch
            val user = repository.getUserProfileOnce()
            if (room.isGroup) {
                triggerGroupAiReplies(
                    room = room,
                    userName = user.displayName,
                    failedPromptForRetry = status.failedPrompt,
                    triggerInstruction = null
                )
            } else {
                val characterId = room.memberIds().firstOrNull() ?: return@launch
                val character = JjkUniverseData.getCharacter(characterId) ?: return@launch
                val messages = repository.getMessagesOnce(roomId)
                val lastUserMsg = messages.lastOrNull { it.senderId == JjkUniverseData.USER_ID }?.text
                    ?: status.failedPrompt
                    ?: return@launch
                val historyBefore = messages.dropLast(1)
                setRoomStatus(roomId, ChatAiStatus.Thinking("${character.shortName} печатает…"))
                try {
                    var finalReply = ""
                    repository.streamPrivateAiReply(
                        character = character,
                        userName = user.displayName,
                        historyBeforeLatestUserMsg = historyBefore,
                        latestUserMessage = lastUserMsg
                    ).collect { partial ->
                        finalReply = partial
                        setRoomStatus(roomId, ChatAiStatus.Streaming(character.id, partial))
                    }
                    if (finalReply.isNotBlank()) {
                        repository.appendCharacterMessage(roomId, character.id, finalReply.trim())
                        setRoomStatus(roomId, ChatAiStatus.Idle)
                    } else {
                        setRoomStatus(roomId, ChatAiStatus.Error("Пустой ответ от модели.", lastUserMsg))
                    }
                } catch (e: TimeoutCancellationException) {
                    Log.e(TAG, "Retry private AI timed out", e)
                    setRoomStatus(roomId, ChatAiStatus.Error("Тайм-аут запроса (60 сек).", lastUserMsg))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Retry private AI failed", e)
                    setRoomStatus(
                        roomId,
                        ChatAiStatus.Error(e.localizedMessage ?: "Ошибка Gemini AI.", lastUserMsg)
                    )
                }
            }
        }
    }

    private suspend fun triggerGroupAiReplies(
        room: ChatRoomEntity,
        userName: String,
        failedPromptForRetry: String?,
        triggerInstruction: String?
    ) {
        val members = room.memberIds().mapNotNull { JjkUniverseData.getCharacter(it) }
        if (members.isEmpty()) return

        setRoomStatus(room.id, ChatAiStatus.Thinking("Участники группы печатают…"))
        try {
            val fullHistory = repository.getMessagesOnce(room.id)
            val replies = repository.generateGroupAiReplies(
                groupTitle = room.title,
                members = members,
                userName = userName,
                history = fullHistory,
                triggerInstruction = triggerInstruction
            )

            replies.forEachIndexed { idx, reply ->
                if (idx > 0) {
                    val nextChar = JjkUniverseData.getCharacter(reply.characterId)
                    setRoomStatus(
                        room.id,
                        ChatAiStatus.Thinking("${nextChar?.shortName ?: "Участник"} отвечает…")
                    )
                    delay(450L)
                }
                repository.appendCharacterMessage(room.id, reply.characterId, reply.text)
            }
            setRoomStatus(room.id, ChatAiStatus.Idle)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Group AI timed out for room=${room.id}", e)
            setRoomStatus(
                room.id,
                ChatAiStatus.Error(
                    "Группа не ответила за 60 сек. Попробуйте снова.",
                    failedPromptForRetry
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Group AI failed for room=${room.id}", e)
            setRoomStatus(
                room.id,
                ChatAiStatus.Error(
                    e.localizedMessage ?: "Не удалось получить ответы группы от Gemini AI.",
                    failedPromptForRetry
                )
            )
        }
    }

    private fun setRoomStatus(roomId: String, status: ChatAiStatus) {
        _chatStatusByRoom.update { current ->
            current + (roomId to status)
        }
    }
}
