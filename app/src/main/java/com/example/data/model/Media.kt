package com.example.data.model

data class Video(
  val id: String,
  val title: String,
  val description: String,
  val videoUrl: String,
  val thumbnailUrl: String,
  val duration: String, // e.g. "12:45"
  val category: String,
  val authorName: String,
  val publishedAt: String,
  val viewCount: Int = 0,
  val likesCount: Int = 0,
  val isFeatured: Boolean = false,
  val isLikedByMe: Boolean = false,
  val isBookmarkedByMe: Boolean = false,
  val tags: List<String> = emptyList()
)

data class PhotoItem(
  val id: String,
  val imageUrl: String,
  val caption: String,
  val photographer: String = ""
)

data class PhotoGallery(
  val id: String,
  val title: String,
  val description: String,
  val coverImageUrl: String,
  val photos: List<PhotoItem>,
  val category: String,
  val authorName: String,
  val publishedAt: String,
  val viewCount: Int = 0,
  val isFeatured: Boolean = false,
  val isBookmarkedByMe: Boolean = false
)
