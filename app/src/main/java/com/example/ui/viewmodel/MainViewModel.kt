package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.NezoraRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppDestination {
  SPLASH,
  MAIN_SHELL,
  ARTICLE_DETAIL,
  VIDEO_PLAYER,
  EVENT_DETAIL,
  COMPETITION_DETAIL,
  PHOTO_GALLERY_VIEWER,
  SETTINGS,
  ABOUT,
  ADMIN_PORTAL,
  NOTIFICATIONS_CENTER,
  SEARCH_SCREEN
}

enum class MainTab(val title: String, val iconResName: String) {
  HOME("Home", "ic_home"),
  EXPLORE("Explore", "ic_explore"),
  EVENTS("Events", "ic_events"),
  MEDIA("Media", "ic_media"),
  PAGEANTS("Pageants", "ic_pageant"),
  PROFILE("Profile", "ic_profile")
}

data class MainUiState(
  val currentDestination: AppDestination = AppDestination.SPLASH,
  val selectedTab: MainTab = MainTab.HOME,
  val activeArticleId: String? = null,
  val activeVideoId: String? = null,
  val activeEventId: String? = null,
  val activeCompetitionId: String? = null,
  val activeGalleryId: String? = null,
  val isRefreshing: Boolean = false,
  val searchQuery: String = "",
  val selectedCategoryFilter: String = "All",
  val selectedDateFilter: String = "All Time",
  val recentSearches: List<String> = listOf("Miss Nezora 2026", "Digital Production Center", "Afrobeats", "Esports", "CleanTech"),
  val darkTheme: Boolean = true,
  val isUserAdmin: Boolean = true,
  val showAuthDialog: Boolean = false,
  val toastMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
  val repository = NezoraRepository(application)

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  val currentUser = repository.currentUser
  val articles = repository.articles
  val videos = repository.videos
  val photoGalleries = repository.photoGalleries
  val events = repository.events
  val competitions = repository.competitions
  val categories = repository.categories
  val comments = repository.comments
  val notifications = repository.notifications
  val votedContestants = repository.votedContestants

  init {
    viewModelScope.launch {
      // Simulate startup splash delay
      delay(1800)
      _uiState.update { it.copy(currentDestination = AppDestination.MAIN_SHELL) }
    }
  }

  // Navigation
  fun navigateToTab(tab: MainTab) {
    _uiState.update { it.copy(currentDestination = AppDestination.MAIN_SHELL, selectedTab = tab) }
  }

  fun openArticleDetail(articleId: String) {
    repository.incrementArticleView(articleId)
    _uiState.update { it.copy(currentDestination = AppDestination.ARTICLE_DETAIL, activeArticleId = articleId) }
  }

  fun openVideoPlayer(videoId: String) {
    repository.incrementVideoView(videoId)
    _uiState.update { it.copy(currentDestination = AppDestination.VIDEO_PLAYER, activeVideoId = videoId) }
  }

  fun openEventDetail(eventId: String) {
    _uiState.update { it.copy(currentDestination = AppDestination.EVENT_DETAIL, activeEventId = eventId) }
  }

  fun openCompetitionDetail(competitionId: String) {
    _uiState.update { it.copy(currentDestination = AppDestination.COMPETITION_DETAIL, activeCompetitionId = competitionId) }
  }

  fun openPhotoGallery(galleryId: String) {
    _uiState.update { it.copy(currentDestination = AppDestination.PHOTO_GALLERY_VIEWER, activeGalleryId = galleryId) }
  }

  fun openSettings() {
    _uiState.update { it.copy(currentDestination = AppDestination.SETTINGS) }
  }

  fun openAbout() {
    _uiState.update { it.copy(currentDestination = AppDestination.ABOUT) }
  }

  fun openAdminPortal() {
    _uiState.update { it.copy(currentDestination = AppDestination.ADMIN_PORTAL) }
  }

  fun openNotificationsCenter() {
    _uiState.update { it.copy(currentDestination = AppDestination.NOTIFICATIONS_CENTER) }
  }

  fun openSearchScreen() {
    _uiState.update { it.copy(currentDestination = AppDestination.SEARCH_SCREEN) }
  }

  fun navigateBack() {
    _uiState.update { it.copy(currentDestination = AppDestination.MAIN_SHELL) }
  }

  // Actions
  fun refreshHome() {
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true) }
      delay(1000)
      _uiState.update { it.copy(isRefreshing = false) }
      showToast("Feed refreshed with latest Nezora stories")
    }
  }

  fun toggleTheme() {
    _uiState.update { it.copy(darkTheme = !it.darkTheme) }
  }

  fun setSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectCategoryFilter(category: String) {
    _uiState.update { it.copy(selectedCategoryFilter = category) }
  }

  fun addRecentSearch(query: String) {
    if (query.isBlank()) return
    val current = _uiState.value.recentSearches.toMutableList()
    current.remove(query)
    current.add(0, query)
    _uiState.update { it.copy(recentSearches = current.take(8)) }
  }

  fun toggleArticleLike(articleId: String) {
    repository.toggleArticleLike(articleId)
  }

  fun toggleArticleBookmark(articleId: String) {
    repository.toggleArticleBookmark(articleId)
    val article = articles.value.firstOrNull { it.id == articleId }
    val isSaved = article?.isBookmarkedByMe == true
    showToast(if (isSaved) "Article removed from saved" else "Article saved to your library")
  }

  fun toggleVideoLike(videoId: String) {
    repository.toggleVideoLike(videoId)
  }

  fun toggleVideoBookmark(videoId: String) {
    repository.toggleVideoBookmark(videoId)
  }

  fun toggleEventSaved(eventId: String) {
    repository.toggleEventSaved(eventId)
    val event = events.value.firstOrNull { it.id == eventId }
    val isSaved = event?.isSavedByMe == true
    showToast(if (isSaved) "Event removed from saved" else "Event saved to your calendar")
  }

  fun toggleEventReminder(eventId: String) {
    repository.toggleEventReminder(eventId)
    val event = events.value.firstOrNull { it.id == eventId }
    val reminder = event?.hasReminderSet == true
    showToast(if (reminder) "Event reminder cancelled" else "Reminder set! We'll notify you 24 hours prior")
  }

  fun registerForEvent(eventId: String) {
    repository.registerForEvent(eventId)
    showToast("Registration confirmed! Digital pass sent to your email")
  }

  fun castVote(competitionId: String, contestantId: String) {
    val success = repository.castVote(competitionId, contestantId)
    if (success) {
      showToast("Vote successfully verified & cast for your contestant!")
    } else {
      showToast("Voting has concluded for this category.")
    }
  }

  fun addComment(contentId: String, text: String, replyToId: String? = null) {
    if (text.isBlank()) return
    repository.addComment(contentId, text, replyToId)
    showToast("Comment published!")
  }

  fun toggleCommentLike(contentId: String, commentId: String) {
    repository.toggleCommentLike(contentId, commentId)
  }

  fun reportComment(contentId: String, commentId: String) {
    repository.reportComment(contentId, commentId)
    showToast("Thank you. Comment submitted for editorial moderation.")
  }

  fun markNotificationRead(id: String) {
    repository.markNotificationAsRead(id)
  }

  fun markAllNotificationsRead() {
    repository.markAllNotificationsRead()
    showToast("All notifications marked as read")
  }

  fun updateUserProfile(name: String, bio: String, avatarUrl: String) {
    repository.updateUserProfile(name, bio, avatarUrl)
    showToast("Profile updated successfully")
  }

  fun showToast(msg: String) {
    _uiState.update { it.copy(toastMessage = msg) }
  }

  fun clearToast() {
    _uiState.update { it.copy(toastMessage = null) }
  }
}
