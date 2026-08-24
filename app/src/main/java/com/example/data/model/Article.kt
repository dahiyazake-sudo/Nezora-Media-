package com.example.data.model

data class Article(
  val id: String,
  val headline: String,
  val subheadline: String = "",
  val content: String,
  val coverImageUrl: String,
  val authorName: String,
  val authorAvatarUrl: String = "",
  val category: String, // e.g. "News", "Technology", "Entertainment", "Interviews"
  val tags: List<String> = emptyList(),
  val publishedAt: String,
  val updatedAt: String = "",
  val readTimeMinutes: Int = 4,
  val viewCount: Int = 0,
  val likesCount: Int = 0,
  val commentsCount: Int = 0,
  val isFeatured: Boolean = false,
  val isBreaking: Boolean = false,
  val isTrending: Boolean = false,
  val isDraft: Boolean = false,
  val isPublished: Boolean = true,
  val embeddedImageUrls: List<String> = emptyList(),
  val embeddedVideoUrl: String? = null,
  val isLikedByMe: Boolean = false,
  val isBookmarkedByMe: Boolean = false
)
