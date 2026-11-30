package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.JjkUniverseData
import com.example.data.local.CharacterStateEntity
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.theme.HollowViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SixEyesCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MyProfileScreen(
    userProfile: UserProfileEntity,
    posts: List<PostEntity>,
    commentsByPost: Map<String, List<CommentEntity>>,
    characterStates: Map<String, CharacterStateEntity>,
    commentAiLoadingPostId: String?,
    commentAiError: String?,
    onUpdateProfile: (displayName: String, handle: String, grade: String, bio: String) -> Unit,
    onToggleLike: (PostEntity) -> Unit,
    onToggleBookmark: (PostEntity) -> Unit,
    onAddComment: (PostEntity, String, Boolean) -> Unit,
    onClearCommentError: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onMessageCharacter: (String) -> Unit
) {
    var showSavedTab by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }

    val myPosts = remember(posts) { posts.filter { it.authorId == JjkUniverseData.USER_ID } }
    val savedPosts = remember(posts) { posts.filter { it.isBookmarked } }
    val followingCount = remember(characterStates) {
        characterStates.values.count { it.isFollowing }
    }
    val displayedPosts = if (showSavedTab) savedPosts else myPosts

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
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    HollowViolet.copy(alpha = 0.28f),
                                    SixEyesCyan.copy(alpha = 0.14f),
                                    ObsidianDeep
                                )
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CharacterAvatar(
                                characterId = JjkUniverseData.USER_ID,
                                size = 84.dp,
                                showStoryRing = true
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileStatItem(myPosts.size.toString(), "Посты")
                                ProfileStatItem(followingCount.toString(), "Подписки")
                                ProfileStatItem(savedPosts.size.toString(), "Закладки")
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = userProfile.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${userProfile.handle} · ${userProfile.grade}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SixEyesCyan
                            )
                            Text(
                                text = userProfile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            border = BorderStroke(1.dp, SixEyesCyan.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("edit_my_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = SixEyesCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Редактировать профиль мага", color = TextPrimary)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = !showSavedTab,
                                onClick = { showSavedTab = false },
                                leadingIcon = {
                                    Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Мои посты (${myPosts.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SixEyesCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = SixEyesCyan,
                                    containerColor = ObsidianCard,
                                    labelColor = TextSecondary
                                )
                            )
                            FilterChip(
                                selected = showSavedTab,
                                onClick = { showSavedTab = true },
                                leadingIcon = {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Закладки (${savedPosts.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HollowViolet.copy(alpha = 0.22f),
                                    selectedLabelColor = HollowViolet,
                                    containerColor = ObsidianCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            if (displayedPosts.isEmpty()) {
                item {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (showSavedTab) "Закладок пока нет" else "Вы ещё не создали постов",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (showSavedTab) {
                                    "Нажмите на иконку закладки на любом посте в ленте, чтобы сохранить его здесь."
                                } else {
                                    "Нажмите «+» в ленте StarGram, чтобы поделиться моментом с магами Токио."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(displayedPosts, key = { it.id }) { post ->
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

    if (showEditDialog) {
        EditUserProfileDialog(
            initial = userProfile,
            onDismiss = { showEditDialog = false },
            onSave = { name, handle, grade, bio ->
                onUpdateProfile(name, handle, grade, bio)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun EditUserProfileDialog(
    initial: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial.displayName) }
    var handle by remember { mutableStateOf(initial.handle) }
    var grade by remember { mutableStateOf(initial.grade) }
    var bio by remember { mutableStateOf(initial.bio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Профиль мага", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Имя") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder
                    )
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Никнейм") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder
                    )
                )
                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Ранг мага") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder
                    )
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("О себе") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SixEyesCyan,
                        unfocusedBorderColor = ObsidianBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, handle, grade, bio) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SixEyesCyan,
                    contentColor = ObsidianDeep
                )
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        }
    )
}
