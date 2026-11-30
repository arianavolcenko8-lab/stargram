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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharacterCategory
import com.example.data.JjkCharacter
import com.example.data.JjkUniverseData
import com.example.data.local.CharacterStateEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SixEyesCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ExploreCharactersScreen(
    characterStates: Map<String, CharacterStateEntity>,
    onOpenProfile: (String) -> Unit,
    onMessageCharacter: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onOpenStory: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(CharacterCategory.ALL) }

    val filtered = remember(query, selectedCategory) {
        JjkUniverseData.characters.filter { c ->
            val matchesCat = selectedCategory == CharacterCategory.ALL || c.categories.contains(selectedCategory)
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.handle.lowercase().contains(q) ||
                c.technique.lowercase().contains(q) ||
                c.grade.lowercase().contains(q)
            matchesCat && matchesQuery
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
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Маги StarGram",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "7 легендарных персонажей Jujutsu Kaisen · Профили и AI-чаты",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Поиск по имени, технике, рангу…", color = TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск",
                                tint = TextSecondary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SixEyesCyan,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("characters_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CharacterCategory.entries) { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelLarge) },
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
                                )
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { character ->
                val state = characterStates[character.id]
                CharacterDirectoryCard(
                    character = character,
                    isFollowing = state?.isFollowing == true,
                    storyViewed = state?.hasViewedStory == true,
                    onOpenProfile = { onOpenProfile(character.id) },
                    onOpenStory = { onOpenStory(character.id) },
                    onMessage = { onMessageCharacter(character.id) },
                    onToggleFollow = { onToggleFollow(character.id) }
                )
            }
        }
    }
}

@Composable
private fun CharacterDirectoryCard(
    character: JjkCharacter,
    isFollowing: Boolean,
    storyViewed: Boolean,
    onOpenProfile: () -> Unit,
    onOpenStory: () -> Unit,
    onMessage: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.32f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenProfile)
            .testTag("character_card_${character.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            character.accentColor.copy(alpha = 0.12f),
                            Color.Transparent,
                            character.secondaryColor.copy(alpha = 0.08f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CharacterAvatar(
                        characterId = character.id,
                        size = 64.dp,
                        showStoryRing = true,
                        storyViewed = storyViewed,
                        showOnlineDot = true,
                        modifier = Modifier.clickable(onClick = onOpenStory)
                    )

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = character.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = character.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "${character.handle} · ${character.grade}",
                            style = MaterialTheme.typography.labelMedium,
                            color = character.accentColor
                        )
                        Text(
                            text = character.technique,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Mood pill + short bio
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = character.statusMood,
                            style = MaterialTheme.typography.labelMedium,
                            color = character.accentColor
                        )
                        Text(
                            text = character.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onMessage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = character.accentColor,
                            contentColor = ObsidianDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("character_chat_btn_${character.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Написать", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onToggleFollow,
                        border = BorderStroke(
                            1.dp,
                            if (isFollowing) ObsidianBorder else character.accentColor.copy(alpha = 0.7f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("character_follow_btn_${character.id}")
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
}
