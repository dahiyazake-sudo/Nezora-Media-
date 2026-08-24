package com.example.data.model

data class User(
  val id: String,
  val name: String,
  val email: String,
  val avatarUrl: String = "",
  val role: UserRole = UserRole.USER,
  val isSuspended: Boolean = false,
  val createdAt: String = "August 2026",
  val bio: String = "Nezora Media Reader & Enthusiast",
  val notificationEnabled: Boolean = true,
  val breakingNewsAlerts: Boolean = true,
  val eventReminders: Boolean = true,
  val pageantVotingUpdates: Boolean = true
)

enum class UserRole {
  USER,
  AUTHOR,
  EDITOR,
  ADMIN
}

data class Comment(
  val id: String,
  val contentId: String, // articleId or videoId
  val authorId: String,
  val authorName: String,
  val authorAvatar: String = "",
  val content: String,
  val timestamp: String,
  val likesCount: Int = 0,
  val isLikedByMe: Boolean = false,
  val replies: List<Comment> = emptyList(),
  val isReported: Boolean = false,
  val isApproved: Boolean = true
)
