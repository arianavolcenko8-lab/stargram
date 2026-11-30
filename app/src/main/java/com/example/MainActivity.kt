package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.ui.components.StoryViewerOverlay
import com.example.ui.screens.CharacterProfileScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.ExploreCharactersScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.theme.CursedCrimson
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SixEyesCyan
import com.example.ui.theme.StarGramTheme
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.ChatAiStatus
import com.example.ui.viewmodel.StarGramViewModel

const val ROUTE_FEED = "feed"
const val ROUTE_CHARACTERS = "characters"
const val ROUTE_CHATS = "chats"
const val ROUTE_MY_PROFILE = "my_profile"
const val ROUTE_CHARACTER_PROFILE = "character_profile/{characterId}"
const val ROUTE_CHAT_DETAIL = "chat_detail/{roomId}"

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(ROUTE_FEED, "Лента", Icons.Filled.Home, Icons.Outlined.Home, "nav_feed"),
    TopLevelDestination(ROUTE_CHARACTERS, "Маги", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_characters"),
    TopLevelDestination(ROUTE_CHATS, "Чаты", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat, "nav_chats"),
    TopLevelDestination(ROUTE_MY_PROFILE, "Профиль", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (REQUIRED): Configure Firebase App Check with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            StarGramTheme {
                StarGramApp()
            }
        }
    }
}

@Composable
fun StarGramApp(
    viewModel: StarGramViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val commentsByPost by viewModel.commentsByPost.collectAsStateWithLifecycle()
    val characterStates by viewModel.characterStates.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val chatRooms by viewModel.chatRooms.collectAsStateWithLifecycle()
    val totalUnreadChats by viewModel.totalUnreadChats.collectAsStateWithLifecycle()
    val chatStatusByRoom by viewModel.chatStatusByRoom.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val commentAiLoadingPostId by viewModel.commentAiLoadingPostId.collectAsStateWithLifecycle()
    val commentAiError by viewModel.commentAiError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val isTopLevel = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openCharacterProfile(characterId: String) {
        navController.navigate("character_profile/$characterId")
    }

    fun openChatRoom(roomId: String) {
        viewModel.markRoomRead(roomId)
        navController.navigate("chat_detail/$roomId")
    }

    fun openDmWithCharacter(characterId: String) {
        viewModel.openDmWithCharacter(characterId) { roomId ->
            openChatRoom(roomId)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianDeep,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 0.dp
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == ROUTE_CHATS && totalUnreadChats > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = CursedCrimson) {
                                                    Text(totalUnreadChats.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SixEyesCyan,
                                    selectedTextColor = SixEyesCyan,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = ObsidianElevated
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == ROUTE_CHATS && totalUnreadChats > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = CursedCrimson) {
                                                    Text(totalUnreadChats.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SixEyesCyan,
                                    selectedTextColor = SixEyesCyan,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = ObsidianElevated
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_FEED
                    ) {
                        composable(ROUTE_FEED) {
                            FeedScreen(
                                posts = posts,
                                commentsByPost = commentsByPost,
                                characterStates = characterStates,
                                totalUnreadChats = totalUnreadChats,
                                commentAiLoadingPostId = commentAiLoadingPostId,
                                commentAiError = commentAiError,
                                onOpenStory = { viewModel.openStory(it) },
                                onOpenProfile = { openCharacterProfile(it) },
                                onOpenChatsTab = { navigateTopLevel(ROUTE_CHATS) },
                                onMessageCharacter = { openDmWithCharacter(it) },
                                onToggleLike = { viewModel.toggleLike(it) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onAddComment = { post, text, askAi ->
                                    viewModel.addComment(post, text, askAi)
                                },
                                onClearCommentError = { viewModel.clearCommentError() },
                                onCreatePost = { caption, location, hashtags, imageKey, imageUri ->
                                    viewModel.createPost(caption, location, hashtags, imageKey, imageUri)
                                }
                            )
                        }

                        composable(ROUTE_CHARACTERS) {
                            ExploreCharactersScreen(
                                characterStates = characterStates,
                                onOpenProfile = { openCharacterProfile(it) },
                                onMessageCharacter = { openDmWithCharacter(it) },
                                onToggleFollow = { viewModel.toggleFollow(it) },
                                onOpenStory = { viewModel.openStory(it) }
                            )
                        }

                        composable(ROUTE_CHATS) {
                            ChatsListScreen(
                                rooms = chatRooms,
                                onOpenRoom = { openChatRoom(it) },
                                onCreateGroup = { title, members ->
                                    viewModel.createGroupChat(title, members) { roomId ->
                                        openChatRoom(roomId)
                                    }
                                },
                                onOpenDmWithCharacter = { openDmWithCharacter(it) }
                            )
                        }

                        composable(ROUTE_MY_PROFILE) {
                            MyProfileScreen(
                                userProfile = userProfile,
                                posts = posts,
                                commentsByPost = commentsByPost,
                                characterStates = characterStates,
                                commentAiLoadingPostId = commentAiLoadingPostId,
                                commentAiError = commentAiError,
                                onUpdateProfile = { name, handle, grade, bio ->
                                    viewModel.updateUserProfile(name, handle, grade, bio)
                                },
                                onToggleLike = { viewModel.toggleLike(it) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onAddComment = { post, text, askAi ->
                                    viewModel.addComment(post, text, askAi)
                                },
                                onClearCommentError = { viewModel.clearCommentError() },
                                onOpenProfile = { openCharacterProfile(it) },
                                onMessageCharacter = { openDmWithCharacter(it) }
                            )
                        }

                        composable(
                            route = ROUTE_CHARACTER_PROFILE,
                            arguments = listOf(navArgument("characterId") { type = NavType.StringType })
                        ) { entry ->
                            val characterId = entry.arguments?.getString("characterId").orEmpty()
                            CharacterProfileScreen(
                                characterId = characterId,
                                characterState = characterStates[characterId],
                                posts = posts,
                                commentsByPost = commentsByPost,
                                commentAiLoadingPostId = commentAiLoadingPostId,
                                commentAiError = commentAiError,
                                onBack = { navController.popBackStack() },
                                onOpenStory = { viewModel.openStory(it) },
                                onMessageCharacter = { openDmWithCharacter(it) },
                                onToggleFollow = { viewModel.toggleFollow(it) },
                                onToggleLike = { viewModel.toggleLike(it) },
                                onToggleBookmark = { viewModel.toggleBookmark(it) },
                                onAddComment = { post, text, askAi ->
                                    viewModel.addComment(post, text, askAi)
                                },
                                onClearCommentError = { viewModel.clearCommentError() }
                            )
                        }

                        composable(
                            route = ROUTE_CHAT_DETAIL,
                            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
                        ) { entry ->
                            val roomId = entry.arguments?.getString("roomId").orEmpty()
                            val roomFlow = remember(roomId) { viewModel.observeRoom(roomId) }
                            val messagesFlow = remember(roomId) { viewModel.observeMessages(roomId) }
                            val room by roomFlow.collectAsStateWithLifecycle(initialValue = null)
                            val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            val aiStatus = chatStatusByRoom[roomId] ?: ChatAiStatus.Idle

                            LaunchedEffect(roomId) {
                                viewModel.markRoomRead(roomId)
                            }

                            ChatDetailScreen(
                                room = room,
                                messages = messages,
                                aiStatus = aiStatus,
                                onBack = { navController.popBackStack() },
                                onOpenProfile = { openCharacterProfile(it) },
                                onSendMessage = { viewModel.sendMessage(roomId, it) },
                                onContinueGroupBanter = { viewModel.continueGroupBanter(roomId) },
                                onClearHistory = { viewModel.clearChatHistory(roomId) },
                                onRetryError = { viewModel.retryLastError(roomId) },
                                onDismissError = { viewModel.dismissRoomError(roomId) }
                            )
                        }
                    }
                }
            }
        }

        // Full-screen Story Viewer overlay
        val storyState = activeStory
        if (storyState != null) {
            StoryViewerOverlay(
                state = storyState,
                onClose = { viewModel.closeStory() },
                onNextSlide = { viewModel.advanceStorySlide() },
                onPreviousSlide = { viewModel.previousStorySlide() },
                onOpenProfile = { openCharacterProfile(it) },
                onReplyToStory = { characterId, storyCaption, replyText ->
                    viewModel.replyToStory(
                        characterId = characterId,
                        storyCaption = storyCaption,
                        replyText = replyText,
                        onRoomReady = { roomId -> openChatRoom(roomId) }
                    )
                }
            )
        }
    }
}
