package com.example.data.model

data class NotificationItem(
  val id: String,
  val title: String,
  val message: String,
  val timestamp: String,
  val type: NotificationType,
  val targetContentId: String? = null,
  val isRead: Boolean = false,
  val imageUrl: String? = null
)

enum class NotificationType {
  BREAKING_NEWS,
  ARTICLE,
  VIDEO,
  EVENT_REMINDER,
  PAGEANT_UPDATE,
  ANNOUNCEMENT
}
