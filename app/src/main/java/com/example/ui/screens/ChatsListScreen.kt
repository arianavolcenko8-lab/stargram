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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.JjkUniverseData
import com.example.data.local.ChatRoomEntity
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.GroupStackedAvatar
import com.example.ui.theme.CursedCrimson
import com.example.ui.theme.HollowViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SixEyesCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class ChatTabFilter(val label: String) {
    ALL("Все"),
    PRIVATE("Личные"),
    GROUPS("Группы")
}

@Composable
fun ChatsListScreen(
    rooms: List<ChatRoomEntity>,
    onOpenRoom: (String) -> Unit,
    onCreateGroup: (title: String, memberIds: List<String>) -> Unit,
    onOpenDmWithCharacter: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(ChatTabFilter.ALL) }
    var showCreateGroupSheet by remember { mutableStateOf(false) }

    val filteredRooms = remember(rooms, selectedFilter) {
        when (selectedFilter) {
            ChatTabFilter.ALL -> rooms
            ChatTabFilter.PRIVATE -> rooms.filter { !it.isGroup }
            ChatTabFilter.GROUPS -> rooms.filter { it.isGroup }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Чаты StarGram",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = HollowViolet,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Gemini AI · Живые характеры и память переписки",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            color = HollowViolet.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HollowViolet.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showCreateGroupSheet = true }
                                .testTag("create_group_chat_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GroupAdd,
                                    contentDescription = "Создать группу",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Группа",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Quick online characters strip to jump right into DM
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(JjkUniverseData.characters, key = { it.id }) { ch ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .width(62.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenDmWithCharacter(ch.id) }
                                    .padding(vertical = 2.dp)
                                    .testTag("quick_dm_${ch.id}")
                            ) {
                                CharacterAvatar(
                                    characterId = ch.id,
                                    size = 52.dp,
                                    showOnlineDot = true
                                )
                                Text(
                                    text = ch.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Filter tabs
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChatTabFilter.entries.forEach { tab ->
                            val selected = selectedFilter == tab
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFilter = tab },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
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
                                modifier = Modifier.testTag("chat_filter_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            items(filteredRooms, key = { it.id }) { room ->
                ChatRoomRow(
                    room = room,
                    onClick = { onOpenRoom(room.id) }
                )
            }
        }
    }

    if (showCreateGroupSheet) {
        CreateGroupBottomSheet(
            onDismiss = { showCreateGroupSheet = false },
            onCreate = { title, members ->
                showCreateGroupSheet = false
                onCreateGroup(title, members)
            }
        )
    }
}

@Composable
private fun ChatRoomRow(
    room: ChatRoomEntity,
    onClick: () -> Unit
) {
    val members = room.memberIds()
    val accent = Color(room.accentHex)
    val senderPrefix = when {
        room.lastMessageSenderId == JjkUniverseData.USER_ID -> "Ты: "
        room.isGroup -> {
            val short = JjkUniverseData.getCharacter(room.lastMessageSenderId)?.shortName
            if (short != null) "$short: " else ""
        }
        else -> ""
    }

    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            if (room.unreadCount > 0) accent.copy(alpha = 0.55f) else ObsidianBorder.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("chat_room_${room.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (room.isGroup) {
                GroupStackedAvatar(memberIds = members, size = 54.dp)
            } else {
                CharacterAvatar(
                    characterId = members.firstOrNull().orEmpty(),
                    size = 54.dp,
                    showOnlineDot = true
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (room.isGroup) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = "Групповой чат",
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatRelativeTime(room.lastMessageTimestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (room.unreadCount > 0) accent else TextMuted
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$senderPrefix${room.lastMessageText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (room.unreadCount > 0) TextPrimary else TextSecondary,
                        fontWeight = if (room.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (room.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(CursedCrimson),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = room.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateGroupBottomSheet(
    onDismiss: () -> Unit,
    onCreate: (title: String, memberIds: List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf("gojo", "yuji") }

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
                text = "Новый групповой чат",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Выберите от 2 до 7 персонажей — они будут общаться с вами и друг с другом через Gemini AI.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название группы") },
                placeholder = { Text("Например: Миссия в Сибуе", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HollowViolet,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_title_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                JjkUniverseData.characters.forEach { ch ->
                    val checked = selectedIds.contains(ch.id)
                    Surface(
                        color = if (checked) ch.accentColor.copy(alpha = 0.16f) else ObsidianCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (checked) ch.accentColor else ObsidianBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (checked) selectedIds.remove(ch.id) else selectedIds.add(ch.id)
                            }
                            .testTag("group_member_toggle_${ch.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CharacterAvatar(characterId = ch.id, size = 38.dp)
                                Column {
                                    Text(
                                        text = ch.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = ch.grade,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ch.accentColor
                                    )
                                }
                            }
                            if (checked) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(ch.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Выбран",
                                        tint = ObsidianDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onCreate(title, selectedIds.toList()) },
                enabled = selectedIds.size >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HollowViolet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_create_group_button")
            ) {
                Text(
                    text = "Создать чат (${selectedIds.size} участн.)",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}
