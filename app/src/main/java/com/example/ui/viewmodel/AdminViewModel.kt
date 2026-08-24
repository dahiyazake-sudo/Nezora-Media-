package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.*
import com.example.data.repository.NezoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class AdminSection {
  DASHBOARD,
  ARTICLES,
  VIDEOS,
  EVENTS,
  PAGEANTS,
  COMMENTS_MODERATION,
  NOTIFICATIONS_BROADCAST,
  USER_MANAGEMENT
}

data class AdminUiState(
  val currentSection: AdminSection = AdminSection.DASHBOARD,
  val editingArticle: Article? = null,
  val isCreatingNewArticle: Boolean = false,
  val editingEvent: Event? = null,
  val isCreatingNewEvent: Boolean = false,
  val editingVideo: Video? = null,
  val isCreatingNewVideo: Boolean = false,
  val editingCompetition: Competition? = null,
  val isCreatingNewCompetition: Boolean = false,
  val adminMessage: String? = null
)

class AdminViewModel(val repository: NezoraRepository) : ViewModel() {
  private val _adminUiState = MutableStateFlow(AdminUiState())
  val adminUiState: StateFlow<AdminUiState> = _adminUiState.asStateFlow()

  val articles = repository.articles
  val videos = repository.videos
  val events = repository.events
  val competitions = repository.competitions
  val comments = repository.comments
  val usersList = repository.usersList
  val categories = repository.categories

  fun setSection(section: AdminSection) {
    _adminUiState.update {
      it.copy(
        currentSection = section,
        editingArticle = null,
        isCreatingNewArticle = false,
        editingEvent = null,
        isCreatingNewEvent = false,
        editingVideo = null,
        isCreatingNewVideo = false,
        editingCompetition = null,
        isCreatingNewCompetition = false
      )
    }
  }

  // Article Management
  fun startNewArticle() {
    _adminUiState.update {
      it.copy(
        isCreatingNewArticle = true,
        editingArticle = Article(
          id = "art_${UUID.randomUUID().toString().take(8)}",
          headline = "",
          subheadline = "",
          content = "",
          coverImageUrl = "https://images.unsplash.com/photo-1598899134739-24c46f58b8c0?w=1200&q=80",
          authorName = "Nezora Editorial Staff",
          authorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&q=80",
          category = "News",
          tags = listOf("Nezora", "Breaking"),
          publishedAt = "Just now",
          isPublished = true,
          isBreaking = false,
          isFeatured = false
        )
      )
    }
  }

  fun startEditArticle(article: Article) {
    _adminUiState.update { it.copy(editingArticle = article, isCreatingNewArticle = false) }
  }

  fun saveArticle(article: Article) {
    if (article.headline.isBlank()) {
      showAdminMessage("Please enter an article headline")
      return
    }
    repository.createOrUpdateArticle(article)
    _adminUiState.update { it.copy(editingArticle = null, isCreatingNewArticle = false) }
    showAdminMessage("Article successfully saved and published!")
  }

  fun deleteArticle(articleId: String) {
    repository.deleteArticle(articleId)
    _adminUiState.update { it.copy(editingArticle = null, isCreatingNewArticle = false) }
    showAdminMessage("Article deleted from Nezora platform")
  }

  // Event Management
  fun startNewEvent() {
    _adminUiState.update {
      it.copy(
        isCreatingNewEvent = true,
        editingEvent = Event(
          id = "evt_${UUID.randomUUID().toString().take(8)}",
          title = "",
          description = "",
          posterUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=1000&q=80",
          category = "Events",
          date = "Dec 18, 2026",
          startTime = "10:00 AM",
          endTime = "06:00 PM",
          venue = "Nezora Arena",
          city = "Nairobi",
          organizer = "Nezora Live",
          contactEmail = "events@nezora.media",
          ticketTiers = listOf(TicketTier("General Pass", "Free", "Admission to standard exhibition"))
        )
      )
    }
  }

  fun startEditEvent(event: Event) {
    _adminUiState.update { it.copy(editingEvent = event, isCreatingNewEvent = false) }
  }

  fun saveEvent(event: Event) {
    if (event.title.isBlank()) {
      showAdminMessage("Please enter an event title")
      return
    }
    repository.createOrUpdateEvent(event)
    _adminUiState.update { it.copy(editingEvent = null, isCreatingNewEvent = false) }
    showAdminMessage("Event published successfully!")
  }

  fun deleteEvent(eventId: String) {
    repository.deleteEvent(eventId)
    _adminUiState.update { it.copy(editingEvent = null, isCreatingNewEvent = false) }
    showAdminMessage("Event deleted successfully")
  }

  // Video Management
  fun startNewVideo() {
    _adminUiState.update {
      it.copy(
        isCreatingNewVideo = true,
        editingVideo = Video(
          id = "vid_${UUID.randomUUID().toString().take(8)}",
          title = "",
          description = "",
          videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
          thumbnailUrl = "https://images.unsplash.com/photo-1579165466741-7f35e4755660?w=1000&q=80",
          duration = "10:00",
          category = "Entertainment",
          authorName = "Nezora Media",
          publishedAt = "Just now"
        )
      )
    }
  }

  fun startEditVideo(video: Video) {
    _adminUiState.update { it.copy(editingVideo = video, isCreatingNewVideo = false) }
  }

  fun saveVideo(video: Video) {
    if (video.title.isBlank()) {
      showAdminMessage("Please enter video title")
      return
    }
    repository.createOrUpdateVideo(video)
    _adminUiState.update { it.copy(editingVideo = null, isCreatingNewVideo = false) }
    showAdminMessage("Video published to Nezora Media stream!")
  }

  fun deleteVideo(videoId: String) {
    repository.deleteVideo(videoId)
    _adminUiState.update { it.copy(editingVideo = null, isCreatingNewVideo = false) }
    showAdminMessage("Video removed")
  }

  // Competition / Pageant Management
  fun startNewCompetition() {
    _adminUiState.update {
      it.copy(
        isCreatingNewCompetition = true,
        editingCompetition = Competition(
          id = "comp_${UUID.randomUUID().toString().take(8)}",
          title = "",
          subtitle = "",
          description = "",
          bannerUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=1200&q=80",
          category = "Pageants",
          startDate = "Nov 01, 2026",
          endDate = "Dec 20, 2026",
          venue = "Grand Hall",
          isVotingOpen = true,
          rules = listOf("1 vote per account daily", "Contestant code of conduct applied")
        )
      )
    }
  }

  fun startEditCompetition(comp: Competition) {
    _adminUiState.update { it.copy(editingCompetition = comp, isCreatingNewCompetition = false) }
  }

  fun saveCompetition(comp: Competition) {
    if (comp.title.isBlank()) {
      showAdminMessage("Please enter competition title")
      return
    }
    repository.createOrUpdateCompetition(comp)
    _adminUiState.update { it.copy(editingCompetition = null, isCreatingNewCompetition = false) }
    showAdminMessage("Competition saved and voting rules updated!")
  }

  fun toggleVoting(comp: Competition) {
    val updated = comp.copy(isVotingOpen = !comp.isVotingOpen)
    repository.createOrUpdateCompetition(updated)
    showAdminMessage(if (updated.isVotingOpen) "Voting is now OPEN for ${comp.title}" else "Voting is now CLOSED for ${comp.title}")
  }

  fun addContestantToComp(comp: Competition, contestant: Contestant) {
    val updated = comp.copy(contestants = comp.contestants + contestant)
    repository.createOrUpdateCompetition(updated)
    showAdminMessage("Contestant ${contestant.name} added!")
  }

  fun deleteCompetition(compId: String) {
    repository.deleteCompetition(compId)
    _adminUiState.update { it.copy(editingCompetition = null, isCreatingNewCompetition = false) }
    showAdminMessage("Competition removed")
  }

  // Comment Moderation
  fun approveComment(contentId: String, commentId: String) {
    repository.approveOrDeleteComment(contentId, commentId, delete = false)
    showAdminMessage("Comment approved & verified")
  }

  fun deleteComment(contentId: String, commentId: String) {
    repository.approveOrDeleteComment(contentId, commentId, delete = true)
    showAdminMessage("Comment deleted from forum")
  }

  // User Management
  fun toggleUserAdminRole(userId: String) {
    repository.toggleUserRole(userId)
    showAdminMessage("User privileges updated")
  }

  fun toggleUserSuspension(userId: String) {
    repository.toggleUserSuspension(userId)
    showAdminMessage("User status toggled")
  }

  // Push Broadcast Notifications
  fun broadcastNotification(title: String, message: String, type: NotificationType) {
    if (title.isBlank() || message.isBlank()) {
      showAdminMessage("Title and message cannot be empty")
      return
    }
    repository.sendBroadcastNotification(title, message, type)
    showAdminMessage("Broadcast sent to all active devices!")
  }

  fun cancelEditing() {
    _adminUiState.update {
      it.copy(
        editingArticle = null,
        isCreatingNewArticle = false,
        editingEvent = null,
        isCreatingNewEvent = false,
        editingVideo = null,
        isCreatingNewVideo = false,
        editingCompetition = null,
        isCreatingNewCompetition = false
      )
    }
  }

  fun showAdminMessage(msg: String) {
    _adminUiState.update { it.copy(adminMessage = msg) }
  }

  fun clearAdminMessage() {
    _adminUiState.update { it.copy(adminMessage = null) }
  }
}
