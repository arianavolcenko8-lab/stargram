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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.JjkCharacter
import com.example.data.JjkUniverseData
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRoomEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.GroupStackedAvatar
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
import com.example.ui.viewmodel.ChatAiStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatDetailScreen(
    room: ChatRoomEntity?,
    messages: List<ChatMessageEntity>,
    aiStatus: ChatAiStatus,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onContinueGroupBanter: () -> Unit,
    onClearHistory: () -> Unit,
    onRetryError: () -> Unit,
    onDismissError: () -> Unit
) {
    if (room == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianDeep),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SixEyesCyan)
        }
        return
    }

    val members = remember(room.memberIdsCsv) {
        room.memberIds().mapNotNull { JjkUniverseData.getCharacter(it) }
    }
    val primaryChar = members.firstOrNull()
    val accent = Color(room.accentHex)

    var inputText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val isBusy = aiStatus is ChatAiStatus.Thinking || aiStatus is ChatAiStatus.Streaming

    LaunchedEffect(messages.size, aiStatus) {
        val totalItems = messages.size + if (aiStatus !is ChatAiStatus.Idle) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .imePadding()
    ) {
        // Top App Bar
        Surface(
            color = ObsidianSurface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = TextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !room.isGroup && primaryChar != null) {
                                primaryChar?.let { onOpenProfile(it.id) }
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (room.isGroup) {
                            GroupStackedAvatar(memberIds = room.memberIds(), size = 42.dp)
                        } else {
                            CharacterAvatar(
                                characterId = primaryChar?.id.orEmpty(),
                                size = 42.dp,
                                showOnlineDot = true
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when (aiStatus) {
                                is ChatAiStatus.Thinking -> aiStatus.label
                                is ChatAiStatus.Streaming -> "${primaryChar?.shortName ?: "Маг"} печатает…"
                                else -> if (room.isGroup) {
                                    "${members.size} участн. · Gemini AI"
                                } else {
                                    "В сети · ${primaryChar?.grade ?: "Gemini AI"}"
                                }
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isBusy) accent else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.testTag("chat_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Меню чата",
                                tint = TextSecondary
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = ObsidianElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.clear_chat_history), color = CursedCrimson) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        tint = CursedCrimson
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onClearHistory()
                                }
                            )
                        }
                    }
                }

                // Group members quick-mention bar + continue banter trigger
                if (room.isGroup && members.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(members, key = { it.id }) { member ->
                            Surface(
                                color = member.accentColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, member.accentColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        val mention = "@${member.shortName} "
                                        if (!inputText.contains(mention)) {
                                            inputText = if (inputText.isBlank()) mention else "$inputText $mention"
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    CharacterAvatar(characterId = member.id, size = 20.dp)
                                    Text(
                                        text = member.shortName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = member.accentColor
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                color = HollowViolet.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, HollowViolet.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isBusy) { onContinueGroupBanter() }
                                    .testTag("continue_group_banter_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Продолжить диалог",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                // Memory badge notice
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SixEyesCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Gemini AI · История переписки сохраняется",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    isGroup = room.isGroup,
                    onOpenProfile = onOpenProfile
                )
            }

            // Streaming bubble
            if (aiStatus is ChatAiStatus.Streaming) {
                item(key = "streaming_bubble") {
                    StreamingCharacterBubble(
                        characterId = aiStatus.senderId,
                        text = aiStatus.text,
                        isGroup = room.isGroup
                    )
                }
            }

            // Thinking indicator
            if (aiStatus is ChatAiStatus.Thinking) {
                item(key = "thinking_indicator") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = accent
                        )
                        Text(
                            text = aiStatus.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                }
            }

            // Error card with retry
            if (aiStatus is ChatAiStatus.Error) {
                item(key = "error_banner") {
                    Surface(
                        color = CursedCrimson.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CursedCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = CursedCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = aiStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onDismissError) {
                                    Text("Скрыть", color = TextSecondary)
                                }
                                TextButton(
                                    onClick = onRetryError,
                                    modifier = Modifier.testTag("chat_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        tint = SixEyesCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.retry_action), color = SixEyesCyan)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick starter prompts (when few messages or idle)
        val starters = remember(room.id, members) {
            if (room.isGroup) {
                listOf(
                    "Ребята, идём сегодня в раменную? 🍜",
                    "Кто главный в Токийском техникуме?",
                    "Как прошла последняя миссия?"
                )
            } else {
                primaryChar?.quickPrompts.orEmpty()
            }
        }

        if (starters.isNotEmpty() && !isBusy) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(starters) { prompt ->
                    Surface(
                        color = ObsidianCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSendMessage(prompt) }
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Message Composer
        Surface(
            color = ObsidianSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.send_message_hint),
                            color = TextMuted
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                Surface(
                    color = if (inputText.isNotBlank() && !isBusy) accent else ObsidianElevated,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = inputText.isNotBlank() && !isBusy) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                        .testTag("chat_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Отправить сообщение",
                            tint = if (inputText.isNotBlank() && !isBusy) ObsidianDeep else TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessageEntity,
    isGroup: Boolean,
    onOpenProfile: (String) -> Unit
) {
    val isUser = message.senderId == JjkUniverseData.USER_ID
    val character: JjkCharacter? = if (!isUser) JjkUniverseData.getCharacter(message.senderId) else null
    val accent = character?.accentColor ?: SixEyesCyan

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            CharacterAvatar(
                characterId = message.senderId,
                size = 34.dp,
                modifier = Modifier
                    .clickable { character?.let { onOpenProfile(it.id) } }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 295.dp)
        ) {
            if (!isUser && isGroup && character != null) {
                Text(
                    text = "${character.name} · ${character.grade}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        )
                    )
                    .then(
                        if (isUser) {
                            Modifier.background(
                                Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7E22CE)))
                            )
                        } else {
                            Modifier
                                .background(ObsidianCard)
                        }
                    )
            ) {
                Surface(
                    color = Color.Transparent,
                    border = if (!isUser) BorderStroke(1.dp, accent.copy(alpha = 0.35f)) else null,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Text(
                            text = formatClockTime(message.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingCharacterBubble(
    characterId: String,
    text: String,
    isGroup: Boolean
) {
    val character = JjkUniverseData.getCharacter(characterId)
    val accent = character?.accentColor ?: SixEyesCyan

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        CharacterAvatar(characterId = characterId, size = 34.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = ObsidianCard,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
            modifier = Modifier.widthIn(max = 295.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (isGroup && character != null) {
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                Text(
                    text = "$text▌",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

private fun formatClockTime(timestampMs: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestampMs))
}
