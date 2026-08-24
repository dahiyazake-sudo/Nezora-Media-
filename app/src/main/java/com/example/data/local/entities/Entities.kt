package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
  @PrimaryKey val id: String,
  val headline: String,
  val subheadline: String,
  val content: String,
  val coverImageUrl: String,
  val authorName: String,
  val authorAvatarUrl: String,
  val category: String,
  val tagsJson: String,
  val publishedAt: String,
  val updatedAt: String,
  val readTimeMinutes: Int,
  val viewCount: Int,
  val likesCount: Int,
  val commentsCount: Int,
  val isFeatured: Boolean,
  val isBreaking: Boolean,
  val isTrending: Boolean,
  val isDraft: Boolean,
  val isPublished: Boolean,
  val isBookmarked: Boolean,
  val isLiked: Boolean,
  val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val posterUrl: String,
  val category: String,
  val date: String,
  val startTime: String,
  val endTime: String,
  val venue: String,
  val city: String,
  val organizer: String,
  val contactEmail: String,
  val isSaved: Boolean,
  val hasReminder: Boolean,
  val attendeesCount: Int
)

@Entity(tableName = "videos")
data class VideoEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val videoUrl: String,
  val thumbnailUrl: String,
  val duration: String,
  val category: String,
  val authorName: String,
  val publishedAt: String,
  val viewCount: Int,
  val likesCount: Int,
  val isFeatured: Boolean,
  val isLiked: Boolean,
  val isBookmarked: Boolean
)
