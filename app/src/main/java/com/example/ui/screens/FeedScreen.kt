package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CharacterCategory
import com.example.data.JjkUniverseData
import com.example.data.local.CharacterStateEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.PostVisualMedia
import com.example.ui.components.postScenePresets
import com.example.ui.components.resolvePostDrawable
import com.example.ui.theme.CursedCrimson
import com.example.ui.theme.HollowViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SixEyesCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class FeedFilter(val label: String) {
    ALL("Все"),
    SPECIAL("Особый ранг"),
    STUDENTS("Первый курс"),
    MENTORS("Наставники"),
    SAVED("Закладки")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    posts: List<PostEntity>,
    commentsByPost: Map<String, List<CommentEntity>>,
    characterStates: Map<String, CharacterStateEntity>,
    totalUnreadChats: Int,
    commentAiLoadingPostId: String?,
    commentAiError: String?,
    onOpenStory: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenChatsTab: () -> Unit,
    onMessageCharacter: (String) -> Unit,
    onToggleLike: (PostEntity) -> Unit,
    onToggleBookmark: (PostEntity) -> Unit,
    onAddComment: (PostEntity, String, Boolean) -> Unit,
    onClearCommentError: () -> Unit,
    onCreatePost: (caption: String, location: String, hashtags: String, imageKey: String?, imageUri: String?) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(FeedFilter.ALL) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var showCreatePostSheet by remember { mutableStateOf(false) }

    val filteredPosts = remember(posts, selectedFilter) {
        when (selectedFilter) {
            FeedFilter.ALL -> posts
            FeedFilter.SAVED -> posts.filter { it.isBookmarked }
            FeedFilter.SPECIAL -> posts.filter {
                JjkUniverseData.getCharacter(it.authorId)?.categories?.contains(CharacterCategory.SPECIAL_GRADE) == true
            }
            FeedFilter.STUDENTS -> posts.filter {
                JjkUniverseData.getCharacter(it.authorId)?.categories?.contains(CharacterCategory.STUDENTS) == true
            }
            FeedFilter.MENTORS -> posts.filter {
                JjkUniverseData.getCharacter(it.authorId)?.categories?.contains(CharacterCategory.MENTORS) == true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Top branded header
            item {
                StarGramTopHeader(
                    totalUnreadChats = totalUnreadChats,
                    onCreatePostClick = { showCreatePostSheet = true },
                    onOpenChatsClick = onOpenChatsTab
                )
            }

            // Stories strip
            item {
                StoriesRail(
                    characterStates = characterStates,
                    onOpenStory = onOpenStory
                )
            }

            // Category filters
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FeedFilter.entries) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SixEyesCyan.copy(alpha = 0.2f),
                                selectedLabelColor = SixEyesCyan,
                                containerColor = ObsidianCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ObsidianBorder,
                                selectedBorderColor = SixEyesCyan
                            ),
                            modifier = Modifier.testTag("feed_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = SixEyesCyan,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "В этой подборке пока пусто",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Сохраняйте понравившиеся посты магов или создайте собственную публикацию.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        comments = commentsByPost[post.id].orEmpty(),
                        onOpenProfile = onOpenProfile,
                        onToggleLike = { onToggleLike(post) },
                        onToggleBookmark = { onToggleBookmark(post) },
                        onOpenComments = { activeCommentPostId = post.id },
                        onMessageAuthor = {
                            if (post.authorId != JjkUniverseData.USER_ID) {
                                onMessageCharacter(post.authorId)
                            }
                        }
                    )
                }
            }
        }
    }

    // Comments Bottom Sheet
    val activeCommentPost = activeCommentPostId?.let { id -> posts.firstOrNull { it.id == id } }
    if (activeCommentPost != null) {
        CommentsBottomSheet(
            post = activeCommentPost,
            comments = commentsByPost[activeCommentPost.id].orEmpty(),
            isAiReplying = commentAiLoadingPostId == activeCommentPost.id,
            aiError = commentAiError,
            onDismiss = {
                activeCommentPostId = null
                onClearCommentError()
            },
            onSendComment = { text, askAi ->
                onAddComment(activeCommentPost, text, askAi)
            }
        )
    }

    // Create Post Bottom Sheet
    if (showCreatePostSheet) {
        CreatePostBottomSheet(
            onDismiss = { showCreatePostSheet = false },
            onPublish = { caption, location, hashtags, imageKey, imageUri ->
                onCreatePost(caption, location, hashtags, imageKey, imageUri)
                showCreatePostSheet = false
            }
        )
    }
}

@Composable
private fun StarGramTopHeader(
    totalUnreadChats: Int,
    onCreatePostClick: () -> Unit,
    onOpenChatsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(listOf(SixEyesCyan, HollowViolet))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = ObsidianDeep,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = "StarGram",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        brush = Brush.linearGradient(listOf(Color.White, SixEyesCyan, HollowViolet))
                    )
                )
                Text(
                    text = "JUJUTSU TOKYO NETWORK",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = ObsidianCard,
                shape = CircleShape,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCreatePostClick)
                    .testTag("create_post_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Создать публикацию",
                        tint = SixEyesCyan
                    )
                }
            }

            Surface(
                color = ObsidianCard,
                shape = CircleShape,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenChatsClick)
                    .testTag("header_chats_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BadgedBox(
                        badge = {
                            if (totalUnreadChats > 0) {
                                Badge(
                                    containerColor = CursedCrimson,
                                    contentColor = Color.White
                                ) {
                                    Text(text = totalUnreadChats.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Открыть чаты",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoriesRail(
    characterStates: Map<String, CharacterStateEntity>,
    onOpenStory: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(JjkUniverseData.characters, key = { it.id }) { character ->
                val viewed = characterStates[character.id]?.hasViewedStory == true
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenStory(character.id) }
                        .padding(vertical = 2.dp)
                        .testTag("story_item_${character.id}")
                ) {
                    CharacterAvatar(
                        characterId = character.id,
                        size = 66.dp,
                        showStoryRing = true,
                        storyViewed = viewed
                    )
                    Text(
                        text = character.shortName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (!viewed) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (!viewed) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.45f))
    }
}

@Composable
fun PostCard(
    post: PostEntity,
    comments: List<CommentEntity>,
    onOpenProfile: (String) -> Unit,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenComments: () -> Unit,
    onMessageAuthor: () -> Unit
) {
    val character = JjkUniverseData.getCharacter(post.authorId)
    val accent = character?.accentColor ?: SixEyesCyan
    val scope = rememberCoroutineScope()
    var showHeartBurst by remember { mutableStateOf(false) }
    val heartScale = remember { Animatable(0.4f) }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("post_card_${post.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Author row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (post.authorId != JjkUniverseData.USER_ID) {
                                onOpenProfile(post.authorId)
                            }
                        }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterAvatar(
                        characterId = post.authorId,
                        size = 44.dp,
                        showStoryRing = post.authorId != JjkUniverseData.USER_ID
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = post.authorDisplayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (character != null) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Подтверждённый маг",
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = post.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = character?.grade ?: "Ты",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Media with double-tap like animation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(post.id, post.isLiked) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (!post.isLiked) onToggleLike()
                                scope.launch {
                                    showHeartBurst = true
                                    heartScale.snapTo(0.4f)
                                    heartScale.animateTo(1.2f, animationSpec = spring(dampingRatio = 0.45f))
                                    delay(350L)
                                    showHeartBurst = false
                                }
                            }
                        )
                    }
            ) {
                PostVisualMedia(
                    imageKey = post.imageKey,
                    imageUri = post.imageUri,
                    visualTheme = post.visualTheme,
                    location = post.location
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = showHeartBurst,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = CursedCrimson,
                        modifier = Modifier
                            .size(84.dp)
                            .scale(heartScale.value)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier.testTag("like_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Нравится",
                            tint = if (post.isLiked) CursedCrimson else TextPrimary
                        )
                    }
                    Text(
                        text = formatCount(post.likesCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onOpenComments,
                        modifier = Modifier.testTag("comment_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Комментарии",
                            tint = TextPrimary
                        )
                    }
                    Text(
                        text = comments.size.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )

                    if (post.authorId != JjkUniverseData.USER_ID) {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onMessageAuthor,
                            modifier = Modifier.testTag("dm_author_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Написать автору",
                                tint = SixEyesCyan
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Сохранить в закладки",
                        tint = if (post.isBookmarked) SixEyesCyan else TextSecondary
                    )
                }
            }

            // Caption
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                        append(post.authorHandle)
                        append("  ")
                    }
                    withStyle(SpanStyle(color = TextPrimary.copy(alpha = 0.92f))) {
                        append(post.caption)
                    }
                },
                style = MaterialTheme.typography.bodyMedium
            )

            if (post.hashtags.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.hashtags,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }

            // Preview of latest comment
            if (comments.isNotEmpty()) {
                val latest = comments.last()
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenComments)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = SixEyesCyan)) {
                                    append(latest.authorName)
                                    append(": ")
                                }
                                withStyle(SpanStyle(color = TextSecondary)) {
                                    append(latest.text)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (comments.size > 1) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Посмотреть все комментарии (${comments.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatRelativeTime(post.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: PostEntity,
    comments: List<CommentEntity>,
    isAiReplying: Boolean,
    aiError: String?,
    onDismiss: () -> Unit,
    onSendComment: (String, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var input by remember { mutableStateOf("") }
    var askAuthorReply by remember { mutableStateOf(post.authorId != JjkUniverseData.USER_ID) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "Комментарии (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(comments, key = { it.id }) { comment ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CharacterAvatar(characterId = comment.authorId, size = 36.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = formatRelativeTime(comment.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (isAiReplying) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = SixEyesCyan
                            )
                            Text(
                                text = "${post.authorDisplayName} отвечает через Gemini AI…",
                                style = MaterialTheme.typography.bodySmall,
                                color = SixEyesCyan
                            )
                        }
                    }
                }
            }

            if (!aiError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = aiError,
                    style = MaterialTheme.typography.bodySmall,
                    color = CursedCrimson
                )
            }

            if (post.authorId != JjkUniverseData.USER_ID) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = HollowViolet,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Ответ автора (Gemini AI)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = askAuthorReply,
                        onCheckedChange = { askAuthorReply = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianDeep,
                            checkedTrackColor = SixEyesCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Написать комментарий…", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input")
                )
                Surface(
                    color = SixEyesCyan,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = input.isNotBlank()) {
                            onSendComment(input, askAuthorReply)
                            input = ""
                        }
                        .testTag("comment_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Отправить комментарий",
                            tint = ObsidianDeep
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePostBottomSheet(
    onDismiss: () -> Unit,
    onPublish: (caption: String, location: String, hashtags: String, imageKey: String?, imageUri: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Токийский магический техникум") }
    var hashtags by remember { mutableStateOf("#StarGram #JujutsuKaisen") }
    var selectedPresetKey by remember { mutableStateOf<String?>("tokyo_night") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri.toString()
            selectedPresetKey = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Новая публикация",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            // Photo picker button + preset selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, SixEyesCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("pick_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = SixEyesCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Фото из галереи", color = SixEyesCyan)
                }

                if (pickedPhotoUri != null) {
                    AsyncImage(
                        model = pickedPhotoUri,
                        contentDescription = "Выбранное фото",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, SixEyesCyan, RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Text(
                text = "Или выберите фон вселенной Токио:",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(postScenePresets) { (key, title) ->
                    val res = resolvePostDrawable(key)
                    val isSelected = selectedPresetKey == key && pickedPhotoUri == null
                    Box(
                        modifier = Modifier
                            .size(width = 92.dp, height = 64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) SixEyesCyan else ObsidianBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedPresetKey = key
                                pickedPhotoUri = null
                            }
                    ) {
                        if (res != null) {
                            Image(
                                painter = painterResource(id = res),
                                contentDescription = title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianDeep.copy(alpha = 0.4f))
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color.White,
                            maxLines = 2,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(5.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Описание поста") },
                placeholder = { Text("Что сегодня произошло в Токио?", color = TextMuted) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SixEyesCyan,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_post_caption_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Локация") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = hashtags,
                    onValueChange = { hashtags = it },
                    label = { Text("Хэштеги") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    onPublish(caption, location, hashtags, selectedPresetKey, pickedPhotoUri)
                },
                enabled = caption.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SixEyesCyan,
                    contentColor = ObsidianDeep
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("publish_post_button")
            ) {
                Text("Опубликовать в StarGram", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

fun formatCount(value: Int): String = when {
    value >= 100_000 -> "${value / 1000}K"
    value >= 1000 -> String.format("%.1fK", value / 1000f)
    else -> value.toString()
}

fun formatRelativeTime(timestampMs: Long): String {
    val diffMinutes = ((System.currentTimeMillis() - timestampMs) / 60_000L).coerceAtLeast(0L)
    return when {
        diffMinutes < 1L -> "только что"
        diffMinutes < 60L -> "$diffMinutes мин назад"
        diffMinutes < 1440L -> "${diffMinutes / 60L} ч назад"
        else -> "${diffMinutes / 1440L} д назад"
    }
}
