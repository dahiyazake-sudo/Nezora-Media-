package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NezoraTopAppBar
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.article.ArticleDetailScreen
import com.example.ui.screens.events.EventDetailScreen
import com.example.ui.screens.events.EventsScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.media.MediaHubScreen
import com.example.ui.screens.media.PhotoGalleryViewerScreen
import com.example.ui.screens.media.VideoPlayerScreen
import com.example.ui.screens.notifications.NotificationsCenterScreen
import com.example.ui.screens.pageants.CompetitionDetailScreen
import com.example.ui.screens.pageants.PageantsScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.settings.AboutScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.theme.NezoraCrimson
import com.example.ui.theme.NezoraMediaTheme
import com.example.ui.viewmodel.*

class MainActivity : ComponentActivity() {
  private val mainViewModel: MainViewModel by viewModels()
  private val adminViewModel: AdminViewModel by lazy {
    AdminViewModel(mainViewModel.repository)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    handleDeepLink(intent)

    setContent {
      val uiState by mainViewModel.uiState.collectAsState()

      NezoraMediaTheme(darkTheme = uiState.darkTheme) {
        val snackbarHostState = remember { SnackbarHostState() }

        // Observe toast messages
        LaunchedEffect(uiState.toastMessage) {
          uiState.toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            mainViewModel.clearToast()
          }
        }

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            when (uiState.currentDestination) {
              AppDestination.SPLASH -> {
                SplashScreen()
              }

              AppDestination.MAIN_SHELL -> {
                MainAppShell(
                  viewModel = mainViewModel,
                  snackbarHostState = snackbarHostState
                )
              }

              AppDestination.ARTICLE_DETAIL -> {
                BackHandler { mainViewModel.navigateBack() }
                ArticleDetailScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.VIDEO_PLAYER -> {
                BackHandler { mainViewModel.navigateBack() }
                VideoPlayerScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.EVENT_DETAIL -> {
                BackHandler { mainViewModel.navigateBack() }
                EventDetailScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.COMPETITION_DETAIL -> {
                BackHandler { mainViewModel.navigateBack() }
                CompetitionDetailScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.PHOTO_GALLERY_VIEWER -> {
                BackHandler { mainViewModel.navigateBack() }
                PhotoGalleryViewerScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.SETTINGS -> {
                BackHandler { mainViewModel.navigateBack() }
                SettingsScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.ABOUT -> {
                BackHandler { mainViewModel.navigateBack() }
                AboutScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.ADMIN_PORTAL -> {
                BackHandler { mainViewModel.navigateBack() }
                AdminDashboardScreen(
                  adminViewModel = adminViewModel,
                  onExitAdmin = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.NOTIFICATIONS_CENTER -> {
                BackHandler { mainViewModel.navigateBack() }
                NotificationsCenterScreen(
                  viewModel = mainViewModel,
                  onBackClick = { mainViewModel.navigateBack() }
                )
              }

              AppDestination.SEARCH_SCREEN -> {
                BackHandler { mainViewModel.navigateBack() }
                ExploreScreen(viewModel = mainViewModel)
              }
            }

            // Snackbar Host
            SnackbarHost(
              hostState = snackbarHostState,
              modifier = Modifier.padding(bottom = 70.dp)
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleDeepLink(intent)
  }

  private fun handleDeepLink(intent: Intent?) {
    val data: Uri? = intent?.data
    if (data != null) {
      val path = data.path ?: ""
      val segments = data.pathSegments
      if (segments.size >= 2) {
        val type = segments[0]
        val id = segments[1]
        when (type) {
          "article" -> mainViewModel.openArticleDetail(id)
          "video" -> mainViewModel.openVideoPlayer(id)
          "event" -> mainViewModel.openEventDetail(id)
          "competition" -> mainViewModel.openCompetitionDetail(id)
        }
      }
    }
  }
}

@Composable
fun MainAppShell(
  viewModel: MainViewModel,
  snackbarHostState: SnackbarHostState,
  modifier: Modifier = Modifier
) {
  val uiState by viewModel.uiState.collectAsState()
  val notifications by viewModel.notifications.collectAsState()
  val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

  Scaffold(
    topBar = {
      NezoraTopAppBar(
        unreadNotificationsCount = unreadCount,
        onSearchClick = { viewModel.navigateToTab(MainTab.EXPLORE) },
        onNotificationsClick = { viewModel.openNotificationsCenter() },
        onProfileClick = { viewModel.navigateToTab(MainTab.PROFILE) }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = Modifier.testTag("main_bottom_nav_bar")
      ) {
        MainTab.values().forEach { tab ->
          val isSelected = uiState.selectedTab == tab
          val (selectedIcon, unselectedIcon) = getTabIcons(tab)

          NavigationBarItem(
            selected = isSelected,
            onClick = { viewModel.navigateToTab(tab) },
            icon = {
              Icon(
                imageVector = if (isSelected) selectedIcon else unselectedIcon,
                contentDescription = tab.title,
                tint = if (isSelected) NezoraCrimson else MaterialTheme.colorScheme.onSurfaceVariant
              )
            },
            label = {
              Text(
                text = tab.title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) NezoraCrimson else MaterialTheme.colorScheme.onSurfaceVariant
              )
            },
            colors = NavigationBarItemDefaults.colors(
              indicatorColor = NezoraCrimson.copy(alpha = 0.12f)
            ),
            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
          )
        }
      }
    },
    modifier = modifier
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (uiState.selectedTab) {
        MainTab.HOME -> HomeScreen(viewModel = viewModel)
        MainTab.EXPLORE -> ExploreScreen(viewModel = viewModel)
        MainTab.EVENTS -> EventsScreen(viewModel = viewModel)
        MainTab.MEDIA -> MediaHubScreen(viewModel = viewModel)
        MainTab.PAGEANTS -> PageantsScreen(viewModel = viewModel)
        MainTab.PROFILE -> ProfileScreen(viewModel = viewModel)
      }
    }
  }
}

private fun getTabIcons(tab: MainTab): Pair<ImageVector, ImageVector> {
  return when (tab) {
    MainTab.HOME -> Icons.Filled.Home to Icons.Outlined.Home
    MainTab.EXPLORE -> Icons.Filled.Explore to Icons.Outlined.Explore
    MainTab.EVENTS -> Icons.Filled.Event to Icons.Outlined.Event
    MainTab.MEDIA -> Icons.Filled.PlayCircle to Icons.Outlined.PlayCircleOutline
    MainTab.PAGEANTS -> Icons.Filled.EmojiEvents to Icons.Outlined.EmojiEvents
    MainTab.PROFILE -> Icons.Filled.Person to Icons.Outlined.Person
  }
}
