package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.JjkUniverseData
import com.example.data.local.CharacterStateEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CharacterProfileScreen(
    characterId: String,
    characterState: CharacterStateEntity?,
    posts: List<PostEntity>,
    commentsByPost: Map<String, List<CommentEntity>>,
    commentAiLoadingPostId: String?,
    commentAiError: String?,
    onBack: () -> Unit,
    onOpenStory: (String) -> Unit,
    onMessageCharacter: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onToggleLike: (PostEntity) -> Unit,
    onToggleBookmark: (PostEntity) -> Unit,
    onAddComment: (PostEntity, String, Boolean) -> Unit,
    onClearCommentError: () -> Unit
) {
    val character = JjkUniverseData.getCharacter(characterId)
    if (character == null) {
        onBack()
        return
    }
    val characterPosts = posts.filter { it.authorId == character.id }
    val isFollowing = characterState?.isFollowing == true
    val storyViewed = characterState?.hasViewedStory == true
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }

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
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Hero Cursed-Energy Banner + Back button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    character.accentColor.copy(alpha = 0.34f),
                                    character.secondaryColor.copy(alpha = 0.16f),
                                    ObsidianDeep
                                )
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ObsidianCard.copy(alpha = 0.7f))
                                    .testTag("profile_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Назад",
                                    tint = TextPrimary
                                )
                            }

                            Surface(
                                color = character.accentColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = character.grade,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = character.accentColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Avatar + Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CharacterAvatar(
                                characterId = character.id,
                                size = 90.dp,
                                showStoryRing = true,
                                storyViewed = storyViewed,
                                showOnlineDot = true,
                                modifier = Modifier
                                    .clickable { onOpenStory(character.id) }
                                    .testTag("profile_story_avatar")
                            )

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileStatItem(characterPosts.size.toString(), "Посты")
                                ProfileStatItem(
                                    formatCount(character.followersCount + if (isFollowing) 1 else 0),
                                    "Подписчики"
                                )
                                ProfileStatItem(character.followingCount.toString(), "Подписки")
                            }
                        }

                        // Name, Handle, Technique, Bio
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = character.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Подтверждённый профиль",
                                    tint = character.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "${character.handle} · ${character.affiliation}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Surface(
                                color = ObsidianCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = character.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = character.technique,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = character.accentColor
                                    )
                                }
                            }
                            Text(
                                text = character.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "Сейчас: ${character.statusMood}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }

                        // Action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onMessageCharacter(character.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = character.accentColor,
                                    contentColor = ObsidianDeep
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("profile_message_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Чат с Gemini AI", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = { onToggleFollow(character.id) },
                                border = BorderStroke(
                                    1.dp,
                                    if (isFollowing) ObsidianBorder else character.accentColor
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_follow_button")
                            ) {
                                Text(
                                    text = if (isFollowing) "В подписках ✓" else "Подписаться",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isFollowing) TextSecondary else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Story highlight strip
            item {
                val story = JjkUniverseData.stories.firstOrNull { it.characterId == character.id }
                if (story != null) {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenStory(character.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Актуальные сторис (${story.slides.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = story.slides.first().caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "Смотреть →",
                                style = MaterialTheme.typography.labelLarge,
                                color = character.accentColor
                            )
                        }
                    }
                }
            }

            // Section header
            item {
                Text(
                    text = "Публикации (${characterPosts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            if (characterPosts.isEmpty()) {
                item {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Пока нет публикаций.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(characterPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        comments = commentsByPost[post.id].orEmpty(),
                        onOpenProfile = {},
                        onToggleLike = { onToggleLike(post) },
                        onToggleBookmark = { onToggleBookmark(post) },
                        onOpenComments = { activeCommentPostId = post.id },
                        onMessageAuthor = { onMessageCharacter(character.id) }
                    )
                }
            }
        }
    }

    val activePost = activeCommentPostId?.let { id -> posts.firstOrNull { it.id == id } }
    if (activePost != null) {
        CommentsBottomSheet(
            post = activePost,
            comments = commentsByPost[activePost.id].orEmpty(),
            isAiReplying = commentAiLoadingPostId == activePost.id,
            aiError = commentAiError,
            onDismiss = {
                activeCommentPostId = null
                onClearCommentError()
            },
            onSendComment = { text, askAi ->
                onAddComment(activePost, text, askAi)
            }
        )
    }
}

@Composable
fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
